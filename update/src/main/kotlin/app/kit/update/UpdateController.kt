package app.kit.update

import android.content.Context
import android.util.Log
import androidx.annotation.VisibleForTesting
import androidx.core.content.edit
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * What [UpdateSheet] and [UpdateCheckRow] show: nothing, a newer release, its download, a verified download in [Ready.file]
 * that the installer has not opened yet, or a failed download.
 */
sealed interface UpdateState {
    data object None : UpdateState
    data class Available(val update: AppUpdate) : UpdateState

    /** [progress] goes from 0 to 1. It is null while the size is unknown, and while [verifying], the check of the downloaded file. */
    data class Downloading(val update: AppUpdate, val progress: Float?, val verifying: Boolean = false) : UpdateState

    data class Ready(val update: AppUpdate, val file: File) : UpdateState
    data class Failed(val update: AppUpdate) : UpdateState
}

/** The last update check: never, running now, succeeded at [Done.time] (epoch milliseconds), or failed. */
sealed interface LastCheck {
    data object Never : LastCheck
    data object Checking : LastCheck
    data class Done(val time: Long) : LastCheck
    data object Failed : LastCheck
}

/** Automatic checks run at most once in this interval. */
const val UPDATE_CHECK_INTERVAL_MS = 24 * 60 * 60 * 1000L

/**
 * Checks [source] for a release newer than [currentVersion] (usually `BuildConfig.VERSION_NAME`),
 * downloads and verifies it, and opens the system installer. [scope] only sets the lifetime of the work, such as
 * `viewModelScope`. State changes run on the main thread. It stores the time and the result of the last successful check in the `kit_updates` preferences.
 * The first controller in a process deletes downloads left from an earlier run.
 */
class UpdateController(context: Context, private val scope: CoroutineScope, source: UpdateSource, private val currentVersion: String) {
    private val updates = GitHubUpdates(context, source)
    private val preferences = context.applicationContext.getSharedPreferences("kit_updates", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow<UpdateState>(UpdateState.None)
    val state: StateFlow<UpdateState> = _state.asStateFlow()
    private val _lastCheck = MutableStateFlow(
        preferences.getLong("succeeded", 0).let { if (it > 0) LastCheck.Done(it) else LastCheck.Never },
    )
    val lastCheck: StateFlow<LastCheck> = _lastCheck.asStateFlow()
    private val _visible = MutableStateFlow(false)

    /** Whether to show [UpdateSheet]. A found release shows it. [hide] and [show] change it, and the state stays. */
    val visible: StateFlow<Boolean> = _visible.asStateFlow()
    private var job: Job? = null
    private var checked = false

    @VisibleForTesting internal var latestUpdate: suspend () -> AppUpdate? = { updates.latest(currentVersion) }
    @VisibleForTesting internal var downloadUpdate: suspend (AppUpdate, suspend (UpdateState.Downloading) -> Unit) -> File = updates::download
    @VisibleForTesting internal var installUpdate: (File) -> Unit = updates::install

    @VisibleForTesting internal val cleanup: Job? =
        if (cacheCleared.compareAndSet(false, true)) scope.launch(Dispatchers.IO) { updates.clearCache() } else null

    companion object {
        @VisibleForTesting internal val cacheCleared = AtomicBoolean(false)
    }

    /**
     * Checks for a newer release, unless a check succeeded in the last [UPDATE_CHECK_INTERVAL_MS] and [force] is false.
     * It does nothing while a download is running. A verified download in [UpdateState.Ready] stays ready.
     * It offers a hidden release again. If the last check found a release, the first check of this controller always
     * runs, so the offer comes back at each launch until the user installs it.
     */
    fun check(now: Long = System.currentTimeMillis(), force: Boolean = false) {
        if (_lastCheck.value == LastCheck.Checking) return
        if (_state.value is UpdateState.Downloading) return
        val offerAgain = !checked && preferences.getBoolean("offered", false)
        if (!force && !offerAgain && now - preferences.getLong("succeeded", 0) in 0 until UPDATE_CHECK_INTERVAL_MS) return
        _lastCheck.value = LastCheck.Checking
        scope.launch(Dispatchers.Main.immediate) {
            val update = try {
                latestUpdate()
            } catch (cause: CancellationException) {
                throw cause
            } catch (cause: Exception) {
                Log.w("KitUpdate", cause.javaClass.name)
                _lastCheck.value = LastCheck.Failed
                return@launch
            }
            checked = true
            preferences.edit {
                putLong("succeeded", now)
                putBoolean("offered", update != null)
            }
            _lastCheck.value = LastCheck.Done(now)
            val offered = _state.value
            val free = offered == UpdateState.None ||
                !_visible.value && (offered is UpdateState.Available || offered is UpdateState.Failed)
            if (update != null && free) {
                _state.value = UpdateState.Available(update)
                _visible.value = true
            }
        }
    }

    /**
     * Downloads the offered release, then opens the system installer, unless the user hid the sheet.
     * A verified download waits in [UpdateState.Ready] and opens the installer again on each call, or downloads again if its file is gone. The installer may not open from the background.
     */
    fun install() {
        val update = when (val state = _state.value) {
            is UpdateState.Ready -> {
                if (state.file.exists()) {
                    open(state.file)
                    return
                }
                state.update
            }
            is UpdateState.Available -> state.update
            is UpdateState.Failed -> state.update
            else -> return
        }
        _state.value = UpdateState.Downloading(update, null)
        job = scope.launch(Dispatchers.Main.immediate) {
            var pending: File? = null
            try {
                val file = downloadUpdate(update) { progress ->
                    withContext(Dispatchers.Main.immediate) {
                        this@launch.ensureActive()
                        _state.value = progress
                    }
                }
                pending = file
                ensureActive()
                _state.value = UpdateState.Ready(update, file)
                pending = null
                if (_visible.value) open(file)
            } catch (cause: CancellationException) {
                throw cause
            } catch (cause: Exception) {
                ensureActive()
                Log.w("KitUpdate", cause.javaClass.name)
                _state.value = UpdateState.Failed(update)
            } finally {
                pending?.delete()
            }
        }
    }

    /** Shows the sheet again, such as from [UpdateCheckRow]. */
    fun show() {
        _visible.value = _state.value != UpdateState.None
    }

    /** Hides the sheet. A running download continues, and a verified download waits in [UpdateState.Ready]. */
    fun hide() {
        _visible.value = false
    }

    /** Cancels a running download and offers the release again. */
    fun cancel() {
        val downloading = _state.value as? UpdateState.Downloading ?: return
        job?.cancel()
        _state.value = UpdateState.Available(downloading.update)
    }

    /** Drops the offer, cancels a running download and deletes a verified download. */
    fun dismiss() {
        job?.cancel()
        _visible.value = false
        (_state.value as? UpdateState.Ready)?.file?.delete()
        _state.value = UpdateState.None
    }

    private fun open(file: File) {
        try {
            installUpdate(file)
        } catch (cause: CancellationException) {
            throw cause
        } catch (cause: Exception) {
            Log.w("KitUpdate", cause.javaClass.name)
        }
    }
}

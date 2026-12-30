package app.kit.ui

import android.app.LocaleManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.kit.theme.Space
import app.kit.theme.ThemeMode

/** Material opacity of disabled content. */
internal const val DisabledAlpha = 0.38f

private fun switchIcon(name: String, lines: PathBuilder.() -> Unit) = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).path(
    stroke = SolidColor(Color.Black),
    strokeLineWidth = 3f,
    strokeLineCap = StrokeCap.Round,
    strokeLineJoin = StrokeJoin.Round,
    pathBuilder = lines,
).build()

internal val SwitchOn = switchIcon("on") {
    moveTo(5f, 12.5f)
    lineTo(10f, 17.5f)
    lineTo(19f, 7f)
}

private val SwitchOff = switchIcon("off") {
    moveTo(6.5f, 6.5f)
    lineTo(17.5f, 17.5f)
    moveTo(17.5f, 6.5f)
    lineTo(6.5f, 17.5f)
}

/** A heading above a group of content. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.semantics { heading() },
    )
}

/** An icon on a tonal tile, 36 dp unless [modifier] sets a size. */
@Composable
fun IconTile(
    icon: Painter,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    Surface(color = color, contentColor = contentColor, shape = MaterialTheme.shapes.medium, modifier = modifier.size(36.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

/** A titled group of segmented rows. Give each row its index and the row count of the group. */
@Composable
fun SettingsGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Space.S8)) {
        if (title != null) SectionTitle(title, Modifier.padding(start = Space.S8))
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap), content = content)
    }
}

/**
 * One segmented settings row, [index] of [count] in its group. With [onCheckedChange], the whole
 * row is a switch for [checked]; with [onClick], a button; otherwise it only shows information.
 * The switch shows a check or a cross. The icon has no tile: 20 dp in `onSurfaceVariant`. With
 * [plainIcon] false, it sits on an [IconTile] in [tileColor] and [iconColor].
 */
@Composable
fun SettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    icon: Painter? = null,
    index: Int = 0,
    count: Int = 1,
    enabled: Boolean = true,
    tileColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    iconColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    plainIcon: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
    checked: Boolean = false,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val shapes = ListItemDefaults.segmentedShapes(index, count)
    val alpha = if (enabled) 1f else DisabledAlpha
    val tile: (@Composable () -> Unit)? = icon?.let {
        {
            if (plainIcon) {
                RowIcon(it, enabled)
            } else {
                IconTile(it, Modifier.size(40.dp).alpha(alpha), tileColor, iconColor)
            }
        }
    }
    val supporting: (@Composable () -> Unit)? = summary?.let { { Text(it) } }
    val headline: @Composable () -> Unit = { Text(title, style = MaterialTheme.typography.titleMedium) }
    val colors = ListItemDefaults.segmentedColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        selectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        selectedContentColor = MaterialTheme.colorScheme.onSurface,
        selectedSupportingContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedTrailingContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    )
    when {
        onCheckedChange != null -> SegmentedListItem(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier.semantics { role = Role.Switch },
            enabled = enabled,
            shapes = shapes,
            colors = colors,
            verticalAlignment = Alignment.CenterVertically,
            leadingContent = tile,
            supportingContent = supporting,
            trailingContent = trailing ?: {
                Switch(
                    checked = checked,
                    onCheckedChange = null,
                    thumbContent = { Icon(if (checked) SwitchOn else SwitchOff, null, Modifier.size(SwitchDefaults.IconSize)) },
                    enabled = enabled,
                )
            },
            content = headline,
        )
        onClick != null -> SegmentedListItem(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shapes = shapes,
            colors = colors,
            verticalAlignment = Alignment.CenterVertically,
            leadingContent = tile,
            supportingContent = supporting,
            trailingContent = trailing,
            content = headline,
        )
        else -> SegmentedListItem(
            modifier = modifier,
            enabled = enabled,
            shapes = shapes,
            colors = colors,
            verticalAlignment = Alignment.CenterVertically,
            leadingContent = tile,
            supportingContent = supporting,
            trailingContent = trailing,
            content = headline,
        )
    }
}

/**
 * The theme setting as a segmented row, [index] of [count] in its group: [title] above
 * [ChoiceButtons] for System, Light and Dark.
 */
@Composable
fun ThemePicker(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    title: String,
    label: @Composable (ThemeMode) -> String,
    modifier: Modifier = Modifier,
    icon: (@Composable (ThemeMode) -> Painter)? = null,
    index: Int = 0,
    count: Int = 1,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = ListItemDefaults.segmentedShapes(index, count).shape,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(start = Space.S16, end = Space.S16, top = Space.S12, bottom = Space.S16)) {
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = Space.S8))
            ChoiceButtons(
                choices = ThemeMode.entries.map { Choice(label(it), icon = icon?.invoke(it)) },
                selected = themeMode.ordinal,
                onSelect = { onThemeModeChange(ThemeMode.entries[it]) },
            )
        }
    }
}

/** Whether the device has wallpaper colors (Android 12+). Without them, [DynamicColorRow] shows nothing. */
@get:ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
val dynamicColorAvailable: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/** Whether Android has a language setting for each app (Android 13+). Without it, [LanguageRow] shows nothing. */
@get:ChecksSdkIntAtLeast(api = Build.VERSION_CODES.TIRAMISU)
val appLanguageAvailable: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/**
 * The dynamic color switch, [index] of [count] in its group: pass [checked] to `KitTheme(dynamicColor = ...)`.
 * It shows nothing before Android 12, so count it only when [dynamicColorAvailable].
 */
@Composable
fun DynamicColorRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    summary: String,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    index: Int = 0,
    count: Int = 1,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    SettingsRow(title, modifier, summary, icon, index, count, checked = checked, onCheckedChange = onCheckedChange)
}

/**
 * The app language row, [index] of [count] in its group. It opens Android's language setting for this
 * app, and does nothing on a device without that screen. [summary] gets the current language, named in
 * that language, and whether the user set it for this app (else it follows the device). The app lists
 * its locales with `generateLocaleConfig` or `android:localeConfig`. It shows nothing before Android 13,
 * so count it only when [appLanguageAvailable]. Pass [openIcon] to show at the end of the row that it leaves the app.
 */
@Composable
fun LanguageRow(
    title: String,
    summary: @Composable (language: String, setForApp: Boolean) -> String,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    index: Int = 0,
    count: Int = 1,
    openIcon: Painter? = null,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val language = locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }
    fun read() = context.getSystemService(LocaleManager::class.java)?.applicationLocales?.isEmpty == false
    var setForApp by remember { mutableStateOf(read()) }
    LifecycleResumeEffect(Unit) {
        setForApp = read()
        onPauseOrDispose {}
    }
    val trailing: (@Composable () -> Unit)? = openIcon?.let { { Icon(it, contentDescription = null, Modifier.size(20.dp)) } }
    SettingsRow(title, modifier, summary(language, setForApp), icon, index, count, trailing = trailing, onClick = {
        try {
            context.startActivity(Intent(Settings.ACTION_APP_LOCALE_SETTINGS, Uri.fromParts("package", context.packageName, null)))
        } catch (_: ActivityNotFoundException) {
        }
    })
}

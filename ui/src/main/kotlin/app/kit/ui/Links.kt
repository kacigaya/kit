package app.kit.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri

private val LinkSchemes = setOf("https", "http", "mailto", "tel")

/**
 * Opens [uri] in another app. Only web, mail and phone links leave the app: `intent:`, `file:`,
 * `content:` and other schemes are dropped. Returns false when the link is dropped or no app handles it.
 */
fun openLink(context: Context, uri: Uri): Boolean {
    val link = uri.normalizeScheme()
    if (link.scheme !in LinkSchemes) return false
    val intent = Intent(Intent.ACTION_VIEW, link)
        .addCategory(Intent.CATEGORY_BROWSABLE)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}

/** [openLink] for a URL string, such as a [ProjectLinks] page. */
fun openLink(context: Context, url: String): Boolean = openLink(context, url.toUri())

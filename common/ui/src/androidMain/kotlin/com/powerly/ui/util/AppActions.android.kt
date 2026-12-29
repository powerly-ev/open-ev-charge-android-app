package com.powerly.ui.util

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.powerly.logging.AppLog

private const val TAG = "AppActions"

@Composable
actual fun rememberAppActions(): AppActions {
    val activity = LocalActivity.current
    return remember(activity) { AndroidAppActions(activity) }
}

private class AndroidAppActions(private val activity: Activity?) : AppActions {
    override fun share(text: String, subject: String) {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            activity?.startActivity(Intent.createChooser(shareIntent, null))
        } catch (e: Exception) {
            AppLog.e(TAG, "can't share", e)
        }
    }

    override fun copy(text: String, label: String) {
        val clipboard = activity?.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    override val close: () -> Unit = { activity?.finish() }
}

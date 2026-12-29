package com.powerly.ui.dialogs.webview

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.multiplatform.webview.web.WebView
import com.multiplatform.webview.web.rememberWebViewState
import com.powerly.resources.Res
import com.powerly.resources.arrow_back
import com.powerly.ui.screen.MyScreen
import com.powerly.ui.screen.ScreenHeader

@Composable
fun WebViewScreen(
    url: String,
    title: String,
    onClose: () -> Unit
) {
    MyScreen(
        header = {
            ScreenHeader(
                title = title,
                onClose = onClose,
                closeIcon = Res.drawable.arrow_back
            )
        }
    ) {
        WebView(
            state = rememberWebViewState(url),
            modifier = Modifier.fillMaxSize()
        )
    }
}

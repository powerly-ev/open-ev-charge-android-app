package com.powerly.user.presentation.welcome.agreement

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.powerly.resources.Res
import com.powerly.resources.welcome_privacy_policy
import com.powerly.resources.welcome_terms_condition
import com.powerly.ui.dialogs.MyProgressView
import com.powerly.ui.dialogs.webview.WebViewPage
import com.powerly.ui.dialogs.webview.WebViewScreen
import com.powerly.ui.util.BackHandler
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

private const val TAG = "UserAgreementDialog"

@Composable
internal fun UserAgreementDialog(
    viewModel: UserAgreementViewModel = koinViewModel(),
    type: Int,
    onDismiss: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var webViewPage by remember { mutableStateOf<WebViewPage?>(null) }

    fun getUserAgreement(type: Int) {
        coroutineScope.launch {
            val title = if (type == 1) {
                getString(Res.string.welcome_privacy_policy)
            } else {
                getString(Res.string.welcome_terms_condition)
            }
            val url = viewModel.getUserAgreementLink(type).orEmpty()
            webViewPage = WebViewPage(
                url = url,
                title = title
            )
        }
    }

    LaunchedEffect(Unit) {
        getUserAgreement(type)
    }

    BackHandler(enabled = true, onBack = {})

    if (webViewPage != null) WebViewScreen(
        url = webViewPage!!.url,
        title = webViewPage!!.title,
        onClose = onDismiss
    ) else MyProgressView()

}

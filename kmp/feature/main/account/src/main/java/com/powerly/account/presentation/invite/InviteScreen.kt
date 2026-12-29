package com.powerly.account.presentation.invite

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.powerly.resources.Res
import com.powerly.resources.app_name
import com.powerly.ui.util.rememberAppActions
import io.github.alexzhirkevich.qrose.options.QrOptions
import io.github.alexzhirkevich.qrose.rememberQrCodePainter
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun InviteScreen(
    viewModel: InviteViewModel = koinViewModel(),
    onBack: () -> Unit
) {
    val appActions = rememberAppActions()
    val appName = stringResource(Res.string.app_name)
    val qrOptions = remember { QrOptions() }
    val qrPainter = rememberQrCodePainter(viewModel.appLink, qrOptions)

    InviteScreenContent(
        qrPainter = qrPainter,
        onShare = { appActions.share(viewModel.appLink, appName) },
        onCopyLink = { appActions.copy(viewModel.appLink, appName) },
        onClose = onBack
    )
}

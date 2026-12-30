package com.powerly.account.presentation.invite

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.powerly.resources.Res
import com.powerly.resources.copy_code
import com.powerly.resources.ic_copy
import com.powerly.resources.ic_share
import com.powerly.resources.invite
import com.powerly.resources.invite_QR_description
import com.powerly.resources.invite_link_copied
import com.powerly.resources.scan
import com.powerly.resources.share_code
import com.powerly.ui.components.ButtonLarge
import com.powerly.ui.screen.MyScreen
import com.powerly.ui.screen.ScreenHeader
import com.powerly.ui.screen.WideScreenPreviews
import com.powerly.ui.theme.AppTheme
import com.powerly.ui.theme.MyColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Preview
@WideScreenPreviews
@Composable
private fun InviteScreenPreview() {
    AppTheme {
        InviteScreenContent(
            qrPainter = painterResource(Res.drawable.scan),
            onClose = {},
            onShare = {},
            onCopyLink = {}
        )
    }
}

@Composable
fun InviteScreenContent(
    qrPainter: Painter,
    onCopyLink: () -> Unit,
    onShare: () -> Unit,
    onClose: () -> Unit
) {
    MyScreen(
        modifier = Modifier.padding(16.dp),
        verticalScroll = true,
        header = {
            ScreenHeader(
                title = stringResource(Res.string.invite),
                onClose = onClose,
                showDivider = true
            )
        }
    ) {
        SectionQrCode(qrPainter)
        Text(
            text = stringResource(Res.string.invite_QR_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        SectionButtons(onShare, onCopyLink)
    }
}

@Composable
private fun ColumnScope.SectionQrCode(qrPainter: Painter) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
    ) {
        Image(
            painter = qrPainter,
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 400.dp)
                .fillMaxWidth(0.8f)
                .aspectRatio(1f)
                .align(Alignment.Center),
            contentDescription = ""
        )
    }
}

@Composable
private fun SectionButtons(
    onShare: () -> Unit,
    onCopyLink: () -> Unit
) {
    ButtonLarge(
        text = stringResource(Res.string.share_code),
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        icon = Res.drawable.ic_share,
        layoutDirection = LayoutDirection.Rtl,
        onClick = onShare
    )
    var linkCopied by remember { mutableStateOf(false) }
    ButtonLarge(
        text = stringResource(
            if (linkCopied) Res.string.invite_link_copied
            else Res.string.copy_code
        ),
        color = if (linkCopied) MaterialTheme.colorScheme.tertiary
        else MaterialTheme.colorScheme.secondary,
        enabled = { linkCopied.not() },
        layoutDirection = LayoutDirection.Rtl,
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        icon = Res.drawable.ic_copy,
        border = BorderStroke(2.dp, color = MyColors.borderColor),
        background = Color.White,
        onClick = {
            linkCopied = true
            onCopyLink()
        }
    )
}

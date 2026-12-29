package com.powerly.splash.presentation.update

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.powerly.resources.Res
import com.powerly.resources.ic_alert
import com.powerly.resources.update_force_desc1
import com.powerly.resources.update_force_desc2
import com.powerly.resources.update_now
import com.powerly.resources.update_required
import com.powerly.ui.components.ButtonLarge
import com.powerly.ui.components.MyIcon
import com.powerly.ui.extensions.asPadding
import com.powerly.ui.screen.MyScreen
import com.powerly.ui.screen.ScreenHeader
import com.powerly.ui.theme.AppTheme
import com.powerly.ui.theme.MyColors
import org.jetbrains.compose.resources.stringResource

@Preview
@Composable
private fun UpdateAppScreenPreview() {
    AppTheme {
        UpdateAppScreenContent(
            appVersion = "Powerly 0.1.4",
            onUpdate = {}
        )
    }
}

@Composable
internal fun UpdateAppScreenContent(
    appVersion: String,
    onUpdate: () -> Unit
) {
    MyScreen(
        header = {
            ScreenHeader(
                title = stringResource(Res.string.update_required),
                closeIcon = null,
                showDivider = true
            )
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        spacing = 16.dp,
        modifier = Modifier.padding(16.dp),
        footerPadding = 16.dp.asPadding,
        footer = {
            ButtonLarge(
                text = stringResource(Res.string.update_now),
                modifier = Modifier.fillMaxWidth(),
                onClick = onUpdate
            )
        }
    ) {
        MyIcon(
            icon = Res.drawable.ic_alert,
            modifier = Modifier.size(150.dp),
            tint = MyColors.red
        )
        Text(
            text = appVersion,
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(Res.string.update_force_desc1),
            color = MaterialTheme.colorScheme.tertiary,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.fillMaxWidth(0.80f),
            textAlign = TextAlign.Justify
        )
        Text(
            text = stringResource(Res.string.update_force_desc2),
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

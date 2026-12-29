package com.powerly.payment.presentation.paymentMethods.add

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.powerly.resources.Res
import com.powerly.resources.card_scanner
import com.powerly.resources.payment_card_add
import com.powerly.resources.payment_card_scan
import com.powerly.stripe.CardDetails
import com.powerly.stripe.CardInput
import com.powerly.ui.components.ButtonLarge
import com.powerly.ui.dialogs.loading.ScreenState
import com.powerly.ui.dialogs.loading.rememberScreenState
import com.powerly.ui.extensions.isPreview
import com.powerly.ui.screen.MyScreen
import com.powerly.ui.screen.ScreenHeader
import com.powerly.ui.theme.AppTheme
import com.powerly.ui.theme.MyColors
import com.powerly.ui.theme.myBorder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.jetbrains.compose.resources.stringResource

private const val TAG = "AddPaymentScreen"

@Preview
@Composable
private fun AddPaymentScreenPreview() {
    AppTheme {
        AddPaymentScreenContent(
            cardNumber = flow { emit("") },
            onAddCard = {},
            onScanCard = {},
            onClose = {}
        )
    }
}

@Composable
internal fun AddPaymentScreenContent(
    screenState: ScreenState = rememberScreenState(),
    cardNumber: Flow<String>,
    onAddCard: (CardDetails) -> Unit,
    onScanCard: () -> Unit,
    onClose: () -> Unit
) {
    var cardParms by remember {
        mutableStateOf<CardDetails?>(null)
    }

    MyScreen(
        screenState = screenState,
        header = {
            ScreenHeader(
                title = stringResource(Res.string.payment_card_add),
                onClose = onClose
            )
        },
        spacing = 16.dp,
        modifier = Modifier.padding(16.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            border = myBorder
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = 8.dp,
                        horizontal = 16.dp
                    )
            ) {
                if (isPreview().not()) CardInput(
                    cardNumber = cardNumber,
                    onFillCard = { cardParms = it }
                ) else Text(
                    text = "Card Input Preview",
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .align(Alignment.CenterStart)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        ButtonLarge(
            text = stringResource(Res.string.payment_card_add),
            color = Color.White,
            modifier = Modifier.fillMaxWidth(),
            background = MaterialTheme.colorScheme.secondary,
            disabledBackground = MaterialTheme.colorScheme.secondary,
            enabled = { cardParms != null },
            onClick = { cardParms?.let { onAddCard(it) } }
        )
        ButtonLarge(
            text = stringResource(Res.string.payment_card_scan),
            color = MaterialTheme.colorScheme.secondary,
            layoutDirection = LayoutDirection.Rtl,
            icon = Res.drawable.card_scanner,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Medium
            ),
            background = MyColors.grey200,
            onClick = onScanCard
        )
    }
}

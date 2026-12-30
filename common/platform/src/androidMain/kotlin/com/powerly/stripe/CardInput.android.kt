package com.powerly.stripe

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.stripe.android.view.CardInputWidget
import kotlinx.coroutines.flow.Flow

@Composable
actual fun CardInput(
    cardNumber: Flow<String>,
    onFillCard: (CardDetails?) -> Unit,
    modifier: Modifier
) {
    val currentOnFillCard by rememberUpdatedState(onFillCard)
    var inputWidget by remember { mutableStateOf<CardInputWidget?>(null) }

    LaunchedEffect(Unit) {
        cardNumber.collect { card ->
            inputWidget?.setCardNumber(card)
            inputWidget?.requestFocus()
        }
    }

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            CardInputWidget(context).apply {
                inputWidget = this
                postalCodeEnabled = false
                setCardValidCallback { isValid, _ ->
                    val card = if (isValid) paymentMethodCard else null
                    currentOnFillCard(card?.let { CardDetails(it) })
                }
            }
        }
    )
}

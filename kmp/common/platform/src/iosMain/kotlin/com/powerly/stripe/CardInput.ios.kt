package com.powerly.stripe

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.coroutines.flow.Flow

@Composable
actual fun CardInput(
    cardNumber: Flow<String>,
    onFillCard: (CardDetails?) -> Unit,
    modifier: Modifier
) {
    val bridge = remember { StripeSetup.bridge }
    if (bridge == null) {
        CardInputUnavailable(modifier)
        return
    }

    val currentOnFillCard by rememberUpdatedState(onFillCard)
    val cardInput = remember {
        bridge.makeCardInput { card -> currentOnFillCard(card?.let { CardDetails(it) }) }
    }

    LaunchedEffect(Unit) {
        cardNumber.collect { bridge.fillCardNumber(cardInput, it) }
    }

    UIKitView(
        factory = { cardInput },
        modifier = modifier.fillMaxWidth().height(48.dp)
    )
}

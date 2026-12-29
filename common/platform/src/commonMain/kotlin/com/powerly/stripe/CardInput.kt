package com.powerly.stripe

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.powerly.resources.Res
import com.powerly.resources.payment_card_unavailable
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource

/**
 * Stripe's card field. Shows a message on web.
 *
 * @param cardNumber Card numbers to fill in, ex: from the scanner.
 * @param onFillCard Called with the card once it is complete, and with null when it no longer is.
 */
@Composable
expect fun CardInput(
    cardNumber: Flow<String>,
    onFillCard: (CardDetails?) -> Unit,
    modifier: Modifier = Modifier
)

@Composable
internal fun CardInputUnavailable(modifier: Modifier) {
    Text(
        text = stringResource(Res.string.payment_card_unavailable),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.tertiary,
        modifier = modifier.padding(vertical = 16.dp)
    )
}

package com.powerly.stripe

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlinx.coroutines.flow.Flow
import org.koin.core.module.Module
import org.koin.dsl.module

actual val stripeModule: Module = module {
    single<PaymentManager> { WebPaymentManager }
}

/** Placeholder. */
private object WebPaymentManager : PaymentManager {
    override fun createToken(
        card: CardDetails,
        onSuccess: (tokenId: String) -> Unit,
        onError: (message: String) -> Unit
    ) = onError(NOT_INITIALIZED)

    override fun handleNextActionForPayment(
        clientSecret: String,
        onResult: (PaymentResult) -> Unit
    ) = onResult(PaymentResult.Failed(NOT_INITIALIZED))

    override fun showCardScanner(onResult: (cardNumber: String) -> Unit) = Unit
}

/** Placeholder. */
@Composable
actual fun CardInput(
    cardNumber: Flow<String>,
    onFillCard: (CardDetails?) -> Unit,
    modifier: Modifier
) = CardInputUnavailable(modifier)

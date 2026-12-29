package com.powerly.stripe

import com.powerly.logging.AppLog
import org.koin.core.module.Module
import org.koin.dsl.module

private const val TAG = "PaymentManager"

actual val stripeModule: Module = module {
    single<PaymentManager> { IosPaymentManager() }
}

private class IosPaymentManager : PaymentManager {

    override fun createToken(
        card: CardDetails,
        onSuccess: (tokenId: String) -> Unit,
        onError: (message: String) -> Unit
    ) {
        val bridge = StripeSetup.bridge ?: return onError(NOT_INITIALIZED)
        AppLog.i(TAG, "createToken")
        bridge.createToken(card.params) { tokenId, error ->
            if (tokenId != null) {
                AppLog.v(TAG, "payment-method $tokenId")
                onSuccess(tokenId)
            } else {
                AppLog.e(TAG, "can't create the token - $error")
                onError(error.orEmpty())
            }
        }
    }

    override fun handleNextActionForPayment(
        clientSecret: String,
        onResult: (PaymentResult) -> Unit
    ) {
        AppLog.v(TAG, "handleNextActionForPayment - $clientSecret")
        val bridge = StripeSetup.bridge
            ?: return onResult(PaymentResult.Failed(NOT_INITIALIZED))
        // the SDK stops debug builds when the secret is missing
        if (clientSecret.isBlank()) onResult(PaymentResult.Failed("No client secret"))
        else bridge.handleNextAction(clientSecret, onResult)
    }

    override fun showCardScanner(onResult: (cardNumber: String) -> Unit) {
        AppLog.v(TAG, "showCardScanner")
        StripeSetup.bridge?.scanCard(onResult)
    }
}

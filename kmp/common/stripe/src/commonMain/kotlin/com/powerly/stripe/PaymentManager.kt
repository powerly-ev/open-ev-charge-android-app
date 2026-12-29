package com.powerly.stripe

import org.koin.core.module.Module

/** Payment operations with the Stripe SDK. Every operation fails on web. */
interface PaymentManager {

    /** Creates a payment token for the card. */
    fun createToken(
        card: CardDetails,
        onSuccess: (tokenId: String) -> Unit,
        onError: (message: String) -> Unit
    )

    /**
     * Handles the next action of a payment intent, such as the bank's confirmation page.
     *
     * @param clientSecret The client secret of the payment intent.
     */
    fun handleNextActionForPayment(clientSecret: String, onResult: (PaymentResult) -> Unit)

    /** Opens the card scanner. [onResult] gets the card number, and isn't called when the user cancels. */
    fun showCardScanner(onResult: (cardNumber: String) -> Unit)
}

sealed class PaymentResult {
    data object Completed : PaymentResult()
    data object Canceled : PaymentResult()
    data class Failed(val message: String) : PaymentResult()
}

/** A complete card from [CardInput]. Holds the card object of the platform's Stripe SDK. */
class CardDetails internal constructor(internal val params: Any)

/** Provides [PaymentManager]. Needs the `Context` on Android. */
expect val stripeModule: Module

internal const val NOT_INITIALIZED = "Stripe is not initialized"

package com.powerly.stripe

import com.powerly.core.config.BuildInfo
import platform.UIKit.UIView

/**
 * The Stripe iOS SDK, which only Swift can call. `app/ios` implements it.
 * Results are delivered on the main thread.
 */
interface StripeBridge {

    fun start(publishableKey: String)

    /** Creates the card field. [onChange] gets the card once it is complete, and null when it no longer is. */
    fun makeCardInput(onChange: (card: Any?) -> Unit): UIView

    fun fillCardNumber(cardInput: UIView, number: String)

    /** Creates a token for a card of [makeCardInput]. */
    fun createToken(card: Any, onResult: (tokenId: String?, error: String?) -> Unit)

    fun handleNextAction(clientSecret: String, onResult: (PaymentResult) -> Unit)

    fun scanCard(onResult: (cardNumber: String) -> Unit)
}

/** Holds the [StripeBridge]. Without one the card field shows a message and payments fail. */
object StripeSetup {
    internal var bridge: StripeBridge? = null
        private set

    /** Call it when the app starts. */
    fun start(bridge: StripeBridge) {
        val publishableKey = BuildInfo.STRIP_PUBLISHABLE_KEY
        if (publishableKey.isBlank()) return
        bridge.start(publishableKey)
        this.bridge = bridge
    }
}

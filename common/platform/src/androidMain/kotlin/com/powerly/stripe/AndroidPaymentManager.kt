// Stripe marks CardScanSheet as internal to its own libraries
@file:Suppress("RestrictedApi")

package com.powerly.stripe

import android.content.Context
import androidx.activity.ComponentActivity
import com.powerly.core.config.BuildInfo
import com.powerly.logging.AppLog
import com.stripe.android.ApiResultCallback
import com.stripe.android.PaymentConfiguration
import com.stripe.android.Stripe
import com.stripe.android.model.CardParams
import com.stripe.android.model.PaymentMethodCreateParams
import com.stripe.android.model.Token
import com.stripe.android.payments.paymentlauncher.PaymentLauncher
import com.stripe.android.stripecardscan.cardscan.CardScanSheet
import com.stripe.android.stripecardscan.cardscan.CardScanSheetResult
import org.koin.core.module.Module
import org.koin.dsl.module
import com.stripe.android.payments.paymentlauncher.PaymentResult as StripePaymentResult

private const val TAG = "PaymentManager"

actual val stripeModule: Module = module {
    single<PaymentManager> {
        AndroidPaymentManager(get<Context>(), BuildInfo.STRIP_PUBLISHABLE_KEY)
    }
}

/** The screens Stripe opens. They belong to the activity, so [initPayment] creates them. */
private object Launchers {
    var payment: PaymentLauncher? = null
    var paymentCallback: ((PaymentResult) -> Unit)? = null
    var cardScanner: CardScanSheet? = null
    var scannerCallback: ((String) -> Unit)? = null
}

/** Prepares the bank confirmation and the card scanner. Call it from the activity's `onCreate`. */
fun initPayment(activity: ComponentActivity) {
    val publishableKey = BuildInfo.STRIP_PUBLISHABLE_KEY
    if (publishableKey.isBlank()) return

    Launchers.payment = PaymentLauncher.create(
        activity = activity,
        publishableKey = publishableKey,
        callback = { result -> Launchers.paymentCallback?.invoke(result.toPaymentResult()) }
    )
    Launchers.cardScanner = CardScanSheet.create(
        from = activity,
        cardScanSheetResultCallback = { result ->
            AppLog.i(TAG, "card scan - ${result::class.simpleName}")
            if (result is CardScanSheetResult.Completed) {
                Launchers.scannerCallback?.invoke(result.scannedCard.pan)
            }
        }
    )
}

private fun StripePaymentResult.toPaymentResult(): PaymentResult = when (this) {
    is StripePaymentResult.Completed -> PaymentResult.Completed
    is StripePaymentResult.Canceled -> PaymentResult.Canceled
    is StripePaymentResult.Failed -> PaymentResult.Failed(throwable.message.orEmpty())
}

/** The same card, in the form Stripe creates a token from. */
private fun PaymentMethodCreateParams.Card.toCardParams(): CardParams {
    val card = toParamMap()
    return CardParams(
        number = card["number"] as String,
        expMonth = card["exp_month"] as Int,
        expYear = card["exp_year"] as Int,
        cvc = card["cvc"] as? String
    )
}

private class AndroidPaymentManager(context: Context, publishableKey: String) : PaymentManager {

    private var stripe: Stripe? = null

    init {
        if (publishableKey.isNotBlank()) {
            PaymentConfiguration.init(context, publishableKey)
            stripe = Stripe(context.applicationContext, publishableKey)
        }
    }

    override fun createToken(
        card: CardDetails,
        onSuccess: (tokenId: String) -> Unit,
        onError: (message: String) -> Unit
    ) {
        val stripe = stripe ?: return onError(NOT_INITIALIZED)
        AppLog.i(TAG, "createToken")
        stripe.createCardToken(
            cardParams = (card.params as PaymentMethodCreateParams.Card).toCardParams(),
            callback = object : ApiResultCallback<Token> {
                override fun onSuccess(result: Token) {
                    AppLog.v(TAG, "payment-method ${result.id}")
                    onSuccess(result.id)
                }

                override fun onError(e: Exception) {
                    AppLog.e(TAG, "can't create the token", e)
                    onError(e.message.orEmpty())
                }
            }
        )
    }

    override fun handleNextActionForPayment(
        clientSecret: String,
        onResult: (PaymentResult) -> Unit
    ) {
        AppLog.v(TAG, "handleNextActionForPayment - $clientSecret")
        val launcher = Launchers.payment ?: return onResult(PaymentResult.Failed(NOT_INITIALIZED))
        Launchers.paymentCallback = onResult
        launcher.handleNextActionForPaymentIntent(clientSecret)
    }

    override fun showCardScanner(onResult: (cardNumber: String) -> Unit) {
        AppLog.v(TAG, "showCardScanner")
        Launchers.scannerCallback = onResult
        Launchers.cardScanner?.present()
    }
}

package com.powerly.payment.presentation.balance.add

import androidx.compose.runtime.Composable
import com.powerly.payment.domain.model.StripCard
import com.powerly.resources.Res
import com.powerly.resources.balance
import com.powerly.resources.ic_payment_balance
import com.powerly.resources.ic_payment_cash_logo
import com.powerly.resources.icon_card
import com.powerly.resources.mada_card
import com.powerly.resources.order_payment_method
import com.powerly.resources.payment_cash_on_delivery
import com.powerly.resources.payment_paypal
import com.powerly.resources.paypal
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun paymentMethodDetails(
    card: StripCard?,
    shortTitle: Boolean = true
): Pair<String, DrawableResource> {
    val title: String
    val icon: DrawableResource
    when (card?.paymentType) {
        StripCard.CASH_ON_DELIVERY -> {
            title = stringResource(Res.string.payment_cash_on_delivery)
            icon = Res.drawable.ic_payment_cash_logo
        }

        StripCard.PAYMENT_METHOD_CARD -> {
            title = if (shortTitle) card.paymentOption
            else "${card.paymentOption} ${card.cardNumber}"
            icon = if (card.isMada) Res.drawable.mada_card
            else Res.drawable.icon_card
        }

        StripCard.PAYPAL -> {
            title = stringResource(Res.string.payment_paypal)
            icon = Res.drawable.paypal
        }

        StripCard.PAYMENT_METHOD_BALANCE -> {
            title = stringResource(Res.string.balance)
            icon = Res.drawable.ic_payment_balance
        }

        else -> {
            title = stringResource(Res.string.order_payment_method)
            icon = Res.drawable.ic_payment_cash_logo
        }
    }
    return Pair(title, icon)
}

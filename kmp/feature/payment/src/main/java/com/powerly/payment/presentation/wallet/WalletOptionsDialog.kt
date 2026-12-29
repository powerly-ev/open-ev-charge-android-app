package com.powerly.payment.presentation.wallet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import com.powerly.payment.domain.model.StripCard
import com.powerly.payment.presentation.wallet.Item
import com.powerly.resources.Res
import com.powerly.resources.balance_add
import com.powerly.resources.payment_card
import com.powerly.resources.payment_make_default
import com.powerly.resources.remove
import com.powerly.ui.dialogs.MyDialogState
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WalletOptionsDialog(
    state: MyDialogState,
    card: () -> StripCard?,
    onRemove: () -> Unit,
    onMakeDefault: () -> Unit,
) {
    val title = stringResource(Res.string.payment_card)
    val options = remember { mutableStateListOf<Item>() }

    suspend fun initCard(card: StripCard) {
        options.clear()
        val paymentType = card.paymentType
        if (paymentType == -1) return

        val defaultItem = Item(
            getString(Res.string.payment_make_default),
            selected = card.default,
            id = "0"
        )
        when (paymentType) {
            StripCard.PAYMENT_METHOD_CARD -> {
                options.add(defaultItem)
                options.add(Item(getString(Res.string.remove), id = "2"))
            }

            StripCard.PAYMENT_METHOD_BALANCE -> {
                options.add(defaultItem)
                options.add(Item(getString(Res.string.balance_add), id = "3"))
            }

            else -> options.add(defaultItem)
        }
    }

    LaunchedEffect(card()) {
        card()?.let { initCard(it) }
    }

    WalletOptionsDialogContent(
        title = title,
        options = options,
        onSelect = {
            if (it.id == "0") onMakeDefault()
            else if (it.id == "2") onRemove()
            state.dismiss()
        },
        state = state
    )
}

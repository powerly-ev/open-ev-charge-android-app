package com.powerly.payment.presentation.balance.add

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.powerly.core.domain.model.asErrorMessage
import com.powerly.payment.presentation.PaymentViewModel
import com.powerly.resources.Res
import com.powerly.resources.balance_refill_select_method
import com.powerly.resources.payment_failed
import com.powerly.ui.dialogs.alert.AlertDialogProperties
import com.powerly.ui.dialogs.alert.MyAlertDialog
import com.powerly.ui.dialogs.loading.rememberScreenState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AddBalanceScreen(
    viewModel: AddBalanceViewModel,
    sharedViewModel: PaymentViewModel,
    addPaymentMethod: () -> Unit,
    selectPaymentMethod: () -> Unit,
    onBack: () -> Unit
) {
    val selectMethodMessage = stringResource(Res.string.balance_refill_select_method)
    val coroutineScope = rememberCoroutineScope()
    val screenState = rememberScreenState()
    val currency by remember { sharedViewModel.userCurrency }
    val balanceItem by remember { sharedViewModel.balanceItem }
    var defaultPaymentMethod by remember { sharedViewModel.defaultPaymentMethod }
    val paymentFailureDialog = remember { viewModel.paymentFailureDialog }

    fun refillBalance() {
        if (defaultPaymentMethod == null) {
            screenState.showMessage(selectMethodMessage.asErrorMessage)
            return
        }
        coroutineScope.launch {
            screenState.loading = true
            val refilled = viewModel.refillBalance(
                offerId = balanceItem.id,
                stripCard = defaultPaymentMethod!!
            )
            screenState.loading = false
            if (refilled) screenState.showSuccess { onBack() }
        }
    }

    LaunchedEffect(Unit) {
        sharedViewModel.loadPaymentMethods()
        if (sharedViewModel.paymentMethods.isEmpty()) addPaymentMethod()
    }

    MyAlertDialog(
        state = paymentFailureDialog,
        title = stringResource(Res.string.payment_failed),
        positiveButtonClick = {},
        properties = AlertDialogProperties(
            type = AlertDialogProperties.MODAL_DIALOG
        )
    )

    AddBalanceScreenContent(
        screenState = screenState,
        balanceItem = balanceItem.apply { this.currency = currency },
        paymentMethod = { defaultPaymentMethod },
        onAddBalance = ::refillBalance,
        onSelectMethod = selectPaymentMethod,
        onClose = onBack
    )
}

package com.powerly.payment.presentation.balance.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.powerly.core.domain.model.Message
import com.powerly.core.domain.repository.UserRepository
import com.powerly.logging.AppLog
import com.powerly.payment.domain.model.BalanceRefillStatus
import com.powerly.payment.domain.model.StripCard
import com.powerly.payment.domain.repository.BalanceRepository
import com.powerly.resources.Res
import com.powerly.resources.payment_failed
import com.powerly.stripe.PaymentManager
import com.powerly.stripe.PaymentResult
import com.powerly.ui.dialogs.alert.initAlertDialogState
import io.ktor.http.parseQueryString
import kotlin.coroutines.resume
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.jetbrains.compose.resources.getString
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class AddBalanceViewModel(
    private val userRepository: UserRepository,
    private val balanceRepository: BalanceRepository,
    private val paymentManager: PaymentManager,
) : ViewModel() {

    val paymentFailureDialog = initAlertDialogState()

    suspend fun refillBalance(offerId: Int, stripCard: StripCard): Boolean {
        val result = balanceRepository.refillBalance(
            offerId = offerId,
            paymentMethodId = stripCard.id
        )
        return when (result) {
            is BalanceRefillStatus.Error -> {
                paymentFailureDialog.show(result.msg.value)
                false
            }

            is BalanceRefillStatus.Authenticate -> {
                val authenticated = authenticatePayment(
                    redirectUrl = result.redirectUrl,
                    message = result.message
                )
                if (authenticated) updateBalanceValue(result.balance)
                authenticated
            }

            is BalanceRefillStatus.Success -> {
                updateBalanceValue(result.balance)
                true
            }

            else -> false
        }
    }

    private fun updateBalanceValue(newBalance: Double) {
        viewModelScope.launch {
            userRepository.updateLocallBalance(newBalance)
        }
    }

    private suspend fun authenticatePayment(
        redirectUrl: String,
        message: Message
    ): Boolean {
        val query = redirectUrl.substringAfter('?', "").substringBefore('#')
        val clientSecret = parseQueryString(query)["payment_intent_client_secret"].orEmpty()
        AppLog.v(TAG, " clientSecret - $clientSecret")
        val result = suspendCancellableCoroutine<PaymentResult> { continuation ->
            paymentManager.handleNextActionForPayment(
                clientSecret = clientSecret,
                onResult = { if (continuation.isActive) continuation.resume(it) }
            )
        }
        return when (result) {
            is PaymentResult.Canceled -> {
                paymentFailureDialog.show(getString(Res.string.payment_failed))
                false
            }

            is PaymentResult.Failed -> {
                paymentFailureDialog.show(result.message)
                false
            }

            is PaymentResult.Completed -> true
        }
    }

    companion object {
        private const val TAG = "AddBalanceViewModel"
    }
}

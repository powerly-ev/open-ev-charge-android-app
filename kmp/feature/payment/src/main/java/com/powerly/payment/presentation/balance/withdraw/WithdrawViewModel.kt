package com.powerly.payment.presentation.balance.withdraw

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.powerly.core.domain.model.ApiStatus
import com.powerly.core.domain.repository.UserRepository
import com.powerly.payment.domain.model.Wallet
import com.powerly.payment.domain.repository.BalanceRepository
import com.powerly.ui.dialogs.loading.LoadingState
import com.powerly.ui.dialogs.loading.initBasicScreenState
import com.powerly.ui.dialogs.message.MessageState
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class WithdrawViewModel(
    private val balanceRepository: BalanceRepository,
    userRepository: UserRepository
) : ViewModel() {
    val screenState = initBasicScreenState(LoadingState(), MessageState())
    val wallets = mutableStateListOf<Wallet>()
    val currency = userRepository.currencyFlow

    fun loadWallets() {
        viewModelScope.launch {
            screenState.loading = true
            val result = balanceRepository.walletList()
            screenState.loading = false
            when (result) {
                is ApiStatus.Error -> screenState.showMessage(result.msg)
                is ApiStatus.Success -> wallets.addAll(result.data)
                else -> {}
            }
        }
    }

    fun walletPayout() = flow {
        emit(ApiStatus.Loading)
        emit(balanceRepository.walletPayout())
    }

    @Suppress("UNUSED_PARAMETER")
    suspend fun getUserAgreementLink(type: Int): String? {
        return null
    }
}

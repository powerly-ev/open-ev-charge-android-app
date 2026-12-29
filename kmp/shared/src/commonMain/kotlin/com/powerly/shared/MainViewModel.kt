package com.powerly.shared

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.powerly.core.domain.repository.UserRepository
import com.powerly.core.domain.model.user.User
import com.powerly.core.network.DeviceHelper
import com.powerly.core.domain.manager.PusherManager
import com.powerly.logging.AppLog
import com.powerly.ui.HomeUiState
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class MainViewModel(
    private val userRepository: UserRepository,
    private val pusherManager: PusherManager,
    deviceHelper: DeviceHelper
) : ViewModel() {

    val uiState = HomeUiState(deviceHelper)

    init {
        viewModelScope.launch {
            with(uiState) {
                languageCode.value = userRepository.getLanguage()
                isLoggedIn.value = userRepository.isLoggedIn()
            }
        }

        viewModelScope.launch {
            userRepository.userFlow.collect { user ->
                if (user != null) {
                    AppLog.v(TAG, "user-updated = $user")
                    updateUserState(user)
                } else {
                    uiState.isLoggedIn.value = false
                    uiState.userName.value = ""
                }
            }
        }

        viewModelScope.launch {
            userRepository.loggedInFlow.collect { loggedIn ->
                AppLog.v(TAG, "user-logged-in = $loggedIn")
                uiState.isLoggedIn.value = loggedIn
                if (loggedIn) {
                    pusherManager.initPusherManager()
                } else {
                    pusherManager.unsubscribeAll()
                    pusherManager.disconnect()
                }
            }
        }

        viewModelScope.launch {
            userRepository.languageFlow.collect {
                AppLog.v(TAG, "language-changed = $it")
                uiState.languageCode.value = it
            }
        }
    }

    private fun updateUserState(details: User) {
        with(uiState) {
            isLoggedIn.value = true
            userName.value = details.firstName
                .ifBlank { details.lastName }
                .ifBlank { details.email.substringBefore("@", "") }
            currency.value = details.currency
            balance.value = details.balance.toString()
        }
    }

    companion object {
        private const val TAG = "MainViewModel"
    }
}

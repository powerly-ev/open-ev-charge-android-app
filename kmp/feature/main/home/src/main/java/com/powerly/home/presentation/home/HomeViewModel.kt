package com.powerly.home.presentation.home

import androidx.lifecycle.ViewModel
import com.powerly.core.domain.model.AppInfo
import com.powerly.core.domain.model.SourceStatus
import com.powerly.core.domain.model.powerly.PowerSource
import com.powerly.core.domain.repository.PowerSourceRepository
import com.powerly.core.domain.repository.UserRepository
import com.powerly.logging.AppLog
import org.koin.core.annotation.KoinViewModel


@KoinViewModel
class HomeViewModel(
    private val userRepository: UserRepository,
    private val powerSourceRepository: PowerSourceRepository,
    private val appInfo: AppInfo,
) : ViewModel() {

    suspend fun isLoggedIn() = userRepository.isLoggedIn()

    /** The station with the given identifier, or null when there is none. */
    suspend fun getPowerSourceFromDeepLink(identifier: String): PowerSource? {
        AppLog.i(TAG, "deep-link-identifier - $identifier")
        val result = powerSourceRepository.getPowerSourceByIdentifier(identifier)
        return if (result is SourceStatus.Success) result.powerSource else null
    }

    val supportNumber: String get() = appInfo.supportNumber

    companion object {
        private const val TAG = "HomeViewModel"
    }
}

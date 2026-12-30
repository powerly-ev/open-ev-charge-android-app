package com.powerly.user.presentation.welcome.language

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.powerly.core.domain.repository.AppRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class WelcomeLanguagesViewModel(
    private val appRepository: AppRepository
) : ViewModel() {

    val language = appRepository.languageFlow

    fun changeAppLanguage(lang: String) {
        viewModelScope.launch {
            withContext(NonCancellable) {
                if (lang != appRepository.getLanguage()) {
                    appRepository.setLanguage(lang)
                }
            }
        }
    }
}

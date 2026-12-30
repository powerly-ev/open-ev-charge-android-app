package com.powerly.user.presentation.welcome.language

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.powerly.ui.dialogs.languages.LanguagesDialogContent
import org.koin.compose.viewmodel.koinViewModel


@Composable
internal fun LanguagesDialog(
    viewModel: WelcomeLanguagesViewModel = koinViewModel(),
    onDismiss: () -> Unit
) {
    val language by viewModel.language.collectAsState(initial = "en")
    LanguagesDialogContent(
        selectedLanguage = language,
        onSelect = {
            viewModel.changeAppLanguage(lang = it)
            onDismiss()
        },
        onDismiss = onDismiss
    )
}

package com.powerly.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSUserDefaults

private const val LANGUAGES_KEY = "AppleLanguages"

@Composable
internal actual fun ProvideLanguage(language: String, content: @Composable () -> Unit) {
    remember(language) {
        language.toLanguageTag().also {
            NSUserDefaults.standardUserDefaults.setObject(listOf(it), LANGUAGES_KEY)
        }
    }
    content()
}

/** The status bar style comes from `UIUserInterfaceStyle` in `Info.plist`. */
@Composable
internal actual fun ConfigureSystemBars(darkTheme: Boolean) = Unit

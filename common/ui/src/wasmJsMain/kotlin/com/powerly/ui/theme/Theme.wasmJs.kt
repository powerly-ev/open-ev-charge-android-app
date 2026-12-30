@file:OptIn(ExperimentalWasmJsInterop::class)

package com.powerly.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
internal actual fun ProvideLanguage(language: String, content: @Composable () -> Unit) {
    remember(language) {
        language.toLanguageTag().also { setBrowserLanguage(it) }
    }
    content()
}

/** Makes the page report [language] as the browser language. */
private fun setBrowserLanguage(language: String): Unit = js(
    """{
        Object.defineProperty(window.navigator, 'languages', {
            configurable: true,
            get: function () { return [language]; }
        });
        document.documentElement.lang = language;
        window.dispatchEvent(new Event('languagechange'));
    }"""
)

@Composable
internal actual fun ConfigureSystemBars(darkTheme: Boolean) = Unit

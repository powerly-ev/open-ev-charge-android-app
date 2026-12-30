package com.powerly.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection


/**
 * Applies the app colors and fonts, and shows [content] in the given [language].
 *
 * Arabic is laid out right to left. The font size setting of the device is ignored.
 */
@Composable
fun AppTheme(
    language: String = "en",
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val isArabic = language == "ar"

    val colorScheme = lightColorScheme(
        primary = ColorGuide1.primary,
        onPrimary = ColorGuide1.onPrimary,
        secondary = ColorGuide1.secondary,
        onSecondary = ColorGuide1.onSecondary,
        tertiary = ColorGuide1.tertiary,
        onTertiary = ColorGuide1.onTertiary,
        background = ColorGuide1.background,
        onBackground = ColorGuide1.onBackground,
        surface = ColorGuide1.surface,
        onSurface = ColorGuide1.onSurface,
        onError = ColorGuide1.secondary,
        error = ColorGuide1.errorColor
    )

    val isPreview = LocalInspectionMode.current
    if (isPreview) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = myTypography(isArabic),
            content = content
        )
    } else {
        ConfigureSystemBars(darkTheme)
        ProvideLanguage(language) {
            val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
            val density = Density(LocalDensity.current.density, fontScale = 1f)
            CompositionLocalProvider(
                LocalLanguage provides language,
                LocalDensity provides density,
                LocalLayoutDirection provides layoutDirection
            ) {
                MaterialTheme(
                    colorScheme = colorScheme,
                    typography = myTypography(isArabic),
                    content = content
                )
            }
        }
    }
}

/** The app language. A new value redraws all the content, so its strings are read again. */
val LocalLanguage = staticCompositionLocalOf { "en" }

/** Sets the locale that strings, dates and native views use, then shows [content]. */
@Composable
internal expect fun ProvideLanguage(language: String, content: @Composable () -> Unit)

/** Sets the colors of the status and navigation bars. */
@Composable
internal expect fun ConfigureSystemBars(darkTheme: Boolean)

/** Turns an Android language code (`pt-rBR`) into a language tag (`pt-BR`). */
internal fun String.toLanguageTag(): String = replace("-r", "-")

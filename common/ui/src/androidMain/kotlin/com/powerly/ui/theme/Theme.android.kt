package com.powerly.ui.theme

import android.content.res.Configuration
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import java.util.Locale

@Composable
internal actual fun ProvideLanguage(language: String, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val activity = LocalActivity.current as? ComponentActivity
    val locale = remember(language) {
        Locale.forLanguageTag(language.toLanguageTag()).also { Locale.setDefault(it) }
    }

    DisposableEffect(language) {
        activity?.let { act ->
            Configuration(act.resources.configuration).apply {
                setLocale(locale)
                setLayoutDirection(locale)
                fontScale = 1f
            }.let { config ->
                @Suppress("DEPRECATION")
                act.resources.updateConfiguration(config, act.resources.displayMetrics)
            }
        }

        onDispose { }
    }

    if (activity != null) {
        val localizedContext = remember(locale) {
            val config = Configuration(activity.resources.configuration).apply {
                setLocale(locale)
                setLayoutDirection(locale)
                fontScale = 1f
            }
            context.createConfigurationContext(config)
        }
        CompositionLocalProvider(
            LocalContext provides localizedContext,
            LocalActivityResultRegistryOwner provides activity,
            LocalMainActivity provides activity,
            content = content
        )
    } else content()
}

@Suppress("DEPRECATION")
@Composable
internal actual fun ConfigureSystemBars(darkTheme: Boolean) {
    val view = LocalView.current
    val window = LocalActivity.current?.window
    if (view.isInEditMode.not() && window != null) {
        SideEffect {
            val systemBarsColor = if (darkTheme) MyColors.background.toArgb()
            else Color.White.toArgb()
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                window.statusBarColor = systemBarsColor
                window.navigationBarColor = systemBarsColor
            }
            val windowInsetsController = WindowCompat.getInsetsController(window, view)
            windowInsetsController.isAppearanceLightStatusBars = darkTheme.not()
            windowInsetsController.isAppearanceLightNavigationBars = darkTheme.not()
        }
    }
}


val LocalMainActivity = staticCompositionLocalOf<ComponentActivity?> { null }

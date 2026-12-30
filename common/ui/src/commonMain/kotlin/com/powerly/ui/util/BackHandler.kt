package com.powerly.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi

/** Calls [onBack] on the Android back button, the iOS back swipe and the browser's back key. */
@Suppress("DEPRECATION")
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun BackHandler(enabled: Boolean = true, onBack: () -> Unit) =
    androidx.compose.ui.backhandler.BackHandler(enabled, onBack)

package com.powerly.ui.components

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow

/**
 * The state of a text field whose text is kept by the caller.
 *
 * Calls [onValueChange] when the user types, and shows [value] when the caller changes it.
 * [onValueChange] has to store the text it gets right away.
 */
@Composable
fun rememberTextFieldState(value: String, onValueChange: (String) -> Unit): TextFieldState {
    val state = remember { TextFieldState(value) }
    val lastValue = remember { LastValue(value) }
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    SideEffect {
        if (value != lastValue.text) {
            lastValue.text = value
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { text ->
            if (text != lastValue.text) {
                lastValue.text = text
                currentOnValueChange(text)
            }
        }
    }
    return state
}

/** The last text the caller and the text field agreed on. */
private class LastValue(var text: String)

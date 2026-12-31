package com.powerly.ui.dialogs.message

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.powerly.core.domain.model.Message
import com.powerly.ui.screen.ScreenMaxWidth
import com.powerly.ui.theme.MyColors
import kotlinx.coroutines.delay

@Preview
@Composable
fun MessageDialogPreview() {
    val messageState = rememberMessageState(
        initialMessage = Message("Hello", Message.ERROR)
    )
    Scaffold {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
        ) {
            MessageDialog(messageState)
        }
    }
}

@Composable
fun MessageDialog(
    state: MessageState,
    timeout: Long = 2000L,
    statusBarHeight: Dp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding(),
    onDone: () -> Unit = {}
) {
    state.message.value?.let { message ->
        LaunchedEffect(Unit) {
            delay(timeout)
            state.dismiss()
            onDone()
        }

        Popup(
            alignment = Alignment.TopCenter,
            onDismissRequest = { },
            properties = PopupProperties(
                focusable = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                clippingEnabled = false
            ),
            offset = IntOffset(0, -with(LocalDensity.current) { statusBarHeight.toPx().toInt() })
        ) {
            Surface(
                color = if (message.isError) MyColors.red500
                else MyColors.greenLight,
                modifier = Modifier
                    .widthIn(max = ScreenMaxWidth)
                    .fillMaxWidth()
            ) {
                Text(
                    text = message.value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = 48.dp,
                            bottom = 24.dp
                        )
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalMessageDialog(
    message: Message,
    timeout: Long = 2000L,
    onDismiss: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(timeout)
        onDismiss()
    }
    ModalBottomSheet(
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        ),
        modifier = Modifier.fillMaxSize(),
        shape = BottomSheetDefaults.HiddenShape,
        onDismissRequest = onDismiss,
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = false
        ),
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        scrimColor = Color.Transparent,
        dragHandle = {},
    ) {
        Column(Modifier.fillMaxSize()) {
            Surface(
                color = if (message.isError) MyColors.red500
                else MyColors.greenLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = message.value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = 48.dp,
                            bottom = 24.dp
                        )
                )
            }
        }
    }
}

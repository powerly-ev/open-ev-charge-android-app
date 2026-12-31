package com.powerly.scan.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import com.powerly.logging.AppLog
import com.powerly.resources.Res
import com.powerly.resources.camera_permission_message
import com.powerly.resources.flash_off
import com.powerly.resources.flash_on
import com.powerly.resources.scan_qr_code
import com.powerly.ui.components.ButtonText
import com.powerly.ui.dialogs.loading.ScreenState
import com.powerly.ui.dialogs.loading.rememberScreenState
import com.powerly.ui.extensions.isPreview
import com.powerly.ui.screen.DialogHeader
import com.powerly.ui.screen.MyScreen
import com.powerly.ui.theme.AppTheme
import com.powerly.ui.theme.MyColors
import com.powerly.ui.util.OnLifecycleEvent
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.ncgroup.kscan.BarcodeFormat
import org.ncgroup.kscan.BarcodeResult
import org.ncgroup.kscan.ScannerController
import org.ncgroup.kscan.ScannerView

private const val TAG = "ScannerScreen"

@Preview
@Composable
private fun ScannerScreenPreview() {
    AppTheme {
        ScannerScreenContent(
            showScanner = { true },
            onRequestCamera = {},
            title = Res.string.scan_qr_code,
            onScan = {}
        )
    }
}


@Composable
fun ScannerScreenContent(
    screenState: ScreenState = rememberScreenState(),
    title: StringResource,
    showScanner: () -> Boolean,
    scanned: () -> Boolean = { false },
    onRequestCamera: () -> Unit,
    onScan: (String) -> Unit,
    onScannerError: () -> Unit = {},
) {
    MyScreen(
        header = {
            DialogHeader(
                title = stringResource(title),
                closeIcon = null
            )
        },
        screenState = screenState
    ) {
        Box(
            modifier = Modifier.background(
                MaterialTheme.colorScheme.background
            )
        ) {
            // closes the camera after the scan
            if (scanned()) Spacer(Modifier.fillMaxSize())
            else if (showScanner()) SectionScanner(
                onScan = onScan,
                onError = onScannerError
            )
            else SectionCameraPermission(
                onRequestCamera = onRequestCamera
            )
        }
    }
}

@Composable
private fun SectionScanner(
    onScan: (String) -> Unit,
    onError: () -> Unit
) {
    val controller = remember { ScannerController() }

    OnLifecycleEvent { _, event ->
        if (event == Lifecycle.Event.ON_PAUSE) controller.setTorch(false)
    }

    Box {
        if (isPreview().not()) ScannerView(
            codeTypes = listOf(BarcodeFormat.FORMAT_QR_CODE),
            scannerController = controller,
            result = { result ->
                when (result) {
                    is BarcodeResult.OnSuccess -> {
                        controller.setTorch(false)
                        onScan(result.barcode.data.trim())
                    }

                    is BarcodeResult.OnFailed -> {
                        AppLog.e(TAG, "scan failed", result.exception)
                        onError()
                    }
                }
            }
        )

        QrCodeFrame(
            color = Color.White,
            stroke = 10.dp,
            modifier = Modifier
                .padding(48.dp)
                .widthIn(max = 340.dp)
                .zIndex(2f)
                .align(Alignment.Center)
        )

        ButtonFlash(
            flashOn = { controller.torchEnabled },
            onToggle = { controller.setTorch(controller.torchEnabled.not()) }
        )
    }
}

@Composable
private fun BoxScope.ButtonFlash(
    flashOn: () -> Boolean,
    onToggle: () -> Unit
) {
    Icon(
        modifier = Modifier
            .padding(bottom = 24.dp)
            .size(45.dp)
            .align(Alignment.BottomCenter)
            .zIndex(2f)
            .clickable(onClick = onToggle),
        painter = painterResource(
            if (flashOn()) Res.drawable.flash_on
            else Res.drawable.flash_off
        ),
        contentDescription = "",
        tint = Color.White
    )
}

@Composable
private fun SectionCameraPermission(
    onRequestCamera: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        ButtonText(
            text = stringResource(Res.string.camera_permission_message),
            background = MaterialTheme.colorScheme.secondary,
            color = MyColors.white,
            onClick = onRequestCamera
        )
    }
}

@Composable
private fun QrCodeFrame(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.secondary,
    stroke: Dp = 10.dp
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
    ) {

        val s = size.width
        val length = s / 3

        drawArc(
            topLeft = Offset(0f, 0f),
            color = color,
            size = Size(length, length),
            startAngle = 180f,
            sweepAngle = 90f,
            useCenter = false,
            style = Stroke(stroke.value)
        )
        drawArc(
            topLeft = Offset(s - length, 0f),
            color = color,
            size = Size(length, length),
            startAngle = 270f,
            sweepAngle = 90f,
            useCenter = false,
            style = Stroke(stroke.value)
        )

        drawArc(
            topLeft = Offset(0f, s - length),
            color = color,
            size = Size(length, length),
            startAngle = 90f,
            sweepAngle = 90f,
            useCenter = false,
            style = Stroke(stroke.value)
        )

        drawArc(
            topLeft = Offset(s - length, s - length),
            color = color,
            size = Size(length, length),
            startAngle = 360f,
            sweepAngle = 90f,
            useCenter = false,
            style = Stroke(stroke.value)
        )
    }
}

package com.powerly.scan.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.powerly.core.domain.model.ApiStatus
import com.powerly.core.domain.model.SourceStatus
import com.powerly.core.domain.model.powerly.PowerSource
import com.powerly.core.domain.model.powerly.SourceCategory
import com.powerly.logging.AppLog
import com.powerly.navigation.CONSTANTS
import com.powerly.resources.Res
import com.powerly.resources.scan_qr_code
import com.powerly.ui.dialogs.loading.LoadingState
import com.powerly.ui.dialogs.loading.rememberBasicScreenState
import com.powerly.ui.dialogs.message.MessageState
import com.powerly.ui.util.AppPermission
import com.powerly.ui.util.rememberPermissionsState
import io.ktor.http.parseQueryString
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

private const val TAG = "ScannerScreen"

@Composable
fun ScannerScreen(
    viewModel: ScannerViewModel = koinViewModel(),
    openPowerSource: (PowerSource) -> Unit,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val screenState = rememberBasicScreenState(LoadingState(), MessageState())
    var scanned by remember { mutableStateOf(false) }
    var showScanner by rememberSaveable { mutableStateOf(false) }
    val permissions = rememberPermissionsState(AppPermission.CAMERA)

    LaunchedEffect(Unit) {
        if (permissions.isGranted()) {
            showScanner = true
        } else permissions.request { granted ->
            showScanner = granted
        }
    }

    fun onScanPowerSourceToken(identifier: String) {
        coroutineScope.launch {
            viewModel.powerSourceDetails(identifier).collect {
                screenState.loading = it is ApiStatus.Loading
                when (it) {
                    is SourceStatus.Success -> {
                        openPowerSource(it.powerSource)
                        onBack()
                    }

                    is SourceStatus.Error -> {
                        screenState.showMessage(it.msg) {
                            onBack()
                        }
                    }

                    else -> {}
                }
            }
        }
    }

    ScannerScreenContent(
        title = Res.string.scan_qr_code,
        screenState = screenState,
        showScanner = { showScanner },
        scanned = { scanned },
        onRequestCamera = {
            permissions.request { granted ->
                if (granted) {
                    showScanner = true
                } else permissions.requestManually {
                    showScanner = it
                }
            }
        },
        onScannerError = { showScanner = false },
        onScan = { code ->
            AppLog.v(TAG, "code = $code")
            scanned = true
            if (code.contains(CONSTANTS.POWER_SOURCE_ID)) {
                val query = code.substringAfter('?', "").substringBefore('#')
                val identifier = parseQueryString(query)[CONSTANTS.POWER_SOURCE_ID]
                AppLog.i(TAG, "identifier = $identifier")
                if (identifier != null) onScanPowerSourceToken(identifier)
                else onBack()
            } else if (listOf(
                    SourceCategory.EV_CHARGER.name,
                    SourceCategory.SMART_METER.name,
                    SourceCategory.SMART_PLUG.name
                ).any { code.startsWith(it) }
            ) {
                onScanPowerSourceToken(code)
            } else {
                onBack()
            }
        }
    )
}

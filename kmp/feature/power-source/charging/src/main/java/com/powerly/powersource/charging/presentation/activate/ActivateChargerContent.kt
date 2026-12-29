package com.powerly.powersource.charging.presentation.activate

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.powerly.core.config.BuildInfo
import com.powerly.core.domain.model.asErrorMessage
import com.powerly.core.domain.model.powerly.ChargingQuantity
import com.powerly.core.domain.model.powerly.Connector
import com.powerly.core.domain.model.powerly.PowerSource
import com.powerly.core.domain.util.toFixed
import com.powerly.resources.Res
import com.powerly.resources.charge
import com.powerly.resources.dollar_symbol
import com.powerly.resources.ic_baseline_access_time_24
import com.powerly.resources.rocket
import com.powerly.resources.station_charging_activate
import com.powerly.resources.station_charging_full
import com.powerly.resources.station_charging_hour
import com.powerly.resources.station_charging_minute
import com.powerly.resources.station_charging_msg_1
import com.powerly.resources.station_charging_msg_2
import com.powerly.resources.station_charging_msg_3
import com.powerly.resources.station_charging_msg_4
import com.powerly.resources.station_charging_start
import com.powerly.resources.station_charging_start_error
import com.powerly.resources.station_per
import com.powerly.resources.station_per_kwh
import com.powerly.resources.station_per_minute
import com.powerly.ui.components.ButtonLarge
import com.powerly.ui.components.ItemConnector
import com.powerly.ui.components.StationIcon
import com.powerly.ui.containers.MyRow
import com.powerly.ui.containers.MySurfaceRow
import com.powerly.ui.dialogs.MyDialog
import com.powerly.ui.dialogs.loading.ScreenState
import com.powerly.ui.dialogs.loading.rememberScreenState
import com.powerly.ui.screen.DialogHeader
import com.powerly.ui.theme.AppTheme
import com.powerly.ui.theme.MyColors
import com.powerly.ui.theme.myBorder
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val connectors = listOf(
    Connector(1, "GB/ T", number = 1),
    Connector(2, "GB/ S", number = 2)
)

@Preview
@Composable
private fun ActivateChargerDialogContentMinutesNearPreview() {
    val ps = PowerSource(
        id = "0", priceUnit = "minutes", distance = 0.1,
        connectors = connectors, sessionLimit = 180, price = 1.0,
        currency = "USD", category = "EV_CHARGER"
    )
    AppTheme {
        ActivateChargerDialogContent(
            powerSource = { ps },
            onStartCharging = { _, _, _ -> }
        )
    }
}

@Preview
@Composable
private fun ActivateChargerDialogContentMinutesFrPreview() {
    val ps = PowerSource(
        id = "0", priceUnit = "minutes", distance = 1000.0,
        connectors = connectors, sessionLimit = 180, price = 1.0,
    ).apply { currency = "USD" }
    AppTheme {
        ActivateChargerDialogContent(
            powerSource = { ps },
            onStartCharging = { _, _, _ -> }
        )
    }
}

@Preview
@Composable
private fun ActivateChargerDialogContentEnergyPreview() {
    val ps = PowerSource(
        id = "0", priceUnit = "energy", distance = 0.1,
        connectors = connectors, sessionLimit = 180, price = 1.0,
    ).apply { currency = "USD" }
    AppTheme {
        ActivateChargerDialogContent(
            powerSource = { ps },
            onDismiss = {},
            onStartCharging = { _, _, _ -> }
        )
    }
}


@Composable
internal fun ActivateChargerDialogContent(
    screenState: ScreenState = rememberScreenState(),
    powerSource: () -> PowerSource?,
    onStartCharging: (
        chargePointId: String,
        time: String,
        connector: Int?
    ) -> Unit,
    onDismiss: () -> Unit = {}
) {
    val ps = powerSource() ?: return
    val connectorMessage = stringResource(Res.string.station_charging_start_error)
    var selectedTime by remember { mutableStateOf(ChargingQuantity()) }
    var selectedConnector by remember { mutableStateOf<Connector?>(null) }

    MyDialog(
        screenState = screenState,
        header = {
            DialogHeader(
                title = stringResource(Res.string.station_charging_activate),
                layoutDirection = LayoutDirection.Ltr,
                onClose = onDismiss
            )
        },
        spacing = 16.dp,
        onDismiss = onDismiss
    ) {
        SectionDescription(ps)
        SectionPrice(
            powerSource = ps,
            quantity = { selectedTime }
        )

        if (ps.isEvCharger) SectionConnectors(
            connectors = ps.connectors.orEmpty(),
            selected = { selectedConnector },
            onSelected = { selectedConnector = it }
        )

        ListTimes(
            times = ps.chargingTimes(includeTest = BuildInfo.DEBUG),
            selectedTime = { selectedTime },
            onSelectTime = { selectedTime = it }
        )

        ButtonLarge(
            text = stringResource(Res.string.station_charging_start),
            color = MyColors.white,
            background = MaterialTheme.colorScheme.secondary,
            icon = Res.drawable.charge,
            layoutDirection = LayoutDirection.Rtl,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (ps.hasConnectors && selectedConnector == null) {
                    screenState.showMessage(connectorMessage.asErrorMessage)
                } else {
                    onStartCharging(
                        ps.id,
                        selectedTime.toQuantity,
                        selectedConnector?.number
                    )
                }
            }
        )
    }
}

@Composable
private fun SectionDescription(powerSource: PowerSource) {
    if (powerSource.isNear) Text(
        text = stringResource(Res.string.station_charging_msg_1),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.secondary
    ) else {
        Text(
            text = stringResource(Res.string.station_charging_msg_2),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.secondary
        )
        Text(
            text = stringResource(Res.string.station_charging_msg_3),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.secondary
        )
        Text(
            text = stringResource(Res.string.station_charging_msg_4),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun SectionConnectors(
    connectors: List<Connector>,
    selected: () -> Connector?,
    onSelected: (Connector) -> Unit
) {
    if (connectors.isEmpty()) return
    MySurfaceRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 16.dp)
            .horizontalScroll(rememberScrollState()),
        spacing = 16.dp,
        cornerRadius = 8.dp,
        border = myBorder,
        color = Color.Transparent
    ) {
        connectors.forEach {
            ItemConnector(
                connector = it,
                width = 120.dp,
                enabled = { it.isAvailable || it.bookedByYou },
                isSelected = { it.id == selected()?.id },
                onClick = { onSelected(it) }
            )
        }
    }
}

@Composable
fun ListTimes(
    times: List<ChargingQuantity>,
    selectedTime: () -> ChargingQuantity,
    margin: PaddingValues = PaddingValues(0.dp, 0.dp),
    onSelectTime: (time: ChargingQuantity) -> Unit
) {
    MyRow(
        modifier = Modifier
            .padding(margin)
            .fillMaxWidth()
            .height(50.dp)
            .horizontalScroll(rememberScrollState()),
        spacing = 16.dp,
    ) {
        times.forEach { time ->
            ItemTime(
                time = time,
                selected = time.minutes == selectedTime().minutes,
                onClick = { onSelectTime(time) }
            )
        }
    }
}

@Composable
private fun ItemTime(
    time: ChargingQuantity,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) MyColors.blueLight
        else MyColors.white,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.height(IntrinsicSize.Min),
        onClick = onClick
    ) {
        MyRow(
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 12.dp
            )
        ) {
            Icon(
                painter = painterResource(
                    if (time.isFull) Res.drawable.rocket
                    else Res.drawable.ic_baseline_access_time_24,
                ),
                tint = MaterialTheme.colorScheme.secondary,
                contentDescription = null
            )

            val minute = stringResource(Res.string.station_charging_minute)
            val hour = stringResource(Res.string.station_charging_hour)
            Text(
                text = if (time.isFull) stringResource(Res.string.station_charging_full)
                else time.toTime(minute = minute, hour = hour),
                modifier = Modifier.width(IntrinsicSize.Max),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun SectionPrice(
    powerSource: PowerSource,
    quantity: () -> ChargingQuantity
) {
    val price = powerSource.price
    val q = quantity()
    val minutes = if (q.isFull || powerSource.isTimedPrice.not()) 1 else q.minutes

    MyRow(modifier = Modifier.fillMaxWidth(), spacing = 4.dp) {
        StationIcon(icon = Res.drawable.dollar_symbol)
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            powerSource.currency,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            (price * minutes).toFixed(2),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary
        )
        val chargingUnit = if (powerSource.isTimedPrice) {
            if (minutes == 1) stringResource(Res.string.station_per_minute)
            else q.toTime(
                per = stringResource(Res.string.station_per),
                hour = stringResource(Res.string.station_charging_hour),
                minute = stringResource(Res.string.station_charging_minute)
            )
        } else stringResource(Res.string.station_per_kwh)

        Text(
            chargingUnit.replaceFirstChar(Char::lowercase),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

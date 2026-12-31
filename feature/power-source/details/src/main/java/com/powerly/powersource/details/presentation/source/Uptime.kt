package com.powerly.powersource.details.presentation.source

import androidx.compose.runtime.Composable
import com.powerly.core.domain.model.powerly.PowerSource
import com.powerly.resources.Res
import com.powerly.resources.station_busy
import com.powerly.resources.station_close_in
import com.powerly.resources.station_closed
import com.powerly.resources.station_offline
import com.powerly.resources.station_open_in
import com.powerly.resources.station_status_booked
import com.powerly.resources.station_status_busy
import com.powerly.resources.station_status_open
import com.powerly.resources.station_status_open24
import com.powerly.resources.station_status_self_booked
import com.powerly.resources.station_status_self_charging
import com.powerly.resources.station_unavailable
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource

internal class PowerSourceUptime {
    var hasTime: Boolean = false
    var workStatus: String = ""
    var workTime: String? = null
    var status: String = ""
    var icon: DrawableResource? = null
}

/** The opening hours and the state of [powerSource], in the app language. */
@Composable
internal fun powerSourceUptime(powerSource: PowerSource): PowerSourceUptime {
    val uptime = PowerSourceUptime()
    val openTime = powerSource.openTime
    val closeTime = powerSource.closeTime

    if (openTime.isNullOrEmpty().not() &&
        closeTime.isNullOrEmpty().not()
    ) {
        uptime.hasTime = true
        val isOpen = powerSource.isOpen
        val isOpen24h = powerSource.open24h7
        val isInUse = powerSource.inUse
        val isReserved = powerSource.reserved
        val isOffline = powerSource.isOffline
        val selfBooked = powerSource.isReservedByYou
        val selfCharging = powerSource.isInUseByYou

        uptime.workStatus = stringResource(
            if (isOpen24h) Res.string.station_status_open24
            else if (isOpen) Res.string.station_status_open
            else Res.string.station_closed
        )

        uptime.workTime = if (isOpen24h) null
        else if (isOpen) stringResource(
            Res.string.station_close_in,
            closeTime.orEmpty()
        ) else stringResource(
            Res.string.station_open_in,
            openTime.orEmpty()
        )

        if (isOffline) {
            uptime.status = stringResource(Res.string.station_unavailable)
            uptime.icon = Res.drawable.station_offline
        } else if (selfCharging) {
            uptime.status = stringResource(Res.string.station_status_self_charging)
            uptime.icon = Res.drawable.station_busy
        } else if (selfBooked) {
            uptime.status = stringResource(Res.string.station_status_self_booked)
            uptime.icon = Res.drawable.station_busy
        } else if (isInUse) {
            uptime.status = stringResource(Res.string.station_status_busy)
            uptime.icon = Res.drawable.station_busy
        } else if (isReserved) {
            uptime.status = stringResource(Res.string.station_status_booked)
            uptime.icon = Res.drawable.station_busy
        } else {
            uptime.status = ""
        }
    }
    return uptime
}

package com.powerly.vehicles.presentation.vehicleDetails.options

import com.powerly.resources.Res
import com.powerly.resources.fuel_electric
import com.powerly.resources.fuel_fuel
import com.powerly.resources.fuel_hybrid
import com.powerly.resources.fuel_other
import com.powerly.resources.fuel_plug_in_hybrid
import kotlin.time.Clock
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.StringResource


internal val fuelTypes = listOf(
    FuelType(
        id = "Gas",
        title = Res.string.fuel_fuel
    ), FuelType(
        id = "Electric",
        title = Res.string.fuel_electric
    ),
    FuelType(
        id = "Hybrid",
        title = Res.string.fuel_hybrid
    ),
    FuelType(
        id = "Hybrid",
        title = Res.string.fuel_plug_in_hybrid
    ),
    FuelType(
        id = "Diesel",
        title = Res.string.fuel_other
    )
)

internal val currentYear: Int =
    Clock.System.todayIn(TimeZoneContext.System.currentTimeZone()).year

val years = (2000..currentYear).map { it.toString() }

internal data class FuelType(
    val id: String,
    val title: StringResource
)

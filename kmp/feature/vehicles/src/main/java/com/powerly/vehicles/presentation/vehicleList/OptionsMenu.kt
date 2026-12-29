package com.powerly.vehicles.presentation.vehicleList

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.powerly.core.domain.model.powerly.Vehicle
import com.powerly.resources.Res
import com.powerly.resources.delete
import com.powerly.resources.edit
import com.powerly.ui.dialogs.ItemOptionsMenu
import com.powerly.ui.dialogs.MyDropdownMenu
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun OptionsMenu(
    vehicle: Vehicle,
    showMenu: () -> Boolean,
    onClose: () -> Unit,
    uiEvents: (VehicleEvents) -> Unit
) {
    MyDropdownMenu(
        onDismiss = onClose,
        expanded = showMenu,
        spacing = 16.dp
    ) {

        ItemOptionsMenu(
            title = stringResource(Res.string.edit),
            onClick = {
                uiEvents(VehicleEvents.Edit(vehicle))
                onClose()
            }
        )

        ItemOptionsMenu(
            title = stringResource(Res.string.delete),
            onClick = {
                uiEvents(VehicleEvents.Delete(vehicle))
                onClose()
            }
        )
    }
}

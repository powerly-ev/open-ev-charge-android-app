package com.powerly.ui.dialogs.locationSearch

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.powerly.core.domain.model.location.Target
import com.powerly.core.managers.PlacesManager
import com.powerly.location.PlaceItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
internal fun LocationSearchScreen(
    onSelectPlace: (Target) -> Unit,
    onClose: () -> Unit
) {
    val placesManager = koinInject<PlacesManager>()
    val coroutineScope = rememberCoroutineScope()
    val places = remember { mutableStateListOf<PlaceItem>() }
    var search by remember { mutableStateOf<Job?>(null) }

    LocationSearchScreenContent(
        places = { places },
        onQueryChanges = { query ->
            search?.cancel()
            search = coroutineScope.launch {
                val result = placesManager.autoCompletePlaces(query)
                places.clear()
                places.addAll(result)
            }
        },
        onSelectPlace = {
            coroutineScope.launch {
                placesManager.fetchPlaceLocation(it.placeId)?.let(onSelectPlace)
            }
        },
        onClose = onClose
    )
}

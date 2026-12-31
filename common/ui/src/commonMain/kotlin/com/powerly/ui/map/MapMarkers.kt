package com.powerly.ui.map

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.powerly.core.domain.model.location.Target
import com.powerly.core.domain.model.powerly.PowerSource
import com.powerly.resources.Res
import com.powerly.resources.ic_baseline_star_24
import com.powerly.resources.station_internal
import com.powerly.resources.station_new
import com.powerly.ui.components.MyIcon
import com.powerly.ui.containers.MyColumn
import com.powerly.ui.containers.MyRow
import com.powerly.ui.theme.AppTheme
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/**
 * The marker of a station. The selected one is larger.
 *
 * @param animated Moves the selected marker up and down.
 */
@Composable
fun PowerSourceMarker(
    powerSource: PowerSource,
    selected: () -> Boolean,
    zoom: () -> Float = { 12f },
    showRating: Boolean = true,
    animated: Boolean = false,
    onClick: () -> Unit
) {
    val isSelected = selected()
    var raised by remember { mutableStateOf(false) }

    if (animated && isSelected) LaunchedEffect(powerSource.id) {
        try {
            repeat(1000) {
                raised = true
                delay(1000)
                raised = false
                delay(1000)
            }
        } finally {
            raised = false
        }
    }

    val location = powerSource.location
    val placement = if (raised) markerPlacement(zoom()) else 0.0
    val rating = when {
        powerSource.isExternal || !showRating -> null
        powerSource.rating > 0 -> powerSource.rating.toString()
        else -> stringResource(Res.string.station_new)
    }

    koinInject<PlatformMap>().Marker(
        position = Target(location.latitude + placement, location.longitude),
        zIndex = if (powerSource.isExternal.not()) 3f else if (isSelected) 2f else 1f,
        keys = listOf(powerSource.id, isSelected, rating.orEmpty()),
        onClick = onClick
    ) {
        PowerSourceMarkerView(rating = rating, selected = isSelected)
    }
}

/** How far the selected marker moves up at a zoom level, in degrees of latitude. */
private fun markerPlacement(zoom: Float): Double = when {
    zoom >= 18f -> 0.0001
    zoom >= 16f -> 0.0002
    zoom >= 14f -> 0.001
    zoom >= 10f -> 0.002
    zoom >= 8f -> 0.03
    zoom >= 5f -> 0.05
    else -> 0.1
}

@Preview
@Composable
private fun PowerSourceMarkerPreview() {
    AppTheme {
        MyRow(verticalAlignment = Alignment.CenterVertically) {
            PowerSourceMarkerView(rating = "5.0", selected = true)
            PowerSourceMarkerView(rating = "New", selected = false)
            PowerSourceMarkerView(rating = null, selected = false)
        }
    }
}

private const val markerWidth = 35
private const val markerHeight = 50

@Composable
private fun PowerSourceMarkerView(
    rating: String?,
    selected: Boolean
) {
    val scale = if (selected) 1.5f else 1f
    MyColumn(
        spacing = 0.dp,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(Color.Transparent)
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        if (rating != null) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
            ) {
                MyRow(
                    spacing = 4.dp,
                    modifier = Modifier.padding(4.dp)
                ) {
                    MyIcon(
                        icon = Res.drawable.ic_baseline_star_24,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = rating,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
        Image(
            painter = painterResource(Res.drawable.station_internal),
            modifier = Modifier.size(
                (markerWidth * scale).dp,
                (markerHeight * scale).dp
            ),
            contentScale = ContentScale.Fit,
            contentDescription = ""
        )
    }
}

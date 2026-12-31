package com.powerly.ui.map

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.powerly.core.domain.model.powerly.PowerSource
import com.powerly.resources.Res
import com.powerly.resources.ic_baseline_star_24
import com.powerly.resources.station_internal
import com.powerly.resources.station_new
import com.powerly.ui.components.MyIcon
import com.powerly.ui.containers.MyColumn
import com.powerly.ui.containers.MyRow
import com.powerly.ui.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/**
 * The markers of the stations. The selected one is larger.
 *
 * @param selected The selected station. Null selects the first one.
 * @param animated Moves the selected marker up and down.
 */
@Composable
fun PowerSourceMarkers(
    powerSources: () -> List<PowerSource>,
    selected: () -> PowerSource?,
    showRating: Boolean = true,
    animated: Boolean = false,
    onClick: (PowerSource) -> Unit
) {
    val map = koinInject<PlatformMap>()
    val sources = powerSources()
    val selectedId = selected()?.id ?: sources.firstOrNull()?.id
    sources.forEach { powerSource ->
        // keeps the marker of a station when the list changes
        key(powerSource.id) {
            PowerSourceMarker(
                map = map,
                powerSource = powerSource,
                selected = powerSource.id == selectedId,
                showRating = showRating,
                animated = animated,
                onClick = { onClick(powerSource) }
            )
        }
    }
}

@Composable
private fun PowerSourceMarker(
    map: PlatformMap,
    powerSource: PowerSource,
    selected: Boolean,
    showRating: Boolean,
    animated: Boolean,
    onClick: () -> Unit
) {
    val bounce = if (animated && selected) rememberBounce() else null
    val rating = when {
        powerSource.isExternal || !showRating -> null
        powerSource.rating > 0 -> powerSource.rating.toString()
        else -> stringResource(Res.string.station_new)
    }

    map.Marker(
        position = powerSource.location,
        anchorY = { bounce?.value ?: 1f },
        zIndex = if (powerSource.isExternal.not()) 3f else if (selected) 2f else 1f,
        keys = listOf(powerSource.id, selected, rating.orEmpty()),
        onClick = onClick
    ) {
        PowerSourceMarkerView(rating = rating, selected = selected)
    }
}

/** The anchor of a marker that moves up and down. */
@Composable
private fun rememberBounce(): State<Float> = rememberInfiniteTransition().animateFloat(
    initialValue = 1f,
    targetValue = 0.93f,
    animationSpec = infiniteRepeatable(tween(durationMillis = 800), RepeatMode.Reverse)
)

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

package com.powerly.home.presentation.map

import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.powerly.core.domain.model.location.Target
import com.powerly.core.domain.model.powerly.Amenity
import com.powerly.core.domain.model.powerly.Connector
import com.powerly.core.domain.model.powerly.PowerSource
import com.powerly.core.domain.model.powerly.SourceType
import com.powerly.core.domain.util.toFixed
import com.powerly.resources.Res
import com.powerly.resources.checked_sign
import com.powerly.resources.ic_baseline_star_24
import com.powerly.resources.logo
import com.powerly.resources.station_busy
import com.powerly.resources.station_km_value
import com.powerly.resources.station_kwh_value
import com.powerly.resources.station_new
import com.powerly.resources.station_offline
import com.powerly.resources.station_status_booked
import com.powerly.resources.station_status_busy
import com.powerly.resources.station_status_self_booked
import com.powerly.resources.station_status_self_charging
import com.powerly.resources.station_unavailable
import com.powerly.resources.unavailable
import com.powerly.ui.components.MyTextDynamic
import com.powerly.ui.containers.MyCardColum
import com.powerly.ui.containers.MyColumn
import com.powerly.ui.containers.MyRow
import com.powerly.ui.theme.AppTheme
import com.powerly.ui.theme.MyColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val TAG = "MapSlider"

@Preview
@Composable
private fun MapSlidePreview() {
    val ps = PowerSource(
        title = "My Power Source",
        rating = 3.5,
        distance = 4.5,
        sourceType = SourceType(0, name = "C Type"),
        connectors = listOf(Connector(maxPower = 60.0, name = "Mennekes")),
        amenities = listOf(Amenity(id = 1, name = "Park")),
        inUse = false,
        reserved = false,
        onlineStatus = 1,
        isExternal = false,
        latitude = 25.0,
        longitude = 23.0,
    )

    val userLocation = Target(
        latitude = 25.0001,
        longitude = 23.0001,
    )

    AppTheme {
        MyColumn {
            ItemMapPowerSource(powerSource = ps)
            ItemMapPowerSource(ps.copy(onlineStatus = 0))
            ItemMapPowerSource(ps.copy(inUse = true))
            ItemMapPowerSource(ps.copy(inUse = true, isInUseByYou = true))
            ItemMapPowerSource(ps.copy(reserved = true))
            ItemMapPowerSource(ps.copy(reserved = true, isReservedByYou = true))
        }
    }
}

@Composable
internal fun PowerSourcesSlider(
    pagerState: PagerState,
    powerSources: () -> List<PowerSource>,
    onOpenPowerSource: (PowerSource) -> Unit,
    onSelectPowerSource: (PowerSource) -> Unit
) {
    val sources = powerSources()
    var isDragged by remember { mutableStateOf(false) }
    val dragState = pagerState.interactionSource.collectIsDraggedAsState()

    fun currentPowerSource(index: Int): PowerSource? =
        sources.getOrNull(index)

    LaunchedEffect(dragState.value) {
        if (dragState.value) {
            isDragged = true
        }
    }

    LaunchedEffect(pagerState.settledPage) {
        if (isDragged) {
            currentPowerSource(pagerState.settledPage)?.let {
                onSelectPowerSource(it)
            }
            isDragged = false
        }
    }

    HorizontalPager(
        state = pagerState,
        pageSpacing = 16.dp
    ) { pageIndex ->
        currentPowerSource(pageIndex)?.let {
            ItemMapPowerSource(
                powerSource = it,
                onClick = { onOpenPowerSource(it) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ItemMapPowerSource(
    powerSource: PowerSource,
    onClick: () -> Unit = {}
) {
    MyCardColum(
        spacing = 4.dp,
        borderStroke = null,
        padding = PaddingValues(16.dp),
        fillMaxWidth = true,
        horizontalAlignment = Alignment.Start,
        onClick = onClick
    ) {

        MyRow(
            verticalAlignment = Alignment.CenterVertically,
            spacing = 4.dp
        ) {
            Icon(
                painterResource(
                    if (powerSource.isAvailable) Res.drawable.checked_sign
                    else if (powerSource.isOffline) Res.drawable.station_offline
                    else Res.drawable.station_busy
                ),
                contentDescription = "",
                tint = if (powerSource.isAvailable) MaterialTheme.colorScheme.primary
                else MyColors.red500,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = powerSource.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(8.dp))
        MyRow(verticalAlignment = Alignment.Top) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (powerSource.isAvailable.not()) {
                    if (powerSource.isOffline) MapChip(
                        text = stringResource(Res.string.station_unavailable),
                        image = Res.drawable.unavailable
                    ) else if (powerSource.reserved) MapChip(
                        text = stringResource(
                            if (powerSource.isReservedByYou)
                                Res.string.station_status_self_booked
                            else
                                Res.string.station_status_booked
                        ),
                        icon = Res.drawable.station_busy,
                        iconTint = MyColors.red500
                    ) else if (powerSource.inUse) MapChip(
                        text = stringResource(
                            if (powerSource.isInUseByYou)
                                Res.string.station_status_self_charging
                            else
                                Res.string.station_status_busy
                        ),
                        icon = Res.drawable.station_busy,
                        iconTint = MyColors.red500
                    )
                }

                MapChip(
                    text = stringResource(
                        Res.string.station_km_value,
                        powerSource.distance().toString()
                    )
                )
                MapChip(
                    text = if (powerSource.rating == 0.0)
                        stringResource(Res.string.station_new)
                    else powerSource.rating.toFixed(1),
                    icon = Res.drawable.ic_baseline_star_24
                )

                powerSource.maxConnector?.let {
                    MapChip(stringResource(Res.string.station_kwh_value, it.maxPower.toString()))
                    MapChip(it.name)
                    powerSource.amenities?.forEach { amenity ->
                        MapChip(amenity.name)
                    }
                }
            }

            Image(
                painter = painterResource(Res.drawable.logo),
                contentDescription = "",
                modifier = Modifier.size(60.dp),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun MapChip(
    text: String,
    icon: DrawableResource? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    image: DrawableResource? = null
) {
    if (text.isEmpty()) return

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(4.dp)
    ) {
        MyRow(
            verticalAlignment = Alignment.CenterVertically,
            spacing = 4.dp,
            modifier = Modifier
                .height(25.dp)
                .padding(horizontal = 2.dp)
        ) {
            icon?.let {
                Icon(
                    painterResource(it),
                    contentDescription = "",
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            image?.let {
                Image(
                    painterResource(it),
                    contentDescription = "",
                    modifier = Modifier.size(20.dp)
                )
            }
            MyTextDynamic(
                text,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 4.dp),
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

package com.powerly.ui.map

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import com.powerly.core.domain.model.location.Target
import com.powerly.logging.AppLog
import org.koin.core.annotation.Single
import org.maplibre.compose.camera.CameraAnimation
import org.maplibre.compose.camera.CameraMoveReason
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.map.CameraConstraints
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.StyleLoadState
import org.maplibre.compose.overlay.MapOverlay
import org.maplibre.compose.overlay.MapOverlayScope
import org.maplibre.compose.overlay.include
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position
import kotlin.time.Duration.Companion.milliseconds
import org.maplibre.compose.map.rememberMapState as rememberMaplibreState

private const val TAG = "OpenStreetMap"

/** OpenFreeMap, which needs no account or key. */
private const val STYLE_URL = "https://tiles.openfreemap.org/styles/positron"

/** MapLibre shows the same area as Google Maps one zoom level lower. */
private const val ZOOM_OFFSET = 1.0

private val LocalMapOverlay = staticCompositionLocalOf<MapOverlayScope?> { null }

private val Target.toPosition: Position
    get() = Position(longitude = longitude, latitude = latitude)

private fun cameraPosition(target: Target, zoom: Float) =
    CameraPosition(center = target.toPosition, zoom = zoom - ZOOM_OFFSET)

@Stable
private class MaplibreCamera(val state: MapState) : MapCamera {
    override val target: Target
        get() = state.cameraPosition.center.let { Target(it.latitude, it.longitude) }

    override val zoom: Float get() = (state.cameraPosition.zoom + ZOOM_OFFSET).toFloat()

    override val isMoving: Boolean get() = state.isCameraMoving

    override val movedByUser: Boolean
        get() = state.cameraMoveReason == CameraMoveReason.Gesture

    override fun move(target: Target, zoom: Float) =
        state.setCameraPosition(cameraPosition(target, zoom))

    override suspend fun animateTo(target: Target, zoom: Float, durationMs: Int) =
        state.animateCamera(
            update = cameraPosition(target, zoom).toCameraUpdate(),
            animation = CameraAnimation.Ease { duration = durationMs.milliseconds }
        )
}

/** OpenStreetMap, drawn by MapLibre. */
@Single(binds = [PlatformMap::class])
internal class OpenStreetMap : PlatformMap {

    @Composable
    override fun rememberCamera(target: Target, zoom: Float): MapCamera {
        val state = rememberMaplibreState(
            baseStyle = BaseStyle.Uri(STYLE_URL),
            initialCameraPosition = cameraPosition(target, zoom)
        )
        return remember(state) { MaplibreCamera(state) }
    }

    @Composable
    override fun Map(
        camera: MapCamera,
        mapState: MapViewState,
        onMapLoaded: () -> Unit,
        onMapClick: () -> Unit,
        onMapLongClick: () -> Unit,
        content: @Composable () -> Unit
    ) {
        val state = (camera as MaplibreCamera).state
        val currentOnMapClick by rememberUpdatedState(onMapClick)
        val currentOnMapLongClick by rememberUpdatedState(onMapLongClick)
        val loadState = state.style.loadState

        LaunchedEffect(loadState) {
            if (loadState is StyleLoadState.Failed) {
                AppLog.e(TAG, "can't load the map - ${loadState.reason}")
                onMapLoaded()
            } else if (loadState == StyleLoadState.Ready) onMapLoaded()
        }

        val interactions = remember(mapState) {
            MapInteractions {
                this.camera {
                    pan { enabled = mapState.scrollGesturesEnabled }
                    zoom { enabled = mapState.zoomGesturesEnabled }
                }
                callbacks {
                    click {
                        onEvent {
                            currentOnMapClick()
                            ClickResult.Consume
                        }
                    }
                    longClick {
                        onEvent {
                            currentOnMapLongClick()
                            ClickResult.Consume
                        }
                    }
                }
            }
        }

        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            state = state,
            cameraConstraints = remember(mapState) {
                CameraConstraints { maxZoom = mapState.maxZoom - ZOOM_OFFSET }
            },
            interactions = interactions
        ) {
            CompositionLocalProvider(LocalMapOverlay provides this) { content() }
            include(MapOverlay.AttributionOnly)
        }
    }

    @Composable
    override fun Marker(
        position: Target,
        anchorY: () -> Float,
        zIndex: Float,
        keys: List<Any>,
        onClick: () -> Unit,
        content: @Composable () -> Unit
    ) {
        val overlay = LocalMapOverlay.current ?: return
        with(overlay) {
            Box(
                modifier = Modifier
                    .placedAt(position.toPosition, Alignment.BottomCenter)
                    .zIndex(zIndex)
                    .graphicsLayer { translationY = (1 - anchorY()) * size.height }
                    .clickable(
                        interactionSource = null,
                        indication = null,
                        onClick = onClick
                    )
            ) {
                content()
            }
        }
    }
}

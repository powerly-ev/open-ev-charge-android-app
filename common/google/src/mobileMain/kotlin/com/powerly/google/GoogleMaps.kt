package com.powerly.google

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import com.powerly.core.domain.model.location.Target
import com.powerly.logging.AppLog
import com.powerly.resources.Res
import com.powerly.ui.map.MapCamera
import com.powerly.ui.map.MapViewState
import com.powerly.ui.map.PlatformMap
import eu.buney.maps.CameraMoveStartedReason
import eu.buney.maps.CameraPosition
import eu.buney.maps.CameraPositionState
import eu.buney.maps.CameraUpdateFactory
import eu.buney.maps.GoogleMap
import eu.buney.maps.LatLng
import eu.buney.maps.MapProperties
import eu.buney.maps.MapStyleOptions
import eu.buney.maps.MapUiSettings
import eu.buney.maps.MarkerComposable
import eu.buney.maps.rememberCameraPositionState
import eu.buney.maps.rememberUpdatedMarkerState
import kotlinx.coroutines.CancellationException
import org.koin.core.annotation.Single

private const val TAG = "GoogleMaps"

/** Gives the Google Maps SDK its key. */
internal expect fun initGoogleMaps()

@Stable
private class GoogleMapCamera(val state: CameraPositionState) : MapCamera {
    override val target: Target
        get() = state.position.target.let { Target(it.latitude, it.longitude) }

    override val zoom: Float get() = state.position.zoom

    override val isMoving: Boolean get() = state.isMoving

    override val movedByUser: Boolean
        get() = state.cameraMoveStartedReason == CameraMoveStartedReason.GESTURE

    override fun move(target: Target, zoom: Float) {
        state.position = CameraPosition(target.toLatLng, zoom)
    }

    override suspend fun animateTo(target: Target, zoom: Float, durationMs: Int) {
        val position = CameraPosition(target.toLatLng, zoom)
        state.animate(CameraUpdateFactory.newCameraPosition(position), durationMs)
    }
}

private val Target.toLatLng: LatLng get() = LatLng(latitude, longitude)

private class LoadedStyle(val options: MapStyleOptions?)

/** Google Maps. */
@Single(binds = [PlatformMap::class])
internal class GoogleMaps : PlatformMap {

    init {
        initGoogleMaps()
    }

    @Composable
    override fun rememberCamera(target: Target, zoom: Float): MapCamera {
        val state = rememberCameraPositionState {
            position = CameraPosition(target.toLatLng, zoom)
        }
        return remember(state) { GoogleMapCamera(state) }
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
        val loadedStyle by produceState<LoadedStyle?>(null) {
            value = try {
                val json = Res.readBytes("files/map_style.json").decodeToString()
                LoadedStyle(MapStyleOptions.fromJson(json))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.e(TAG, "can't read the map style", e)
                LoadedStyle(null)
            }
        }
        val style = loadedStyle ?: return

        // the iOS map keeps the first callbacks it gets
        val currentOnMapClick by rememberUpdatedState(onMapClick)
        val currentOnMapLongClick by rememberUpdatedState(onMapLongClick)

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = (camera as GoogleMapCamera).state,
            properties = remember(style) {
                MapProperties(
                    mapStyleOptions = style.options,
                    maxZoomPreference = mapState.maxZoom
                )
            },
            uiSettings = remember(mapState) {
                MapUiSettings(
                    mapToolbarEnabled = false,
                    zoomControlsEnabled = false,
                    zoomGesturesEnabled = mapState.zoomGesturesEnabled,
                    scrollGesturesEnabled = mapState.scrollGesturesEnabled
                )
            },
            onMapClick = { currentOnMapClick() },
            onMapLongClick = { currentOnMapLongClick() },
            onMapLoaded = onMapLoaded,
            content = content
        )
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
        val currentOnClick by rememberUpdatedState(onClick)
        // iOS draws the marker outside of AppTheme
        val colorScheme = MaterialTheme.colorScheme
        val typography = MaterialTheme.typography

        MarkerComposable(
            keys = keys.toTypedArray(),
            state = rememberUpdatedMarkerState(position.toLatLng),
            anchor = Offset(0.5f, anchorY()),
            zIndex = zIndex,
            onClick = {
                currentOnClick()
                false
            }
        ) {
            MaterialTheme(colorScheme = colorScheme, typography = typography, content = content)
        }
    }
}

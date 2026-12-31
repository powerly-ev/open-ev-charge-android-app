package com.powerly.ui.map

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.powerly.core.domain.model.location.Target
import com.powerly.core.managers.PlacesManager
import com.powerly.logging.AppLog
import com.powerly.resources.Res
import com.powerly.resources.ic_location_pin
import com.powerly.ui.extensions.isPreview
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import kotlin.time.Duration.Companion.milliseconds

private const val TAG = "MyMapScreen"


@Preview
@Composable
private fun MapScreenPreview() {
    MyMapScreen(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White),
        mapState = rememberMapState(
            initialLocation = Target(25.0, 25.0),
            showCenterPin = true
        ),
        onSearchClick = {

        },
        floatingContent = {

        }
    )
}

@Composable
fun MyMapScreen(
    modifier: Modifier,
    mapState: MapViewState,
    onMapLoaded: (() -> Unit)? = null,
    onMapClick: (() -> Unit)? = null,
    onMapLongClick: (() -> Unit)? = null,
    onSearchClick: (() -> Unit)? = null,
    onMapDrag: (() -> Unit)? = null,
    onCameraLongMove: ((Double, Double) -> Unit)? = null,
    floatingContent: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable () -> Unit = {},
) {
    Box(modifier = modifier) {

        if (onSearchClick != null) SectionSearchBox {
            onSearchClick()
        }
        if (mapState.showCenterPin) Image(
            painter = painterResource(Res.drawable.ic_location_pin),
            contentDescription = "",
            modifier = Modifier
                .align(Alignment.Center)
                .zIndex(2f)
        )

        floatingContent?.let {
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .zIndex(3f)
            ) {
                it()
            }
        }

        MyMapView(
            mapState = mapState,
            content = content,
            onCameraLongMove = onCameraLongMove,
            onMapDrag = onMapDrag,
            onMapLongClick = onMapLongClick,
            onMapClick = onMapClick,
            onMapLoaded = onMapLoaded
        )
    }
}

/**
 * The app's [PlatformMap]. Shows nothing in previews, or until [mapState] has a location.
 *
 * @param onMapDrag Called one second after the user moved the map.
 * @param onCameraLongMove Called when the user moved the map more than 50 km.
 * @param content The markers of the map.
 */
@Composable
fun MyMapView(
    mapState: MapViewState,
    onMapLoaded: (() -> Unit)? = null,
    onMapClick: (() -> Unit)? = null,
    onMapLongClick: (() -> Unit)? = null,
    onMapDrag: (() -> Unit)? = null,
    onCameraLongMove: ((Double, Double) -> Unit)? = null,
    content: @Composable () -> Unit
) {
    if (isPreview()) return
    val map = koinInject<PlatformMap>()
    val coroutineScope = rememberCoroutineScope()
    var centerLocation by remember { mapState.centerLocation }
    val location = centerLocation ?: return
    val camera = map.rememberCamera(location, mapState.zoom)
    val currentOnMapDrag by rememberUpdatedState(onMapDrag)
    val currentOnCameraLongMove by rememberUpdatedState(onCameraLongMove)
    val placesManager = if (mapState.observeLocation) koinInject<PlacesManager>() else null

    map.Map(
        camera = camera,
        mapState = mapState,
        onMapLoaded = { onMapLoaded?.invoke() },
        onMapClick = { onMapClick?.invoke() },
        onMapLongClick = { onMapLongClick?.invoke() },
        content = content
    )

    /**
     * Animates the camera to the given target and zoom level.
     *
     * @param target The target location to move the camera to.
     * @param zoom The zoom level to set the camera to.
     */
    fun moveCamera(target: Target, zoom: Float) {
        centerLocation = target
        coroutineScope.launch {
            try {
                camera.animateTo(target, zoom, durationMs = 1000)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.e(TAG, "can't move the camera", e)
            }
        }
    }

    fun updateAddress(target: Target) {
        coroutineScope.launch {
            placesManager?.detectAddress(
                lang = mapState.lang,
                latitude = target.latitude,
                longitude = target.longitude
            )?.let { myAddress ->
                mapState.address = myAddress
                centerLocation = camera.target
            }
        }
    }

    LaunchedEffect(Unit) {
        if (mapState.pinMapCenter) return@LaunchedEffect
        if (location != camera.target || mapState.currentCameraZoom != camera.zoom) {
            AppLog.v(TAG, "update-map-center-location")
            camera.move(location, mapState.currentCameraZoom)
        }
    }

    LaunchedEffect(camera) {
        // update map camera location with default zoom value
        mapState.moveCamera = {
            AppLog.i(TAG, "moveCamera")
            mapState.currentCameraZoom = mapState.zoom
            moveCamera(it, mapState.zoom)
        }
        //update map camera location with current zoom value
        mapState.moveCameraKeepZoom = {
            AppLog.i(TAG, "moveCameraKeepZoom")
            moveCamera(it, camera.zoom)
        }
    }

    if (mapState.observeLocation) {
        LaunchedEffect(Unit) {
            updateAddress(location)
        }
    }

    LaunchedEffect(camera) {
        // read in a flow, so a moving camera doesn't recompose the map
        snapshotFlow {
            Triple(camera.target, camera.zoom, camera.isMoving)
        }.collectLatest { (target, zoom, isMoving) ->
            if (isMoving) return@collectLatest
            if (mapState.observeLocation) updateAddress(target)
            if (camera.movedByUser) {
                delay(1000.milliseconds)
                AppLog.i(TAG, "onMapDrag")
                mapState.currentCameraZoom = zoom
                centerLocation = target
                currentOnMapDrag?.invoke()
                // call onCameraLongMove function only when camera move by dragging
                // and if camera moved to a distance `Distance.RANGE > 50` km
                val onLongMove = currentOnCameraLongMove
                if (onLongMove != null && Distance.outsideRange(target.latitude, target.longitude)) {
                    AppLog.i(TAG, "onCameraLongMove")
                    onLongMove(target.latitude, target.longitude)
                }
            }
        }
    }
}

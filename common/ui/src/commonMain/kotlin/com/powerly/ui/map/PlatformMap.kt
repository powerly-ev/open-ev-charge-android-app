package com.powerly.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.powerly.core.domain.model.location.Target

/** The camera of a [PlatformMap]. Zoom levels are the ones of Google Maps. */
@Stable
interface MapCamera {
    val target: Target
    val zoom: Float
    val isMoving: Boolean

    /** True when the last movement was a gesture. */
    val movedByUser: Boolean

    fun move(target: Target, zoom: Float)

    suspend fun animateTo(target: Target, zoom: Float, durationMs: Int)
}

/** The map library: [OpenStreetMap], or Google Maps from `common:google`. */
interface PlatformMap {

    /** Remembers a camera that starts at the given location. */
    @Composable
    fun rememberCamera(target: Target, zoom: Float): MapCamera

    /** The native map. [content] holds its [Marker]s. */
    @Composable
    fun Map(
        camera: MapCamera,
        mapState: MapViewState,
        onMapLoaded: () -> Unit,
        onMapClick: () -> Unit,
        onMapLongClick: () -> Unit,
        content: @Composable () -> Unit
    )

    /**
     * Shows [content] on the map, centered above [position].
     *
     * @param anchorY The part of the marker's height that is at [position]: 0 is its top, 1 its bottom.
     * @param keys What [content] shows. Google Maps draws the marker as an image, and draws it again only
     * when these change.
     */
    @Composable
    fun Marker(
        position: Target,
        anchorY: () -> Float,
        zIndex: Float,
        keys: List<Any>,
        onClick: () -> Unit,
        content: @Composable () -> Unit
    )
}

package br.com.ondeto.ui.map

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.location.Location
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import br.com.ondeto.data.model.Bookmark
import org.mapsforge.core.graphics.Bitmap
import org.mapsforge.core.model.LatLong
import org.mapsforge.map.android.graphics.AndroidBitmap
import org.mapsforge.map.android.graphics.AndroidGraphicFactory
import org.mapsforge.map.android.util.AndroidUtil
import org.mapsforge.map.android.view.MapView
import org.mapsforge.map.datastore.MapDataStore
import org.mapsforge.map.datastore.MultiMapDataStore
import org.mapsforge.map.layer.cache.TileCache
import org.mapsforge.map.layer.overlay.Marker
import org.mapsforge.map.layer.renderer.TileRendererLayer
import org.mapsforge.map.reader.MapFile
import org.mapsforge.map.rendertheme.internal.MapsforgeThemes
import java.io.File

@Composable
fun MapsforgeMapView(
    modifier: Modifier = Modifier,
    mapFiles: List<File>,
    selectedMapFile: File?,
    currentLocation: Location?,
    bookmarks: List<Bookmark>,
    controller: MapViewController,
    initialCenter: LatLong = LatLong(-15.7975, -47.8919), // Brasília / DF default
    initialZoom: Byte = 11,
    onMapTapped: ((LatLong) -> Unit)? = null
) {
    val context = LocalContext.current

    // Markers bitmaps
    val gpsBitmap = remember(context) { createGpsMarkerBitmap() }
    val bookmarkBitmap = remember(context) { createPoiMarkerBitmap(0xFFE65100.toInt()) }

    var tileCache: TileCache? = null
    var tileRendererLayer: TileRendererLayer? = null
    var currentDataStore: MapDataStore? = null
    var userLocationMarker: Marker? = null
    val bookmarkMarkers = mutableListOf<Marker>()
    var hasAutoCentered by remember { mutableStateOf(false) }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            AndroidGraphicFactory.createInstance(ctx.applicationContext as android.app.Application)

            MapView(ctx).apply {
                isClickable = true
                mapScaleBar.isVisible = true
                setBuiltInZoomControls(false)

                // If user location is already available and map is loaded, center on user immediately
                if (currentLocation != null && (selectedMapFile != null || mapFiles.isNotEmpty())) {
                    model.mapViewPosition.center = LatLong(currentLocation.latitude, currentLocation.longitude)
                    model.mapViewPosition.zoomLevel = 15.toByte()
                    hasAutoCentered = true
                } else {
                    model.mapViewPosition.center = initialCenter
                    model.mapViewPosition.zoomLevel = initialZoom
                }

                // Setup Tile Cache
                val cache = AndroidUtil.createTileCache(
                    ctx,
                    "mapcache",
                    model.displayModel.tileSize,
                    1f,
                    model.frameBufferModel.overdrawFactor
                )
                tileCache = cache

                // Determine active data store:
                // If a specific map is selected, use it; otherwise combine all installed maps
                val activeDataStore: MapDataStore? = when {
                    selectedMapFile != null && selectedMapFile.exists() -> {
                        try {
                            MapFile(selectedMapFile)
                        } catch (_: Exception) {
                            null
                        }
                    }
                    mapFiles.isNotEmpty() -> {
                        try {
                            val multi = MultiMapDataStore()
                            mapFiles.filter { it.exists() }.forEach { file ->
                                try {
                                    multi.addMapDataStore(MapFile(file), false, false)
                                } catch (_: Exception) {}
                            }
                            multi
                        } catch (_: Exception) {
                            null
                        }
                    }
                    else -> null
                }

                currentDataStore = activeDataStore

                if (activeDataStore != null) {
                    val renderer = TileRendererLayer(
                        cache,
                        activeDataStore,
                        model.mapViewPosition,
                        AndroidGraphicFactory.INSTANCE
                    )
                    renderer.setXmlRenderTheme(MapsforgeThemes.DEFAULT)
                    tileRendererLayer = renderer
                    layerManager.layers.add(renderer)
                }

                // Attach controller functions
                controller.zoomIn = {
                    model.mapViewPosition.zoomIn()
                }
                controller.zoomOut = {
                    model.mapViewPosition.zoomOut()
                }
                controller.centerTo = { target, targetZoom ->
                    model.mapViewPosition.center = target
                    if (targetZoom != null) {
                        model.mapViewPosition.zoomLevel = targetZoom
                    }
                }
            }
        },
        update = { mapView ->
            // Auto-center on user position once location is acquired and a map is loaded
            if (currentLocation != null) {
                val userPos = LatLong(currentLocation.latitude, currentLocation.longitude)
                if (!hasAutoCentered && (selectedMapFile != null || mapFiles.isNotEmpty())) {
                    mapView.model.mapViewPosition.center = userPos
                    mapView.model.mapViewPosition.zoomLevel = 15.toByte()
                    hasAutoCentered = true
                }

                // Update user location marker if GPS is active
                if (userLocationMarker == null) {
                    val marker = Marker(
                        userPos,
                        gpsBitmap,
                        -gpsBitmap.width / 2,
                        -gpsBitmap.height / 2
                    )
                    userLocationMarker = marker
                    mapView.layerManager.layers.add(marker)
                } else {
                    userLocationMarker?.latLong = userPos
                    userLocationMarker?.requestRedraw()
                }
            } else {
                userLocationMarker?.let {
                    mapView.layerManager.layers.remove(it)
                    userLocationMarker = null
                }
            }

            // Update bookmarks markers
            bookmarkMarkers.forEach { mapView.layerManager.layers.remove(it) }
            bookmarkMarkers.clear()
            bookmarks.forEach { bookmark ->
                val marker = Marker(
                    LatLong(bookmark.latitude, bookmark.longitude),
                    bookmarkBitmap,
                    -bookmarkBitmap.width / 2,
                    -bookmarkBitmap.height
                )
                bookmarkMarkers.add(marker)
                mapView.layerManager.layers.add(marker)
            }
        }
    )

    DisposableEffect(Unit) {
        onDispose {
            try {
                tileRendererLayer?.onDestroy()
                tileCache?.destroy()
                currentDataStore?.close()
            } catch (_: Exception) {}
        }
    }
}

/**
 * Creates a vector GPS location dot with pulse ring.
 */
private fun createGpsMarkerBitmap(): Bitmap {
    val size = 56
    val androidBitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = Canvas(androidBitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Outer translucent accuracy circle
    paint.color = 0x332979FF
    canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)

    // White border ring
    paint.color = 0xFFFFFFFF.toInt()
    canvas.drawCircle(size / 2f, size / 2f, size / 3.2f, paint)

    // Inner bright blue dot
    paint.color = 0xFF2979FF.toInt()
    canvas.drawCircle(size / 2f, size / 2f, size / 4.2f, paint)

    return AndroidBitmap(androidBitmap)
}

/**
 * Creates a vector Pin marker for bookmarks / POIs.
 */
private fun createPoiMarkerBitmap(color: Int): Bitmap {
    val width = 44
    val height = 58
    val androidBitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = Canvas(androidBitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.color = color

    // Draw pin outline
    val path = Path()
    path.moveTo(width / 2f, height.toFloat())
    path.cubicTo(0f, height * 0.65f, 0f, 0f, width / 2f, 0f)
    path.cubicTo(width.toFloat(), 0f, width.toFloat(), height * 0.65f, width / 2f, height.toFloat())
    canvas.drawPath(path, paint)

    // White dot inside pin
    paint.color = 0xFFFFFFFF.toInt()
    canvas.drawCircle(width / 2f, height * 0.35f, width * 0.16f, paint)

    return AndroidBitmap(androidBitmap)
}


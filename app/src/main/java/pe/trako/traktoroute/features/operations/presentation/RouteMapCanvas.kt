package pe.trako.traktoroute.features.operations.presentation

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.doOnLayout
import androidx.core.view.doOnAttach
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import okhttp3.Cache
import okhttp3.OkHttpClient
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.module.http.HttpRequestUtil
import org.maplibre.android.style.sources.GeoJsonSource
import pe.trako.traktoroute.R
import java.io.File

private object RouteMapNetwork {
    private var initialized = false
    @Synchronized fun initialize(context: Context) {
        if (initialized) return
        MapLibre.getInstance(context.applicationContext)
        // Dedicated MapLibre client: not the backend API client, no bearer tokens.
        val http = OkHttpClient.Builder()
            .cache(Cache(File(context.cacheDir, "trakto-map-http"), 32L * 1024 * 1024))
            .addInterceptor { chain ->
                val request = chain.request()
                val identified = if (request.url.host == "tile.openstreetmap.org")
                    request.newBuilder().header("User-Agent", "TraktoRoute-Android/1.0 (academic prototype)").build()
                else request
                chain.proceed(identified)
            }.build()
        HttpRequestUtil.setOkHttpClient(http)
        initialized = true
    }
}

private const val MAP_STYLE = """{
  "version":8,
  "sources":{
    "osm":{"type":"raster","tiles":["https://tile.openstreetmap.org/{z}/{x}/{y}.png"],"tileSize":256,"minzoom":0,"maxzoom":19,"attribution":"© OpenStreetMap contributors"},
    "route-data":{"type":"geojson","data":{"type":"FeatureCollection","features":[]}}
  },
  "layers":[
    {"id":"basemap","type":"raster","source":"osm"},
    {"id":"route-line","type":"line","source":"route-data","filter":["==",["geometry-type"],"LineString"],"layout":{"line-cap":"round","line-join":"round"},"paint":{"line-color":"#0A4D8C","line-width":5}},
    {"id":"pins","type":"circle","source":"route-data","filter":["==",["geometry-type"],"Point"],"paint":{"circle-color":["match",["get","kind"],"origin","#15803D","destination","#B91C1C","gps","#D97706","#64748B"],"circle-radius":8,"circle-stroke-color":"#FFFFFF","circle-stroke-width":2}}
  ]
}"""

private class RouteMapLifecycle(private val view: MapView) : DefaultLifecycleObserver {
    private var started = false
    private var resumed = false
    private var destroyed = false
    override fun onStart(owner: LifecycleOwner) { if (!destroyed && !started) { view.onStart(); started = true } }
    override fun onResume(owner: LifecycleOwner) { if (!destroyed && !resumed) { view.onResume(); resumed = true } }
    override fun onPause(owner: LifecycleOwner) { if (resumed) { view.onPause(); resumed = false } }
    override fun onStop(owner: LifecycleOwner) { if (started) { view.onStop(); started = false } }
    override fun onDestroy(owner: LifecycleOwner) { dispose(owner) }
    fun dispose(owner: LifecycleOwner) {
        if (destroyed) return
        onPause(owner); onStop(owner); view.onDestroy(); destroyed = true
    }
}

@Composable
internal fun RouteMapCanvas(
    origin: MapLatLng,
    destination: MapLatLng,
    encodedPolyline: String?,
    lastGps: MapLatLng?,
    progressPercent: Int?
) {
    val points = remember(encodedPolyline) { RouteGeometry.route(encodedPolyline) }
    val uriHandler = LocalUriHandler.current
    var retry by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(if (progressPercent == null) stringResource(R.string.trk_map_progress_unknown) else stringResource(R.string.trk_map_progress, progressPercent.coerceIn(0, 100)), style = MaterialTheme.typography.titleMedium)
        key(retry) {
            InteractiveRouteMap(origin, destination, points, lastGps) { retry++ }
        }
        Text(stringResource(R.string.trk_map_legend), style = MaterialTheme.typography.bodySmall)
        if (points.isEmpty()) Text(stringResource(R.string.trk_map_no_route), style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = { uriHandler.openUri("https://www.openstreetmap.org/copyright") }) {
            Text("© OpenStreetMap contributors")
        }
    }
}

@Composable
private fun InteractiveRouteMap(
    origin: MapLatLng,
    destination: MapLatLng,
    route: List<MapLatLng>,
    gps: MapLatLng?,
    onRetry: () -> Unit
) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val view = remember(context) {
        RouteMapNetwork.initialize(context)
        MapView(context, MapLibreMapOptions.createFromAttributes(context).textureMode(true)).apply { onCreate(null) }
    }
    var readyMap by remember(view) { mutableStateOf<MapLibreMap?>(null) }
    var failed by remember(view) { mutableStateOf(false) }
    var fitCounter by remember(view) { mutableIntStateOf(0) }
    var rendered by remember(view) { mutableStateOf(false) }
    var fullyVisible by remember(view) { mutableStateOf(false) }
    val screenHeight = with(LocalDensity.current) { LocalConfiguration.current.screenHeightDp.dp.toPx() }
    val geoJson = remember(origin, destination, route, gps) { RouteGeometry.geoJson(origin, destination, route, gps) }

    DisposableEffect(view, owner) {
        var disposed = false
        val observer = RouteMapLifecycle(view)
        val failure = MapView.OnDidFailLoadingMapListener { _ -> if (!disposed) failed = true }
        val renderedListener = MapView.OnDidFinishRenderingMapListener { _ -> if (!disposed) rendered = true }
        view.addOnDidFailLoadingMapListener(failure)
        view.addOnDidFinishRenderingMapListener(renderedListener)
        owner.lifecycle.addObserver(observer)
        view.getMapAsync { map ->
            if (!disposed) {
                map.setPrefetchZoomDelta(0)
                map.setStyle(Style.Builder().fromJson(MAP_STYLE)) {
                    if (!disposed) { readyMap = map; failed = false }
                }
            }
        }
        onDispose {
            disposed = true
            owner.lifecycle.removeObserver(observer)
            view.removeOnDidFailLoadingMapListener(failure)
            view.removeOnDidFinishRenderingMapListener(renderedListener)
            observer.dispose(owner)
        }
    }
    LaunchedEffect(readyMap, geoJson) {
        readyMap?.style?.getSourceAs<GeoJsonSource>("route-data")?.setGeoJson(geoJson)
    }
    // Fit on geometry/endpoint changes, not on each GPS refresh. Button allows manual refit.
    LaunchedEffect(readyMap, rendered, fullyVisible, origin, destination, route, fitCounter) {
        val map = readyMap ?: return@LaunchedEffect
        if (!rendered || !fullyVisible) return@LaunchedEffect
        val points = RouteGeometry.bounds(origin, destination, route, gps)
        if (points.isEmpty()) return@LaunchedEffect
        view.doOnAttach { view.doOnLayout {
            if (readyMap != map || !view.isAttachedToWindow) return@doOnLayout
            if (points.size == 1) {
                val p = points.first()
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(p.lat, p.lon), 13.0))
            } else {
                val builder = LatLngBounds.Builder()
                points.forEach { builder.include(LatLng(it.lat, it.lon)) }
                val bounds = builder.build()
                val padding = (24 * view.resources.displayMetrics.density).toInt()
                map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
            }
        } }
    }
    Box(Modifier.fillMaxWidth().height(280.dp).onGloballyPositioned { coordinates ->
        val top = coordinates.positionInWindow().y
        fullyVisible = top >= 0f && top + coordinates.size.height <= screenHeight && coordinates.size.height > 0
    }) {
        AndroidView(factory = { view }, modifier = Modifier.matchParentSize())
        if (readyMap == null || failed) Text(
            stringResource(if (failed) R.string.trk_map_error else R.string.trk_map_loading),
            modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
            style = MaterialTheme.typography.bodySmall
        )
    }
    if (failed) Button(onClick = onRetry) { Text(stringResource(R.string.trk_map_retry)) }
    else if (readyMap != null) TextButton(onClick = { fitCounter++ }) { Text(stringResource(R.string.trk_map_fit)) }
    if (failed) Text(stringResource(R.string.trk_map_connection_note), style = MaterialTheme.typography.bodySmall)
}

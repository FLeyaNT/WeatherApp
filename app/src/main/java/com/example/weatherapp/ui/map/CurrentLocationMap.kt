package com.example.weatherapp.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory.*
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.Point

private const val LOCATION = "current-location"
private const val LOCATION_ZOOM = 14.0

@Composable
internal fun CurrentLocationMap(
    location: LatLng,
    locationFix: Int,
    onError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val onMapError by rememberUpdatedState(onError)
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    var style by remember { mutableStateOf<Style?>(null) }
    val mapView = remember(context) {
        MapLibre.getInstance(context)
        val options = MapLibreMapOptions.createFromAttributes(context).textureMode(true)
        MapView(context, options).apply {
            onCreate(null)
            addOnDidFailLoadingMapListener { onMapError() }
            getMapAsync { readyMap ->
                map = readyMap
                readyMap.cameraPosition = CameraPosition.Builder().target(location).zoom(LOCATION_ZOOM).build()
                readyMap.setStyle(Style.Builder().fromUri("https://tiles.openfreemap.org/styles/dark")) {
                    style = it
                }
            }
        }
    }

    MapLifecycle(mapView)
    AndroidView(factory = { mapView }, modifier = modifier)

    LaunchedEffect(style, location, locationFix) {
        val readyStyle = style ?: return@LaunchedEffect
        val point = Feature.fromGeometry(Point.fromLngLat(location.longitude, location.latitude))
        val source = readyStyle.getSourceAs<GeoJsonSource>(LOCATION)
        if (source != null) source.setGeoJson(point)
        else {
            readyStyle.addSource(GeoJsonSource(LOCATION, point))
            readyStyle.addLayer(CircleLayer(LOCATION, LOCATION).withProperties(
                circleRadius(7f), circleColor("#62BCFF"), circleStrokeColor("#FFFFFF"), circleStrokeWidth(2f)
            ))
        }
        map?.animateCamera(CameraUpdateFactory.newLatLngZoom(location, LOCATION_ZOOM))
    }
}

@Composable
private fun MapLifecycle(view: MapView) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(view, lifecycle) {
        var started = false
        var resumed = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> { view.onStart(); started = true }
                Lifecycle.Event.ON_RESUME -> { view.onResume(); resumed = true }
                Lifecycle.Event.ON_PAUSE -> { view.onPause(); resumed = false }
                Lifecycle.Event.ON_STOP -> { view.onStop(); started = false }
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            if (resumed) view.onPause()
            if (started) view.onStop()
            view.onDestroy()
        }
    }
}

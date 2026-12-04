package com.example.weatherapp.ui.map

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.weatherapp.R
import com.example.weatherapp.data.location.LocationRepository
import com.example.weatherapp.model.GpsAccuracy
import com.example.weatherapp.ui.common.ScreenBackHeader
import com.example.weatherapp.ui.common.localizedText
import com.example.weatherapp.ui.location.LocationErrorDialog
import com.example.weatherapp.ui.location.rememberCoordinatesAction
import com.example.weatherapp.ui.settings.LocalAppSettings
import org.maplibre.android.geometry.LatLng

@Composable
fun CurrentLocationMapScreen(locationRepository: LocationRepository, onBack: () -> Unit) {
    val context = LocalContext.current
    val accuracy = LocalAppSettings.current.gpsAccuracy
    val manager = remember(context) { context.getSystemService(LocationManager::class.java) }
    var location by remember { mutableStateOf<LatLng?>(null) }
    var locationFix by remember { mutableIntStateOf(0) }
    var locationEnabled by remember { mutableStateOf(manager.isLocationEnabled) }
    var mapFailed by remember { mutableStateOf(false) }
    var mapAttempt by remember { mutableIntStateOf(0) }
    val action = rememberCoordinatesAction(locationRepository) {
        if (manager.isLocationEnabled) {
            location = LatLng(it.latitude, it.longitude)
            locationFix++
        }
    }

    val onLocationSettingChanged by rememberUpdatedState<() -> Unit> {
        locationEnabled = manager.isLocationEnabled
        if (locationEnabled && context.hasLocationPermission(accuracy)) {
            if (location == null) action.request()
        } else {
            location = null
        }
    }
    LifecycleResumeEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = onLocationSettingChanged()
        }
        ContextCompat.registerReceiver(
            context, receiver, IntentFilter(LocationManager.MODE_CHANGED_ACTION),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onLocationSettingChanged()
        onPauseOrDispose { context.unregisterReceiver(receiver) }
    }

    Scaffold(topBar = { ScreenBackHeader(stringResource(R.string.location_map), onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val point = location
                if (point != null) {
                    key(mapAttempt) {
                        CurrentLocationMap(point, locationFix, { mapFailed = true }, Modifier.fillMaxSize())
                    }
                    if (mapFailed) Surface(tonalElevation = 6.dp) {
                        Column(
                            Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(stringResource(R.string.location_map_unavailable))
                            TextButton(onClick = { mapFailed = false; mapAttempt++ }) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                } else if (action.locating && locationEnabled) {
                    CircularProgressIndicator()
                } else {
                    Text(
                        stringResource(
                            if (locationEnabled) R.string.location_map_request else R.string.location_map_disabled
                        ),
                        modifier = Modifier.padding(24.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            Surface(tonalElevation = 3.dp) {
                Column(
                    Modifier.fillMaxWidth().padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    TextButton(
                        enabled = locationEnabled && !action.locating,
                        onClick = action.request
                    ) {
                        Text(stringResource(if (action.locating) R.string.locating else R.string.my_location))
                    }
                }
            }
        }
    }
    if (locationEnabled) action.error?.let { LocationErrorDialog(it.localizedText(), action.dismissError) }
}

private fun Context.hasLocationPermission(accuracy: GpsAccuracy): Boolean {
    val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fine == PackageManager.PERMISSION_GRANTED ||
        (accuracy != GpsAccuracy.HIGH && coarse == PackageManager.PERMISSION_GRANTED)
}

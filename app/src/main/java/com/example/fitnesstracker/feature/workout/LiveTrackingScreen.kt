package com.example.fitnesstracker.feature.workout

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitnesstracker.core.ui.theme.FitTrackerColors
import com.example.fitnesstracker.domain.model.GpsSignalQuality
import com.example.fitnesstracker.domain.model.TrackingState
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveTrackingScreen(
    modifier: Modifier = Modifier,
    viewModel: LiveTrackingViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onWorkoutSaved: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showStopDialog by remember { mutableStateOf(false) }
    var elapsedTime by remember { mutableStateOf(0L) }
    var showPermissionDeniedDialog by remember { mutableStateOf(false) }
    
    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        
        if (fineLocationGranted || coarseLocationGranted) {
            // Permission granted, initialize location tracking
            viewModel.onPermissionGranted()
        } else {
            // Permission denied
            showPermissionDeniedDialog = true
        }
    }
    
    // Request permissions on first composition
    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }
    
    // Timer effect for elapsed time
    LaunchedEffect(uiState.trackingState) {
        while (uiState.trackingState == TrackingState.TRACKING) {
            delay(1000)
            elapsedTime = (System.currentTimeMillis() - uiState.startTime) / 1000
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Live Tracking", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        GpsIndicator(quality = uiState.gpsSignalQuality)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (uiState.trackingState == TrackingState.TRACKING) {
                            showStopDialog = true
                        } else {
                            onNavigateBack()
                        }
                    }) {
                        Icon(Icons.Default.Close, "Close")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Map View
            var googleMapInstance by remember { mutableStateOf<com.google.android.gms.maps.GoogleMap?>(null) }
            
            AndroidView(
                factory = { context ->
                    MapView(context).apply {
                        onCreate(null)
                        onResume()
                        getMapAsync { map ->
                            googleMapInstance = map
                            // Enable my location button
                            try {
                                map.isMyLocationEnabled = true
                                map.uiSettings.isMyLocationButtonEnabled = true
                            } catch (e: SecurityException) {
                                // Permission not granted
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            
            // Update map when location or route changes
            LaunchedEffect(uiState.currentLocation, uiState.routePoints, uiState.trackingState) {
                googleMapInstance?.let { googleMap ->
                    googleMap.clear()
                    
                    val currentLocation = uiState.currentLocation
                    val routePoints = uiState.routePoints
                    val trackingState = uiState.trackingState
                    
                    // Show current location when IDLE (before tracking starts)
                    if (trackingState == TrackingState.IDLE && currentLocation != null) {
                        val currentLatLng = LatLng(
                            currentLocation.latitude,
                            currentLocation.longitude
                        )
                        googleMap.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(currentLatLng, 16f)
                        )
                        googleMap.addMarker(
                            MarkerOptions()
                                .position(currentLatLng)
                                .title("Current Location")
                                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
                        )
                    }
                    
                    // Show route when tracking has started
                    if (trackingState != TrackingState.IDLE && routePoints.isNotEmpty()) {
                        // Draw polyline for the route
                        if (routePoints.size > 1) {
                            val polylineOptions = PolylineOptions()
                                .color(FitTrackerColors.Primary.hashCode())
                                .width(10f)
                            
                            routePoints.forEach { point ->
                                polylineOptions.add(LatLng(point.latitude, point.longitude))
                            }
                            
                            googleMap.addPolyline(polylineOptions)
                        }
                        
                        // Add start point marker (green)
                        val startPoint = routePoints.first()
                        googleMap.addMarker(
                            MarkerOptions()
                                .position(LatLng(startPoint.latitude, startPoint.longitude))
                                .title("Start Point")
                                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
                        )
                        
                        // Add end point marker (red) if tracking stopped
                        if (trackingState == TrackingState.STOPPED && routePoints.size > 1) {
                            val endPoint = routePoints.last()
                            googleMap.addMarker(
                                MarkerOptions()
                                    .position(LatLng(endPoint.latitude, endPoint.longitude))
                                    .title("End Point")
                                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
                            )
                        }
                        
                        // Move camera to follow during tracking
                        val lastPoint = routePoints.last()
                        if (trackingState == TrackingState.TRACKING) {
                            googleMap.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(
                                    LatLng(lastPoint.latitude, lastPoint.longitude),
                                    16f
                                )
                            )
                        } else if (trackingState == TrackingState.STOPPED) {
                            // Fit bounds to show entire route when stopped
                            val builder = com.google.android.gms.maps.model.LatLngBounds.Builder()
                            routePoints.forEach { point ->
                                builder.include(LatLng(point.latitude, point.longitude))
                            }
                            val bounds = builder.build()
                            val padding = 100 // padding in pixels
                            googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
                        }
                    }
                }
            }

            // Stats Overlay
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
            ) {
                // Live Stats Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.95f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        // Duration
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatItem(
                                icon = Icons.Default.Timer,
                                label = "Duration",
                                value = formatDuration(elapsedTime),
                                color = FitTrackerColors.Blue
                            )
                            StatItem(
                                icon = Icons.Default.Speed,
                                label = "Pace",
                                value = formatPace(uiState.currentPace),
                                color = FitTrackerColors.Orange
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatItem(
                                icon = Icons.Default.Route,
                                label = "Distance",
                                value = String.format(Locale.US, "%.2f km", uiState.totalDistance),
                                color = FitTrackerColors.Primary
                            )
                            StatItem(
                                icon = Icons.Default.LocalFireDepartment,
                                label = "Calories",
                                value = "${uiState.caloriesBurned.toInt()}",
                                color = FitTrackerColors.Red
                            )
                        }
                    }
                }
            }

            // Control Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                when (uiState.trackingState) {
                    TrackingState.IDLE -> {
                        // Start Button
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.startTracking() },
                            containerColor = FitTrackerColors.Primary,
                            contentColor = Color.White,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PlayArrow, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Start Tracking", fontWeight = FontWeight.Bold)
                        }
                    }
                    TrackingState.TRACKING -> {
                        // Pause Button
                        FloatingActionButton(
                            onClick = { viewModel.pauseTracking() },
                            containerColor = FitTrackerColors.Orange,
                            contentColor = Color.White,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Icon(Icons.Default.Pause, null, modifier = Modifier.size(32.dp))
                        }
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        // Stop Button
                        FloatingActionButton(
                            onClick = { showStopDialog = true },
                            containerColor = FitTrackerColors.Red,
                            contentColor = Color.White,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Icon(Icons.Default.Stop, null, modifier = Modifier.size(32.dp))
                        }
                    }
                    TrackingState.PAUSED -> {
                        // Resume Button
                        FloatingActionButton(
                            onClick = { viewModel.resumeTracking() },
                            containerColor = FitTrackerColors.Primary,
                            contentColor = Color.White,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(32.dp))
                        }
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        // Stop Button
                        FloatingActionButton(
                            onClick = { showStopDialog = true },
                            containerColor = FitTrackerColors.Red,
                            contentColor = Color.White,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Icon(Icons.Default.Stop, null, modifier = Modifier.size(32.dp))
                        }
                    }
                    TrackingState.STOPPED -> {
                        // Save Button
                        ExtendedFloatingActionButton(
                            onClick = {
                                viewModel.saveWorkout()
                                onWorkoutSaved()
                            },
                            containerColor = FitTrackerColors.Primary,
                            contentColor = Color.White,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Save, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Workout", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Stop Confirmation Dialog
    if (showStopDialog) {
        AlertDialog(
            onDismissRequest = { showStopDialog = false },
            title = { Text("Stop Tracking?") },
            text = { Text("Are you sure you want to stop tracking this workout?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.stopTracking()
                        showStopDialog = false
                    }
                ) {
                    Text("Stop", color = FitTrackerColors.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStopDialog = false }) {
                    Text("Continue")
                }
            }
        )
    }

    // Permission Denied Dialog
    if (showPermissionDeniedDialog) {
        AlertDialog(
            onDismissRequest = { 
                showPermissionDeniedDialog = false
                onNavigateBack()
            },
            icon = {
                Icon(
                    Icons.Default.LocationOff,
                    contentDescription = null,
                    tint = FitTrackerColors.Red,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("Location Permission Required") },
            text = { 
                Text(
                    "Live tracking requires location permission to track your workout route. " +
                    "Please grant location permission in your device settings to use this feature.",
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionDeniedDialog = false
                        onNavigateBack()
                    }
                ) {
                    Text("Go Back")
                }
            }
        )
    }
}

@Composable
private fun StatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            value,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        )
        Text(
            label,
            fontSize = 12.sp,
            color = FitTrackerColors.TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun GpsIndicator(quality: GpsSignalQuality) {
    val color = when (quality) {
        GpsSignalQuality.NO_SIGNAL -> FitTrackerColors.Red
        GpsSignalQuality.POOR -> FitTrackerColors.Orange
        GpsSignalQuality.FAIR -> Color.Yellow
        GpsSignalQuality.GOOD -> FitTrackerColors.Primary
        GpsSignalQuality.EXCELLENT -> FitTrackerColors.Primary
    }
    
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.GpsFixed,
            null,
            tint = color,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            quality.name,
            fontSize = 10.sp,
            color = color
        )
    }
}

private fun formatDuration(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, secs)
    }
}

private fun formatPace(pace: Float): String {
    return if (pace > 0) {
        val minutes = pace.toInt()
        val seconds = ((pace - minutes) * 60).toInt()
        String.format(Locale.US, "%d:%02d /km", minutes, seconds)
    } else {
        "--:-- /km"
    }
}

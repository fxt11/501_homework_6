package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.*

// Sample hiking trail coordinates (Yosemite Valley Trail)
private val hikingTrailCoordinates = listOf(
    LatLng(37.7489, -119.5889), // Yosemite Valley
    LatLng(37.7500, -119.5900),
    LatLng(37.7520, -119.5920),
    LatLng(37.7540, -119.5940),
    LatLng(37.7560, -119.5960),
    LatLng(37.7580, -119.5980),
    LatLng(37.7600, -119.6000),
    LatLng(37.7620, -119.6020),
    LatLng(37.7640, -119.6040),
    LatLng(37.7660, -119.6060),
)

// Sample park area coordinates (polygon around a park area)
private val parkAreaCoordinates = listOf(
    LatLng(37.7480, -119.5850),
    LatLng(37.7520, -119.5850),
    LatLng(37.7540, -119.5880),
    LatLng(37.7520, -119.5910),
    LatLng(37.7480, -119.5910),
    LatLng(37.7460, -119.5880),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen() {
    val context = LocalContext.current
    var googleMap by remember { mutableStateOf<GoogleMap?>(null) }
    var polyline by remember { mutableStateOf<Polyline?>(null) }
    var polygon by remember { mutableStateOf<Polygon?>(null) }
    var showCustomizationDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf<String?>(null) }
    var customizationType by remember { mutableStateOf<CustomizationType>(CustomizationType.POLYLINE) }
    
    // Default customization values
    var polylineColor by remember { mutableStateOf(ComposeColor(0xFF2196F3)) } // Blue
    var polylineWidth by remember { mutableStateOf(10f) }
    var polygonColor by remember { mutableStateOf(ComposeColor(0xFF4CAF50)) } // Green
    var polygonStrokeWidth by remember { mutableStateOf(8f) }
    
    val lifecycleOwner = LocalLifecycleOwner.current
    var mapView: MapView? by remember { mutableStateOf(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Map View
        Box(modifier = Modifier.weight(1f)) {
            AndroidView(
                factory = { ctx ->
                    MapView(ctx).apply {
                        mapView = this
                        onCreate(null)
                        onResume()
                        getMapAsync { map ->
                            googleMap = map
                            
                            // Configure map
                            map.uiSettings.isZoomControlsEnabled = true
                            map.uiSettings.isMyLocationButtonEnabled = true
                            map.mapType = GoogleMap.MAP_TYPE_TERRAIN
                            
                            // Move camera to trail location
                            val cameraPosition = CameraPosition.Builder()
                                .target(LatLng(37.7520, -119.5900))
                                .zoom(14f)
                                .build()
                            map.moveCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
                            
                            // Create initial polyline
                            polyline = map.addPolyline(
                                PolylineOptions()
                                    .addAll(hikingTrailCoordinates)
                                    .color(polylineColor.toArgb())
                                    .width(polylineWidth)
                            )
                            
                            // Create initial polygon
                            polygon = map.addPolygon(
                                PolygonOptions()
                                    .addAll(parkAreaCoordinates)
                                    .fillColor(polygonColor.copy(alpha = 0.3f).toArgb())
                                    .strokeColor(polygonColor.toArgb())
                                    .strokeWidth(polygonStrokeWidth)
                            )
                            
                            // Add click listener for polyline
                            map.setOnPolylineClickListener { clickedPolyline ->
                                if (clickedPolyline == polyline) {
                                    showInfoDialog = """
                                        Hiking Trail Information
                                        
                                        Name: Yosemite Valley Trail
                                        Length: ~2.5 miles
                                        Difficulty: Moderate
                                        Elevation Gain: 500 ft
                                        Estimated Time: 1.5 hours
                                        
                                        This scenic trail offers beautiful views of Yosemite Valley with moderate elevation changes.
                                    """.trimIndent()
                                }
                            }
                            
                            // Add click listener for polygon
                            map.setOnPolygonClickListener { clickedPolygon ->
                                if (clickedPolygon == polygon) {
                                    showInfoDialog = """
                                        Park Area Information
                                        
                                        Name: Yosemite Valley Park Area
                                        Area: ~0.5 square miles
                                        Features:
                                        - Picnic areas
                                        - Restrooms
                                        - Visitor center
                                        - Parking available
                                        
                                        This area includes facilities and amenities for visitors.
                                    """.trimIndent()
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxSize(),
                update = { view ->
                    // Handle lifecycle updates if needed
                }
            )
            
            // Lifecycle observer for MapView
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> mapView?.onResume()
                        Lifecycle.Event.ON_PAUSE -> mapView?.onPause()
                        Lifecycle.Event.ON_DESTROY -> mapView?.onDestroy()
                        else -> {}
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }
            
            // Customization Button
            FloatingActionButton(
                onClick = { showCustomizationDialog = true },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Text("⚙️", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
    
    // Update polyline when customization changes
    LaunchedEffect(polylineColor, polylineWidth) {
        polyline?.let {
            it.color = polylineColor.toArgb()
            it.width = polylineWidth
        }
    }
    
    // Update polygon when customization changes
    LaunchedEffect(polygonColor, polygonStrokeWidth) {
        polygon?.let {
            it.fillColor = polygonColor.copy(alpha = 0.3f).toArgb()
            it.strokeColor = polygonColor.toArgb()
            it.strokeWidth = polygonStrokeWidth
        }
    }
    
    // Customization Dialog
    if (showCustomizationDialog) {
        CustomizationDialog(
            customizationType = customizationType,
            polylineColor = polylineColor,
            polylineWidth = polylineWidth,
            polygonColor = polygonColor,
            polygonStrokeWidth = polygonStrokeWidth,
            onDismiss = { showCustomizationDialog = false },
            onPolylineColorChange = { polylineColor = it },
            onPolylineWidthChange = { polylineWidth = it },
            onPolygonColorChange = { polygonColor = it },
            onPolygonStrokeWidthChange = { polygonStrokeWidth = it },
            onTypeChange = { customizationType = it }
        )
    }
    
    // Info Dialog
    showInfoDialog?.let { info ->
        AlertDialog(
            onDismissRequest = { showInfoDialog = null },
            title = { Text("Information") },
            text = {
                Text(
                    text = info,
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = null }) {
                    Text("OK")
                }
            }
        )
    }
}

enum class CustomizationType {
    POLYLINE, POLYGON
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizationDialog(
    customizationType: CustomizationType,
    polylineColor: androidx.compose.ui.graphics.Color,
    polylineWidth: Float,
    polygonColor: androidx.compose.ui.graphics.Color,
    polygonStrokeWidth: Float,
    onDismiss: () -> Unit,
    onPolylineColorChange: (androidx.compose.ui.graphics.Color) -> Unit,
    onPolylineWidthChange: (Float) -> Unit,
    onPolygonColorChange: (androidx.compose.ui.graphics.Color) -> Unit,
    onPolygonStrokeWidthChange: (Float) -> Unit,
    onTypeChange: (CustomizationType) -> Unit
) {
    val colors = listOf(
        "Blue" to ComposeColor(0xFF2196F3),
        "Red" to ComposeColor(0xFFF44336),
        "Green" to ComposeColor(0xFF4CAF50),
        "Yellow" to ComposeColor(0xFFFFEB3B),
        "Orange" to ComposeColor(0xFFFF9800),
        "Purple" to ComposeColor(0xFF9C27B0),
        "Pink" to ComposeColor(0xFFE91E63),
        "Cyan" to ComposeColor(0xFF00BCD4),
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize Overlay") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Type Selection
                Text("Select Overlay Type:", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = customizationType == CustomizationType.POLYLINE,
                        onClick = { onTypeChange(CustomizationType.POLYLINE) },
                        label = { Text("Polyline") }
                    )
                    FilterChip(
                        selected = customizationType == CustomizationType.POLYGON,
                        onClick = { onTypeChange(CustomizationType.POLYGON) },
                        label = { Text("Polygon") }
                    )
                }
                
                Divider()
                
                // Color Selection
                Text(
                    text = if (customizationType == CustomizationType.POLYLINE) 
                        "Polyline Color:" else "Polygon Color:",
                    style = MaterialTheme.typography.titleSmall
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(colors) { (name, color) ->
                        val isSelected = when (customizationType) {
                            CustomizationType.POLYLINE -> color == polylineColor
                            CustomizationType.POLYGON -> color == polygonColor
                        }
                        
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .padding(4.dp)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            width = 3.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                    } else Modifier
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        color = color,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        when (customizationType) {
                                            CustomizationType.POLYLINE -> onPolylineColorChange(color)
                                            CustomizationType.POLYGON -> onPolygonColorChange(color)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Text("✓", color = ComposeColor.White)
                                }
                            }
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
                
                // Width Selection
                Text(
                    text = if (customizationType == CustomizationType.POLYLINE) 
                        "Polyline Width: ${polylineWidth.toInt()}px" 
                    else "Polygon Stroke Width: ${polygonStrokeWidth.toInt()}px",
                    style = MaterialTheme.typography.titleSmall
                )
                Slider(
                    value = if (customizationType == CustomizationType.POLYLINE) 
                        polylineWidth else polygonStrokeWidth,
                    onValueChange = { value ->
                        if (customizationType == CustomizationType.POLYLINE) {
                            onPolylineWidthChange(value)
                        } else {
                            onPolygonStrokeWidthChange(value)
                        }
                    },
                    valueRange = 5f..30f,
                    steps = 24
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}


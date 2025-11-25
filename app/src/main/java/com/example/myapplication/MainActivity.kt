package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlin.math.min

class MainActivity : ComponentActivity() {
    private var permissionState = mutableStateOf(false)

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        permissionState.value = isGranted
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        permissionState.value = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        setContent {
            MyApplicationTheme {
                val permission by permissionState
                SoundMeterScreen(
                    permissionState = permissionState,
                    onRequestPermission = {
                        requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                )
            }
        }
    }
}

@Composable
fun SoundMeterScreen(
    permissionState: State<Boolean>,
    onRequestPermission: () -> Unit
) {
    val hasPermission by permissionState
    var decibel by remember { mutableStateOf(0.0) }
    var isRecording by remember { mutableStateOf(false) }
    val threshold = 70.0
    var audioManager: AudioRecordManager? by remember { mutableStateOf(null) }

    LaunchedEffect(isRecording, hasPermission) {
        if (isRecording && hasPermission) {
            val manager = AudioRecordManager { db ->
                decibel = db
            }
            audioManager = manager
            manager.startRecording()
        } else {
            audioManager?.stopRecording()
            audioManager = null
            if (!isRecording) {
                decibel = 0.0
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            audioManager?.release()
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Sound Level Meter",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            if (!hasPermission) {
                Text(
                    text = "Microphone permission is required",
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Button(onClick = onRequestPermission) {
                    Text("Grant Permission")
                }
            } else {
                SoundMeterVisual(
                    decibel = decibel,
                    threshold = threshold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .padding(vertical = 32.dp)
                )

                Text(
                    text = String.format("%.1f dB", decibel),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (decibel > threshold) Color.Red else Color.Unspecified,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                if (decibel > threshold) {
                    Text(
                        text = "⚠ High noise level detected!",
                        fontSize = 18.sp,
                        color = Color.Red,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                Button(
                    onClick = {
                        isRecording = !isRecording
                    },
                    modifier = Modifier.padding(top = 24.dp)
                ) {
                    Text(if (isRecording) "Stop Recording" else "Start Recording")
                }
            }
        }
    }
}

@Composable
fun SoundMeterVisual(
    decibel: Double,
    threshold: Double,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val maxDb = 90.0
            val progress = min(decibel / maxDb, 1.0).toFloat()
            
            val totalBars = 30
            val barWidth = (width / totalBars) * 0.8f
            val barSpacing = (width / totalBars) * 0.2f
            val activeBars = (progress * totalBars).toInt()
            val thresholdBar = (threshold / maxDb * totalBars).toInt()

            for (i in 0 until totalBars) {
                val barHeight = height * 0.9f * ((i + 1).toFloat() / totalBars)
                val x = (width - (totalBars * (barWidth + barSpacing))) / 2 + i * (barWidth + barSpacing)
                val y = height - barHeight

                val isActive = i < activeBars
                val color = when {
                    isActive && i < thresholdBar -> Color(0xFF4CAF50)
                    isActive && i >= thresholdBar && i < thresholdBar + 3 -> Color(0xFFFFEB3B)
                    isActive -> Color(0xFFFF5722)
                    else -> Color.Gray.copy(alpha = 0.2f)
                }

                drawRect(
                    color = color,
                    topLeft = Offset(x, y),
                    size = androidx.compose.ui.geometry.Size(barWidth, barHeight)
                )
            }
        }
    }
}
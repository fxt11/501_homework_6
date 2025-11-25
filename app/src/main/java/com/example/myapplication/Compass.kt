package com.example.myapplication

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun Compass(
    heading: Float,
    modifier: Modifier = Modifier
) {
    val animatedHeading by animateFloatAsState(
        targetValue = heading,
        animationSpec = tween(durationMillis = 200),
        label = "heading"
    )
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF2C3E50),
                            Color(0xFF1A1A2E)
                        )
                    )
                )
        ) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = size.minDimension / 2
            
            rotate(animatedHeading, center) {
                drawCircle(
                    color = Color(0x66FFFFFF),
                    radius = radius * 0.95f,
                    style = Stroke(width = 2.dp.toPx())
                )
                
                for (i in 0 until 36) {
                    val angle = i * 10f
                    val startRadius = if (i % 3 == 0) radius * 0.85f else radius * 0.9f
                    val endRadius = radius * 0.95f
                    
                    val x1 = center.x + startRadius * sin(Math.toRadians(angle.toDouble())).toFloat()
                    val y1 = center.y - startRadius * cos(Math.toRadians(angle.toDouble())).toFloat()
                    val x2 = center.x + endRadius * sin(Math.toRadians(angle.toDouble())).toFloat()
                    val y2 = center.y - endRadius * cos(Math.toRadians(angle.toDouble())).toFloat()
                    
                    drawLine(
                        color = if (i % 3 == 0) Color.White else Color(0xCCFFFFFF),
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = if (i % 3 == 0) 3.dp.toPx() else 1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                
                val needleLength = radius * 0.6f
                val needleWidth = 8.dp.toPx()
                
                val northX = center.x + needleLength * sin(0.0).toFloat()
                val northY = center.y - needleLength * cos(0.0).toFloat()
                val southX = center.x - needleLength * 0.3f * sin(0.0).toFloat()
                val southY = center.y + needleLength * 0.3f * cos(0.0).toFloat()
                
                drawLine(
                    color = Color(0xFFFF4444),
                    start = center,
                    end = Offset(northX, northY),
                    strokeWidth = needleWidth,
                    cap = StrokeCap.Round
                )
                
                drawLine(
                    color = Color(0xFF4444FF),
                    start = center,
                    end = Offset(southX, southY),
                    strokeWidth = needleWidth,
                    cap = StrokeCap.Round
                )
                
                drawCircle(
                    color = Color.White,
                    radius = 8.dp.toPx(),
                    center = center
                )
            }
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "${animatedHeading.toInt()}°",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = getDirection(animatedHeading),
                color = Color(0xFFFFD700),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun getDirection(heading: Float): String {
    return when {
        heading >= 337.5f || heading < 22.5f -> "N"
        heading >= 22.5f && heading < 67.5f -> "NE"
        heading >= 67.5f && heading < 112.5f -> "E"
        heading >= 112.5f && heading < 157.5f -> "SE"
        heading >= 157.5f && heading < 202.5f -> "S"
        heading >= 202.5f && heading < 247.5f -> "SW"
        heading >= 247.5f && heading < 292.5f -> "W"
        heading >= 292.5f && heading < 337.5f -> "NW"
        else -> "N"
    }
}


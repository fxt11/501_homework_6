package com.example.myapplication

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

@Composable
fun DigitalLevel(
    roll: Float,
    pitch: Float,
    modifier: Modifier = Modifier
) {
    val animatedRoll by animateFloatAsState(
        targetValue = roll,
        animationSpec = tween(durationMillis = 100),
        label = "roll"
    )
    val animatedPitch by animateFloatAsState(
        targetValue = pitch,
        animationSpec = tween(durationMillis = 100),
        label = "pitch"
    )
    
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LevelIndicator(
            title = "Roll",
            value = animatedRoll,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )
        
        LevelIndicator(
            title = "Pitch",
            value = animatedPitch,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ValueCard(
                label = "Roll",
                value = animatedRoll,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            ValueCard(
                label = "Pitch",
                value = animatedPitch,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LevelIndicator(
    title: String,
    value: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF3498DB),
                        Color(0xFF2980B9)
                    )
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
            ) {
                val centerY = size.height / 2
                val centerX = size.width / 2
                
                val maxAngle = 45f
                val normalizedValue = (value / maxAngle).coerceIn(-1f, 1f)
                val bubbleX = centerX + normalizedValue * (size.width - 40.dp.toPx()) / 2
                
                drawLine(
                    color = Color.White.copy(alpha = 0.5f),
                    start = Offset(centerX, 0f),
                    end = Offset(centerX, size.height),
                    strokeWidth = 2.dp.toPx()
                )
                
                for (i in -3..3) {
                    if (i == 0) continue
                    val tickX = centerX + (i * size.width / 6)
                    val tickY = centerY
                    drawLine(
                        color = Color.White.copy(alpha = 0.7f),
                        start = Offset(tickX, tickY - 10.dp.toPx()),
                        end = Offset(tickX, tickY + 10.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )
                }
                
                val bubbleRadius = 30.dp.toPx()
                val bubbleColor = when {
                    abs(normalizedValue) < 0.05f -> Color(0xFF2ECC71)
                    abs(normalizedValue) < 0.15f -> Color(0xFFF39C12)
                    else -> Color(0xFFE74C3C)
                }
                
                drawCircle(
                    color = bubbleColor,
                    radius = bubbleRadius,
                    center = Offset(bubbleX, centerY)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.3f),
                    radius = bubbleRadius * 0.6f,
                    center = Offset(bubbleX - bubbleRadius * 0.2f, centerY - bubbleRadius * 0.2f)
                )
            }
        }
    }
}

@Composable
private fun ValueCard(
    label: String,
    value: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF9B59B6),
                        Color(0xFF8E44AD)
                    )
                )
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = String.format("%.2f°", value),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


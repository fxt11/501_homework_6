package com.example.myapplication

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.View
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class GameView(context: Context) : View(context), SensorEventListener {
    
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    
    private val ballPaint = Paint().apply {
        color = 0xFF2196F3.toInt()
        isAntiAlias = true
    }
    
    private val wallPaint = Paint().apply {
        color = 0xFF424242.toInt()
        isAntiAlias = true
    }
    
    private val obstaclePaint = Paint().apply {
        color = 0xFFFF5722.toInt()
        isAntiAlias = true
    }
    
    private val ballRadius = 30f
    private var ballX = 0f
    private var ballY = 0f
    
    private val walls = mutableListOf<Wall>()
    private val obstacles = mutableListOf<Obstacle>()
    
    private var tiltX = 0f
    private var tiltY = 0f
    
    private val speedMultiplier = 15f
    
    data class Wall(val x1: Float, val y1: Float, val x2: Float, val y2: Float)
    data class Obstacle(val x: Float, val y: Float, val radius: Float)
    
    init {
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
    }
    
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        
        ballX = w / 2f
        ballY = h / 2f
        
        walls.clear()
        obstacles.clear()
        
        val margin = 50f
        val wallThickness = 20f
        
        walls.add(Wall(margin, margin, w - margin, margin))
        walls.add(Wall(w - margin, margin, w - margin, h - margin))
        walls.add(Wall(w - margin, h - margin, margin, h - margin))
        walls.add(Wall(margin, h - margin, margin, margin))
        
        walls.add(Wall(w * 0.3f, h * 0.2f, w * 0.3f, h * 0.6f))
        walls.add(Wall(w * 0.7f, h * 0.4f, w * 0.7f, h * 0.8f))
        walls.add(Wall(w * 0.2f, h * 0.5f, w * 0.6f, h * 0.5f))
        walls.add(Wall(w * 0.5f, h * 0.3f, w * 0.8f, h * 0.3f))
        
        obstacles.add(Obstacle(w * 0.4f, h * 0.3f, 40f))
        obstacles.add(Obstacle(w * 0.6f, h * 0.7f, 35f))
        obstacles.add(Obstacle(w * 0.8f, h * 0.6f, 30f))
        obstacles.add(Obstacle(w * 0.25f, h * 0.75f, 35f))
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        canvas.drawColor(0xFFF5F5F5.toInt())
        
        for (wall in walls) {
            canvas.drawLine(wall.x1, wall.y1, wall.x2, wall.y2, wallPaint.apply {
                strokeWidth = 20f
            })
        }
        
        for (obstacle in obstacles) {
            canvas.drawCircle(obstacle.x, obstacle.y, obstacle.radius, obstaclePaint)
        }
        
        canvas.drawCircle(ballX, ballY, ballRadius, ballPaint)
        
        updateBallPosition()
        invalidate()
    }
    
    private fun updateBallPosition() {
        val deltaX = tiltX * speedMultiplier
        val deltaY = tiltY * speedMultiplier
        
        var newX = ballX + deltaX
        var newY = ballY + deltaY
        
        val wallThickness = 10f
        val minDistance = ballRadius + wallThickness
        
        for (wall in walls) {
            val newDist = distanceToLineSegment(newX, newY, wall.x1, wall.y1, wall.x2, wall.y2)
            val oldDist = distanceToLineSegment(ballX, ballY, wall.x1, wall.y1, wall.x2, wall.y2)
            
            if (newDist < minDistance || oldDist < minDistance) {
                val dx = wall.x2 - wall.x1
                val dy = wall.y2 - wall.y1
                val len = kotlin.math.sqrt(dx * dx + dy * dy)
                if (len > 0) {
                    val normalX = -dy / len
                    val normalY = dx / len
                    
                    val closestPoint = getClosestPointOnLineSegment(newX, newY, wall.x1, wall.y1, wall.x2, wall.y2)
                    val toBallX = newX - closestPoint.x
                    val toBallY = newY - closestPoint.y
                    val dot = toBallX * normalX + toBallY * normalY
                    
                    if (newDist < minDistance) {
                        if (abs(dot) < 0.01f) {
                            val oldClosest = getClosestPointOnLineSegment(ballX, ballY, wall.x1, wall.y1, wall.x2, wall.y2)
                            val oldToBallX = ballX - oldClosest.x
                            val oldToBallY = ballY - oldClosest.y
                            val oldDot = oldToBallX * normalX + oldToBallY * normalY
                            
                            if (oldDot >= 0) {
                                newX = closestPoint.x + normalX * minDistance
                                newY = closestPoint.y + normalY * minDistance
                            } else {
                                newX = closestPoint.x - normalX * minDistance
                                newY = closestPoint.y - normalY * minDistance
                            }
                        } else if (dot >= 0) {
                            newX = closestPoint.x + normalX * minDistance
                            newY = closestPoint.y + normalY * minDistance
                        } else {
                            newX = closestPoint.x - normalX * minDistance
                            newY = closestPoint.y - normalY * minDistance
                        }
                    }
                    
                    if (oldDist < minDistance) {
                        val oldClosest = getClosestPointOnLineSegment(ballX, ballY, wall.x1, wall.y1, wall.x2, wall.y2)
                        val oldToBallX = ballX - oldClosest.x
                        val oldToBallY = ballY - oldClosest.y
                        val oldDot = oldToBallX * normalX + oldToBallY * normalY
                        
                        if (abs(oldDot) < minDistance) {
                            if (oldDot >= 0) {
                                ballX = oldClosest.x + normalX * minDistance
                                ballY = oldClosest.y + normalY * minDistance
                            } else {
                                ballX = oldClosest.x - normalX * minDistance
                                ballY = oldClosest.y - normalY * minDistance
                            }
                        }
                    }
                }
            }
        }
        
        for (obstacle in obstacles) {
            val dx = newX - obstacle.x
            val dy = newY - obstacle.y
            val distance = kotlin.math.sqrt(dx * dx + dy * dy)
            val minDist = ballRadius + obstacle.radius
            
            if (distance < minDist && distance > 0) {
                val pushDistance = minDist - distance
                val pushX = (dx / distance) * pushDistance
                val pushY = (dy / distance) * pushDistance
                newX += pushX
                newY += pushY
            }
        }
        
        val leftBound = ballRadius + wallThickness
        val rightBound = width - ballRadius - wallThickness
        val topBound = ballRadius + wallThickness
        val bottomBound = height - ballRadius - wallThickness
        
        newX = max(leftBound, min(rightBound, newX))
        newY = max(topBound, min(bottomBound, newY))
        
        ballX = newX
        ballY = newY
    }
    
    private fun getClosestPointOnLineSegment(px: Float, py: Float, x1: Float, y1: Float, x2: Float, y2: Float): PointF {
        val dx = x2 - x1
        val dy = y2 - y1
        val lengthSquared = dx * dx + dy * dy
        
        if (lengthSquared == 0f) {
            return PointF(x1, y1)
        }
        
        val t = max(0f, min(1f, ((px - x1) * dx + (py - y1) * dy) / lengthSquared))
        return PointF(x1 + t * dx, y1 + t * dy)
    }
    
    private fun distanceToLineSegment(px: Float, py: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x2 - x1
        val dy = y2 - y1
        val lengthSquared = dx * dx + dy * dy
        
        if (lengthSquared == 0f) {
            val dX = px - x1
            val dY = py - y1
            return kotlin.math.sqrt(dX * dX + dY * dY)
        }
        
        val t = max(0f, min(1f, ((px - x1) * dx + (py - y1) * dy) / lengthSquared))
        val projX = x1 + t * dx
        val projY = y1 + t * dy
        val dX = px - projX
        val dY = py - projY
        return kotlin.math.sqrt(dX * dX + dY * dY)
    }
    
    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            
            val magnitude = kotlin.math.sqrt(x * x + y * y + z * z)
            if (magnitude > 0) {
                tiltX = -x / magnitude * 9.8f
                tiltY = y / magnitude * 9.8f
            } else {
                tiltX = 0f
                tiltY = 0f
            }
            
            val threshold = 0.3f
            if (abs(tiltX) < threshold) tiltX = 0f
            if (abs(tiltY) < threshold) tiltY = 0f
        }
    }
    
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    
    fun onDestroy() {
        sensorManager.unregisterListener(this)
    }
}



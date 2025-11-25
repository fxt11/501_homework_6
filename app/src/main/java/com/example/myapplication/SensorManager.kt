package com.example.myapplication

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager as AndroidSensorManager
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import kotlin.math.*

class SensorManager(private val context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as AndroidSensorManager
    
    val heading = mutableFloatStateOf(0f)
    val roll = mutableFloatStateOf(0f)
    val pitch = mutableFloatStateOf(0f)
    val isSensorAvailable = mutableStateOf(false)
    
    private val accelerometerReading = FloatArray(3)
    private val magnetometerReading = FloatArray(3)
    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    
    fun start() {
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        
        if (accelerometer != null && magnetometer != null && gyroscope != null) {
            sensorManager.registerListener(this, accelerometer, AndroidSensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(this, magnetometer, AndroidSensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(this, gyroscope, AndroidSensorManager.SENSOR_DELAY_UI)
            isSensorAvailable.value = true
        }
    }
    
    fun stop() {
        sensorManager.unregisterListener(this)
    }
    
    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, accelerometerReading, 0, accelerometerReading.size)
                updateOrientation()
                updateLevel()
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, magnetometerReading, 0, magnetometerReading.size)
                updateOrientation()
            }
            Sensor.TYPE_GYROSCOPE -> {
            }
        }
    }
    
    private fun updateOrientation() {
        AndroidSensorManager.getRotationMatrix(
            rotationMatrix,
            null,
            accelerometerReading,
            magnetometerReading
        )
        
        AndroidSensorManager.getOrientation(rotationMatrix, orientationAngles)
        
        val azimuth = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
        heading.value = (azimuth + 360f) % 360f
    }
    
    private fun updateLevel() {
        val accelMagnitude = sqrt(
            accelerometerReading[0] * accelerometerReading[0] +
            accelerometerReading[1] * accelerometerReading[1] +
            accelerometerReading[2] * accelerometerReading[2]
        )
        
        if (accelMagnitude > 0.1f) {
            roll.value = Math.toDegrees(atan2(accelerometerReading[1], accelerometerReading[2]).toDouble()).toFloat()
            pitch.value = Math.toDegrees(asin(-accelerometerReading[0] / accelMagnitude).toDouble()).toFloat()
        }
    }
    
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}


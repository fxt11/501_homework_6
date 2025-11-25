package com.example.myapplication.ui.altimeter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlin.math.pow

class AltimeterViewModel : ViewModel() {

    private val P0 = 1013.25f // Reference pressure in hPa

    private val _pressure = MutableLiveData<Float>(P0)
    val pressure: LiveData<Float> = _pressure

    private val _altitude = MutableLiveData<Float>(0f)
    val altitude: LiveData<Float> = _altitude

    init {
        // Initialize with default pressure
        updatePressure(P0)
    }

    /**
     * Calculate altitude from pressure using the formula:
     * h = 44330 × (1 - (P / P₀)^(1/5.255))
     */
    fun calculateAltitude(pressure: Float): Float {
        if (pressure <= 0) return 0f
        val ratio = (pressure / P0).pow(1f / 5.255f)
        return 44330f * (1f - ratio)
    }

    /**
     * Update pressure reading and calculate altitude
     */
    fun updatePressure(pressure: Float) {
        _pressure.value = pressure
        _altitude.value = calculateAltitude(pressure)
    }
}


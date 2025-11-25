package com.example.myapplication.ui.altimeter

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.R
import com.example.myapplication.databinding.FragmentAltimeterBinding
import java.util.Locale

class AltimeterFragment : Fragment(), SensorEventListener {

    private var _binding: FragmentAltimeterBinding? = null
    private val binding get() = _binding!!

    private lateinit var altimeterViewModel: AltimeterViewModel
    private var sensorManager: SensorManager? = null
    private var pressureSensor: Sensor? = null
    private var isUsingRealSensor = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        altimeterViewModel = ViewModelProvider(this)[AltimeterViewModel::class.java]
        _binding = FragmentAltimeterBinding.inflate(inflater, container, false)
        val root: View = binding.root

        setupSensor()
        setupObservers()

        return root
    }

    private fun setupSensor() {
        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        pressureSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_PRESSURE)

        if (pressureSensor != null) {
            // Device has pressure sensor
            val sensorName = pressureSensor?.name ?: "Pressure Sensor"
            binding.sensorStatusText.text = "${getString(R.string.sensor_available)}\n($sensorName)"
            binding.sensorStatusText.setTextColor(
                ContextCompat.getColor(requireContext(), android.R.color.holo_green_dark)
            )
        } else {
            // No pressure sensor
            binding.sensorStatusText.text = getString(R.string.sensor_not_available)
            binding.sensorStatusText.setTextColor(
                ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark)
            )
        }
    }

    private fun setupObservers() {
        altimeterViewModel.pressure.observe(viewLifecycleOwner) { pressure ->
            binding.pressureText.text = String.format(Locale.getDefault(), "%.2f hPa", pressure)
        }

        altimeterViewModel.altitude.observe(viewLifecycleOwner) { altitude ->
            binding.altitudeText.text = String.format(Locale.getDefault(), "%.2f m", altitude)
            updateBackgroundColor(altitude)
        }
    }

    private fun updateBackgroundColor(altitude: Float) {
        // Change background color based on altitude
        // Higher altitude = darker color
        // Altitude range: 0m to 10000m (typical range)
        val normalizedAltitude = (altitude.coerceIn(0f, 10000f) / 10000f)
        
        // Interpolate from light blue (sea level) to dark blue/purple (high altitude)
        val red = (135 - normalizedAltitude * 50).toInt().coerceIn(0, 255)
        val green = (206 - normalizedAltitude * 100).toInt().coerceIn(0, 255)
        val blue = (235 - normalizedAltitude * 80).toInt().coerceIn(0, 255)
        
        val color = android.graphics.Color.rgb(red, green, blue)
        binding.root.setBackgroundColor(color)
    }

    override fun onResume() {
        super.onResume()
        pressureSensor?.let { sensor ->
            sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
            isUsingRealSensor = true
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager?.unregisterListener(this)
        isUsingRealSensor = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_PRESSURE && isUsingRealSensor) {
            // Convert from hPa to hPa (Android returns pressure in hPa)
            val pressure = event.values[0]
            altimeterViewModel.updatePressure(pressure)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Handle accuracy changes if needed
    }

    override fun onDestroyView() {
        super.onDestroyView()
        sensorManager?.unregisterListener(this)
        _binding = null
    }
}


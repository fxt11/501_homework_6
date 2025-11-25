package com.example.myapplication

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.sqrt

class AudioRecordManager(
    private val onDecibelUpdate: (Double) -> Unit
) {
    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    private var recordingThread: Thread? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    private val sampleRate = 44100
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat) * 2

    fun startRecording() {
        if (isRecording) return

        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize
            )

            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                audioRecord?.release()
                audioRecord = null
                return
            }

            audioRecord?.startRecording()
            isRecording = true

            recordingThread = Thread {
                val buffer = ShortArray(bufferSize)
                while (isRecording) {
                    val read = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                    if (read > 0) {
                        val decibel = calculateDecibel(buffer, read)
                        mainHandler.post {
                            onDecibelUpdate(decibel)
                        }
                    }
                }
            }.apply { start() }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopRecording() {
        isRecording = false
        recordingThread?.join()
        recordingThread = null
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
    }

    private fun calculateDecibel(buffer: ShortArray, readSize: Int): Double {
        var sumSquares = 0.0
        for (i in 0 until readSize) {
            val sample = buffer[i] / 32768.0
            sumSquares += sample * sample
        }
        val rms = sqrt(sumSquares / readSize)
        
        if (rms > 0.0) {
            val db = 20 * log10(rms)
            return max(0.0, db + 90.0)
        }
        return 0.0
    }

    fun release() {
        stopRecording()
    }
}


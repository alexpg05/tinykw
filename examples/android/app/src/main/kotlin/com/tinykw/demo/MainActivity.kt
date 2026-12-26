// This demo uses AudioRecord to read the microphone audio and TinyKW to detect keywords.
package com.tinykw.demo

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView
import com.tinykw.TkwEngine
import kotlin.concurrent.thread

// Encoding of keywords can be retrieved from https://tinykw.com/encoder.
val HELLO_WORLD = bytes(
    0x11, 0xb4, 0x15, 0xc0, 0x54, 0xb6, 0xcc, 0x22,
    0xc5, 0xb6, 0xd6, 0x2e, 0x7a, 0xe3, 0xb9, 0x75,
    0xf6, 0xb6, 0xbc, 0x70, 0xf7, 0x29, 0x3b, 0x14,
    0x67, 0x9a, 0x81, 0x07, 0x93, 0x51, 0xa2, 0x90,
    0x40, 0x74, 0xc9, 0x06, 0xb6, 0x41, 0x6a, 0xf5,
    0x2a, 0xe2, 0x7c, 0x39, 0xfa, 0x9e, 0x5a, 0x92
)
val BANANA_SPLIT = bytes(
    0x58, 0xef, 0x25, 0x32, 0x4b, 0x18, 0x95, 0x67,
    0x20, 0x52, 0x85, 0x4b, 0x34, 0x02, 0x7b, 0x9e,
    0x6b, 0x61, 0x8a, 0x17, 0xf9, 0x6f, 0x8c, 0xfd,
    0x8a, 0x7f, 0x2b, 0x1f, 0x49, 0x5b, 0x46, 0x81,
    0xed, 0x3e, 0xdf, 0xc1, 0x5a, 0x98, 0x40, 0x9c,
    0xd0, 0x59, 0xed, 0xdd, 0x6e, 0x3a, 0xa2, 0x56
)
val ACTIVATE = bytes(
    0xb2, 0xfd, 0xa7, 0x25, 0x47, 0xaf, 0x4a, 0xda,
    0x87, 0x6a, 0x99, 0x51, 0x71, 0x1a, 0x9a, 0xdb,
    0x80, 0xa5, 0x9a, 0x53, 0x92, 0x92, 0x49, 0xbc,
    0x50, 0xbf, 0x48, 0x8e, 0xf5, 0xff, 0x1a, 0xb9,
    0x46, 0xce, 0x9f, 0xd1, 0xb7, 0xb2, 0x40, 0xa3,
    0x98, 0xc0, 0x3c, 0x63, 0xde, 0x09, 0x7c, 0x8c
)

fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

class MainActivity : Activity() {
    private lateinit var label: TextView
    @Volatile private var running = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        label = TextView(this).apply { textSize = 24f; gravity = Gravity.CENTER }
        setContentView(label)

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            start()
        } else {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 0)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) start()
        else label.text = "Microphone permission denied"
    }

    override fun onDestroy() {
        running = false
        super.onDestroy()
    }

    private fun start() {
        label.text = "Say \"hello world\", \"banana split\" or \"activate\""
        running = true
        thread { listen() }
    }

    @SuppressLint("MissingPermission") // checked in onCreate()
    private fun listen() {
        // 1. Initialization of the engine.
        val engine = TkwEngine("en")

        // 2. Add the keywords to the engine, each with a name.
        engine.addKeyword("hello world", HELLO_WORLD, 0.5f)
        engine.addKeyword("banana split", BANANA_SPLIT, 0.5f)
        engine.addKeyword("activate", ACTIVATE, 0.5f)

        // 3. Set the function called when a keyword is detected. It receives the keyword's name.
        engine.setCallback { name -> runOnUiThread { label.text = "$name detected" } }

        // 4. Read and process the microphone's data: 16-bit PCM, 16 kHz, mono.
        val minBufferSize = AudioRecord.getMinBufferSize(16000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        // Note: sound played by the phone itself (e.g. music) is picked up by the microphone. To reduce it, VOICE_COMMUNICATION
        // can be tried instead of MIC: it enables the phone's echo cancellation, but its level is much lower so a gain is
        // needed before processFrame(), e.g. x32 (+30 dB). On a Galaxy A54 the music was only partially removed, and a
        // fixed gain clipped when the music was loud.
        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC, 16000,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
            maxOf(minBufferSize, engine.frameSize * 2 * 4)
        )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            runOnUiThread { label.text = "Could not open the microphone" }
            engine.close()
            return
        }
        val frame = ShortArray(engine.frameSize)
        recorder.startRecording()
        while (running) {
            if (recorder.read(frame, 0, frame.size) == frame.size) {
                engine.processFrame(frame) // process one audio frame, the callback is called if a keyword is detected
            }
        }
        recorder.stop()
        recorder.release()
        engine.close()
    }
}

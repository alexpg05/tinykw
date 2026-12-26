package com.tinykw

import kotlin.math.roundToInt

class TkwException(message: String) : RuntimeException(message)

/**
 * Keyword spotting engine for one language, e.g. TkwEngine("en").
 * The language must be bundled in the app as libtinykw_<language>.so.
 */
class TkwEngine(language: String) : AutoCloseable {
    val frameSize = 480

    private var ctx = nativeCreate(language).also {
        if (it == 0L) throw TkwException("language '$language' is not available")
    }
    private val names = mutableMapOf<Int, String>() // keyword id -> name
    private val detected = ByteArray(256)
    private var callback: ((String) -> Unit)? = null

    /**
     * Sets the function called when a keyword is detected, or null to remove it.
     * It receives the name of the detected keyword (as given to addKeyword()) and is called from within processFrame().
     */
    fun setCallback(callback: ((String) -> Unit)?) {
        this.callback = callback
    }

    /**
     * Adds a keyword to the engine.
     *
     * @param name name of the keyword, passed to the callback when it is detected. Must be unique.
     * @param data 48 bytes keyword encoding (can be obtained from https://tinykw.com/encoder).
     * @param detectionThreshold value between 0 and 1. Higher: fewer false positives, but more missed detections.
     *   A good starting point is 0.5.
     */
    fun addKeyword(name: String, data: ByteArray, detectionThreshold: Float = 0.5f) {
        require(name !in names.values) { "keyword '$name' already added" }
        require(data.size == 48) { "data must be exactly 48 bytes, got ${data.size}" }
        require(detectionThreshold in 0f..1f) { "detectionThreshold must be in [0, 1]" }
        val threshold = (detectionThreshold * 256).roundToInt().coerceIn(0, 255)
        names[checkStatus(nativeAddKeyword(ctx, data, threshold))] = name
    }

    /** Removes a keyword, given its name as passed to addKeyword(). */
    fun removeKeyword(name: String) {
        val id = names.entries.firstOrNull { it.value == name }?.key
            ?: throw IllegalArgumentException("unknown keyword '$name'")
        checkStatus(nativeRemoveKeyword(ctx, id))
        names.remove(id)
    }

    /**
     * Processes one frame of 16-bit PCM audio sampled at 16 kHz, of length frameSize.
     * The callback is called for each detected keyword.
     */
    fun processFrame(samples: ShortArray) {
        require(samples.size == frameSize) { "samples must have length $frameSize, got ${samples.size}" }
        val count = checkStatus(nativeProcessFrame(ctx, samples, detected))
        for (i in 0 until count) {
            callback?.invoke(names.getValue(detected[i].toInt() and 0xFF))
        }
    }

    override fun close() {
        if (ctx != 0L) {
            nativeDestroy(ctx)
            ctx = 0L
        }
    }

    private fun checkStatus(result: Int): Int {
        if (result < 0) throw TkwException(nativeStatusString(ctx, -result))
        return result
    }

    private external fun nativeCreate(language: String): Long
    private external fun nativeDestroy(ctx: Long)
    private external fun nativeAddKeyword(ctx: Long, data: ByteArray, threshold: Int): Int
    private external fun nativeRemoveKeyword(ctx: Long, id: Int): Int
    private external fun nativeProcessFrame(ctx: Long, samples: ShortArray, out: ByteArray): Int
    private external fun nativeStatusString(ctx: Long, status: Int): String

    private companion object {
        init {
            System.loadLibrary("tinykw_jni")
        }
    }
}

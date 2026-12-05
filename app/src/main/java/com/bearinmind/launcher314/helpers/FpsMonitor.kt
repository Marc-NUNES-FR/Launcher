package com.bearinmind.launcher314.helpers

import android.view.Choreographer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/**
 * Rolling one-second frame monitor for the experimental FPS overlay.
 *
 * Counts Choreographer frames and the worst frame time in the last window, so
 * a "feels like 20 fps" report turns into numbers: fps plus the longest frame
 * (a big worst-frame with ok average points at a specific expensive frame —
 * blur, recomposition storm, decode — while uniformly low fps points at a
 * saturated GPU or a capped panel).
 */
object FpsMonitor {
    var fps by mutableIntStateOf(0)
        private set
    var worstFrameMs by mutableFloatStateOf(0f)
        private set

    private var running = false
    private var frames = 0
    private var windowStartNanos = 0L
    private var lastFrameNanos = 0L
    private var worst = 0f

    private val callback = object : Choreographer.FrameCallback {
        override fun doFrame(nanos: Long) {
            if (!running) return
            if (lastFrameNanos != 0L) {
                val ms = (nanos - lastFrameNanos) / 1_000_000f
                if (ms > worst) worst = ms
                frames++
            }
            lastFrameNanos = nanos
            if (nanos - windowStartNanos >= 1_000_000_000L) {
                fps = frames
                worstFrameMs = worst
                frames = 0
                worst = 0f
                windowStartNanos = nanos
            }
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun start() {
        if (running) return
        running = true
        frames = 0
        worst = 0f
        lastFrameNanos = 0L
        windowStartNanos = 0L
        Choreographer.getInstance().postFrameCallback(callback)
    }

    fun stop() {
        running = false
        Choreographer.getInstance().removeFrameCallback(callback)
        fps = 0
        worstFrameMs = 0f
    }
}

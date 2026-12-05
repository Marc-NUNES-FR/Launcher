package com.bearinmind.launcher314.helpers

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * One-shot blurred copy of the custom wallpaper.
 *
 * The home/drawer swipe used to drive a per-frame [androidx.compose.ui.graphics.BlurEffect]
 * on full-screen layers (base wallpaper blur + a 0→22 dp depth ramp), forcing the GPU to
 * re-blur the whole screen every drag frame — the main source of the "15 fps" feel.
 * Pre-blurring once on a background thread and crossfading the result as a plain image
 * layer is visually equivalent and nearly free per frame.
 */
object WallpaperBlurCache {
    @Volatile
    private var cachedPath: String? = null

    @Volatile
    private var cachedBitmap: Bitmap? = null

    /** Blurred wallpaper for [path], computed off the main thread and cached until the path changes. */
    suspend fun blurred(context: Context, path: String): Bitmap? = withContext(Dispatchers.IO) {
        if (cachedPath == path) return@withContext cachedBitmap
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

            // A blurred image doesn't need full resolution — ~1/3 screen is
            // indistinguishable and keeps the one-shot decode cheap.
            val metrics = context.resources.displayMetrics
            val target = maxOf(metrics.widthPixels, metrics.heightPixels) / 3
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= target && bounds.outHeight / (sample * 2) >= target) sample *= 2
            val src = BitmapFactory.decodeFile(
                path,
                BitmapFactory.Options().apply { inSampleSize = sample }
            ) ?: return@withContext null

            val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                maskFilter = BlurMaskFilter(src.width / 20f, BlurMaskFilter.Blur.NORMAL)
            }
            // Draw oversized so the blur's soft edges land outside the canvas
            // instead of fading to transparent at the screen borders.
            val grow = 0.12f
            canvas.drawBitmap(
                src, null,
                RectF(
                    -src.width * grow, -src.height * grow,
                    src.width * (1 + grow), src.height * (1 + grow)
                ),
                paint
            )
            src.recycle()

            cachedPath = path
            cachedBitmap = out
            out
        } catch (_: Exception) {
            null
        }
    }
}

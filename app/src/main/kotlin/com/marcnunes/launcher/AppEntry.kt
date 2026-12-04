package com.marcnunes.launcher

import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.Drawable

data class AppEntry(
    val label: String,
    val icon: Drawable?,
    val component: ComponentName,
    val hue: Float,
    val isColorful: Boolean
) {
    fun key(): String = component.flattenToString()

    companion object {
        fun hueOf(drawable: Drawable?): Pair<Float, Boolean> {
            if (drawable == null) return 0f to false
            val size = 32
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, size, size)
            drawable.draw(canvas)
            var red = 0L
            var green = 0L
            var blue = 0L
            var count = 0L
            for (y in 0 until size step 4) {
                for (x in 0 until size step 4) {
                    val pixel = bitmap.getPixel(x, y)
                    if (Color.alpha(pixel) < 128) continue
                    red += Color.red(pixel)
                    green += Color.green(pixel)
                    blue += Color.blue(pixel)
                    count++
                }
            }
            bitmap.recycle()
            if (count == 0L) return 0f to false
            val hsv = FloatArray(3)
            Color.RGBToHSV(
                (red / count).toInt(),
                (green / count).toInt(),
                (blue / count).toInt(),
                hsv
            )
            return hsv[0] to (hsv[1] > 0.15f && hsv[2] > 0.15f)
        }
    }
}

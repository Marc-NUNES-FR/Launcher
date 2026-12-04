package com.bearinmind.launcher314.data

import android.content.Context
import android.graphics.BitmapFactory
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.math.roundToInt

/**
 * Per-app icon colors backing the drawer's Color sort option.
 *
 * Decoding every icon on the UI thread would jank the drawer open, so the
 * dominant color is extracted once per app from a tiny downsampled bitmap on a
 * background coroutine and cached two tiers (mirroring [DrawerAppCache]):
 *  - `memory` survives drawer close (lost on process death);
 *  - the JSON file survives process death.
 *
 * An entry is invalidated when the app's icon file path or update time changes,
 * so icon-pack picks and app updates re-extract on the next drawer open.
 */
object DrawerColorSort {
    private const val FILE = "drawer_color_sort.json"
    private const val MAX_DIM = 48

    @Volatile
    private var memory: MutableMap<String, Entry>? = null

    @Serializable
    private data class Entry(val iconPath: String, val lastUpdateTime: Long, val argb: Int)

    @Serializable
    private data class Store(val entries: Map<String, Entry> = emptyMap())

    /**
     * Rainbow sort key for [argb]: hue bucket (0..11) × brightness step (0..4),
     * so icons order around the color wheel, dark → light inside each hue.
     * Low-saturation (grayscale) icons sort after every hue; missing colors
     * (argb 0) sort last with the name as tiebreak.
     */
    fun sortKey(argb: Int): Int {
        if (argb == 0) return Int.MAX_VALUE
        val r = (argb shr 16 and 0xFF) / 255f
        val g = (argb shr 8 and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val delta = max - min
        if (delta < 0.12f) return 120 + (max * 5f).roundToInt().coerceIn(0, 4)
        val hue = when (max) {
            r -> ((g - b) / delta).mod(6f)
            g -> (b - r) / delta + 2f
            else -> (r - g) / delta + 4f
        } * 60f
        val hueBucket = (hue / 30f).toInt().coerceIn(0, 11)
        val lightStep = (max * 5f).roundToInt().coerceIn(0, 4)
        return hueBucket * 5 + lightStep
    }

    /**
     * Keys for [apps], computing and persisting any missing/stale entries off
     * the main thread. Returns a map of [lastOpenedKey] → extracted ARGB
     * (0 when an icon can't be read).
     */
    suspend fun keys(context: Context, apps: List<AppInfo>): Map<String, Int> =
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val store = load(context)
            var changed = false
            val result = HashMap<String, Int>(apps.size)
            for (app in apps) {
                val key = lastOpenedKey(app.packageName, app.userSerial)
                val cached = store[key]
                if (cached == null || cached.iconPath != app.iconPath || cached.lastUpdateTime != app.lastUpdateTime) {
                    val argb = extract(app.iconPath) ?: 0
                    if (argb != 0) {
                        store[key] = Entry(app.iconPath, app.lastUpdateTime, argb)
                        changed = true
                    }
                    result[key] = argb
                } else {
                    result[key] = cached.argb
                }
            }
            if (changed) save(context, store)
            result
        }

    private fun load(context: Context): MutableMap<String, Entry> {
        memory?.let { return it }
        val loaded = try {
            val f = File(context.filesDir, FILE)
            if (f.exists()) Json.decodeFromString<Store>(f.readText()).entries.toMutableMap()
            else mutableMapOf()
        } catch (_: Exception) {
            mutableMapOf()
        }
        memory = loaded
        return loaded
    }

    private fun save(context: Context, store: Map<String, Entry>) {
        try {
            File(context.filesDir, FILE).writeText(Json.encodeToString(Store(store)))
        } catch (_: Exception) {
        }
    }

    /** Average color of [iconPath] downsampled to ~[MAX_DIM]px; null when unreadable or fully transparent. */
    private fun extract(iconPath: String): Int? {
        if (iconPath.isBlank()) return null
        return try {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(iconPath, opts)
            if (opts.outWidth <= 0 || opts.outHeight <= 0) return null
            var sample = 1
            while (opts.outWidth / (sample * 2) >= MAX_DIM && opts.outHeight / (sample * 2) >= MAX_DIM) sample *= 2
            val bmp = BitmapFactory.decodeFile(iconPath, BitmapFactory.Options().apply { inSampleSize = sample })
                ?: return null
            var r = 0L; var g = 0L; var b = 0L; var n = 0
            val w = bmp.width; val h = bmp.height
            val pixels = IntArray(w * h)
            bmp.getPixels(pixels, 0, w, 0, 0, w, h)
            for (p in pixels) {
                if (p ushr 24 < 64) continue
                r += (p shr 16 and 0xFF)
                g += (p shr 8 and 0xFF)
                b += (p and 0xFF)
                n++
            }
            bmp.recycle()
            if (n == 0) null
            else 0xFF shl 24 or (((r / n).toInt() shl 16) or ((g / n).toInt() shl 8) or (b / n).toInt())
        } catch (_: Exception) {
            null
        }
    }
}

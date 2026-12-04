package com.bearinmind.launcher314.helpers

import android.content.Context
import android.os.Build
import android.provider.Settings

/**
 * Gesture navigation state and recovery.
 *
 * On several Android builds (original Android 10, MIUI/HyperOS, some OEM skins)
 * the system force-switches to 3-button navigation and grays out the gesture
 * option as soon as a third-party launcher is set as Home — SystemUI reports
 * the gesture mode ("com.android.internal.systemui.navbar.gestural") as
 * unsupported for non-system launchers. Re-enabling it needs shell/root, so the
 * app can only detect the state and hand the user the one-line ADB command.
 */
object GestureNavHelper {
    /** Settings.Secure.NAVIGATION_MODE value for full gesture navigation. */
    const val MODE_GESTURE = 2

    const val ADB_ENABLE_GESTURAL =
        "adb shell cmd overlay enable com.android.internal.systemui.navbar.gestural"

    private const val PREFS = "launcher_prefs"
    private const val KEY_HINT_DISMISSED = "gesture_nav_hint_dismissed"

    /** Current system navigation mode, or null below Android 10. */
    fun navigationMode(context: Context): Int? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                Settings.Secure.getInt(context.contentResolver, Settings.Secure.NAVIGATION_MODE)
            } catch (_: Exception) {
                null
            }
        } else null

    fun isGestureNavActive(context: Context): Boolean = navigationMode(context) == MODE_GESTURE

    /**
     * True when the system is NOT in gesture mode (typically forced to buttons
     * after a third-party HOME was set) and the user hasn't dismissed the hint.
     */
    fun shouldShowHint(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        if (isGestureNavActive(context)) return false
        return !context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_HINT_DISMISSED, false)
    }

    /** Persist the dismissal so the hint only shows once per re-enable. */
    fun dismissHint(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_HINT_DISMISSED, true).apply()
    }
}

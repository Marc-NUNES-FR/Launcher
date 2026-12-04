package com.bearinmind.launcher314.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bearinmind.launcher314.helpers.FpsMonitor
import java.util.Locale

/** Tiny always-on-top frame counter (Experimental → FPS overlay) for diagnosing jank in the field. */
@Composable
fun FpsOverlay(modifier: Modifier = Modifier) {
    LaunchedEffect(Unit) { FpsMonitor.start() }
    DisposableEffect(Unit) {
        onDispose { FpsMonitor.stop() }
    }
    Text(
        text = "${FpsMonitor.fps} fps · worst ${
            String.format(Locale.US, "%.0f", FpsMonitor.worstFrameMs)
        } ms",
        color = Color.White,
        fontSize = 12.sp,
        fontFamily = FontFamily.Monospace,
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

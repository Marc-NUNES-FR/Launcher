package com.bearinmind.launcher314.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily

/**
 * One-time explanation shown in launcher mode when the system is not in
 * gesture navigation — on some Android builds the mode is force-disabled
 * because a third-party launcher is set as Home. The overlay can only be
 * re-enabled from a shell, so the dialog hands over the ADB command.
 */
@Composable
fun GestureNavHintDialog(
    adbCommand: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gesture navigation unavailable") },
        text = {
            Column {
                Text(
                    "Android switched to button navigation because a third-party " +
                        "launcher is set as Home (this build marks gesture navigation " +
                        "as unsupported for it). Re-enable it from a computer with ADB:"
                )
                SelectionContainer {
                    Text(
                        adbCommand,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("adb", adbCommand))
                Toast.makeText(context, "ADB command copied", Toast.LENGTH_SHORT).show()
                onDismiss()
            }) { Text("Copy ADB command") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Later") }
        }
    )
}

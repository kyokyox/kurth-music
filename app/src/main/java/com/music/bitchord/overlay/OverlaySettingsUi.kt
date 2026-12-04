package com.music.bitchord.overlay

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.R

/** Ready-made island colours: start and end of the gradient. Equal colours are a flat fill. */
private val Presets: List<Pair<Int, Int>> = listOf(
    0xFF000000.toInt() to 0xFF000000.toInt(),
    0xFF1B2A4A.toInt() to 0xFF3E6FD9.toInt(),
    0xFF7A1FA2.toInt() to 0xFFFF4F81.toInt(),
    0xFF0F7A5A.toInt() to 0xFF9BE15D.toInt(),
    0xFFFF6A00.toInt() to 0xFFFFC837.toInt(),
    0xFFFFFFFF.toInt() to 0xFFD9D9D9.toInt(),
)

/** Opens the system screen where the user lets kurth draw over other apps. */
fun requestOverlayPermission(context: Context) {
    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try { context.startActivity(intent) } catch (_: Throwable) {}
}

/** Android 13+ can put the tile in Quick Settings with one prompt. Returns false when it can't. */
fun requestAddTile(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
    val bar = context.getSystemService(StatusBarManager::class.java) ?: return false
    bar.requestAddTileService(
        ComponentName(context, KurthTileService::class.java),
        context.getString(R.string.tile_mini_player),
        Icon.createWithResource(context, R.drawable.ic_notification_logo),
        context.mainExecutor,
    ) {}
    return true
}

@Composable
fun OverlayColorPresets(modifier: Modifier = Modifier) {
    val c1 by OverlayPrefs.colorStart.collectAsStateWithLifecycle()
    val c2 by OverlayPrefs.colorEnd.collectAsStateWithLifecycle()
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        for ((a, b) in Presets) {
            val selected = a == c1 && b == c2
            Column(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(a), Color(b))))
                    .border(
                        BorderStroke(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                        CircleShape,
                    )
                    .clickable { OverlayPrefs.setColors(a, b) },
            ) {}
        }
    }
}

@Composable
fun OverlaySliderRow(
    label: String,
    value: Int,
    range: IntRange,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(value.toString(), style = MaterialTheme.typography.bodyMedium)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
        )
    }
}

package com.music.bitchord.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import coil3.compose.AsyncImage
import kotlin.math.cos
import kotlin.math.sin

/** The bits of the player an overlay draws, kept in Compose state. */
class OverlayPlayerState(private val player: Player) {
    var metadata by mutableStateOf(player.mediaMetadata)
        private set
    var isPlaying by mutableStateOf(player.isPlaying)
        private set
    var positionMs by mutableLongStateOf(0L)
        private set
    var durationMs by mutableLongStateOf(0L)
        private set

    private val listener = object : Player.Listener {
        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) { metadata = mediaMetadata }
        override fun onIsPlayingChanged(isPlaying: Boolean) { this@OverlayPlayerState.isPlaying = isPlaying }
    }

    fun attach() { player.addListener(listener) }
    fun detach() { player.removeListener(listener) }

    fun poll() {
        positionMs = player.currentPosition
        durationMs = player.duration.coerceAtLeast(0L)
        metadata = player.mediaMetadata
        isPlaying = player.isPlaying
    }

    fun togglePlay() { if (player.isPlaying) player.pause() else player.play() }
    fun next() { player.seekToNextMediaItem() }
    fun previous() { player.seekToPreviousMediaItem() }
    fun seekTo(ms: Long) { player.seekTo(ms) }
}

@Composable
private fun rememberPolledState(player: Player, intervalMs: Long): OverlayPlayerState {
    val state = remember(player) { OverlayPlayerState(player) }
    DisposableEffect(state) {
        state.attach()
        onDispose { state.detach() }
    }
    LaunchedEffect(state) {
        while (true) {
            state.poll()
            kotlinx.coroutines.delay(intervalMs)
        }
    }
    return state
}

private fun angleBrush(start: Int, end: Int, angleDeg: Int): Brush {
    val c1 = Color(start)
    val c2 = Color(end)
    if (start == end) return Brush.linearGradient(listOf(c1, c2))
    val rad = Math.toRadians(angleDeg.toDouble())
    return object : ShaderBrush() {
        override fun createShader(size: Size): androidx.compose.ui.graphics.Shader {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val dx = cos(rad).toFloat() * size.width / 2f
            val dy = sin(rad).toFloat() * size.height / 2f
            return LinearGradientShader(
                from = Offset(cx - dx, cy - dy),
                to = Offset(cx + dx, cy + dy),
                colors = listOf(c1, c2),
            )
        }
    }
}

/** The pill at the top of the screen: cover, title or current lyric line, play/pause. */
@Composable
fun IslandContent(player: Player, lyricLine: () -> String?) {
    val state = rememberPolledState(player, 500L)
    val c1 by OverlayPrefs.colorStart.collectAsStateWithLifecycle()
    val c2 by OverlayPrefs.colorEnd.collectAsStateWithLifecycle()
    val angle by OverlayPrefs.angle.collectAsStateWithLifecycle()
    val showLyrics by OverlayPrefs.showLyrics.collectAsStateWithLifecycle()
    val width by OverlayPrefs.widthPercent.collectAsStateWithLifecycle()
    var expanded by remember { mutableStateOf(false) }
    var line by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(state, showLyrics) {
        while (true) {
            line = if (showLyrics) lyricLine() else null
            kotlinx.coroutines.delay(500L)
        }
    }
    val meta = state.metadata
    val textColor = remember(c1, c2) { readableOn(c1, c2) }

    Column(
        modifier = Modifier
            .width((260 * width / 100f).dp)
            .clip(RoundedCornerShape(26.dp))
            .background(angleBrush(c1, c2, angle))
            .clickable { expanded = !expanded }
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = meta.artworkUri?.toString(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.12f)),
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(
                    text = line ?: meta.title?.toString().orEmpty(),
                    color = textColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                if (line != null) {
                    Text(
                        text = meta.title?.toString().orEmpty(),
                        color = textColor.copy(alpha = 0.65f), fontSize = 11.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            GlyphButton(if (state.isPlaying) "❚❚" else "▶", textColor) { state.togglePlay() }
        }
        if (expanded) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlyphButton("⏮", textColor) { state.previous() }
                GlyphButton(if (state.isPlaying) "❚❚" else "▶", textColor) { state.togglePlay() }
                GlyphButton("⏭", textColor) { state.next() }
            }
        }
    }
}

/** The draggable player: cover, title, controls, progress. Dragging is done by the window host. */
@Composable
fun MiniPlayerContent(player: Player, onClose: () -> Unit) {
    val state = rememberPolledState(player, 500L)
    val meta = state.metadata
    Column(
        modifier = Modifier
            .width(280.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xE61A1A1F))
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = meta.artworkUri?.toString(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.12f)),
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(meta.title?.toString().orEmpty(), color = Color.White, fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(meta.artist?.toString().orEmpty(), color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            GlyphButton("✕", Color.White.copy(alpha = 0.7f)) { onClose() }
        }
        Box(
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(4.dp)
                .clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.18f)),
        ) {
            val frac = if (state.durationMs > 0) (state.positionMs.toFloat() / state.durationMs).coerceIn(0f, 1f) else 0f
            Box(Modifier.fillMaxWidth(frac).height(4.dp).background(Color.White))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlyphButton("⏮", Color.White) { state.previous() }
            GlyphButton(if (state.isPlaying) "❚❚" else "▶", Color.White) { state.togglePlay() }
            GlyphButton("⏭", Color.White) { state.next() }
        }
    }
}

@Composable
private fun GlyphButton(glyph: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(glyph, color = color, fontSize = 15.sp)
    }
}

/** White text on dark gradients, black on light ones. */
private fun readableOn(a: Int, b: Int): Color {
    fun lum(c: Int): Double {
        val col = Color(c)
        return 0.2126 * col.red + 0.7152 * col.green + 0.0722 * col.blue
    }
    return if ((lum(a) + lum(b)) / 2 > 0.6) Color.Black else Color.White
}

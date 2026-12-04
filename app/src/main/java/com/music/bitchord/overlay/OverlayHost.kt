package com.music.bitchord.overlay

import android.content.Context
import android.view.Gravity
import android.view.MotionEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.media3.common.Player
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Owns the two floating windows for as long as the player service lives.
 *
 * Living inside the service means no second foreground service or
 * notification: the player's own already keeps the process alive, and the
 * overlay follows it.
 */
class OverlayHost(
    private val context: Context,
    private val player: Player,
    private val lyricLine: () -> String?,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var island: OverlayWindow? = null
    private var mini: OverlayWindow? = null

    fun start() {
        OverlayPrefs.init(context)
        scope.launch {
            combine(OverlayPrefs.islandEnabled, OverlayPrefs.miniVisible, OverlayPrefs.topOffsetDp) { i, m, t -> Triple(i, m, t) }
                .collect { (islandOn, miniOn, top) ->
                    if (islandOn) showIsland(top) else { island?.hide(); island = null }
                    if (miniOn) showMini() else { mini?.hide(); mini = null }
                }
        }
    }

    fun stop() {
        island?.hide(); island = null
        mini?.hide(); mini = null
        scope.cancel()
    }

    private fun showIsland(topDp: Int) {
        val density = context.resources.displayMetrics.density
        val existing = island
        if (existing != null && existing.isShown) {
            existing.update { y = (topDp * density).toInt() }
            return
        }
        val params = OverlayWindow.params(Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply {
            y = (topDp * density).toInt()
        }
        island = OverlayWindow(context, params) { IslandContent(player, lyricLine) }.also { it.show() }
    }

    private fun showMini() {
        if (mini?.isShown == true) return
        val params = OverlayWindow.params(Gravity.TOP or Gravity.START).apply {
            x = OverlayPrefs.miniX
            y = OverlayPrefs.miniY
        }
        lateinit var window: OverlayWindow
        window = OverlayWindow(context, params) {
            Box(
                Modifier.pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = {
                            OverlayPrefs.miniX = params.x
                            OverlayPrefs.miniY = params.y
                        },
                    ) { change, drag ->
                        change.consume()
                        window.update {
                            x += drag.x.toInt()
                            y += drag.y.toInt()
                        }
                    }
                },
            ) {
                MiniPlayerContent(player, onClose = { OverlayPrefs.setMiniVisible(false) })
            }
        }
        mini = window
        window.show()
    }
}

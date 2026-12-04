package com.music.bitchord.overlay

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.music.bitchord.R

/**
 * The Quick Settings tile: shows or hides the floating mini player.
 * Without the overlay permission it opens the system screen to grant it.
 */
class KurthTileService : TileService() {

    override fun onStartListening() {
        OverlayPrefs.init(this)
        refresh()
    }

    override fun onClick() {
        OverlayPrefs.init(this)
        if (!canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
            return
        }
        OverlayPrefs.setMiniVisible(!OverlayPrefs.miniVisible.value)
        refresh()
    }

    private fun refresh() {
        val tile = qsTile ?: return
        tile.state = if (OverlayPrefs.miniVisible.value) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.tile_mini_player)
        tile.updateTile()
    }
}

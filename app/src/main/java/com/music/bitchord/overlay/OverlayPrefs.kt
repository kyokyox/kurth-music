package com.music.bitchord.overlay

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Settings of the floating surfaces (Dynamic Island and mini player).
 *
 * Kept apart from AppSettings on purpose: the overlay is a self-contained
 * feature, and this file is the only thing it needs to read or write.
 */
object OverlayPrefs {
    private const val FILE = "kurth_overlay"
    private var prefs: SharedPreferences? = null

    private val _islandEnabled = MutableStateFlow(false)
    val islandEnabled: StateFlow<Boolean> = _islandEnabled.asStateFlow()

    private val _miniVisible = MutableStateFlow(false)
    val miniVisible: StateFlow<Boolean> = _miniVisible.asStateFlow()

    private val _showLyrics = MutableStateFlow(true)
    val showLyrics: StateFlow<Boolean> = _showLyrics.asStateFlow()

    /** ARGB. The island is a gradient from [colorStart] to [colorEnd]. */
    private val _colorStart = MutableStateFlow(0xFF000000.toInt())
    val colorStart: StateFlow<Int> = _colorStart.asStateFlow()

    private val _colorEnd = MutableStateFlow(0xFF000000.toInt())
    val colorEnd: StateFlow<Int> = _colorEnd.asStateFlow()

    /** Gradient angle in degrees, 0 = left to right. */
    private val _angle = MutableStateFlow(0)
    val angle: StateFlow<Int> = _angle.asStateFlow()

    /** Distance from the top edge in dp. */
    private val _topOffsetDp = MutableStateFlow(8)
    val topOffsetDp: StateFlow<Int> = _topOffsetDp.asStateFlow()

    /** Width scale in percent, 70..130. */
    private val _widthPercent = MutableStateFlow(100)
    val widthPercent: StateFlow<Int> = _widthPercent.asStateFlow()

    /** Saved position of the mini player. */
    var miniX: Int
        get() = prefs?.getInt("mini_x", 24) ?: 24
        set(v) { prefs?.edit()?.putInt("mini_x", v)?.apply() }
    var miniY: Int
        get() = prefs?.getInt("mini_y", 240) ?: 240
        set(v) { prefs?.edit()?.putInt("mini_y", v)?.apply() }

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        prefs = p
        _islandEnabled.value = p.getBoolean("island", false)
        _miniVisible.value = p.getBoolean("mini", false)
        _showLyrics.value = p.getBoolean("lyrics", true)
        _colorStart.value = p.getInt("c1", 0xFF000000.toInt())
        _colorEnd.value = p.getInt("c2", 0xFF000000.toInt())
        _angle.value = p.getInt("angle", 0)
        _topOffsetDp.value = p.getInt("top", 8)
        _widthPercent.value = p.getInt("width", 100)
    }

    fun setIslandEnabled(v: Boolean) { _islandEnabled.value = v; put("island", v) }
    fun setMiniVisible(v: Boolean) { _miniVisible.value = v; put("mini", v) }
    fun setShowLyrics(v: Boolean) { _showLyrics.value = v; put("lyrics", v) }
    fun setColors(start: Int, end: Int) {
        _colorStart.value = start; _colorEnd.value = end
        prefs?.edit()?.putInt("c1", start)?.putInt("c2", end)?.apply()
    }
    fun setAngle(v: Int) { _angle.value = v; prefs?.edit()?.putInt("angle", v)?.apply() }
    fun setTopOffsetDp(v: Int) { _topOffsetDp.value = v; prefs?.edit()?.putInt("top", v)?.apply() }
    fun setWidthPercent(v: Int) { _widthPercent.value = v; prefs?.edit()?.putInt("width", v)?.apply() }

    private fun put(key: String, v: Boolean) { prefs?.edit()?.putBoolean(key, v)?.apply() }
}

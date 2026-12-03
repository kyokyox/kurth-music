package com.music.bitchord.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Which look the app is wearing, read by every [StyledCornerShape].
 *
 * It is plain state rather than a CompositionLocal because shapes are built all
 * over the app, many of them outside any composable. The setting that drives it
 * lives in the app module; this is only the switch the shapes look at.
 */
object AppStyleState {
    /** True while the Pixel style is on. */
    var pixel: Boolean by mutableStateOf(false)

    /** Pixels per dp, set by the theme; sizes the pixel cell. 0 until it is set. */
    var density: Float = 0f
}

/** One pixel cell of the Pixel style, in dp. Corners are cut in whole cells. */
private const val PIXEL_CELL_DP = 3f

/** The most cells a single corner is stepped over. */
private const val PIXEL_MAX_STEPS = 5

/**
 * A rounded rectangle that becomes a stepped, pixel-cut one while
 * [AppStyleState.pixel] is on. With it off it is the same round-rect outline a
 * RoundedCornerShape gives, so the Apple style is unchanged.
 *
 * A [CornerBasedShape], so everything that reads corner sizes off one (the
 * glass shaders, borders, clips) takes it as it would the plain shape.
 */
class StyledCornerShape(
    topStart: CornerSize,
    topEnd: CornerSize,
    bottomEnd: CornerSize,
    bottomStart: CornerSize,
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize,
    ): CornerBasedShape = StyledCornerShape(topStart, topEnd, bottomEnd, bottomStart)

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection,
    ): Outline {
        if (topStart + topEnd + bottomEnd + bottomStart == 0f) return Outline.Rectangle(size.toRect())
        val ltr = layoutDirection == LayoutDirection.Ltr
        val topLeft = if (ltr) topStart else topEnd
        val topRight = if (ltr) topEnd else topStart
        val bottomRight = if (ltr) bottomEnd else bottomStart
        val bottomLeft = if (ltr) bottomStart else bottomEnd

        if (!AppStyleState.pixel) {
            return Outline.Rounded(
                RoundRect(
                    rect = size.toRect(),
                    topLeft = CornerRadius(topLeft),
                    topRight = CornerRadius(topRight),
                    bottomRight = CornerRadius(bottomRight),
                    bottomLeft = CornerRadius(bottomLeft),
                ),
            )
        }

        val w = size.width
        val h = size.height
        val density = if (AppStyleState.density > 0f) AppStyleState.density else 2.75f
        val cell = max(1f, PIXEL_CELL_DP * density)
        val tl = stepCorner(topLeft, cell)
        val tr = stepCorner(topRight, cell)
        val br = stepCorner(bottomRight, cell)
        val bl = stepCorner(bottomLeft, cell)

        // Clockwise from the left edge. The top-left staircase is built once and
        // mirrored into the other three corners.
        val path = Path()
        path.moveTo(tl[0].x, tl[0].y)
        for (i in 1 until tl.size) path.lineTo(tl[i].x, tl[i].y)
        for (i in tr.indices.reversed()) path.lineTo(w - tr[i].x, tr[i].y)
        for (i in br.indices) path.lineTo(w - br[i].x, h - br[i].y)
        for (i in bl.indices.reversed()) path.lineTo(bl[i].x, h - bl[i].y)
        path.close()
        return Outline.Generic(path)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is StyledCornerShape) return false
        return topStart == other.topStart && topEnd == other.topEnd &&
            bottomEnd == other.bottomEnd && bottomStart == other.bottomStart
    }

    override fun hashCode(): Int {
        var result = topStart.hashCode()
        result = 31 * result + topEnd.hashCode()
        result = 31 * result + bottomEnd.hashCode()
        result = 31 * result + bottomStart.hashCode()
        return result
    }

    override fun toString(): String =
        "StyledCornerShape(topStart = $topStart, topEnd = $topEnd, bottomEnd = $bottomEnd, bottomStart = $bottomStart)"
}

/**
 * The top-left corner of a pixel-cut rectangle, as points running from the left
 * edge up to the top edge.
 *
 * The corner is a quarter circle of [radius] drawn in whole cells: a cell is in
 * if its centre is inside the circle, which is how a pixel circle is rastered.
 * A corner too small for that to leave a step is one square notch instead.
 * Cells are whole device pixels so every edge lands exactly on a pixel and stays
 * crisp, and they never add up to more than [radius], so neighbouring corners of
 * a small shape cannot overlap.
 */
private fun stepCorner(radius: Float, cell: Float): List<Offset> {
    if (radius < 1f) return listOf(Offset.Zero)
    val n = (radius / cell).roundToInt().coerceIn(1, PIXEL_MAX_STEPS)
    val s = max(1f, floor(radius / n))
    val box = n * s
    val indent = IntArray(n)
    if (n == 1) {
        indent[0] = 1
    } else {
        val r2 = n.toFloat() * n
        for (j in 0 until n) {
            val dy = j + 0.5f - n
            var i = 0
            while (i < n) {
                val dx = i + 0.5f - n
                if (dx * dx + dy * dy <= r2) break
                i++
            }
            indent[j] = i
        }
    }
    val points = ArrayList<Offset>(2 * n + 1)
    points.add(Offset(0f, box))
    for (j in n - 1 downTo 0) {
        val x = indent[j] * s
        points.add(Offset(x, (j + 1) * s))
        points.add(Offset(x, j * s))
    }
    return points
}

// Drop-in replacements for the foundation's RoundedCornerShape and CircleShape.
// Files import these instead, so the whole app follows the style switch without
// touching a single call site.

fun RoundedCornerShape(corner: CornerSize): CornerBasedShape =
    StyledCornerShape(corner, corner, corner, corner)

fun RoundedCornerShape(size: Dp): CornerBasedShape = RoundedCornerShape(CornerSize(size))

fun RoundedCornerShape(size: Float): CornerBasedShape = RoundedCornerShape(CornerSize(size))

fun RoundedCornerShape(percent: Int): CornerBasedShape = RoundedCornerShape(CornerSize(percent))

fun RoundedCornerShape(
    topStart: Dp = 0.dp,
    topEnd: Dp = 0.dp,
    bottomEnd: Dp = 0.dp,
    bottomStart: Dp = 0.dp,
): CornerBasedShape = StyledCornerShape(
    CornerSize(topStart), CornerSize(topEnd), CornerSize(bottomEnd), CornerSize(bottomStart),
)

fun RoundedCornerShape(
    topStart: Float = 0f,
    topEnd: Float = 0f,
    bottomEnd: Float = 0f,
    bottomStart: Float = 0f,
): CornerBasedShape = StyledCornerShape(
    CornerSize(topStart), CornerSize(topEnd), CornerSize(bottomEnd), CornerSize(bottomStart),
)

fun RoundedCornerShape(
    topStartPercent: Int = 0,
    topEndPercent: Int = 0,
    bottomEndPercent: Int = 0,
    bottomStartPercent: Int = 0,
): CornerBasedShape = StyledCornerShape(
    CornerSize(topStartPercent), CornerSize(topEndPercent),
    CornerSize(bottomEndPercent), CornerSize(bottomStartPercent),
)

/** A circle in the Apple style; a stepped pixel circle in the Pixel style. */
val CircleShape: CornerBasedShape = StyledCornerShape(
    CornerSize(50), CornerSize(50), CornerSize(50), CornerSize(50),
)

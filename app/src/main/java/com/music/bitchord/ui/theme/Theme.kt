package com.music.bitchord.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.R
import com.music.bitchord.data.settings.AppFont
import com.music.bitchord.data.settings.AppStyle

// Apple Music's signature red. No longer the primary accent, but kept for the
// spots (Replay's rank badge) that want that specific red regardless of theme.
val AccentRed = Color(0xFFFA2D48)

private val DarkColors = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF0D0D0F),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1C1C1E),
    onSurfaceVariant = Color(0xFF8E8E93),
    outline = Color(0xFF2C2C2E),
)

private val LightColors = lightColorScheme(
    primary = Color.Black,
    onPrimary = Color.White,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color(0xFFF7F7F9),
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFF2F2F7),
    onSurfaceVariant = Color(0xFF6E6E73),
    outline = Color(0xFFE5E5EA),
)

// The Pixel style's palette: deep navy and violet from the app icon, periwinkle as
// the accent, and outlines strong enough to draw the hard borders the style uses.
private val PixelDarkColors = darkColorScheme(
    primary = Color(0xFF8C9EFF),
    onPrimary = Color(0xFF0B0A1F),
    secondary = Color(0xFFB794FF),
    onSecondary = Color(0xFF0B0A1F),
    background = Color(0xFF0B0A1F),
    onBackground = Color(0xFFF2F1FF),
    surface = Color(0xFF13122B),
    onSurface = Color(0xFFF2F1FF),
    surfaceVariant = Color(0xFF1D1B40),
    onSurfaceVariant = Color(0xFF9C9BD0),
    outline = Color(0xFF3A3870),
    outlineVariant = Color(0xFF2A2858),
)

private val PixelLightColors = lightColorScheme(
    primary = Color(0xFF3F4BE8),
    onPrimary = Color.White,
    secondary = Color(0xFF7B4DEB),
    onSecondary = Color.White,
    background = Color(0xFFF3F4FF),
    onBackground = Color(0xFF14143A),
    surface = Color.White,
    onSurface = Color(0xFF14143A),
    surfaceVariant = Color(0xFFE6E8FF),
    onSurfaceVariant = Color(0xFF55589A),
    outline = Color(0xFF9AA0E8),
    outlineVariant = Color(0xFFC9CCF6),
)

/**
 * SF Pro Display, the face Apple Music itself is set in, drawn one weight
 * lighter than it is asked for.
 *
 * Measured against Apple Music's own screens, every weight here came out a
 * cut heavier than the same text there: its titles are Semibold where these
 * asked for Bold, its metadata Medium where these asked for Semibold. The
 * shift is made once, in the family, so it reaches the type scale and every
 * weight set in place alike and keeps the steps between them: Heavy draws
 * Bold, Bold draws Semibold, Semibold draws Medium, Medium draws Regular.
 * Regular stays Regular — no lighter cut is bundled, and Apple's body text is
 * Regular too. A FontWeight in this app therefore names the step it sits at in
 * the scale, not the cut it draws.
 *
 * Compose synthesises nothing, so a weight outside these falls back to the
 * nearest one listed.
 */
// kurth bundles Inter (SIL OFL 1.1, see licenses/Inter-OFL.txt) as kurth_sans_*.
// The SFProDisplay names and the spacing below were set up for SF Pro Display and
// are kept so no call site changes; check text widths when tuning.
val SFProDisplay = FontFamily(
    Font(R.font.kurth_sans_regular, FontWeight.W400),
    Font(R.font.kurth_sans_regular, FontWeight.W500),
    Font(R.font.kurth_sans_medium, FontWeight.W600),
    Font(R.font.kurth_sans_semibold, FontWeight.W700),
    Font(R.font.kurth_sans_bold, FontWeight.W800),
)

/*
 * Letter spacing measured off Apple Music's own screens: the spacing the
 * bundled Display cut needs, at the weight it draws, to set a line to the
 * width Apple sets it. Apple sets text under 20pt in SF Pro Text, which is
 * spaced looser than Display, so the small sizes open up — about +0.25 to
 * +0.4 at 12 to 14 — and the spacing closes as the size grows, to just under
 * nothing for semibold titles at 18 to 24. The large titles had nothing to
 * measure against and follow the same trend.
 */
private val BitChordTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 34.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 30.sp, letterSpacing = (-0.4).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W700, fontSize = 22.sp, letterSpacing = (-0.25).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 20.sp, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 16.sp, letterSpacing = 0.05.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp, letterSpacing = 0.2.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp, letterSpacing = 0.3.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 12.sp, letterSpacing = 0.25.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W600, fontSize = 11.sp, letterSpacing = 0.3.sp),
).withFamily(SFProDisplay)

/**
 * SF Pro Display as the app first shipped it, before [SFProDisplay] moved every
 * weight a cut lighter: each weight draws its own cut, Heavy included. Kept for
 * [AppFont.LEGACY].
 */
val SFProDisplayLegacy = FontFamily(
    Font(R.font.kurth_sans_regular, FontWeight.W400),
    Font(R.font.kurth_sans_medium, FontWeight.W500),
    Font(R.font.kurth_sans_semibold, FontWeight.W600),
    Font(R.font.kurth_sans_bold, FontWeight.W700),
    Font(R.font.kurth_sans_heavy, FontWeight.W800),
)

// Heavy, tight typography — the original scale [AppFont.LEGACY] restores.
private val LegacyTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 34.sp, letterSpacing = (-0.8).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 30.sp, letterSpacing = (-0.7).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W700, fontSize = 22.sp, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 20.sp, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 16.sp, letterSpacing = (-0.2).sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 12.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W600, fontSize = 11.sp),
).withFamily(SFProDisplayLegacy)

/** Applies [family] to every style in the scale, so nothing is left on Roboto. */
private fun Typography.withFamily(family: FontFamily) = Typography(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family),
)

/**
 * The Pixel style's face for headings and big numbers: Pixelify Sans (SIL OFL
 * 1.1, see licenses/PixelifySans-OFL.txt), a pixel face that stays readable.
 * Heavy is drawn Bold; there is nothing heavier bundled.
 */
private val PixelHeadingFamily = FontFamily(
    Font(R.font.kurth_pixel_regular, FontWeight.W400),
    Font(R.font.kurth_pixel_medium, FontWeight.W500),
    Font(R.font.kurth_pixel_semibold, FontWeight.W600),
    Font(R.font.kurth_pixel_bold, FontWeight.W700),
    Font(R.font.kurth_pixel_bold, FontWeight.W800),
)

/**
 * Sets the large styles (display, headline and the 20sp title) in the pixel face
 * and leaves everything smaller in Inter, so lists and long text stay easy to
 * read. The pixel face is spaced by its own metrics, hence no tracking.
 */
private fun Typography.pixelHeadings(): Typography {
    fun TextStyle.pixel(weight: FontWeight) =
        copy(fontFamily = PixelHeadingFamily, fontWeight = weight, letterSpacing = 0.sp)
    return copy(
        displayLarge = displayLarge.pixel(FontWeight.W700),
        displayMedium = displayMedium.pixel(FontWeight.W700),
        displaySmall = displaySmall.pixel(FontWeight.W700),
        headlineLarge = headlineLarge.pixel(FontWeight.W700),
        headlineMedium = headlineMedium.pixel(FontWeight.W600),
        headlineSmall = headlineSmall.pixel(FontWeight.W600),
        titleLarge = titleLarge.pixel(FontWeight.W600),
    )
}

/**
 * Material's own corner sizes, cut from the styled shapes so a component that
 * falls back on the theme's shape follows the style too. In the Apple style
 * these are the same sizes Material ships.
 */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BitChordTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    font: AppFont = AppFont.DEFAULT,
    style: AppStyle = AppStyle.APPLE,
    content: @Composable () -> Unit,
) {
    val pixel = style == AppStyle.PIXEL
    // Sizes the pixel cell the styled shapes are cut from.
    AppStyleState.density = LocalDensity.current.density
    val typography = remember(font, pixel) {
        val base = when (font) {
            AppFont.DEFAULT -> BitChordTypography
            AppFont.LEGACY -> LegacyTypography
        }
        if (pixel) base.pixelHeadings() else base
    }
    MaterialTheme(
        colorScheme = when {
            pixel && darkTheme -> PixelDarkColors
            pixel -> PixelLightColors
            darkTheme -> DarkColors
            else -> LightColors
        },
        typography = typography,
        shapes = AppShapes,
        content = content,
    )
}

/**
 * Draws the status and navigation bar glyphs dark or light.
 *
 * `enableEdgeToEdge()` decides this from the *system* dark-mode setting, which
 * is the wrong input the moment the in-app theme disagrees with it: Light theme
 * on a phone in dark mode left white icons on a white bar, invisible. The bars
 * have to follow the content the app is actually painting. The player supplies
 * its own stable light-icon value and paints contrast behind it; every other
 * surface follows the theme. Hence a parameter rather than reading it here.
 */
@Composable
fun SystemBarIcons(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val window = findWindow(view) ?: return
    SideEffect {
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = dark
            isAppearanceLightNavigationBars = dark
        }
    }
}


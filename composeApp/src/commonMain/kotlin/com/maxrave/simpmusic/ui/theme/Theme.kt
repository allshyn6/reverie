package com.maxrave.simpmusic.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.materialkolor.PaletteStyle
import com.materialkolor.rememberDynamicColorScheme
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.expect.ui.SystemBarAppearanceEffect
import com.maxrave.simpmusic.expect.ui.platformDynamicColorScheme

/**
 * Semantic colors that sit outside the Material 3 ColorScheme.
 * Read them via [LocalAppColors] inside composables.
 */
@Immutable
data class AppColors(
    val favorite: Color,
    val lyricActive: Color,
    val shimmerBackground: Color,
    val shimmerLine: Color,
    val overlay: Color,
    val overlayHeavy: Color,
)

private val DarkAppColors =
    AppColors(
        favorite = favoriteColor,
        lyricActive = lyricActiveColor,
        shimmerBackground = shimmerBackground,
        shimmerLine = shimmerLine,
        overlay = overlay,
        overlayHeavy = blackMoreOverlay,
    )

// Overlays stay dark in both themes: they cover artwork, where content is always light.
private val LightAppColors =
    DarkAppColors.copy(
        favorite = Color(0xFF8B337D),
        lyricActive = Color(0xFF8B337D),
        shimmerBackground = shimmerBackgroundLight,
        shimmerLine = shimmerLineLight,
    )

val LocalAppColors = staticCompositionLocalOf { DarkAppColors }

/** The one corner every rounded artwork takes — covers, thumbnails, sleeves — as Spotify's 4dp. */
val ArtworkShape = RoundedCornerShape(4.dp)

/** True in dark theme. Provided by [AppTheme] so platform glass (blur/tint) can adapt reliably. */
val LocalIsDarkTheme = staticCompositionLocalOf { true }

/**
 * Whether liquid-glass surfaces may actually draw glass.
 *
 * Provided by [AppTheme] from the user's setting; the default is true so previews and anything
 * composed outside [AppTheme] keep today's look. The setting row is Android-only, so Desktop always
 * provides true — its capsule player and detail-screen buttons are glass by design, with no switch.
 */
val LocalLiquidGlassEnabled = staticCompositionLocalOf { true }

/**
 * Whether long text may scroll ([com.maxrave.simpmusic.extension.titleMarquee]). Provided by
 * [AppTheme] from the "Scroll long text" setting, and by the Desktop mini player window, which sits
 * outside it; true elsewhere, which is today's behaviour.
 */
val LocalTitleMarquee = staticCompositionLocalOf { true }

/**
 * Whether text uses the device's font instead of Poppins ([fontFamily]). Provided by [AppTheme] from the
 * "Use system font" setting, and by the Desktop mini player window, which sits outside it; false elsewhere.
 */
val LocalSystemFont = staticCompositionLocalOf { false }

/** Whether the AMOLED theme is on: pure black pages, which the Desktop panels follow too ([desktopPanelDark]). */
val LocalIsAmoled = staticCompositionLocalOf { false }

/**
 * The dark scheme to use for immersive screens while the app itself is on the light theme.
 * Provided by [AppTheme], consumed by [ForceDarkContent]; null only outside of [AppTheme].
 */
val LocalForcedDarkColorScheme = staticCompositionLocalOf<ColorScheme?> { null }

/**
 * The app's own scheme and light/dark, as [AppTheme] resolved them, so [SheetTheme] can give a sheet
 * the app theme back inside a [ForceDarkContent] screen. Null/true only outside of [AppTheme].
 */
val LocalAppColorScheme = staticCompositionLocalOf<ColorScheme?> { null }
val LocalAppIsDark = staticCompositionLocalOf { true }

/**
 * True inside a sheet that [SheetTheme] took out of a [ForceDarkContent] screen: the sheet follows the
 * app theme while the page behind it stays dark, which the sheet's glass has to account for.
 */
val LocalSheetOverDarkScreen = staticCompositionLocalOf { false }

/** Parses "RRGGBB" or "AARRGGBB" (optionally "#"-prefixed) into a [Color]; null if malformed. */
fun parseThemeColorHex(hex: String): Color? {
    val clean = hex.trim().removePrefix("#")
    val argb =
        when (clean.length) {
            6 -> "FF$clean"
            8 -> clean
            else -> return null
        }
    return argb.toLongOrNull(16)?.let { Color(it) }
}

/**
 * Neutral surfaces for the light theme, on a pure neutral-grey ramp (R=G=B, no seed tint);
 * primary/secondary/tertiary stay seed-derived. The page background is #FAFAFA (neutral tone 98,
 * the Material 3 stance) rather than pure white: a full-bleed #FFFFFF expanse glares on a large
 * desktop window, and even Apple — who pins systemBackground to white — puts #F2F2F7 behind
 * list pages. Pure white is kept for surfaceBright/surfaceContainerLowest so cards and sheets
 * still have a brighter-than-page tier to lift onto. Dark keeps the generated neutrals (a tone-6
 * page), not AMOLED pure black.
 */
private fun ColorScheme.withNeutralLightSurfaces(): ColorScheme =
    copy(
        background = Color(0xFFFAFAFA),
        onBackground = Color(0xFF1B1B1B),
        surface = Color(0xFFFAFAFA),
        onSurface = Color(0xFF1B1B1B),
        surfaceVariant = Color(0xFFE2E2E2),
        onSurfaceVariant = Color(0xFF474747),
        surfaceTint = primary,
        surfaceBright = Color(0xFFFFFFFF),
        surfaceDim = Color(0xFFDADADA),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F7F7),
        surfaceContainer = Color(0xFFF1F1F1),
        surfaceContainerHigh = Color(0xFFECECEC),
        surfaceContainerHighest = Color(0xFFE6E6E6),
        outline = Color(0xFF777777),
        outlineVariant = Color(0xFFC7C7C7),
        inverseSurface = Color(0xFF303030),
        inverseOnSurface = Color(0xFFF1F1F1),
    )

/** Reverie's ultraviolet stereo palette. Keep Material's generated error and fixed-color roles. */
private fun ColorScheme.withUltravioletStereo(isDark: Boolean): ColorScheme =
    if (isDark) {
        copy(
            primary = Color(0xFFC5DEFF),
            onPrimary = Color(0xFF19145C),
            primaryContainer = Color(0xFF3420B5),
            onPrimaryContainer = Color(0xFFF1EEFF),
            secondary = Color(0xFFED91DB),
            onSecondary = Color(0xFF481448),
            secondaryContainer = Color(0xFF59215D),
            onSecondaryContainer = Color(0xFFFAD4F2),
            tertiary = Color(0xFFBBB5FF),
            onTertiary = Color(0xFF20175B),
            tertiaryContainer = Color(0xFF44368D),
            onTertiaryContainer = Color(0xFFF1EEFF),
            background = Color(0xFF241D5D),
            onBackground = Color(0xFFF1EEFF),
            surface = Color(0xFF241D5D),
            onSurface = Color(0xFFF1EEFF),
            surfaceVariant = Color(0xFF332B80),
            onSurfaceVariant = Color(0xFFC5DEFF),
            surfaceTint = Color(0xFFC5DEFF),
            surfaceBright = Color(0xFF3A3284),
            surfaceDim = Color(0xFF100D38),
            surfaceContainerLowest = Color(0xFF100D38),
            surfaceContainerLow = Color(0xFF211B67),
            surfaceContainer = Color(0xFF272075),
            surfaceContainerHigh = Color(0xFF30297D),
            surfaceContainerHighest = Color(0xFF3A3284),
            outline = Color(0xFFA3A4E1),
            outlineVariant = Color(0xFF5F58A5),
            inverseSurface = Color(0xFFE6E4FF),
            inverseOnSurface = Color(0xFF19145C),
            inversePrimary = Color(0xFF3420B5),
        )
    } else {
        copy(
            primary = Color(0xFF3420B5),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFDCD7FF),
            onPrimaryContainer = Color(0xFF19145C),
            secondary = Color(0xFF8B337D),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFF8D4F2),
            onSecondaryContainer = Color(0xFF481448),
            tertiary = Color(0xFF3653A7),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFD9E7FF),
            onTertiaryContainer = Color(0xFF142C76),
            background = Color(0xFFF1F3FF),
            onBackground = Color(0xFF19145C),
            surface = Color(0xFFF1F3FF),
            onSurface = Color(0xFF19145C),
            surfaceVariant = Color(0xFFE2E0FF),
            onSurfaceVariant = Color(0xFF353174),
            surfaceTint = Color(0xFF3420B5),
            surfaceBright = Color(0xFFFFFFFF),
            surfaceDim = Color(0xFFD5D2F5),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFEEEDFF),
            surfaceContainer = Color(0xFFE8E6FF),
            surfaceContainerHigh = Color(0xFFE1DEFF),
            surfaceContainerHighest = Color(0xFFDAD6FA),
            outline = Color(0xFF716BB0),
            outlineVariant = Color(0xFFBDB8E8),
            inverseSurface = Color(0xFF272075),
            inverseOnSurface = Color(0xFFF1EEFF),
            inversePrimary = Color(0xFFC5DEFF),
        )
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppTheme(
    themeMode: String = DataStoreManager.THEME_MODE_DARK,
    themeColorSource: String = DataStoreManager.THEME_COLOR_DEFAULT,
    customThemeColor: Color? = null,
    liquidGlassEnabled: Boolean = true,
    titleMarquee: Boolean = true,
    systemFont: Boolean = false,
    textSize: TextSize = TextSize.DEFAULT,
    content:
        @Composable()
        () -> Unit,
) {
    val isDark = isDarkTheme(themeMode)
    val isAmoled = themeMode == DataStoreManager.THEME_MODE_AMOLED
    val wallpaperScheme =
        if (themeColorSource == DataStoreManager.THEME_COLOR_WALLPAPER) {
            platformDynamicColorScheme(isDark)?.let { scheme ->
                if (isAmoled) scheme.copy(background = Color.Black, surface = Color.Black) else scheme
            }
        } else {
            null
        }
    val seedColor =
        if (themeColorSource == DataStoreManager.THEME_COLOR_CUSTOM) {
            customThemeColor ?: seed
        } else {
            seed
        }
    // Only override the default scheme; explicit custom colors, wallpaper, and AMOLED keep their own behavior.
    val useUltravioletStereo = themeColorSource == DataStoreManager.THEME_COLOR_DEFAULT && !isAmoled
    val colorScheme =
        wallpaperScheme
            ?: rememberDynamicColorScheme(
                seedColor = seedColor,
                isDark = isDark,
                // AMOLED theme: MaterialKolor pins background/surface to #000 and onBackground/onSurface to #FFF.
                isAmoled = isAmoled,
                style = PaletteStyle.TonalSpot,
                modifyColorScheme = { cs ->
                    when {
                        useUltravioletStereo -> cs.withUltravioletStereo(isDark)
                        isDark -> cs
                        else -> cs.withNeutralLightSurfaces()
                    }
                },
            )
    // Immersive screens stay dark even at light theme (see [ForceDarkContent]). Resolve their scheme
    // once here instead of letting every such subtree build a palette of its own.
    val forcedDarkScheme =
        if (isDark) {
            colorScheme
        } else {
            rememberDynamicColorScheme(
                seedColor = seedColor,
                isDark = true,
                style = PaletteStyle.TonalSpot,
                modifyColorScheme = { cs -> if (useUltravioletStereo) cs.withUltravioletStereo(true) else cs },
            )
        }
    val reverieChrome = if (useUltravioletStereo && getPlatform() == Platform.iOS) {
        if (isDark) DarkReverieChrome else LightReverieChrome
    } else {
        null
    }
    SystemBarAppearanceEffect(isDark)
    // Provided outside the theme: typo() below reads them while building the theme's typography.
    CompositionLocalProvider(LocalSystemFont provides systemFont, LocalTextScale provides textSize.scale) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            content = {
                CompositionLocalProvider(
                    LocalRippleConfiguration provides SoftRippleConfiguration,
                    LocalContentColor provides colorScheme.onSurfaceVariant,
                    LocalAppColors provides if (isDark) DarkAppColors else LightAppColors,
                    LocalIsDarkTheme provides isDark,
                    LocalForcedDarkColorScheme provides forcedDarkScheme,
                    LocalAppColorScheme provides colorScheme,
                    LocalAppIsDark provides isDark,
                    LocalLiquidGlassEnabled provides liquidGlassEnabled,
                    LocalTitleMarquee provides titleMarquee,
                    LocalIsAmoled provides isAmoled,
                    LocalReverieChrome provides reverieChrome,
                    content = content,
                )
            },
            typography = typo(colorScheme),
        )
    }
}

/**
 * A quieter ripple than the Material default, applied app-wide.
 *
 * Material 3's own alphas are tuned for light surfaces; on the near-black background this app
 * uses they read as a grey flash rather than a touch response. Each value is roughly 40% of
 * the default — enough to register the touch, not enough to wash the surface.
 *
 * The colour is left unspecified on purpose, so the ripple keeps deriving from LocalContentColor
 * and stays correct inside [ForceDarkContent] subtrees, which run a different scheme.
 *
 * This reaches bare `Modifier.clickable` too, not just Material components: MaterialTheme
 * already provides `material3.ripple()` as LocalIndication, and that is the one indication that
 * reads this configuration. Nothing extra has to be provided for it.
 *
 * The (color, rippleAlpha) constructor is deprecated in favour of one that also takes a `focus`,
 * but that three-argument version is internal to material3, and the two public replacements —
 * (color) and (focus, color) — drop rippleAlpha entirely. Adjusting ripple alpha therefore has
 * no non-deprecated path in this version, so the warning is suppressed rather than designed
 * around. Revisit once material3 opens up the full constructor.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("DEPRECATION")
private val SoftRippleConfiguration =
    RippleConfiguration(
        // Colour is deliberately left alone. Ripple derives it from LocalContentColor, which is
        // light on the dark theme and dark on the light one — always contrasting with what it
        // covers. Pinning a dark grey here instead made the ripple paint *darker* than the black
        // surface underneath, so a tap read as a sooty smudge rather than a highlight.
        // Alpha is the only lever that softens without changing which way the contrast runs.
        rippleAlpha =
            RippleAlpha(
                draggedAlpha = 0.06f,
                focusedAlpha = 0.04f,
                hoveredAlpha = 0.03f,
                pressedAlpha = 0.04f,
            ),
    )

/**
 * Wraps immersive screens — artist, album, playlist, local playlist, podcast and the players — which
 * always draw over dark artwork and must therefore render dark even on the light theme.
 *
 * [LocalForceDarkText] alone is not enough: it only recolors text through [typo]. Icons, buttons and
 * every other Material default read [LocalContentColor] and [MaterialTheme.colorScheme], which at
 * light theme resolve to dark-on-light and turn grey and unreadable over the artwork. Providing the
 * dark scheme here fixes the whole subtree in one place.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ForceDarkContent(content: @Composable () -> Unit) {
    val darkScheme = LocalForcedDarkColorScheme.current ?: MaterialTheme.colorScheme
    MaterialExpressiveTheme(
        colorScheme = darkScheme,
        content = {
            CompositionLocalProvider(
                LocalForceDarkText provides true,
                LocalIsDarkTheme provides true,
                LocalContentColor provides darkScheme.onSurfaceVariant,
                LocalAppColors provides DarkAppColors,
                content = content,
            )
        },
        typography = typo(darkScheme, forceDark = true),
    )
}

/**
 * Gives a sheet the app theme back. Sheets follow the app theme on every platform, even when the
 * screen that opened them is forced dark ([ForceDarkContent]: Now Playing, Artist, Album, Playlist…);
 * without this they inherit the forced scheme, because a sheet keeps its caller's CompositionLocals.
 * Dialogs opened from a sheet take it too. Outside a forced-dark screen, and nested in another
 * [SheetTheme], it changes nothing.
 *
 * [com.maxrave.simpmusic.ui.component.SheetSurface] applies it to its content. A sheet that reads the
 * theme outside that content (a colour taken before the sheet opens, a full-screen sheet without a
 * SheetSurface, a dialog declared beside the sheet) wraps that part itself.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SheetTheme(content: @Composable () -> Unit) {
    val appScheme = LocalAppColorScheme.current
    if (!LocalForceDarkText.current || appScheme == null) {
        content()
        return
    }
    val appIsDark = LocalAppIsDark.current
    MaterialExpressiveTheme(
        colorScheme = appScheme,
        content = {
            CompositionLocalProvider(
                LocalForceDarkText provides false,
                LocalSheetOverDarkScreen provides true,
                LocalIsDarkTheme provides appIsDark,
                LocalContentColor provides appScheme.onSurfaceVariant,
                LocalAppColors provides if (appIsDark) DarkAppColors else LightAppColors,
                content = content,
            )
        },
        typography = typo(appScheme, forceDark = false),
    )
}

/**
 * Resolves the stored theme mode to a plain boolean.
 *
 * Pulled out of [AppTheme] so chrome living *outside* it can ask the same question — DesktopApp
 * themes the macOS system title bar before AppTheme is entered, so it has no MaterialTheme to read
 * and would otherwise need its own copy of this `when`.
 */
@Composable
fun isDarkTheme(themeMode: String): Boolean =
    when (themeMode) {
        DataStoreManager.THEME_MODE_LIGHT -> false
        DataStoreManager.THEME_MODE_SYSTEM -> isSystemInDarkTheme()
        DataStoreManager.THEME_MODE_AMOLED -> true
        else -> true
    }

package com.maxrave.simpmusic.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

// ===== Brand =====

/**
 * Reverie's violet seed for generated Material 3 colors. The default scheme
 * also receives explicit ultraviolet stereo colors in [AppTheme].
 */
val seed = Color(0xFF6550F5)

// ===== Semantic colors (not derivable from the color scheme) =====

/** Liked/favorite state (heart buttons, favorite tiles). */
val favoriteColor = Color(0xFFED91DB)

/** Currently playing lyric line. */
val lyricActiveColor = Color(0xFFED91DB)

val shimmerBackground = Color(0x7E30297D)
val shimmerLine = Color(0xFF554AA0)

// Light-theme counterparts of the shimmer tokens.
val shimmerBackgroundLight = Color(0x7EE1DEFF)
val shimmerLineLight = Color(0xFFC6BFF2)

val overlay = Color(0x32100D38)
val blackMoreOverlay = Color(0x8F100D38)

// ===== Desktop shell =====
// Spotify-style layering for the desktop window: the window itself takes the extreme, panels
// step one shade back towards the middle so they read as raised. The light panel is not here —
// it comes from colorScheme.surfaceContainer, which already sits at the right distance.

val desktopWindowDark = Color(0xFF000000)
val desktopWindowLight = Color(0xFFFFFFFF)
// Under the AMOLED theme the panels go pure black with the window, like every other page.
val desktopPanelDark: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalIsAmoled.current) Color.Black else Color(0xFF121212)

// ===== Legacy — do not add new usages =====

/**
 * Old M3 primary (lavender). Kept only for the SettingScreen storage bar,
 * which stays untouched by owner's decision.
 */
@Deprecated("Legacy storage bar color only — use MaterialTheme.colorScheme.primary in new code")
val md_theme_dark_primary = Color(0xFFB2C5FF)

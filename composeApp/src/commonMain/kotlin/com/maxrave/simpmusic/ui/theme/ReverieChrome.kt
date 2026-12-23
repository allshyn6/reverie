package com.maxrave.simpmusic.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Component-specific maerum colors. Null outside the default iOS theme. */
@Immutable
data class ReverieChrome(
    val homeHeader: Color,
    val navigation: Color,
    val navigationSelected: Color,
    val navigationText: Color,
    val navigationSelectedText: Color,
    val playerSurface: Color,
    val playerPlay: Color,
    val playerOnPlay: Color,
    val playerProgress: Color,
    val playerTrack: Color,
    val glassSelected: Color,
    val glassText: Color,
)

internal val LocalReverieChrome = staticCompositionLocalOf<ReverieChrome?> { null }

internal val DarkReverieChrome = ReverieChrome(
    homeHeader = Color(0xFF31469F),
    navigation = Color(0xFF3949B2),
    navigationSelected = Color(0xFF5843B3),
    navigationText = Color(0xFFF1F3FF),
    navigationSelectedText = Color(0xFFE4DCFF),
    playerSurface = Color(0xFF263282),
    playerPlay = Color(0xFFF69EDC),
    playerOnPlay = Color(0xFF241D5D),
    playerProgress = Color(0xFF879FEA),
    playerTrack = Color(0xFF4A4BAB),
    glassSelected = Color(0xFFE4DCFF),
    glassText = Color(0xFFF1F3FF),
)

internal val LightReverieChrome = ReverieChrome(
    homeHeader = Color(0xFFCFDAFF),
    navigation = Color(0xFFDCE5FF),
    navigationSelected = Color(0xFFE4DCFF),
    navigationText = Color(0xFF263282),
    navigationSelectedText = Color(0xFF301CD1),
    playerSurface = Color(0xFFE2D8F8),
    playerPlay = Color(0xFFCC6ACB),
    playerOnPlay = Color(0xFF030E6E),
    playerProgress = Color(0xFF495ED9),
    playerTrack = Color(0xFFCFDAFF),
    glassSelected = Color(0xFF301CD1),
    glassText = Color(0xFF241D5D),
)

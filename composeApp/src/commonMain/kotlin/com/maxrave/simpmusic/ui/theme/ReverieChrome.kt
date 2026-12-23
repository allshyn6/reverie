package com.maxrave.simpmusic.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Component-specific maerum colors. Null outside the default iOS theme. */
@Immutable
data class ReverieChrome(
    val homeHeader: Color,
    val homeBloom: Color,
    val detail: Color,
    val edge: Color,
    val sectionAccents: List<Color>,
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
    val librarySurfaces: List<Color>,
    val libraryHeader: Color,
    val searchHeader: Color,
    val searchField: Color,
)

internal val LocalReverieChrome = staticCompositionLocalOf<ReverieChrome?> { null }

internal val DarkReverieChrome = ReverieChrome(
    homeHeader = Color(0xFF31469F),
    homeBloom = Color(0xFF9A58C9),
    detail = Color(0xFFE6C9FF),
    edge = Color(0xFFB8BFFF).copy(alpha = 0.38f),
    sectionAccents = listOf(Color(0xFFB4C7FF), Color(0xFFF6B5E2), Color(0xFFD8C2FF), Color(0xFFF1F3FF)),
    navigation = Color(0xFF3949B2),
    navigationSelected = Color(0xFF6841AD),
    navigationText = Color(0xFFF1F3FF),
    navigationSelectedText = Color(0xFFE4DCFF),
    playerSurface = Color(0xFF35317F),
    playerPlay = Color(0xFFF69EDC),
    playerOnPlay = Color(0xFF241D5D),
    playerProgress = Color(0xFF879FEA),
    playerTrack = Color(0xFF4A4BAB),
    glassSelected = Color(0xFFE4DCFF),
    glassText = Color(0xFFF1F3FF),
    librarySurfaces = listOf(Color(0xFF5843A0), Color(0xFF31469F), Color(0xFF46337E), Color(0xFF343F89), Color(0xFF643B83)),
    libraryHeader = Color(0xFF3949B2),
    searchHeader = Color(0xFF5843A0),
    searchField = Color(0xFF35317F),
)

internal val LightReverieChrome = ReverieChrome(
    homeHeader = Color(0xFFCFDAFF),
    homeBloom = Color(0xFFF0A2DB),
    detail = Color(0xFF6944A2),
    edge = Color(0xFF5D58B1).copy(alpha = 0.30f),
    sectionAccents = listOf(Color(0xFF3048A5), Color(0xFF873474), Color(0xFF6740A4), Color(0xFF263282)),
    navigation = Color(0xFFDCE5FF),
    navigationSelected = Color(0xFFEAD6F7),
    navigationText = Color(0xFF263282),
    navigationSelectedText = Color(0xFF301CD1),
    playerSurface = Color(0xFFE8D9F5),
    playerPlay = Color(0xFFCC6ACB),
    playerOnPlay = Color(0xFF030E6E),
    playerProgress = Color(0xFF495ED9),
    playerTrack = Color(0xFFCFDAFF),
    glassSelected = Color(0xFF301CD1),
    glassText = Color(0xFF241D5D),
    librarySurfaces = listOf(Color(0xFFF5D9F1), Color(0xFFCFDAFF), Color(0xFFE4DCFF), Color(0xFFDCE5FF), Color(0xFFF0D4F9)),
    libraryHeader = Color(0xFFCFDAFF),
    searchHeader = Color(0xFFE4DCFF),
    searchField = Color(0xFFF9F3FF),
)

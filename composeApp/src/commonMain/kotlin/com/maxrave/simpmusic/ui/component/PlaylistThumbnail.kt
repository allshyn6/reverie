package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.background
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import com.maxrave.simpmusic.ui.theme.LocalReverieChrome
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.logger.Logger
import org.jetbrains.compose.resources.painterResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.monochrome
import kotlin.math.abs

@Composable
fun PlaylistThumbnail(
    title: String,
    modifier: Modifier = Modifier,
) {
    val reverie = LocalReverieChrome.current != null
    val gradientColors = playlistTitleGradient(title, reverie)
    Box(
        modifier = modifier
            .background(
                brush = Brush.linearGradient(
                    colors = gradientColors
                )
            ).then(if (reverie) Modifier.drawBehind { drawReverieSleeve(title) } else Modifier)
    ) {

        // Title in bottom right
        Text(
            text = title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            maxLines = if (reverie) 2 else Int.MAX_VALUE,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        )
    }
}

// Generate deterministic gradient colors from title
internal fun generateGradientFromTitle(title: String): List<Color> {
    val hash = title.hashCode()

    // Extract RGB components from hash
    val hue1 = ((hash and 0xFF) / 255f) * 360f
    val hue2 = (((hash shr 8) and 0xFF) / 255f) * 360f

    // Convert HSV to RGB for vibrant colors
    val color1 = hsvToColor(hue1, 0.7f, 0.9f)
    val color2 = hsvToColor(hue2, 0.7f, 0.85f)

    return listOf(color1, color2)
}

/**
 * Deterministic placeholder gradient colors for a playlist title — matches the
 * [PlaylistThumbnail] / [painterPlaylistThumbnail] placeholder, so a screen can tint
 * its background to match a local playlist that has no real artwork.
 */
fun playlistTitleGradient(title: String, reverie: Boolean = false): List<Color> =
    if (reverie) {
        val palettes = listOf(
            listOf(Color(0xFF030E6E), Color(0xFF31469F)),
            listOf(Color(0xFF301C91), Color(0xFF5843B3)),
            listOf(Color(0xFF4E236F), Color(0xFF853D83)),
            listOf(Color(0xFF263282), Color(0xFF4E4FAA)),
            listOf(Color(0xFF241D5D), Color(0xFF6A3A91)),
        )
        palettes[(title.hashCode() and Int.MAX_VALUE) % palettes.size]
    } else generateGradientFromTitle(title)

/** Original sleeve engravings, confined to the upper part of the generated artwork.
 * Real artwork is never altered. The title stays on the dark lower plane.
 */
private fun DrawScope.drawReverieSleeve(title: String) {
    val unit = minOf(size.width, size.height)
    if (unit <= 0f) return
    val variant = (title.hashCode() and Int.MAX_VALUE) % 4
    val ink = listOf(Color(0xFFB4C7FF), Color(0xFFF69EDC), Color(0xFFE4DCFF), Color(0xFFC372ED))[variant]
    val line = maxOf(1f, unit * 0.008f)
    val x = size.width * 0.69f
    val y = size.height * 0.29f
    when (variant) {
        0 -> {
            // Grooved record, with a label and spindle.
            for (i in 1..5) drawCircle(ink.copy(alpha = 0.42f), unit * (0.055f + i * 0.027f), Offset(x, y), style = Stroke(line))
            drawCircle(Color(0xFFF69EDC), unit * 0.068f, Offset(x, y))
            drawCircle(Color(0xFF241D5D), unit * 0.015f, Offset(x, y))
        }
        1 -> {
            // Four linked star points, like an etched constellation.
            val nodes = listOf(Offset(x - unit * 0.20f, y + unit * 0.10f), Offset(x - unit * 0.07f, y - unit * 0.12f), Offset(x + unit * 0.09f, y), Offset(x + unit * 0.18f, y - unit * 0.12f))
            nodes.zipWithNext().forEach { (a, b) -> drawLine(ink.copy(alpha = 0.65f), a, b, line) }
            nodes.forEach { a ->
                drawLine(ink, a - Offset(unit * 0.025f, 0f), a + Offset(unit * 0.025f, 0f), line)
                drawLine(ink, a - Offset(0f, unit * 0.025f), a + Offset(0f, unit * 0.025f), line)
            }
        }
        2 -> {
            // Signal meter with deliberately varied segment heights.
            listOf(2, 4, 6, 3, 5, 2).forEachIndexed { column, bars ->
                repeat(bars) { row ->
                    drawRoundRect(
                        color = if (row % 2 == 0) ink.copy(alpha = 0.75f) else Color(0xFF879FEA).copy(alpha = 0.8f),
                        topLeft = Offset(x - unit * 0.22f + column * unit * 0.065f, y + unit * 0.12f - row * unit * 0.047f),
                        size = Size(unit * 0.047f, unit * 0.031f),
                        cornerRadius = CornerRadius(line, line),
                    )
                }
            }
        }
        else -> {
            // An offset jewel with a bright engraved edge.
            for (i in 0..2) {
                val r = unit * (0.08f + i * 0.048f)
                val points = listOf(Offset(x, y - r), Offset(x + r, y), Offset(x, y + r), Offset(x - r, y), Offset(x, y - r))
                points.zipWithNext().forEach { (a, b) -> drawLine(ink.copy(alpha = 0.65f), a, b, line) }
            }
            drawCircle(Color(0xFFF4B1FC), unit * 0.028f, Offset(x, y))
        }
    }
    // Single small edge mark connects the engraving to the sleeve itself.
    drawLine(ink.copy(alpha = 0.5f), Offset(unit * 0.10f, unit * 0.10f), Offset(unit * 0.31f, unit * 0.10f), line)
}


// HSV to RGB conversion
private fun hsvToColor(hue: Float, saturation: Float, value: Float): Color {
    val h = hue / 60f
    val c = value * saturation
    val x = c * (1 - abs((h % 2) - 1))
    val m = value - c

    val (r, g, b) = when (h.toInt()) {
        0 -> Triple(c, x, 0f)
        1 -> Triple(x, c, 0f)
        2 -> Triple(0f, c, x)
        3 -> Triple(0f, x, c)
        4 -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }

    return Color(
        red = (r + m),
        green = (g + m),
        blue = (b + m),
        alpha = 1f
    )
}

private class PlaylistThumbnailPainter(
    private val size: Size,
    private val title: String,
    private val textLayoutResult: TextLayoutResult,
    private val iconPainter: Painter,
    private val reverie: Boolean,
): Painter() {
    override val intrinsicSize: Size
        get() = size

    override fun DrawScope.onDraw() {
        val colors = playlistTitleGradient(title, reverie)
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = colors
            ),
            size = size,
            cornerRadius = CornerRadius(16f, 16f),
        )
        if (reverie) drawReverieSleeve(title)
        drawText(textLayoutResult, topLeft = calculateTopLeft(
            alignment = Alignment.BottomStart,
            textSize = IntSize(
                width = textLayoutResult.size.width,
                height = textLayoutResult.size.height,
            ),
            containerSize = IntSize(
                size.width.toInt(),
                size.height.toInt(),
            ),
        ))
        if (reverie) return
        Logger.d("PlaylistThumbnailPainter", "Drawing icon $title")
        Logger.d("PlaylistThumbnailPainter", "Colors: ${colors.map { it.toArgb() }}")
        val centerX = size.width * 0.9f
        val centerY = size.height * 0.1f
        val circleRadius = size.width * 0.1f / 2

        drawCircle(
            center = Offset(centerX, centerY),
            color = Color.White,
            radius = circleRadius
        )

        translate(
            left = centerX - size.width * 0.15f / 2,
            top = centerY - size.height * 0.15f / 2,
        ) {
            with(iconPainter) {
                draw(size * 0.15f, alpha = 0.2f)
            }
        }
    }
}

private fun calculateTopLeft(
    alignment: Alignment,
    textSize: IntSize,
    containerSize: IntSize,
): Offset {
    val alignmentOffset =
        alignment.align(
            size = textSize.let { (width, height) ->
                IntSize(
                    width = width,
                    height = height,
                )
            },
            space = containerSize,
            layoutDirection = LayoutDirection.Ltr,
        )

    return Offset(
        x = alignmentOffset.x.toFloat() + 16f,
        y = alignmentOffset.y.toFloat() - 16f,
    )
}

@Composable
fun painterPlaylistThumbnail(
    title: String,
    style: TextStyle,
    sizeDp: Pair<Dp, Dp>,
): Painter {
    val reverie = LocalReverieChrome.current != null
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val textLayoutResult =
        remember(title, style, sizeDp) {
            textMeasurer.measure(
                title,
                style.copy(
                    color = Color.White,
                    textAlign = TextAlign.Start
                ),
                maxLines = 2,
                softWrap = true,
                overflow = TextOverflow.Ellipsis,
                layoutDirection = LayoutDirection.Ltr,
                constraints =
                    Constraints(
                        maxWidth = with(density) { (sizeDp.first - 32.dp).toPx().toInt() },
                        maxHeight = with(density) { (sizeDp.second - 32.dp).toPx().toInt() },
                    ),
            )
        }
    val painterRes = painterResource(Res.drawable.monochrome)
    return PlaylistThumbnailPainter(
        size = Size(
            width = with(density) { sizeDp.first.toPx() },
            height = with(density) { sizeDp.second.toPx() },
        ),
        title = title,
        textLayoutResult = textLayoutResult,
        iconPainter = painterRes,
        reverie = reverie,
    )
}
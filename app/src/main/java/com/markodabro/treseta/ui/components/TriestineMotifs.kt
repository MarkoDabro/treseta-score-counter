package com.markodabro.treseta.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.markodabro.treseta.ui.theme.CardInk
import com.markodabro.treseta.ui.theme.CardWhitePure
import com.markodabro.treseta.ui.theme.LocalTresetaPalette
import com.markodabro.treseta.ui.theme.ModianoGold
import com.markodabro.treseta.ui.theme.TriestineBlue
import com.markodabro.treseta.ui.theme.TriestineCrimson
import com.markodabro.treseta.ui.theme.TriestineOlive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Signature 12-petal Modiano Trieste Danari rosette:
 * white outer halo, split Cobalt Blue / Modiano Gold scalloped petals,
 * crimson central medallion with an 8-ray ink starburst.
 */
@Composable
fun DanariRosette(
    modifier: Modifier = Modifier,
    flipHalves: Boolean = false,
    showOuterHalo: Boolean = true,
    primaryColor: Color = LocalTresetaPalette.current.teamMiAccent,
    goldColor: Color = LocalTresetaPalette.current.goldAccent
) {
    Canvas(modifier = modifier) {
        val d = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerR = d * 0.48f
        val strokeW = (d * 0.032f).coerceAtLeast(1f)

        val leftColor = if (flipHalves) goldColor else primaryColor
        val rightColor = if (flipHalves) primaryColor else goldColor

        val innerR = if (showOuterHalo) {
            drawCircle(color = CardWhitePure, radius = outerR, center = center)
            drawCircle(
                color = CardInk,
                radius = outerR,
                center = center,
                style = Stroke(width = strokeW)
            )
            outerR * 0.80f
        } else {
            outerR
        }

        // 12 scalloped petals split along the vertical axis (6 on right, 6 on left)
        val petalCount = 12
        val stepDeg = 360f / petalCount
        val coreR = innerR * 0.36f
        val petalBaseR = coreR * 0.92f
        val petalTipR = innerR * 0.98f

        for (i in 0 until petalCount) {
            // Start at -90 deg (12 o'clock) so vertical split cleanly divides right (0..5) and left (6..11)
            val startAngleDeg = -90f + i * stepDeg
            val midAngleDeg = startAngleDeg + stepDeg * 0.5f
            val endAngleDeg = startAngleDeg + stepDeg

            val isRightSide = i < petalCount / 2
            val fillColor = if (isRightSide) rightColor else leftColor

            val startRad = startAngleDeg * PI / 180.0
            val midRad = midAngleDeg * PI / 180.0
            val endRad = endAngleDeg * PI / 180.0

            val pStart = Offset(
                center.x + (petalBaseR * cos(startRad)).toFloat(),
                center.y + (petalBaseR * sin(startRad)).toFloat()
            )
            val pTipControl1 = Offset(
                center.x + (petalTipR * 1.07f * cos(startRad + (midRad - startRad) * 0.35)).toFloat(),
                center.y + (petalTipR * 1.07f * sin(startRad + (midRad - startRad) * 0.35)).toFloat()
            )
            val pTipControl2 = Offset(
                center.x + (petalTipR * 1.07f * cos(endRad - (endRad - midRad) * 0.35)).toFloat(),
                center.y + (petalTipR * 1.07f * sin(endRad - (endRad - midRad) * 0.35)).toFloat()
            )
            val pEnd = Offset(
                center.x + (petalBaseR * cos(endRad)).toFloat(),
                center.y + (petalBaseR * sin(endRad)).toFloat()
            )

            val petalPath = Path().apply {
                moveTo(pStart.x, pStart.y)
                cubicTo(
                    pTipControl1.x, pTipControl1.y,
                    pTipControl2.x, pTipControl2.y,
                    pEnd.x, pEnd.y
                )
                close()
            }

            drawPath(path = petalPath, color = fillColor)
            drawPath(
                path = petalPath,
                color = CardInk,
                style = Stroke(width = strokeW * 0.72f, join = StrokeJoin.Round)
            )
        }

        // Crisp outer rim of petal wheel
        drawCircle(
            color = CardInk,
            radius = innerR,
            center = center,
            style = Stroke(width = strokeW * 0.9f)
        )

        // Vertical woodblock split line
        drawLine(
            color = CardInk,
            start = Offset(center.x, center.y - innerR),
            end = Offset(center.x, center.y + innerR),
            strokeWidth = strokeW * 0.85f
        )

        // Central Crimson medallion
        drawCircle(color = TriestineCrimson, radius = coreR, center = center)
        drawCircle(
            color = CardInk,
            radius = coreR,
            center = center,
            style = Stroke(width = strokeW * 0.85f)
        )

        // 8-ray ink starburst inside crimson medallion
        val rayR = coreR * 0.78f
        for (r in 0 until 8) {
            val angle = r * (PI / 4.0)
            drawLine(
                color = CardInk,
                start = center,
                end = Offset(
                    center.x + (rayR * cos(angle)).toFloat(),
                    center.y + (rayR * sin(angle)).toFloat()
                ),
                strokeWidth = (strokeW * 0.65f).coerceAtLeast(0.8f),
                cap = StrokeCap.Round
            )
        }
        drawCircle(color = CardInk, radius = coreR * 0.22f, center = center)
    }
}

/**
 * Symmetrical horizontal baroque acanthus flourish inspired by the Ace of Danari (1) borders.
 */
@Composable
fun TriestineFiligreeOrnament(
    modifier: Modifier = Modifier,
    flipVertical: Boolean = false
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val strokeW = (h * 0.065f).coerceIn(1.1f, 2.2f)

        withTransform({
            if (flipVertical) {
                scale(scaleX = 1f, scaleY = -1f, pivot = Offset(cx, h / 2f))
            }
        }) {
            // Draw left and mirrored right baroque tendrils
            listOf(-1f, 1f).forEach { dir ->
                // Outer blue S-scroll
                val blueScroll = Path().apply {
                    moveTo(cx + dir * w * 0.03f, h * 0.76f)
                    cubicTo(
                        cx + dir * w * 0.10f, h * 0.14f,
                        cx + dir * w * 0.23f, h * 0.14f,
                        cx + dir * w * 0.27f, h * 0.56f
                    )
                    cubicTo(
                        cx + dir * w * 0.29f, h * 0.82f,
                        cx + dir * w * 0.18f, h * 0.88f,
                        cx + dir * w * 0.15f, h * 0.62f
                    )
                    cubicTo(
                        cx + dir * w * 0.19f, h * 0.54f,
                        cx + dir * w * 0.22f, h * 0.44f,
                        cx + dir * w * 0.14f, h * 0.36f
                    )
                    cubicTo(
                        cx + dir * w * 0.08f, h * 0.36f,
                        cx + dir * w * 0.06f, h * 0.54f,
                        cx + dir * w * 0.03f, h * 0.76f
                    )
                    close()
                }
                drawPath(blueScroll, color = TriestineBlue)
                drawPath(
                    blueScroll,
                    color = CardInk,
                    style = Stroke(width = strokeW, join = StrokeJoin.Round)
                )

                // Outer crimson flourish wing
                val crimsonWing = Path().apply {
                    moveTo(cx + dir * w * 0.26f, h * 0.46f)
                    cubicTo(
                        cx + dir * w * 0.33f, h * 0.12f,
                        cx + dir * w * 0.44f, h * 0.20f,
                        cx + dir * w * 0.47f, h * 0.52f
                    )
                    cubicTo(
                        cx + dir * w * 0.42f, h * 0.42f,
                        cx + dir * w * 0.36f, h * 0.48f,
                        cx + dir * w * 0.37f, h * 0.68f
                    )
                    cubicTo(
                        cx + dir * w * 0.33f, h * 0.86f,
                        cx + dir * w * 0.27f, h * 0.72f,
                        cx + dir * w * 0.26f, h * 0.46f
                    )
                    close()
                }
                drawPath(crimsonWing, color = TriestineCrimson)
                drawPath(
                    crimsonWing,
                    color = CardInk,
                    style = Stroke(width = strokeW, join = StrokeJoin.Round)
                )

                // Small olive acanthus leaf tuck
                val oliveLeaf = Path().apply {
                    moveTo(cx + dir * w * 0.34f, h * 0.70f)
                    quadraticTo(
                        cx + dir * w * 0.41f, h * 0.66f,
                        cx + dir * w * 0.45f, h * 0.86f
                    )
                    quadraticTo(
                        cx + dir * w * 0.37f, h * 0.88f,
                        cx + dir * w * 0.34f, h * 0.70f
                    )
                    close()
                }
                drawPath(oliveLeaf, color = TriestineOlive)
                drawPath(
                    oliveLeaf,
                    color = CardInk,
                    style = Stroke(width = strokeW * 0.85f, join = StrokeJoin.Round)
                )
            }

            // Central golden crown diamond & side beads
            val diamond = Path().apply {
                moveTo(cx, h * 0.14f)
                lineTo(cx + w * 0.032f, h * 0.50f)
                lineTo(cx, h * 0.86f)
                lineTo(cx - w * 0.032f, h * 0.50f)
                close()
            }
            drawPath(diamond, color = ModianoGold)
            drawPath(
                diamond,
                color = CardInk,
                style = Stroke(width = strokeW, join = StrokeJoin.Round)
            )
        }
    }
}

/**
 * Circular golden seal inspired by the Ace of Danari framing a DanariRosette.
 */
@Composable
fun AceOfDanariSeal(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val d = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = d * 0.48f
            val innerR = d * 0.36f
            val ringCenterR = (outerR + innerR) / 2f
            val ringStroke = outerR - innerR
            val lineW = (d * 0.018f).coerceAtLeast(1.1f)

            // Golden ring band
            drawCircle(
                color = ModianoGold,
                radius = ringCenterR,
                center = center,
                style = Stroke(width = ringStroke)
            )
            // Outer and inner ink rings
            drawCircle(
                color = CardInk,
                radius = outerR,
                center = center,
                style = Stroke(width = lineW)
            )
            drawCircle(
                color = CardInk,
                radius = innerR,
                center = center,
                style = Stroke(width = lineW)
            )

            // Decorative dots along the golden ring
            val dotCount = 16
            val dotR = (ringStroke * 0.14f).coerceAtLeast(1.2f)
            for (i in 0 until dotCount) {
                val angle = i * (2.0 * PI / dotCount)
                val dx = center.x + (ringCenterR * cos(angle)).toFloat()
                val dy = center.y + (ringCenterR * sin(angle)).toFloat()
                drawCircle(color = CardInk, radius = dotR, center = Offset(dx, dy))
            }
        }

        DanariRosette(
            modifier = Modifier.fillMaxSize(0.64f),
            showOuterHalo = true
        )
    }
}

/**
 * Deep playing-table background with radial vignette and theme-specific felt pattern.
 */
@Composable
fun TriestineTableBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalTresetaPalette.current

    Box(
        modifier = modifier
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(palette.tableMid, palette.tableDeep)
                )
            )
            .drawBehind {
                val step = 42.dp.toPx()
                val halfStep = step / 2f
                val lineColor = Color.White.copy(alpha = 0.035f)
                val diamondColor = palette.goldAccent.copy(alpha = 0.045f)

                var x = -step
                while (x < size.width + step) {
                    drawLine(
                        color = lineColor,
                        start = Offset(x, 0f),
                        end = Offset(x + size.height, size.height),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = lineColor,
                        start = Offset(x, size.height),
                        end = Offset(x + size.height, 0f),
                        strokeWidth = 1f
                    )
                    x += step
                }

                var rowY = halfStep
                while (rowY < size.height) {
                    var colX = halfStep
                    while (colX < size.width) {
                        drawTinyDiamond(
                            center = Offset(colX, rowY),
                            radius = 2.2.dp.toPx(),
                            color = diamondColor
                        )
                        colX += step
                    }
                    rowY += step
                }
            },
        content = content
    )
}

private fun DrawScope.drawTinyDiamond(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius, center.y)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius, center.y)
        close()
    }
    drawPath(path = path, color = color)
}

/**
 * Playing-card container with crisp double outer/accent inner border
 * and optional serif corner indices (top-left and rotated 180° bottom-right).
 */
@Composable
fun TriestineCardSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    cornerIndex: String? = null,
    fillHeight: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalTresetaPalette.current

    Surface(
        modifier = modifier,
        color = palette.cardSurface,
        shape = RoundedCornerShape(cornerRadius),
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, palette.cardOuterBorder)
    ) {
        Box(
            modifier = (if (fillHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
                .drawBehind {
                    val outerInset = 5.dp.toPx()
                    val innerInset = 7.5.dp.toPx()
                    val rOuter = (cornerRadius.toPx() - outerInset).coerceAtLeast(4f)
                    val rInner = (cornerRadius.toPx() - innerInset).coerceAtLeast(3f)

                    drawRoundRect(
                        color = palette.cardOuterBorder.copy(alpha = 0.85f),
                        topLeft = Offset(outerInset, outerInset),
                        size = Size(size.width - outerInset * 2f, size.height - outerInset * 2f),
                        cornerRadius = CornerRadius(rOuter, rOuter),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                    drawRoundRect(
                        color = palette.cardInnerAccent.copy(alpha = 0.50f),
                        topLeft = Offset(innerInset, innerInset),
                        size = Size(size.width - innerInset * 2f, size.height - innerInset * 2f),
                        cornerRadius = CornerRadius(rInner, rInner),
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                }
        ) {
            if (cornerIndex != null) {
                Text(
                    text = cornerIndex,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = palette.cardInkMuted,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 11.dp, top = 8.dp)
                )
                Text(
                    text = cornerIndex,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = palette.cardInkMuted,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 11.dp, bottom = 8.dp)
                        .rotate(180f)
                )
            }

            content()
        }
    }
}

/**
 * Court-card inspired title banner with double rules and theme-matched emblems.
 */
@Composable
fun CardBannerRibbon(
    text: String,
    modifier: Modifier = Modifier,
    showRosettes: Boolean = true
) {
    val palette = LocalTresetaPalette.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (showRosettes) {
                DanariRosette(modifier = Modifier.size(22.dp), flipHalves = false)
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .width(IntrinsicSize.Max)
                    .background(palette.cardPaperWarm, RoundedCornerShape(3.dp))
                    .padding(horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalDivider(thickness = 1.5.dp, color = palette.cardOuterBorder)
                Box(
                    modifier = Modifier
                        .padding(vertical = 3.dp, horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = text,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        letterSpacing = 2.2.sp,
                        color = palette.cardInk,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
                HorizontalDivider(thickness = 1.5.dp, color = palette.cardOuterBorder)
            }

            if (showRosettes) {
                DanariRosette(modifier = Modifier.size(22.dp), flipHalves = true)
            }
        }
    }
}

/**
 * Clean circular refresh/reset arrow drawn in Compose Canvas.
 */
@Composable
fun TriestineRefreshIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.11f
        val radius = (size.minDimension - strokeWidth) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawArc(
            color = tint,
            startAngle = -45f,
            sweepAngle = 285f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        val arrowSize = size.minDimension * 0.28f
        val tipX = center.x + radius * 0.72f
        val tipY = center.y - radius * 0.72f

        val arrowPath = Path().apply {
            moveTo(tipX, tipY)
            lineTo(tipX - arrowSize, tipY)
            lineTo(tipX, tipY - arrowSize)
            close()
        }
        drawPath(path = arrowPath, color = tint)
    }
}

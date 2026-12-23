package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.drawings.RegionMath
import com.example.data.model.ColoringPage
import com.example.data.model.DetailMark
import com.example.data.model.DrawingStroke
import com.example.ui.theme.NavyInk
import com.example.ui.theme.PaperWhite

/**
 * Pure Compose renderer for closed-region vector coloring pages.
 * Fills are strictly painted inside each closed vector geometry BEFORE outlines and details,
 * guaranteeing color can NEVER leak outside the line art.
 */
@Composable
fun ColoringPagePreview(
    page: ColoringPage,
    fills: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(PaperWhite)
    ) {
        drawColoringPageContent(page = page, fills = fills)
    }
}

fun DrawScope.drawColoringPageContent(
    page: ColoringPage,
    fills: Map<String, Int>
) {
    val sx = size.width / 100f
    val sy = size.height / 100f
    val scale = minOf(sx, sy)
    val ox = (size.width - 100f * scale) / 2f
    val oy = (size.height - 100f * scale) / 2f

    // Clean white paper backdrop
    drawRect(color = PaperWhite)

    // Draw each region: solid fill inside closed path, then thick rounded dark-navy outline
    for (region in page.regions) {
        val rawPath = RegionMath.buildComposePath(region.geometry, scale, scale)
        rawPath.translate(Offset(ox, oy))

        val fillColor = fills[region.id]?.let { Color(it) }
            ?: region.defaultFillArgb?.let { Color(it) }
            ?: PaperWhite

        drawPath(path = rawPath, color = fillColor)
        drawPath(
            path = rawPath,
            color = NavyInk,
            style = Stroke(
                width = page.strokeWidth * scale * 0.58f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }

    // Draw non-fillable facial expressions / whiskers / accents cleanly on top
    for (detail in page.details) {
        when (detail) {
            is DetailMark.Dot -> {
                drawCircle(
                    color = Color(detail.colorArgb),
                    radius = detail.r * scale,
                    center = Offset(ox + detail.cx * scale, oy + detail.cy * scale)
                )
            }
            is DetailMark.Line -> {
                drawLine(
                    color = Color(detail.colorArgb),
                    start = Offset(ox + detail.x1 * scale, oy + detail.y1 * scale),
                    end = Offset(ox + detail.x2 * scale, oy + detail.y2 * scale),
                    strokeWidth = detail.width * scale * 0.55f,
                    cap = StrokeCap.Round
                )
            }
            is DetailMark.ArcSmile -> {
                drawArc(
                    color = NavyInk,
                    startAngle = detail.startAngle,
                    sweepAngle = detail.sweepAngle,
                    useCenter = false,
                    topLeft = Offset(
                        ox + (detail.cx - detail.rx) * scale,
                        oy + (detail.cy - detail.ry) * scale
                    ),
                    size = Size(detail.rx * 2f * scale, detail.ry * 2f * scale),
                    style = Stroke(
                        width = detail.width * scale * 0.55f,
                        cap = StrokeCap.Round
                    )
                )
            }
        }
    }
}

/**
 * Pure Compose renderer for smooth Free Draw strokes using quadratic Bézier smoothing.
 */
@Composable
fun FreeDrawPreview(
    strokes: List<DrawingStroke>,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(PaperWhite)
    ) {
        drawFreeDrawStrokes(strokes = strokes, activeStroke = null)
    }
}

fun DrawScope.drawFreeDrawStrokes(
    strokes: List<DrawingStroke>,
    activeStroke: DrawingStroke?
) {
    drawRect(color = PaperWhite)
    val scale = minOf(size.width, size.height) / 100f
    val ox = (size.width - 100f * scale) / 2f
    val oy = (size.height - 100f * scale) / 2f

    val all = if (activeStroke != null) strokes + activeStroke else strokes
    for (stroke in all) {
        val pts = stroke.points
        if (pts.isEmpty()) continue
        val strokeColor = if (stroke.isEraser) PaperWhite else Color(stroke.colorArgb)
        val widthPx = (stroke.strokeWidth / 10f) * scale * 1.4f

        if (pts.size == 1) {
            drawCircle(
                color = strokeColor,
                radius = widthPx / 2f,
                center = Offset(ox + pts[0].x * scale, oy + pts[0].y * scale)
            )
            continue
        }

        val path = Path().apply {
            moveTo(ox + pts[0].x * scale, oy + pts[0].y * scale)
            for (i in 1 until pts.size - 1) {
                val p0 = pts[i]
                val p1 = pts[i + 1]
                val midX = (p0.x + p1.x) / 2f
                val midY = (p0.y + p1.y) / 2f
                quadraticTo(
                    ox + p0.x * scale,
                    oy + p0.y * scale,
                    ox + midX * scale,
                    oy + midY * scale
                )
            }
            val last = pts.last()
            lineTo(ox + last.x * scale, oy + last.y * scale)
        }

        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(
                width = widthPx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

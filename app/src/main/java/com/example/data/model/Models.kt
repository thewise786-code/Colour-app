package com.example.data.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.ui.theme.*

enum class ArtworkCategory(val label: String) {
    ALL("All"),
    ANIMALS("Animals"),
    VEHICLES("Vehicles"),
    FRUIT("Fruit"),
    LETTERS("Letters"),
    NUMBERS("Numbers"),
    SHAPES("Shapes")
}

enum class DrawingMode(val id: String, val label: String) {
    TAP_FILL("tap_fill", "Tap Fill"),
    FREE_DRAW("free_draw", "Free Draw")
}

data class ColoringColor(
    val id: String,
    val name: String,
    val color: Color
) {
    val argb: Int get() = color.toArgb()
}

object CrayonPalette {
    val twelveColors: List<ColoringColor> = listOf(
        ColoringColor("red", "Red", CrayonRed),
        ColoringColor("orange", "Orange", CrayonOrange),
        ColoringColor("yellow", "Yellow", CrayonYellow),
        ColoringColor("lime", "Lime", CrayonLime),
        ColoringColor("green", "Green", CrayonGreen),
        ColoringColor("teal", "Teal", CrayonTeal),
        ColoringColor("sky", "Sky Blue", CrayonSky),
        ColoringColor("blue", "Blue", CrayonBlue),
        ColoringColor("purple", "Purple", CrayonPurple),
        ColoringColor("pink", "Pink", CrayonPink),
        ColoringColor("brown", "Brown", CrayonBrown),
        ColoringColor("charcoal", "Charcoal", CrayonCharcoal)
    )

    val eraserColor: Color = PaperWhite

    val avatarColors: List<Color> = listOf(
        CoralPrimary,
        SkyBlue,
        MintGreen,
        SunnyYellow,
        BerryPurple,
        PinkBubble
    )
}

enum class BrushSize(val label: String, val strokeWidth: Float, val previewDp: Float) {
    SMALL("Small", 10f, 10f),
    MEDIUM("Medium", 22f, 18f),
    LARGE("Large", 38f, 26f),
    JUMBO("Jumbo", 60f, 34f)
}

data class StrokePoint(val x: Float, val y: Float)

data class DrawingStroke(
    val colorArgb: Int,
    val strokeWidth: Float,
    val isEraser: Boolean = false,
    val points: List<StrokePoint>
)

/**
 * Defines a fillable closed vector region in a normalized 100x100 canvas coordinate space.
 * Hit testing runs against the closed region polygon or circle/oval geometry in reverse draw order
 * so overlapping foreground regions (like wings, spots, or windows) are selected accurately.
 */
sealed class RegionGeometry {
    data class Poly(val pts: List<Pair<Float, Float>>) : RegionGeometry()
    data class Oval(val cx: Float, val cy: Float, val rx: Float, val ry: Float) : RegionGeometry()
    data class RoundedBox(
        val left: Float,
        val top: Float,
        val right: Float,
        val bottom: Float,
        val radius: Float
    ) : RegionGeometry()
    data class SvgPath(val pathData: String, val fallbackBounds: Bounds) : RegionGeometry()
}

data class Bounds(val left: Float, val top: Float, val right: Float, val bottom: Float)

data class VectorRegion(
    val id: String,
    val geometry: RegionGeometry,
    val labelNumber: Int = 1,
    val isFillable: Boolean = true,
    val defaultFillArgb: Int? = null
)

/**
 * Non-fillable decorative detail drawn above all fillable regions (eyes, smiles, inner lines)
 * so colors can never leak over character faces or crisp linework.
 */
sealed class DetailMark {
    data class Dot(val cx: Float, val cy: Float, val r: Float, val colorArgb: Int = NavyInk.toArgb()) : DetailMark()
    data class Line(
        val x1: Float,
        val y1: Float,
        val x2: Float,
        val y2: Float,
        val width: Float = 2.2f,
        val colorArgb: Int = NavyInk.toArgb()
    ) : DetailMark()
    data class ArcSmile(
        val cx: Float,
        val cy: Float,
        val rx: Float,
        val ry: Float,
        val startAngle: Float,
        val sweepAngle: Float,
        val width: Float = 2.2f
    ) : DetailMark()
}

data class ColoringPage(
    val id: String,
    val title: String,
    val category: ArtworkCategory,
    val regions: List<VectorRegion>,
    val details: List<DetailMark> = emptyList(),
    val strokeWidth: Float = 2.4f
) {
    val fillableRegionIds: List<String>
        get() = regions.filter { it.isFillable }.map { it.id }
}

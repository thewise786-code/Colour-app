package com.example.data.drawings

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.PathParser
import com.example.data.model.Bounds
import com.example.data.model.ColoringPage
import com.example.data.model.RegionGeometry
import kotlin.math.hypot

object RegionMath {

    fun regularPolygon(
        cx: Float,
        cy: Float,
        r: Float,
        sides: Int,
        startDeg: Float = -90f
    ): List<Pair<Float, Float>> {
        return List(sides) { i ->
            val rad = Math.toRadians((startDeg + i * (360f / sides)).toDouble())
            (cx + r * kotlin.math.cos(rad).toFloat()) to (cy + r * kotlin.math.sin(rad).toFloat())
        }
    }

    fun buildComposePath(geometry: RegionGeometry, scaleX: Float, scaleY: Float): Path {
        val path = Path()
        when (geometry) {
            is RegionGeometry.Poly -> {
                if (geometry.pts.isNotEmpty()) {
                    path.moveTo(geometry.pts[0].first * scaleX, geometry.pts[0].second * scaleY)
                    for (i in 1 until geometry.pts.size) {
                        path.lineTo(geometry.pts[i].first * scaleX, geometry.pts[i].second * scaleY)
                    }
                    path.close()
                }
            }
            is RegionGeometry.Oval -> {
                path.addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = (geometry.cx - geometry.rx) * scaleX,
                        top = (geometry.cy - geometry.ry) * scaleY,
                        right = (geometry.cx + geometry.rx) * scaleX,
                        bottom = (geometry.cy + geometry.ry) * scaleY
                    )
                )
            }
            is RegionGeometry.RoundedBox -> {
                val r = geometry.radius * minOf(scaleX, scaleY)
                path.addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = geometry.left * scaleX,
                        top = geometry.top * scaleY,
                        right = geometry.right * scaleX,
                        bottom = geometry.bottom * scaleY,
                        radiusX = r,
                        radiusY = r
                    )
                )
            }
            is RegionGeometry.SvgPath -> {
                val parsed = PathParser().parsePathString(geometry.pathData).toPath()
                val matrix = androidx.compose.ui.graphics.Matrix()
                matrix.scale(scaleX, scaleY)
                parsed.transform(matrix)
                return parsed
            }
        }
        return path
    }

    fun findHitRegionId(page: ColoringPage, normX: Float, normY: Float): String? {
        // Reverse order checks topmost painted regions first (eyes, spots, wings, windows, etc.)
        for (region in page.regions.asReversed()) {
            if (!region.isFillable) continue
            if (containsNormalized(region.geometry, normX, normY)) {
                return region.id
            }
        }
        return null
    }

    private fun containsNormalized(geometry: RegionGeometry, x: Float, y: Float): Boolean {
        return when (geometry) {
            is RegionGeometry.Oval -> {
                val dx = (x - geometry.cx) / geometry.rx
                val dy = (y - geometry.cy) / geometry.ry
                (dx * dx + dy * dy) <= 1.04f
            }
            is RegionGeometry.RoundedBox -> {
                x in geometry.left..geometry.right && y in geometry.top..geometry.bottom
            }
            is RegionGeometry.Poly -> pointInPolygon(x, y, geometry.pts)
            is RegionGeometry.SvgPath -> {
                try {
                    val androidPath = androidx.core.graphics.PathParser.createPathFromPathData(geometry.pathData)
                    if (androidPath != null) {
                        val region = android.graphics.Region()
                        val clip = android.graphics.Region(0, 0, 1000, 1000)
                        val matrix = android.graphics.Matrix()
                        matrix.setScale(10f, 10f)
                        androidPath.transform(matrix)
                        region.setPath(androidPath, clip)
                        region.contains((x * 10f).toInt(), (y * 10f).toInt())
                    } else {
                        inBounds(geometry.fallbackBounds, x, y)
                    }
                } catch (_: Exception) {
                    inBounds(geometry.fallbackBounds, x, y)
                }
            }
        }
    }

    private fun inBounds(b: Bounds, x: Float, y: Float): Boolean =
        x in b.left..b.right && y in b.top..b.bottom

    private fun pointInPolygon(x: Float, y: Float, pts: List<Pair<Float, Float>>): Boolean {
        if (pts.size < 3) return false
        var inside = false
        var j = pts.size - 1
        for (i in pts.indices) {
            val xi = pts[i].first
            val yi = pts[i].second
            val xj = pts[j].first
            val yj = pts[j].second
            val intersect = ((yi > y) != (yj > y)) &&
                (x < (xj - xi) * (y - yi) / ((yj - yi).takeIf { kotlin.math.abs(it) > 1e-5f } ?: 1e-5f) + xi)
            if (intersect) inside = !inside
            j = i
        }
        return inside
    }

    /** Helpful small helper for arc-like polygons */
    fun arcPoints(
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        startDeg: Float,
        endDeg: Float,
        steps: Int = 16
    ): List<Pair<Float, Float>> {
        return List(steps + 1) { i ->
            val t = i.toFloat() / steps
            val rad = Math.toRadians((startDeg + (endDeg - startDeg) * t).toDouble())
            (cx + rx * kotlin.math.cos(rad).toFloat()) to (cy + ry * kotlin.math.sin(rad).toFloat())
        }
    }

    fun dist(x1: Float, y1: Float, x2: Float, y2: Float): Float = hypot(x2 - x1, y2 - y1)
}

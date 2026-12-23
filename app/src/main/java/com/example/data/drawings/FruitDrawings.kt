package com.example.data.drawings

import com.example.data.model.ArtworkCategory
import com.example.data.model.ColoringPage
import com.example.data.model.DetailMark
import com.example.data.model.RegionGeometry
import com.example.data.model.VectorRegion

object FruitDrawings {

    val pages: List<ColoringPage> = listOf(
        sweetApple(),
        juicyPear(),
        sunnyStrawberry()
    )

    private fun sweetApple() = ColoringPage(
        id = "sweet_apple",
        title = "Sweet Apple",
        category = ArtworkCategory.FRUIT,
        regions = listOf(
            VectorRegion("stem", RegionGeometry.RoundedBox(47f, 14f, 54f, 32f, 3f), 1),
            VectorRegion("leaf", RegionGeometry.Poly(listOf(52f to 24f, 68f to 13f, 78f to 22f, 62f to 31f)), 2),
            VectorRegion("lobe_l", RegionGeometry.Oval(39f, 56f, 23f, 27f), 3),
            VectorRegion("lobe_r", RegionGeometry.Oval(61f, 56f, 23f, 27f), 3),
            VectorRegion("shine", RegionGeometry.Oval(31f, 46f, 6f, 11f), 4),
            VectorRegion("cheek_l", RegionGeometry.Oval(37f, 62f, 4.5f, 3f), 5),
            VectorRegion("cheek_r", RegionGeometry.Oval(63f, 62f, 4.5f, 3f), 5)
        ),
        details = listOf(
            DetailMark.Dot(43f, 56f, 2.4f),
            DetailMark.Dot(57f, 56f, 2.4f),
            DetailMark.ArcSmile(50f, 61f, 6f, 3.8f, 10f, 160f)
        )
    )

    private fun juicyPear() = ColoringPage(
        id = "juicy_pear",
        title = "Juicy Pear",
        category = ArtworkCategory.FRUIT,
        regions = listOf(
            VectorRegion("stem", RegionGeometry.RoundedBox(47f, 11f, 53f, 26f, 2.5f), 1),
            VectorRegion("leaf", RegionGeometry.Poly(listOf(52f to 20f, 68f to 11f, 75f to 20f, 60f to 26f)), 2),
            VectorRegion("top_neck", RegionGeometry.Oval(50f, 40f, 16f, 18f), 3),
            VectorRegion("bottom_belly", RegionGeometry.Oval(50f, 64f, 25f, 24f), 3),
            VectorRegion("shine", RegionGeometry.Oval(35f, 60f, 5.5f, 10f), 4),
            VectorRegion("cheek_l", RegionGeometry.Oval(38f, 67f, 4f, 2.8f), 5),
            VectorRegion("cheek_r", RegionGeometry.Oval(62f, 67f, 4f, 2.8f), 5)
        ),
        details = listOf(
            DetailMark.Dot(43f, 60f, 2.4f),
            DetailMark.Dot(57f, 60f, 2.4f),
            DetailMark.ArcSmile(50f, 65f, 6f, 3.6f, 10f, 160f)
        )
    )

    private fun sunnyStrawberry() = ColoringPage(
        id = "sunny_strawberry",
        title = "Sunny Berry",
        category = ArtworkCategory.FRUIT,
        regions = listOf(
            VectorRegion("body", RegionGeometry.Poly(
                listOf(24f to 36f, 76f to 36f, 74f to 58f, 58f to 84f, 50f to 88f, 42f to 84f, 26f to 58f)
            ), 1),
            VectorRegion("stem", RegionGeometry.RoundedBox(47f, 14f, 53f, 28f, 2.5f), 2),
            VectorRegion("leaf_l", RegionGeometry.Poly(listOf(50f to 28f, 22f to 24f, 30f to 40f, 46f to 36f)), 3),
            VectorRegion("leaf_m", RegionGeometry.Poly(listOf(42f to 30f, 50f to 44f, 58f to 30f)), 3),
            VectorRegion("leaf_r", RegionGeometry.Poly(listOf(50f to 28f, 78f to 24f, 70f to 40f, 54f to 36f)), 3),
            VectorRegion("seed1", RegionGeometry.Oval(36f, 48f, 3.2f, 4.5f), 4),
            VectorRegion("seed2", RegionGeometry.Oval(64f, 48f, 3.2f, 4.5f), 4),
            VectorRegion("seed3", RegionGeometry.Oval(38f, 66f, 3.2f, 4.5f), 4),
            VectorRegion("seed4", RegionGeometry.Oval(62f, 66f, 3.2f, 4.5f), 4),
            VectorRegion("seed5", RegionGeometry.Oval(50f, 74f, 3.2f, 4.5f), 4)
        ),
        details = listOf(
            DetailMark.Dot(43f, 53f, 2.2f),
            DetailMark.Dot(57f, 53f, 2.2f),
            DetailMark.ArcSmile(50f, 57f, 5.5f, 3.2f, 10f, 160f)
        )
    )
}

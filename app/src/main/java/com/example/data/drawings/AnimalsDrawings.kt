package com.example.data.drawings

import com.example.data.model.ArtworkCategory
import com.example.data.model.ColoringPage
import com.example.data.model.DetailMark
import com.example.data.model.RegionGeometry
import com.example.data.model.VectorRegion

object AnimalsDrawings {

    val pages: List<ColoringPage> = listOf(
        happyCat(),
        smilingFish(),
        friendlyDuck(),
        sleepyBear(),
        bouncyFrog()
    )

    private fun happyCat() = ColoringPage(
        id = "happy_cat",
        title = "Happy Cat",
        category = ArtworkCategory.ANIMALS,
        regions = listOf(
            VectorRegion("tail", RegionGeometry.Poly(listOf(64f to 74f, 82f to 66f, 88f to 50f, 82f to 45f, 75f to 58f, 62f to 64f)), 1),
            VectorRegion("body", RegionGeometry.Oval(50f, 68f, 20f, 20f), 2),
            VectorRegion("belly", RegionGeometry.Oval(50f, 71f, 11f, 12f), 3),
            VectorRegion("paw_l", RegionGeometry.Oval(38f, 85f, 7f, 5.5f), 4),
            VectorRegion("paw_r", RegionGeometry.Oval(62f, 85f, 7f, 5.5f), 4),
            VectorRegion("ear_l", RegionGeometry.Poly(listOf(28f to 36f, 26f to 14f, 44f to 24f)), 5),
            VectorRegion("ear_r", RegionGeometry.Poly(listOf(72f to 36f, 74f to 14f, 56f to 24f)), 5),
            VectorRegion("ear_in_l", RegionGeometry.Poly(listOf(31f to 32f, 30f to 20f, 40f to 26f)), 6),
            VectorRegion("ear_in_r", RegionGeometry.Poly(listOf(69f to 32f, 70f to 20f, 60f to 26f)), 6),
            VectorRegion("head", RegionGeometry.Oval(50f, 40f, 22f, 18f), 2),
            VectorRegion("collar", RegionGeometry.RoundedBox(36f, 54f, 64f, 60f, 3f), 1),
            VectorRegion("bell", RegionGeometry.Oval(50f, 60f, 4.2f, 4.2f), 3)
        ),
        details = listOf(
            DetailMark.Dot(42f, 38f, 2.5f),
            DetailMark.Dot(58f, 38f, 2.5f),
            DetailMark.Dot(50f, 44f, 2.2f, 0xFFFF70A6.toInt()),
            DetailMark.ArcSmile(46.5f, 45f, 3.5f, 2.6f, 0f, 180f),
            DetailMark.ArcSmile(53.5f, 45f, 3.5f, 2.6f, 0f, 180f),
            DetailMark.Line(22f, 41f, 35f, 42f, 1.8f),
            DetailMark.Line(22f, 46f, 35f, 45f, 1.8f),
            DetailMark.Line(65f, 42f, 78f, 41f, 1.8f),
            DetailMark.Line(65f, 45f, 78f, 46f, 1.8f)
        )
    )

    private fun smilingFish() = ColoringPage(
        id = "smiling_fish",
        title = "Smiling Fish",
        category = ArtworkCategory.ANIMALS,
        regions = listOf(
            VectorRegion("tail", RegionGeometry.Poly(listOf(68f to 52f, 90f to 30f, 84f to 52f, 90f to 74f)), 1),
            VectorRegion("fin_top", RegionGeometry.Poly(listOf(34f to 36f, 48f to 16f, 62f to 34f)), 2),
            VectorRegion("fin_bot", RegionGeometry.Poly(listOf(42f to 68f, 52f to 84f, 62f to 66f)), 2),
            VectorRegion("body", RegionGeometry.Oval(46f, 52f, 28f, 20f), 3),
            VectorRegion("stripe1", RegionGeometry.RoundedBox(42f, 34f, 49f, 70f, 3f), 4),
            VectorRegion("stripe2", RegionGeometry.RoundedBox(55f, 35f, 61f, 69f, 3f), 5),
            VectorRegion("fin_side", RegionGeometry.Oval(42f, 56f, 7f, 4.5f), 1),
            VectorRegion("bubble1", RegionGeometry.Oval(14f, 34f, 5f, 5f), 6),
            VectorRegion("bubble2", RegionGeometry.Oval(22f, 22f, 4f, 4f), 6),
            VectorRegion("bubble3", RegionGeometry.Oval(12f, 20f, 3f, 3f), 6)
        ),
        details = listOf(
            DetailMark.Dot(29f, 47f, 3.0f),
            DetailMark.Dot(28.2f, 46.2f, 1.0f, 0xFFFFFFFF.toInt()),
            DetailMark.ArcSmile(27f, 54f, 6f, 3.5f, 10f, 140f)
        )
    )

    private fun friendlyDuck() = ColoringPage(
        id = "friendly_duck",
        title = "Friendly Duck",
        category = ArtworkCategory.ANIMALS,
        regions = listOf(
            VectorRegion("water", RegionGeometry.RoundedBox(8f, 74f, 92f, 89f, 7f), 1),
            VectorRegion("tail", RegionGeometry.Poly(listOf(72f to 58f, 86f to 48f, 82f to 66f)), 2),
            VectorRegion("body", RegionGeometry.Oval(54f, 64f, 26f, 17f), 3),
            VectorRegion("wing", RegionGeometry.Oval(56f, 64f, 13f, 9f), 2),
            VectorRegion("head", RegionGeometry.Oval(36f, 36f, 16f, 15f), 3),
            VectorRegion("tuft", RegionGeometry.Poly(listOf(34f to 22f, 38f to 11f, 42f to 22f)), 4),
            VectorRegion("beak", RegionGeometry.Poly(listOf(22f to 36f, 9f to 40f, 22f to 45f)), 4),
            VectorRegion("sun", RegionGeometry.Oval(80f, 22f, 9f, 9f), 3)
        ),
        details = listOf(
            DetailMark.Dot(32f, 34f, 2.4f),
            DetailMark.Dot(31.3f, 33.2f, 0.9f, 0xFFFFFFFF.toInt()),
            DetailMark.ArcSmile(34f, 42f, 3.5f, 2f, 15f, 150f),
            DetailMark.ArcSmile(24f, 82f, 7f, 2.2f, 0f, 180f),
            DetailMark.ArcSmile(50f, 82f, 8f, 2.2f, 0f, 180f),
            DetailMark.ArcSmile(76f, 82f, 7f, 2.2f, 0f, 180f)
        )
    )

    private fun sleepyBear() = ColoringPage(
        id = "sleepy_bear",
        title = "Sleepy Bear",
        category = ArtworkCategory.ANIMALS,
        regions = listOf(
            VectorRegion("ear_l", RegionGeometry.Oval(31f, 22f, 9f, 9f), 1),
            VectorRegion("ear_r", RegionGeometry.Oval(69f, 22f, 9f, 9f), 1),
            VectorRegion("ear_in_l", RegionGeometry.Oval(31f, 22f, 5f, 5f), 2),
            VectorRegion("ear_in_r", RegionGeometry.Oval(69f, 22f, 5f, 5f), 2),
            VectorRegion("arm_l", RegionGeometry.Oval(27f, 62f, 8f, 13f), 1),
            VectorRegion("arm_r", RegionGeometry.Oval(73f, 62f, 8f, 13f), 1),
            VectorRegion("body", RegionGeometry.Oval(50f, 68f, 22f, 20f), 1),
            VectorRegion("belly", RegionGeometry.Oval(50f, 70f, 13f, 13f), 3),
            VectorRegion("foot_l", RegionGeometry.Oval(36f, 86f, 9f, 6f), 2),
            VectorRegion("foot_r", RegionGeometry.Oval(64f, 86f, 9f, 6f), 2),
            VectorRegion("head", RegionGeometry.Oval(50f, 38f, 22f, 19f), 1),
            VectorRegion("snout", RegionGeometry.Oval(50f, 44f, 9f, 6.8f), 3)
        ),
        details = listOf(
            DetailMark.ArcSmile(41f, 35f, 3.6f, 2.2f, 10f, 160f),
            DetailMark.ArcSmile(59f, 35f, 3.6f, 2.2f, 10f, 160f),
            DetailMark.Dot(50f, 42f, 2.6f),
            DetailMark.Line(50f, 44.5f, 50f, 47.5f, 1.8f),
            DetailMark.ArcSmile(50f, 46.5f, 4f, 2.5f, 10f, 160f)
        )
    )

    private fun bouncyFrog() = ColoringPage(
        id = "bouncy_frog",
        title = "Bouncy Frog",
        category = ArtworkCategory.ANIMALS,
        regions = listOf(
            VectorRegion("lily", RegionGeometry.Oval(50f, 82f, 38f, 10f), 1),
            VectorRegion("leg_l", RegionGeometry.Oval(27f, 74f, 12f, 8f), 2),
            VectorRegion("leg_r", RegionGeometry.Oval(73f, 74f, 12f, 8f), 2),
            VectorRegion("body", RegionGeometry.Oval(50f, 66f, 21f, 16f), 2),
            VectorRegion("belly", RegionGeometry.Oval(50f, 69f, 13f, 10f), 3),
            VectorRegion("eye_l", RegionGeometry.Oval(36f, 28f, 10f, 10f), 2),
            VectorRegion("eye_r", RegionGeometry.Oval(64f, 28f, 10f, 10f), 2),
            VectorRegion("head", RegionGeometry.Oval(50f, 44f, 25f, 16f), 2),
            VectorRegion("cheek_l", RegionGeometry.Oval(32f, 47f, 5f, 3.5f), 4),
            VectorRegion("cheek_r", RegionGeometry.Oval(68f, 47f, 5f, 3.5f), 4)
        ),
        details = listOf(
            DetailMark.Dot(36f, 28f, 4.2f, 0xFFFFFFFF.toInt()),
            DetailMark.Dot(64f, 28f, 4.2f, 0xFFFFFFFF.toInt()),
            DetailMark.Dot(36f, 28f, 2.4f),
            DetailMark.Dot(64f, 28f, 2.4f),
            DetailMark.ArcSmile(50f, 46f, 12f, 5.5f, 10f, 160f)
        )
    )
}

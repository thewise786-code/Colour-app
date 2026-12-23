package com.example.data.drawings

import com.example.data.model.ArtworkCategory
import com.example.data.model.ColoringPage
import com.example.data.model.DetailMark
import com.example.data.model.RegionGeometry
import com.example.data.model.VectorRegion

object VehiclesDrawings {

    val pages: List<ColoringPage> = listOf(
        littleCar(),
        sailboat(),
        rocketShip(),
        toyTrain()
    )

    private fun littleCar() = ColoringPage(
        id = "little_car",
        title = "Little Car",
        category = ArtworkCategory.VEHICLES,
        regions = listOf(
            VectorRegion("roof", RegionGeometry.RoundedBox(28f, 30f, 70f, 54f, 10f), 1),
            VectorRegion("win_l", RegionGeometry.RoundedBox(33f, 35f, 48f, 49f, 4f), 2),
            VectorRegion("win_r", RegionGeometry.RoundedBox(52f, 35f, 66f, 49f, 4f), 2),
            VectorRegion("body", RegionGeometry.RoundedBox(12f, 48f, 88f, 74f, 10f), 3),
            VectorRegion("headlight", RegionGeometry.Oval(16f, 58f, 4.5f, 4.5f), 4),
            VectorRegion("taillight", RegionGeometry.Oval(84f, 58f, 4f, 4f), 5),
            VectorRegion("wheel_l", RegionGeometry.Oval(30f, 74f, 11f, 11f), 6),
            VectorRegion("hub_l", RegionGeometry.Oval(30f, 74f, 5f, 5f), 4),
            VectorRegion("wheel_r", RegionGeometry.Oval(70f, 74f, 11f, 11f), 6),
            VectorRegion("hub_r", RegionGeometry.Oval(70f, 74f, 5f, 5f), 4)
        ),
        details = listOf(
            DetailMark.Line(50f, 48f, 50f, 73f, 2f),
            DetailMark.Line(44f, 57f, 48f, 57f, 2.2f),
            DetailMark.Line(53f, 57f, 57f, 57f, 2.2f)
        )
    )

    private fun sailboat() = ColoringPage(
        id = "sailboat",
        title = "Sailboat",
        category = ArtworkCategory.VEHICLES,
        regions = listOf(
            VectorRegion("sun", RegionGeometry.Oval(80f, 20f, 10f, 10f), 1),
            VectorRegion("cloud", RegionGeometry.RoundedBox(10f, 14f, 32f, 26f, 6f), 2),
            VectorRegion("mast", RegionGeometry.RoundedBox(47f, 16f, 52f, 64f, 2f), 3),
            VectorRegion("sail_l", RegionGeometry.Poly(listOf(46f to 20f, 18f to 58f, 46f to 58f)), 4),
            VectorRegion("sail_r", RegionGeometry.Poly(listOf(53f to 24f, 78f to 58f, 53f to 58f)), 5),
            VectorRegion("hull", RegionGeometry.Poly(listOf(12f to 62f, 88f to 62f, 76f to 78f, 24f to 78f)), 6),
            VectorRegion("hull_band", RegionGeometry.Poly(listOf(18f to 69f, 82f to 69f, 78f to 74f, 22f to 74f)), 1),
            VectorRegion("water", RegionGeometry.RoundedBox(6f, 77f, 94f, 90f, 6f), 2)
        ),
        details = listOf(
            DetailMark.ArcSmile(22f, 84f, 7f, 2.2f, 0f, 180f),
            DetailMark.ArcSmile(48f, 84f, 8f, 2.2f, 0f, 180f),
            DetailMark.ArcSmile(74f, 84f, 7f, 2.2f, 0f, 180f)
        )
    )

    private fun rocketShip() = ColoringPage(
        id = "rocket_ship",
        title = "Rocket Ship",
        category = ArtworkCategory.VEHICLES,
        regions = listOf(
            VectorRegion("flame_out", RegionGeometry.Poly(listOf(38f to 72f, 50f to 93f, 62f to 72f)), 1),
            VectorRegion("flame_in", RegionGeometry.Poly(listOf(43f to 72f, 50f to 85f, 57f to 72f)), 2),
            VectorRegion("fin_l", RegionGeometry.Poly(listOf(34f to 54f, 16f to 74f, 36f to 70f)), 3),
            VectorRegion("fin_r", RegionGeometry.Poly(listOf(66f to 54f, 84f to 74f, 64f to 70f)), 3),
            VectorRegion("body", RegionGeometry.RoundedBox(34f, 28f, 66f, 72f, 10f), 4),
            VectorRegion("nose", RegionGeometry.Poly(listOf(34f to 31f, 50f to 10f, 66f to 31f)), 3),
            VectorRegion("window_rim", RegionGeometry.Oval(50f, 45f, 9.5f, 9.5f), 2),
            VectorRegion("window", RegionGeometry.Oval(50f, 45f, 6f, 6f), 5),
            VectorRegion("star_l", RegionGeometry.Poly(RegionMath.regularPolygon(18f, 28f, 6f, 5)), 2),
            VectorRegion("star_r", RegionGeometry.Poly(RegionMath.regularPolygon(83f, 32f, 5f, 5)), 2)
        ),
        details = listOf(
            DetailMark.Dot(48f, 43f, 1.4f, 0xFFFFFFFF.toInt()),
            DetailMark.Dot(22f, 50f, 1.5f),
            DetailMark.Dot(78f, 56f, 1.5f)
        )
    )

    private fun toyTrain() = ColoringPage(
        id = "toy_train",
        title = "Toy Train",
        category = ArtworkCategory.VEHICLES,
        regions = listOf(
            VectorRegion("puff1", RegionGeometry.Oval(66f, 22f, 6f, 6f), 1),
            VectorRegion("puff2", RegionGeometry.Oval(76f, 16f, 7.5f, 6.5f), 1),
            VectorRegion("stack", RegionGeometry.RoundedBox(59f, 28f, 70f, 44f, 3f), 2),
            VectorRegion("cab_roof", RegionGeometry.RoundedBox(14f, 24f, 46f, 32f, 4f), 3),
            VectorRegion("cab", RegionGeometry.RoundedBox(18f, 31f, 42f, 70f, 5f), 4),
            VectorRegion("cab_win", RegionGeometry.RoundedBox(23f, 37f, 37f, 51f, 3f), 1),
            VectorRegion("boiler", RegionGeometry.RoundedBox(42f, 43f, 80f, 70f, 6f), 5),
            VectorRegion("bumper", RegionGeometry.Poly(listOf(80f to 58f, 92f to 70f, 80f to 70f)), 3),
            VectorRegion("wheel1", RegionGeometry.Oval(30f, 73f, 10f, 10f), 6),
            VectorRegion("wheel2", RegionGeometry.Oval(53f, 75f, 8f, 8f), 6),
            VectorRegion("wheel3", RegionGeometry.Oval(72f, 75f, 8f, 8f), 6)
        ),
        details = listOf(
            DetailMark.Dot(30f, 73f, 3f, 0xFFFFFFFF.toInt()),
            DetailMark.Dot(53f, 75f, 2.5f, 0xFFFFFFFF.toInt()),
            DetailMark.Dot(72f, 75f, 2.5f, 0xFFFFFFFF.toInt()),
            DetailMark.Line(10f, 83f, 92f, 83f, 2.5f)
        )
    )
}

package com.example.data.drawings

import com.example.data.model.ArtworkCategory
import com.example.data.model.ColoringPage

object ColoringPagesRegistry {
    val allPages: List<ColoringPage> =
        AnimalsDrawings.pages +
            VehiclesDrawings.pages +
            FruitDrawings.pages +
            LettersNumbersShapesDrawings.pages

    fun getById(id: String?): ColoringPage? = allPages.firstOrNull { it.id == id }

    fun getByCategory(category: ArtworkCategory): List<ColoringPage> =
        if (category == ArtworkCategory.ALL) allPages
        else allPages.filter { it.category == category }
}

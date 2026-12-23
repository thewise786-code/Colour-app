package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Abc
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Looks3
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.SavedArtworkEntity
import com.example.data.db.TinyCrayonRepository
import com.example.data.drawings.ColoringPagesRegistry
import com.example.data.model.ArtworkCategory
import com.example.ui.components.ColoringPagePreview
import com.example.ui.components.KidIconButton
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MintGreen
import com.example.ui.theme.NavyInk
import com.example.ui.theme.OutlineSoft
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.WarmWhite

@Composable
fun GalleryScreen(
    selectedCategory: ArtworkCategory,
    latestFillByPageId: Map<String, SavedArtworkEntity>,
    onSelectCategory: (ArtworkCategory) -> Unit,
    onSelectPage: (pageId: String, existingArtworkId: String?) -> Unit,
    onBack: () -> Unit
) {
    val pages = remember(selectedCategory) {
        ColoringPagesRegistry.getByCategory(selectedCategory)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 960.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KidIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.canvas_back),
                onClick = onBack,
                testTag = "gallery_back_button"
            )
            Text(
                text = stringResource(R.string.gallery_title),
                style = MaterialTheme.typography.headlineLarge,
                color = NavyInk
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Icon-forward Category Filter Bar (min 56dp height for kids)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 960.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(ArtworkCategory.entries, key = { it.name }) { category ->
                val isSelected = category == selectedCategory
                Surface(
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("category_${category.name.lowercase()}")
                        .clip(CircleShape)
                        .clickable { onSelectCategory(category) },
                    shape = CircleShape,
                    color = if (isSelected) CoralPrimary else WarmWhite,
                    shadowElevation = if (isSelected) 4.dp else 1.dp,
                    border = BorderStroke(
                        width = 2.dp,
                        color = if (isSelected) CoralPrimary else OutlineSoft
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = categoryIcon(category),
                            contentDescription = null,
                            tint = if (isSelected) PaperWhite else NavyInk,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) PaperWhite else NavyInk
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Responsive Grid of all 20 Original Vector Coloring Pages
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 154.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 960.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(pages, key = { it.id }) { page ->
                val saved = latestFillByPageId[page.id]
                val decodedFills = remember(saved?.fillsJson) {
                    saved?.let { TinyCrayonRepository.decodeFills(it.fillsJson) } ?: emptyMap()
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("page_card_${page.id}")
                        .clip(RoundedCornerShape(28.dp))
                        .clickable { onSelectPage(page.id, saved?.id) },
                    shape = RoundedCornerShape(28.dp),
                    color = WarmWhite,
                    shadowElevation = 4.dp,
                    border = BorderStroke(
                        width = if (saved?.isCompleted == true) 3.dp else 2.dp,
                        color = if (saved?.isCompleted == true) MintGreen else OutlineSoft
                    )
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(22.dp))
                        ) {
                            ColoringPagePreview(
                                page = page,
                                fills = decodedFills,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (saved?.isCompleted == true) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MintGreen,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(28.dp)
                                        .background(PaperWhite, CircleShape)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = page.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = NavyInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun categoryIcon(category: ArtworkCategory): ImageVector = when (category) {
    ArtworkCategory.ALL -> Icons.Rounded.GridView
    ArtworkCategory.ANIMALS -> Icons.Rounded.Pets
    ArtworkCategory.VEHICLES -> Icons.Rounded.DirectionsCar
    ArtworkCategory.FRUIT -> Icons.Rounded.Eco
    ArtworkCategory.LETTERS -> Icons.Rounded.Abc
    ArtworkCategory.NUMBERS -> Icons.Rounded.Looks3
    ArtworkCategory.SHAPES -> Icons.Rounded.Star
}

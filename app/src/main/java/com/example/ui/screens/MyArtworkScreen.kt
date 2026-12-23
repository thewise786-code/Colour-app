package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.SavedArtworkEntity
import com.example.data.db.TinyCrayonRepository
import com.example.data.drawings.ColoringPagesRegistry
import com.example.data.model.DrawingMode
import com.example.ui.components.ColoringPagePreview
import com.example.ui.components.FreeDrawPreview
import com.example.ui.components.KidIconButton
import com.example.ui.components.KidPillButton
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MutedInk
import com.example.ui.theme.NavyInk
import com.example.ui.theme.OutlineSoft
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.WarmWhite

@Composable
fun MyArtworkScreen(
    artworks: List<SavedArtworkEntity>,
    onBack: () -> Unit,
    onOpenArtwork: (SavedArtworkEntity) -> Unit,
    onDeleteArtwork: (String) -> Unit,
    onStartTapFill: () -> Unit,
    onStartFreeDraw: () -> Unit
) {
    var pendingDelete by remember { mutableStateOf<SavedArtworkEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
                testTag = "artwork_back_button"
            )
            Text(
                text = stringResource(R.string.artwork_title),
                style = MaterialTheme.typography.headlineLarge,
                color = NavyInk
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (artworks.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_easel),
                    contentDescription = stringResource(R.string.cd_empty_easel),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .widthIn(max = 300.dp)
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(32.dp))
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.artwork_empty_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NavyInk
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.artwork_empty_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 340.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KidPillButton(
                        label = stringResource(R.string.artwork_start_fill),
                        icon = Icons.Rounded.FormatColorFill,
                        onClick = onStartTapFill,
                        containerColor = CoralPrimary
                    )
                    KidPillButton(
                        label = stringResource(R.string.artwork_start_draw),
                        icon = Icons.Rounded.Brush,
                        onClick = onStartFreeDraw,
                        containerColor = SkyBlue
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 960.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(artworks, key = { it.id }) { art ->
                    val isTapFill = art.mode == DrawingMode.TAP_FILL.id
                    val page = remember(art.pageId) { ColoringPagesRegistry.getById(art.pageId) }
                    val fills = remember(art.fillsJson) { TinyCrayonRepository.decodeFills(art.fillsJson) }
                    val strokes = remember(art.strokesJson) { TinyCrayonRepository.decodeStrokes(art.strokesJson) }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("saved_artwork_${art.id}")
                            .clip(RoundedCornerShape(28.dp))
                            .clickable { onOpenArtwork(art) },
                        shape = RoundedCornerShape(28.dp),
                        color = WarmWhite,
                        shadowElevation = 4.dp,
                        border = BorderStroke(2.dp, OutlineSoft)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(22.dp))
                            ) {
                                if (isTapFill && page != null) {
                                    ColoringPagePreview(page = page, fills = fills)
                                } else {
                                    FreeDrawPreview(strokes = strokes)
                                }

                                if (art.isCompleted) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MintGreen,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(26.dp)
                                            .background(PaperWhite, CircleShape)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
                                    Text(
                                        text = art.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NavyInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(
                                            if (isTapFill) R.string.artwork_tag_fill else R.string.artwork_tag_free
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isTapFill) CoralPrimary else SkyBlue
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .semantics { contentDescription = "Delete ${art.title}" }
                                        .clickable { pendingDelete = art },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        tint = CoralPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { art ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            shape = RoundedCornerShape(32.dp),
            containerColor = WarmWhite,
            title = {
                Text(
                    text = stringResource(R.string.artwork_delete_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NavyInk
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.artwork_delete_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = NavyInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = art.id
                        pendingDelete = null
                        onDeleteArtwork(id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    shape = CircleShape,
                    modifier = Modifier.height(52.dp)
                ) {
                    Text(stringResource(R.string.artwork_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }, modifier = Modifier.height(52.dp)) {
                    Text(stringResource(R.string.profiles_cancel), color = NavyInk)
                }
            }
        )
    }
}

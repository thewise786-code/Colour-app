package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.CrayonColorBar
import com.example.ui.components.KidIconButton
import com.example.ui.components.drawColoringPageContent
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MintGreen
import com.example.ui.theme.NavyInk
import com.example.ui.theme.OutlineSoft
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.WarmWhite
import com.example.ui.viewmodel.CanvasViewModel
import kotlinx.coroutines.delay

@Composable
fun TapFillCanvasScreen(
    profileId: Long,
    pageId: String,
    artworkId: String?,
    viewModel: CanvasViewModel,
    onBack: () -> Unit
) {
    LaunchedEffect(profileId, pageId, artworkId) {
        viewModel.initTapFill(profileId, pageId, artworkId)
    }

    val state by viewModel.state.collectAsStateWithLifecycle()
    var showClearDialog by remember { mutableStateOf(false) }
    var showSavedBanner by remember { mutableStateOf(false) }

    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(state.saveMessageCounter) {
        if (state.saveMessageCounter > 0) {
            showSavedBanner = true
            delay(1800)
            showSavedBanner = false
        }
    }

    LaunchedEffect(state.showCelebration) {
        if (state.showCelebration) {
            delay(3200)
            viewModel.dismissCelebration()
        }
    }

    val page = state.page
    val totalRegions = page?.fillableRegionIds?.size ?: 0
    val filledCount = page?.fillableRegionIds?.count { state.fills.containsKey(it) } ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Kid-Friendly Toolbar (all >= 64dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 920.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KidIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.canvas_back),
                onClick = {
                    viewModel.saveNow(explicitSave = false)
                    onBack()
                },
                testTag = "canvas_back_button"
            )

            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(28.dp),
                color = WarmWhite,
                border = BorderStroke(2.dp, OutlineSoft)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = state.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyInk,
                        maxLines = 1
                    )
                    if (totalRegions > 0) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (state.isCompleted) MintGreen.copy(alpha = 0.2f) else SunnyYellow.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = stringResource(R.string.canvas_progress, filledCount, totalRegions),
                                style = MaterialTheme.typography.labelMedium,
                                color = NavyInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            KidIconButton(
                icon = Icons.AutoMirrored.Rounded.Undo,
                contentDescription = stringResource(R.string.canvas_undo),
                onClick = { viewModel.undo() },
                enabled = state.canUndo,
                testTag = "undo_button"
            )
            KidIconButton(
                icon = Icons.AutoMirrored.Rounded.Redo,
                contentDescription = stringResource(R.string.canvas_redo),
                onClick = { viewModel.redo() },
                enabled = state.canRedo,
                testTag = "redo_button"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Main Drawing Sheet + Secondary Action Rail
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 920.dp),
            contentAlignment = Alignment.Center
        ) {
            val maxSide = minOf(maxWidth, maxHeight)
            Surface(
                modifier = Modifier
                    .size(maxSide)
                    .clip(RoundedCornerShape(32.dp)),
                shape = RoundedCornerShape(32.dp),
                color = PaperWhite,
                shadowElevation = 6.dp,
                border = BorderStroke(3.dp, OutlineSoft)
            ) {
                if (page != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .onSizeChanged { canvasSize = it }
                            .pointerInput(zoom, pan, canvasSize, page.id) {
                                detectTransformGestures { _, panChange, zoomChange, _ ->
                                    val newZoom = (zoom * zoomChange).coerceIn(1f, 3.2f)
                                    zoom = newZoom
                                    if (newZoom <= 1.02f) {
                                        pan = Offset.Zero
                                    } else {
                                        val maxPanX = (canvasSize.width * (newZoom - 1f)) / 2f
                                        val maxPanY = (canvasSize.height * (newZoom - 1f)) / 2f
                                        pan = Offset(
                                            x = (pan.x + panChange.x).coerceIn(-maxPanX, maxPanX),
                                            y = (pan.y + panChange.y).coerceIn(-maxPanY, maxPanY)
                                        )
                                    }
                                }
                            }
                            .pointerInput(zoom, pan, canvasSize, page.id) {
                                detectTapGestures { tapOffset ->
                                    if (canvasSize.width <= 0 || canvasSize.height <= 0) return@detectTapGestures
                                    val w = canvasSize.width.toFloat()
                                    val h = canvasSize.height.toFloat()
                                    val cx = w / 2f
                                    val cy = h / 2f
                                    // Invert graphicsLayer scale & translation around center
                                    val localX = (tapOffset.x - cx - pan.x) / zoom + cx
                                    val localY = (tapOffset.y - cy - pan.y) / zoom + cy

                                    val scale = minOf(w, h) / 100f
                                    val ox = (w - 100f * scale) / 2f
                                    val oy = (h - 100f * scale) / 2f
                                    val normX = (localX - ox) / scale
                                    val normY = (localY - oy) / scale
                                    viewModel.tapNormalizedPoint(normX, normY)
                                }
                            }
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("tap_fill_canvas")
                                .graphicsLayer {
                                    scaleX = zoom
                                    scaleY = zoom
                                    translationX = pan.x
                                    translationY = pan.y
                                }
                        ) {
                            drawColoringPageContent(page = page, fills = state.fills)
                        }
                    }
                }
            }

            // Floating celebration reward badge when all regions filled
            Box(modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp)) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.showCelebration,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(32.dp),
                        color = SunnyYellow,
                        shadowElevation = 8.dp,
                        border = BorderStroke(3.dp, PaperWhite)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NavyInk)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.canvas_yay_done),
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyInk
                            )
                        }
                    }
                }
            }

            // Saved confirmation pill
            Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = showSavedBanner,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MintGreen,
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = PaperWhite)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.canvas_saved_toast),
                                style = MaterialTheme.typography.labelLarge,
                                color = PaperWhite
                            )
                        }
                    }
                }
            }

            // Subtle reset-zoom button appears only when zoomed in
            Box(modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = zoom > 1.08f,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    KidIconButton(
                        icon = Icons.Rounded.ZoomOutMap,
                        contentDescription = stringResource(R.string.canvas_zoom_reset),
                        onClick = {
                            zoom = 1f
                            pan = Offset.Zero
                        },
                        containerColor = SunnyYellow.copy(alpha = 0.92f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom Controls Row: Clear + 12-Color Bar + Save
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 920.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KidIconButton(
                icon = Icons.Rounded.DeleteOutline,
                contentDescription = stringResource(R.string.canvas_clear),
                onClick = { showClearDialog = true },
                enabled = state.fills.isNotEmpty(),
                iconTint = CoralPrimary,
                testTag = "clear_button"
            )

            Box(modifier = Modifier.weight(1f)) {
                CrayonColorBar(
                    selectedColor = state.selectedColor,
                    isEraserSelected = state.isEraser,
                    onColorSelected = { color, index -> viewModel.selectColor(color, index) },
                    onEraserToggle = { viewModel.toggleEraser() }
                )
            }

            KidIconButton(
                icon = Icons.Rounded.Save,
                contentDescription = stringResource(R.string.canvas_save),
                onClick = { viewModel.saveNow(explicitSave = true) },
                containerColor = MintGreen,
                iconTint = PaperWhite,
                testTag = "save_button"
            )
        }
    }

    if (showClearDialog) {
        ClearConfirmDialog(
            onConfirm = {
                showClearDialog = false
                viewModel.clearCanvas()
            },
            onDismiss = { showClearDialog = false }
        )
    }
}

@Composable
fun ClearConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(32.dp),
        containerColor = WarmWhite,
        title = {
            Text(
                text = stringResource(R.string.canvas_clear_title),
                style = MaterialTheme.typography.headlineMedium,
                color = NavyInk
            )
        },
        text = {
            Text(
                text = stringResource(R.string.canvas_clear_message),
                style = MaterialTheme.typography.bodyLarge,
                color = NavyInk
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                shape = CircleShape,
                modifier = Modifier.height(52.dp).testTag("confirm_clear_button")
            ) {
                Text(
                    text = stringResource(R.string.canvas_clear_confirm),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(52.dp)
            ) {
                Text(
                    text = stringResource(R.string.canvas_clear_cancel),
                    style = MaterialTheme.typography.labelLarge,
                    color = NavyInk
                )
            }
        }
    )
}

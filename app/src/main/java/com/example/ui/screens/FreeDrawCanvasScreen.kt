package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.BrushSize
import com.example.ui.components.CrayonColorBar
import com.example.ui.components.KidIconButton
import com.example.ui.components.drawFreeDrawStrokes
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
fun FreeDrawCanvasScreen(
    profileId: Long,
    artworkId: String?,
    viewModel: CanvasViewModel,
    onBack: () -> Unit
) {
    LaunchedEffect(profileId, artworkId) {
        viewModel.initFreeDraw(profileId, artworkId)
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

    fun toNormalized(screenPos: Offset): Pair<Float, Float>? {
        if (canvasSize.width <= 0 || canvasSize.height <= 0) return null
        val w = canvasSize.width.toFloat()
        val h = canvasSize.height.toFloat()
        val cx = w / 2f
        val cy = h / 2f
        val localX = (screenPos.x - cx - pan.x) / zoom + cx
        val localY = (screenPos.y - cy - pan.y) / zoom + cy
        val scale = minOf(w, h) / 100f
        val ox = (w - 100f * scale) / 2f
        val oy = (h - 100f * scale) / 2f
        return ((localX - ox) / scale) to ((localY - oy) / scale)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Toolbar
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
                testTag = "free_draw_back_button"
            )

            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(28.dp),
                color = WarmWhite,
                border = BorderStroke(2.dp, OutlineSoft)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.canvas_free_draw_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyInk
                    )

                    // Compact Brush Size Selector inside top pill (or clean row below)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BrushSize.entries.forEach { brush ->
                            val isSelected = !state.isEraser && state.selectedBrush == brush
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .testTag("brush_${brush.name.lowercase()}")
                                    .semantics { contentDescription = "${brush.label} brush" }
                                    .clickable { viewModel.selectBrush(brush) },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size((brush.previewDp).dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) state.selectedColor.color else NavyInk.copy(alpha = 0.25f))
                                        .border(
                                            width = if (isSelected) 2.5.dp else 0.dp,
                                            color = if (isSelected) NavyInk else PaperWhite,
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }
                }
            }

            KidIconButton(
                icon = Icons.AutoMirrored.Rounded.Undo,
                contentDescription = stringResource(R.string.canvas_undo),
                onClick = { viewModel.undo() },
                enabled = state.canUndo,
                testTag = "free_undo_button"
            )
            KidIconButton(
                icon = Icons.AutoMirrored.Rounded.Redo,
                contentDescription = stringResource(R.string.canvas_redo),
                onClick = { viewModel.redo() },
                enabled = state.canRedo,
                testTag = "free_redo_button"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Smooth Blank Drawing Paper (1 finger draws, 2 fingers pinch-zoom & pan)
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { canvasSize = it }
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val firstDown = awaitFirstDown(requireUnconsumed = false)
                                var isTransforming = false
                                val startNorm = toNormalized(firstDown.position)
                                if (startNorm != null) {
                                    viewModel.startStroke(startNorm.first, startNorm.second)
                                }

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val pressedCount = event.changes.count { it.pressed }
                                    if (pressedCount == 0) {
                                        if (!isTransforming) {
                                            viewModel.finishStroke()
                                        }
                                        break
                                    }

                                    if (pressedCount >= 2) {
                                        if (!isTransforming) {
                                            isTransforming = true
                                            viewModel.cancelActiveStroke()
                                        }
                                        val zoomChange = event.calculateZoom()
                                        val panChange = event.calculatePan()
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
                                        event.changes.forEach { if (it.positionChanged()) it.consume() }
                                    } else if (!isTransforming) {
                                        val activeChange = event.changes.firstOrNull { it.pressed }
                                        if (activeChange != null) {
                                            val pt = toNormalized(activeChange.position)
                                            if (pt != null) {
                                                viewModel.appendStrokePoint(pt.first, pt.second)
                                            }
                                            activeChange.consume()
                                        }
                                    }
                                }
                            }
                        }
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("free_draw_canvas")
                            .graphicsLayer {
                                scaleX = zoom
                                scaleY = zoom
                                translationX = pan.x
                                translationY = pan.y
                            }
                    ) {
                        drawFreeDrawStrokes(
                            strokes = state.strokes,
                            activeStroke = state.activeStroke
                        )
                    }
                }
            }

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

        // Bottom controls: Clear + 12-Color Bar + Save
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
                enabled = state.strokes.isNotEmpty(),
                iconTint = CoralPrimary,
                testTag = "free_clear_button"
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
                testTag = "free_save_button"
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

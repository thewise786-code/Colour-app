package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.db.TinyCrayonRepository
import com.example.data.drawings.ColoringPagesRegistry
import com.example.data.drawings.RegionMath
import com.example.data.model.BrushSize
import com.example.data.model.ColoringColor
import com.example.data.model.ColoringPage
import com.example.data.model.CrayonPalette
import com.example.data.model.DrawingMode
import com.example.data.model.DrawingStroke
import com.example.data.model.StrokePoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class CanvasUiState(
    val artworkId: String = UUID.randomUUID().toString(),
    val profileId: Long = 1L,
    val mode: DrawingMode = DrawingMode.TAP_FILL,
    val page: ColoringPage? = null,
    val title: String = "Free Draw",
    val selectedColor: ColoringColor = CrayonPalette.twelveColors.first(),
    val selectedBrush: BrushSize = BrushSize.MEDIUM,
    val isEraser: Boolean = false,
    val fills: Map<String, Int> = emptyMap(),
    val strokes: List<DrawingStroke> = emptyList(),
    val activeStroke: DrawingStroke? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val isCompleted: Boolean = false,
    val showCelebration: Boolean = false,
    val lastSavedAt: Long? = null,
    val saveMessageCounter: Int = 0
)

class CanvasViewModel(
    private val repository: TinyCrayonRepository,
    val soundManager: SoundManager
) : ViewModel() {

    private val _state = MutableStateFlow(CanvasUiState())
    val state: StateFlow<CanvasUiState> = _state.asStateFlow()

    private val fillUndoStack = ArrayDeque<Map<String, Int>>()
    private val fillRedoStack = ArrayDeque<Map<String, Int>>()
    private val strokeUndoStack = ArrayDeque<List<DrawingStroke>>()
    private val strokeRedoStack = ArrayDeque<List<DrawingStroke>>()

    private var autosaveJob: Job? = null
    private var loadedKey: String? = null

    fun initTapFill(profileId: Long, pageId: String, existingArtworkId: String?) {
        val key = "tap:$profileId:$pageId:${existingArtworkId ?: "new"}"
        if (loadedKey == key) return
        loadedKey = key
        fillUndoStack.clear()
        fillRedoStack.clear()

        val page = ColoringPagesRegistry.getById(pageId) ?: ColoringPagesRegistry.allPages.first()
        viewModelScope.launch {
            val saved = if (!existingArtworkId.isNullOrBlank()) {
                repository.getArtworkById(existingArtworkId)
            } else {
                repository.getLatestForPage(profileId, DrawingMode.TAP_FILL.id, page.id)
            }

            val fills = saved?.let { TinyCrayonRepository.decodeFills(it.fillsJson) } ?: emptyMap()
            val done = isPageComplete(page, fills)
            _state.value = CanvasUiState(
                artworkId = saved?.id ?: UUID.randomUUID().toString(),
                profileId = profileId,
                mode = DrawingMode.TAP_FILL,
                page = page,
                title = page.title,
                fills = fills,
                isCompleted = done,
                showCelebration = false,
                lastSavedAt = saved?.updatedAt
            )
        }
    }

    fun initFreeDraw(profileId: Long, existingArtworkId: String?) {
        val key = "free:$profileId:${existingArtworkId ?: "new"}"
        if (loadedKey == key) return
        loadedKey = key
        strokeUndoStack.clear()
        strokeRedoStack.clear()

        viewModelScope.launch {
            val saved = if (!existingArtworkId.isNullOrBlank()) {
                repository.getArtworkById(existingArtworkId)
            } else null

            val strokes = saved?.let { TinyCrayonRepository.decodeStrokes(it.strokesJson) } ?: emptyList()
            _state.value = CanvasUiState(
                artworkId = saved?.id ?: UUID.randomUUID().toString(),
                profileId = profileId,
                mode = DrawingMode.FREE_DRAW,
                page = null,
                title = saved?.title ?: "Free Draw",
                strokes = strokes,
                lastSavedAt = saved?.updatedAt
            )
        }
    }

    fun selectColor(color: ColoringColor, index: Int) {
        soundManager.playColorPick(index)
        _state.update { it.copy(selectedColor = color, isEraser = false) }
    }

    fun selectBrush(brush: BrushSize) {
        soundManager.playTap()
        _state.update { it.copy(selectedBrush = brush, isEraser = false) }
    }

    fun toggleEraser() {
        soundManager.playTap()
        _state.update { it.copy(isEraser = !it.isEraser) }
    }

    fun tapNormalizedPoint(normX: Float, normY: Float) {
        val current = _state.value
        val page = current.page ?: return
        val hitId = RegionMath.findHitRegionId(page, normX, normY) ?: return

        val newColorArgb = if (current.isEraser) null else current.selectedColor.argb
        val prevColor = current.fills[hitId]
        if (prevColor == newColorArgb) return

        fillUndoStack.addLast(current.fills)
        if (fillUndoStack.size > 40) fillUndoStack.removeFirst()
        fillRedoStack.clear()

        val updated = current.fills.toMutableMap()
        if (newColorArgb == null) {
            updated.remove(hitId)
        } else {
            updated[hitId] = newColorArgb
        }

        val nowComplete = isPageComplete(page, updated)
        val celebrateNow = nowComplete && !current.isCompleted
        if (celebrateNow) soundManager.playCelebrate() else soundManager.playFillPop()

        _state.update {
            it.copy(
                fills = updated,
                canUndo = fillUndoStack.isNotEmpty(),
                canRedo = fillRedoStack.isNotEmpty(),
                isCompleted = nowComplete,
                showCelebration = celebrateNow
            )
        }
        scheduleAutosave()
    }

    fun dismissCelebration() {
        _state.update { it.copy(showCelebration = false) }
    }

    fun startStroke(normX: Float, normY: Float) {
        val current = _state.value
        val strokeWidth = if (current.isEraser) current.selectedBrush.strokeWidth * 1.45f else current.selectedBrush.strokeWidth
        val colorArgb = if (current.isEraser) 0xFFFFFFFF.toInt() else current.selectedColor.argb
        _state.update {
            it.copy(
                activeStroke = DrawingStroke(
                    colorArgb = colorArgb,
                    strokeWidth = strokeWidth,
                    isEraser = current.isEraser,
                    points = listOf(StrokePoint(normX.coerceIn(0f, 100f), normY.coerceIn(0f, 100f)))
                )
            )
        }
    }

    fun appendStrokePoint(normX: Float, normY: Float) {
        val active = _state.value.activeStroke ?: return
        val last = active.points.lastOrNull()
        val nx = normX.coerceIn(0f, 100f)
        val ny = normY.coerceIn(0f, 100f)
        if (last != null && RegionMath.dist(last.x, last.y, nx, ny) < 0.35f) return

        _state.update {
            it.copy(activeStroke = active.copy(points = active.points + StrokePoint(nx, ny)))
        }
    }

    fun finishStroke() {
        val current = _state.value
        val active = current.activeStroke ?: return
        strokeUndoStack.addLast(current.strokes)
        if (strokeUndoStack.size > 40) strokeUndoStack.removeFirst()
        strokeRedoStack.clear()

        val nextStrokes = current.strokes + active
        _state.update {
            it.copy(
                strokes = nextStrokes,
                activeStroke = null,
                canUndo = strokeUndoStack.isNotEmpty(),
                canRedo = strokeRedoStack.isNotEmpty()
            )
        }
        scheduleAutosave()
    }

    fun cancelActiveStroke() {
        _state.update { it.copy(activeStroke = null) }
    }

    fun undo() {
        val current = _state.value
        if (current.mode == DrawingMode.TAP_FILL) {
            if (fillUndoStack.isEmpty()) return
            soundManager.playUndo()
            fillRedoStack.addLast(current.fills)
            val prev = fillUndoStack.removeLast()
            val done = current.page?.let { isPageComplete(it, prev) } ?: false
            _state.update {
                it.copy(
                    fills = prev,
                    canUndo = fillUndoStack.isNotEmpty(),
                    canRedo = fillRedoStack.isNotEmpty(),
                    isCompleted = done,
                    showCelebration = false
                )
            }
        } else {
            if (strokeUndoStack.isEmpty()) return
            soundManager.playUndo()
            strokeRedoStack.addLast(current.strokes)
            val prev = strokeUndoStack.removeLast()
            _state.update {
                it.copy(
                    strokes = prev,
                    canUndo = strokeUndoStack.isNotEmpty(),
                    canRedo = strokeRedoStack.isNotEmpty()
                )
            }
        }
        scheduleAutosave()
    }

    fun redo() {
        val current = _state.value
        if (current.mode == DrawingMode.TAP_FILL) {
            if (fillRedoStack.isEmpty()) return
            soundManager.playFillPop()
            fillUndoStack.addLast(current.fills)
            val next = fillRedoStack.removeLast()
            val done = current.page?.let { isPageComplete(it, next) } ?: false
            _state.update {
                it.copy(
                    fills = next,
                    canUndo = fillUndoStack.isNotEmpty(),
                    canRedo = fillRedoStack.isNotEmpty(),
                    isCompleted = done
                )
            }
        } else {
            if (strokeRedoStack.isEmpty()) return
            soundManager.playTap()
            strokeUndoStack.addLast(current.strokes)
            val next = strokeRedoStack.removeLast()
            _state.update {
                it.copy(
                    strokes = next,
                    canUndo = strokeUndoStack.isNotEmpty(),
                    canRedo = strokeRedoStack.isNotEmpty()
                )
            }
        }
        scheduleAutosave()
    }

    fun clearCanvas() {
        val current = _state.value
        soundManager.playClear()
        if (current.mode == DrawingMode.TAP_FILL) {
            if (current.fills.isEmpty()) return
            fillUndoStack.addLast(current.fills)
            fillRedoStack.clear()
            _state.update {
                it.copy(
                    fills = emptyMap(),
                    canUndo = fillUndoStack.isNotEmpty(),
                    canRedo = false,
                    isCompleted = false,
                    showCelebration = false
                )
            }
        } else {
            if (current.strokes.isEmpty()) return
            strokeUndoStack.addLast(current.strokes)
            strokeRedoStack.clear()
            _state.update {
                it.copy(
                    strokes = emptyList(),
                    canUndo = strokeUndoStack.isNotEmpty(),
                    canRedo = false
                )
            }
        }
        scheduleAutosave()
    }

    fun saveNow(explicitSave: Boolean = true) {
        autosaveJob?.cancel()
        viewModelScope.launch {
            persistCurrent()
            if (explicitSave) {
                soundManager.playSave()
                _state.update { it.copy(saveMessageCounter = it.saveMessageCounter + 1) }
            }
        }
    }

    private fun scheduleAutosave() {
        autosaveJob?.cancel()
        autosaveJob = viewModelScope.launch {
            delay(500L)
            persistCurrent()
        }
    }

    private suspend fun persistCurrent() {
        val current = _state.value
        val hasContent = when (current.mode) {
            DrawingMode.TAP_FILL -> current.fills.isNotEmpty()
            DrawingMode.FREE_DRAW -> current.strokes.isNotEmpty()
        }
        if (!hasContent && current.lastSavedAt == null) return

        val now = System.currentTimeMillis()
        repository.saveArtwork(
            id = current.artworkId,
            profileId = current.profileId,
            mode = current.mode.id,
            pageId = current.page?.id,
            title = current.title,
            fills = current.fills,
            strokes = current.strokes,
            isCompleted = current.isCompleted
        )
        _state.update { it.copy(lastSavedAt = now) }
    }

    private fun isPageComplete(page: ColoringPage, fills: Map<String, Int>): Boolean {
        val ids = page.fillableRegionIds
        return ids.isNotEmpty() && ids.all { fills.containsKey(it) }
    }

    companion object {
        fun factory(repository: TinyCrayonRepository, soundManager: SoundManager): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CanvasViewModel(repository, soundManager) as T
                }
            }
    }
}

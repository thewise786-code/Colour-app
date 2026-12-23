package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.db.AppSettingsEntity
import com.example.data.db.ChildProfileEntity
import com.example.data.db.SavedArtworkEntity
import com.example.data.db.TinyCrayonRepository
import com.example.data.model.ArtworkCategory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
    private val repository: TinyCrayonRepository,
    val soundManager: SoundManager
) : ViewModel() {

    val profiles: StateFlow<List<ChildProfileEntity>> = repository.profiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSettingsEntity> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsEntity())

    val activeProfile: StateFlow<ChildProfileEntity?> = combine(profiles, settings) { list, cfg ->
        list.firstOrNull { it.id == cfg.activeProfileId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val savedArtworks: StateFlow<List<SavedArtworkEntity>> = activeProfile
        .flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else repository.observeArtworks(profile.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestFillByPageId: StateFlow<Map<String, SavedArtworkEntity>> = savedArtworks
        .map { list ->
            list.filter { it.mode == "tap_fill" && it.pageId != null }
                .groupBy { it.pageId!! }
                .mapValues { (_, items) -> items.maxByOrNull { it.updatedAt }!! }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val _selectedCategory = MutableStateFlow(ArtworkCategory.ALL)
    val selectedCategory: StateFlow<ArtworkCategory> = _selectedCategory.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultsExist()
        }
        viewModelScope.launch {
            settings.collect { cfg ->
                soundManager.isEnabled = cfg.soundEnabled
            }
        }
    }

    fun selectCategory(category: ArtworkCategory) {
        soundManager.playTap()
        _selectedCategory.value = category
    }

    fun selectProfile(profileId: Long) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.setActiveProfile(profileId)
        }
    }

    fun createProfile(name: String, colorArgb: Int, iconIndex: Int) {
        val clean = name.trim().take(18)
        if (clean.isEmpty()) return
        soundManager.playSave()
        viewModelScope.launch {
            val id = repository.addProfile(clean, colorArgb, iconIndex)
            repository.setActiveProfile(id)
        }
    }

    fun deleteProfile(profileId: Long) {
        soundManager.playClear()
        viewModelScope.launch {
            val currentList = profiles.value
            if (currentList.size <= 1) return@launch
            repository.deleteProfile(profileId)
            val fallback = currentList.firstOrNull { it.id != profileId }
            if (fallback != null && settings.value.activeProfileId == profileId) {
                repository.setActiveProfile(fallback.id)
            }
        }
    }

    fun toggleSound() {
        val next = !settings.value.soundEnabled
        soundManager.isEnabled = next
        if (next) soundManager.playTap()
        viewModelScope.launch {
            repository.setSoundEnabled(next)
        }
    }

    fun deleteArtwork(id: String) {
        soundManager.playClear()
        viewModelScope.launch {
            repository.deleteArtwork(id)
        }
    }

    companion object {
        fun factory(repository: TinyCrayonRepository, soundManager: SoundManager): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AppViewModel(repository, soundManager) as T
                }
            }
    }
}

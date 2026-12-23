package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "child_profiles")
data class ChildProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val avatarColorArgb: Int,
    val avatarIconIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_artworks")
data class SavedArtworkEntity(
    @PrimaryKey val id: String,
    val profileId: Long,
    val mode: String, // "tap_fill" or "free_draw"
    val pageId: String?, // null for free draw
    val title: String,
    val fillsJson: String, // JSON map of regionId -> colorArgb
    val strokesJson: String, // JSON list of DrawingStroke
    val updatedAt: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val activeProfileId: Long = 1L,
    val soundEnabled: Boolean = true,
    val difficultyHard: Boolean = false,
    val adsRemoved: Boolean = false
)

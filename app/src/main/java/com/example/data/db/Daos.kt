package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChildProfileDao {
    @Query("SELECT * FROM child_profiles ORDER BY createdAt ASC")
    fun observeAllProfiles(): Flow<List<ChildProfileEntity>>

    @Query("SELECT COUNT(*) FROM child_profiles")
    suspend fun getProfileCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ChildProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: ChildProfileEntity)

    @Query("DELETE FROM child_profiles WHERE id = :id")
    suspend fun deleteProfile(id: Long)
}

@Dao
interface SavedArtworkDao {
    @Query("SELECT * FROM saved_artworks WHERE profileId = :profileId ORDER BY updatedAt DESC")
    fun observeArtworksForProfile(profileId: Long): Flow<List<SavedArtworkEntity>>

    @Query("SELECT * FROM saved_artworks WHERE id = :id LIMIT 1")
    suspend fun getArtworkById(id: String): SavedArtworkEntity?

    @Query(
        "SELECT * FROM saved_artworks WHERE profileId = :profileId AND mode = :mode AND pageId = :pageId ORDER BY updatedAt DESC LIMIT 1"
    )
    suspend fun getLatestForPage(profileId: Long, mode: String, pageId: String): SavedArtworkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArtwork(artwork: SavedArtworkEntity)

    @Query("DELETE FROM saved_artworks WHERE id = :id")
    suspend fun deleteArtworkById(id: String)

    @Query("DELETE FROM saved_artworks WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: Long)
}

@Dao
interface AppSettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)
}

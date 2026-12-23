package com.example.data.db

import androidx.compose.ui.graphics.toArgb
import com.example.data.model.DrawingStroke
import com.example.data.model.StrokePoint
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.SkyBlue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class TinyCrayonRepository(private val db: AppDatabase) {

    private val profileDao = db.childProfileDao()
    private val artworkDao = db.savedArtworkDao()
    private val settingsDao = db.appSettingsDao()

    val profiles: Flow<List<ChildProfileEntity>> = profileDao.observeAllProfiles()

    val settings: Flow<AppSettingsEntity> = settingsDao.observeSettings().map {
        it ?: AppSettingsEntity()
    }

    fun observeArtworks(profileId: Long): Flow<List<SavedArtworkEntity>> =
        artworkDao.observeArtworksForProfile(profileId)

    suspend fun ensureDefaultsExist() {
        if (profileDao.getProfileCount() == 0) {
            val defaultId = profileDao.insertProfile(
                ChildProfileEntity(
                    name = "Mia",
                    avatarColorArgb = CoralPrimary.toArgb(),
                    avatarIconIndex = 0
                )
            )
            profileDao.insertProfile(
                ChildProfileEntity(
                    name = "Leo",
                    avatarColorArgb = SkyBlue.toArgb(),
                    avatarIconIndex = 1
                )
            )
            settingsDao.upsertSettings(
                AppSettingsEntity(activeProfileId = defaultId, soundEnabled = true)
            )
        } else if (settingsDao.getSettings() == null) {
            settingsDao.upsertSettings(AppSettingsEntity())
        }
    }

    suspend fun addProfile(name: String, avatarColorArgb: Int, avatarIconIndex: Int): Long {
        return profileDao.insertProfile(
            ChildProfileEntity(
                name = name.trim(),
                avatarColorArgb = avatarColorArgb,
                avatarIconIndex = avatarIconIndex
            )
        )
    }

    suspend fun deleteProfile(profileId: Long) {
        artworkDao.deleteAllForProfile(profileId)
        profileDao.deleteProfile(profileId)
    }

    suspend fun setActiveProfile(profileId: Long) {
        val current = settingsDao.getSettings() ?: AppSettingsEntity()
        settingsDao.upsertSettings(current.copy(activeProfileId = profileId))
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        val current = settingsDao.getSettings() ?: AppSettingsEntity()
        settingsDao.upsertSettings(current.copy(soundEnabled = enabled))
    }

    suspend fun getArtworkById(id: String): SavedArtworkEntity? = artworkDao.getArtworkById(id)

    suspend fun getLatestForPage(profileId: Long, mode: String, pageId: String): SavedArtworkEntity? =
        artworkDao.getLatestForPage(profileId, mode, pageId)

    suspend fun saveArtwork(
        id: String,
        profileId: Long,
        mode: String,
        pageId: String?,
        title: String,
        fills: Map<String, Int>,
        strokes: List<DrawingStroke>,
        isCompleted: Boolean
    ) {
        artworkDao.upsertArtwork(
            SavedArtworkEntity(
                id = id,
                profileId = profileId,
                mode = mode,
                pageId = pageId,
                title = title,
                fillsJson = encodeFills(fills),
                strokesJson = encodeStrokes(strokes),
                updatedAt = System.currentTimeMillis(),
                isCompleted = isCompleted
            )
        )
    }

    suspend fun deleteArtwork(id: String) = artworkDao.deleteArtworkById(id)

    companion object {
        fun encodeFills(fills: Map<String, Int>): String {
            val obj = JSONObject()
            for ((key, value) in fills) {
                obj.put(key, value)
            }
            return obj.toString()
        }

        fun decodeFills(json: String): Map<String, Int> {
            if (json.isBlank()) return emptyMap()
            return try {
                val obj = JSONObject(json)
                val map = mutableMapOf<String, Int>()
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    map[k] = obj.getInt(k)
                }
                map
            } catch (_: Exception) {
                emptyMap()
            }
        }

        fun encodeStrokes(strokes: List<DrawingStroke>): String {
            val arr = JSONArray()
            for (s in strokes) {
                val obj = JSONObject()
                obj.put("c", s.colorArgb)
                obj.put("w", s.strokeWidth.toDouble())
                obj.put("e", s.isEraser)
                val pts = JSONArray()
                for (p in s.points) {
                    pts.put(p.x.toDouble())
                    pts.put(p.y.toDouble())
                }
                obj.put("p", pts)
                arr.put(obj)
            }
            return arr.toString()
        }

        fun decodeStrokes(json: String): List<DrawingStroke> {
            if (json.isBlank()) return emptyList()
            return try {
                val arr = JSONArray(json)
                val list = mutableListOf<DrawingStroke>()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val ptsArr = obj.getJSONArray("p")
                    val pts = mutableListOf<StrokePoint>()
                    var j = 0
                    while (j + 1 < ptsArr.length()) {
                        pts.add(
                            StrokePoint(
                                ptsArr.getDouble(j).toFloat(),
                                ptsArr.getDouble(j + 1).toFloat()
                            )
                        )
                        j += 2
                    }
                    if (pts.isNotEmpty()) {
                        list.add(
                            DrawingStroke(
                                colorArgb = obj.getInt("c"),
                                strokeWidth = obj.getDouble("w").toFloat(),
                                isEraser = obj.optBoolean("e", false),
                                points = pts
                            )
                        )
                    }
                }
                list
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}

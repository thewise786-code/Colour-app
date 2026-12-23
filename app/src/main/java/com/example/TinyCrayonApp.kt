package com.example

import android.app.Application
import com.example.audio.SoundManager
import com.example.data.db.AppDatabase
import com.example.data.db.TinyCrayonRepository

class TinyCrayonApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: TinyCrayonRepository by lazy { TinyCrayonRepository(database) }
    val soundManager: SoundManager by lazy { SoundManager() }
}

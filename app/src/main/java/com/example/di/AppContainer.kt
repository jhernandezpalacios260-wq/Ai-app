package com.example.di

import android.content.Context
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.LunaDatabase
import com.example.data.local.LunaRepository
import com.example.data.local.SettingsRepository

class AppContainer(context: Context) {
    private val database: LunaDatabase = LunaDatabase.getInstance(context)
    val lunaRepository: LunaRepository = LunaRepository(database.creationDao())
    val settingsRepository: SettingsRepository = SettingsRepository(context)
    val aiRepository: AiRepository = PlaceholderAiRepository()
}

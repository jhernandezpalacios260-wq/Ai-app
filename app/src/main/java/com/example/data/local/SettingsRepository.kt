package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AspectRatioOption
import com.example.data.model.StudioSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(name = "luna_studio_prefs")

class SettingsRepository(private val context: Context) {
    private object Keys {
        val DEFAULT_ASPECT = stringPreferencesKey("default_aspect_ratio")
        val EXPORT_QUALITY = stringPreferencesKey("export_quality")
        val ADD_WATERMARK = booleanPreferencesKey("add_watermark")
        val AUTO_SAVE = booleanPreferencesKey("auto_save_gallery")
        val HYPER_OS_TURBO = booleanPreferencesKey("hyperos_turbo")
    }

    val settingsFlow: Flow<StudioSettings> = context.studioDataStore.data.map { prefs ->
        val aspectId = prefs[Keys.DEFAULT_ASPECT] ?: AspectRatioOption.PORTRAIT_9_16.id
        val aspect = AspectRatioOption.entries.firstOrNull { it.id == aspectId }
            ?: AspectRatioOption.PORTRAIT_9_16
        StudioSettings(
            defaultAspectRatio = aspect,
            exportQuality = prefs[Keys.EXPORT_QUALITY] ?: "4K UHD",
            addWatermark = prefs[Keys.ADD_WATERMARK] ?: true,
            autoSaveToGallery = prefs[Keys.AUTO_SAVE] ?: true,
            hyperOsTurboEnabled = prefs[Keys.HYPER_OS_TURBO] ?: true
        )
    }

    suspend fun setDefaultAspectRatio(aspect: AspectRatioOption) {
        context.studioDataStore.edit { it[Keys.DEFAULT_ASPECT] = aspect.id }
    }

    suspend fun setExportQuality(quality: String) {
        context.studioDataStore.edit { it[Keys.EXPORT_QUALITY] = quality }
    }

    suspend fun setAddWatermark(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.ADD_WATERMARK] = enabled }
    }

    suspend fun setAutoSaveToGallery(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.AUTO_SAVE] = enabled }
    }

    suspend fun setHyperOsTurbo(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.HYPER_OS_TURBO] = enabled }
    }
}

package com.ludooffline.app.data
import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.ludooffline.app.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.ds by preferencesDataStore("ludo_offline")
class Stores(private val context: Context) {
    private object K {
        val SFX = booleanPreferencesKey("sfx"); val MUSIC = booleanPreferencesKey("music")
        val VOL = floatPreferencesKey("volume"); val VIB = booleanPreferencesKey("vibration")
        val SAVE = stringPreferencesKey("save_json")
    }
    val settings: Flow<AppSettings> = context.ds.data.map { p ->
        AppSettings(p[K.SFX] ?: true, p[K.MUSIC] ?: true, p[K.VOL] ?: 0.8f, p[K.VIB] ?: true) }
    suspend fun setSettings(s: AppSettings) { context.ds.edit { p ->
        p[K.SFX] = s.sfxOn; p[K.MUSIC] = s.musicOn; p[K.VOL] = s.volume; p[K.VIB] = s.vibrationOn } }
    suspend fun saveGame(json: String?) { context.ds.edit { p -> if (json == null) p.remove(K.SAVE) else p[K.SAVE] = json } }
    suspend fun loadSave(): String? = context.ds.data.first()[K.SAVE]
    fun saveFlow(): Flow<String?> = context.ds.data.map { it[K.SAVE] }
}

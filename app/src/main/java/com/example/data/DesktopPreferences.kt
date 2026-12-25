package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.desktopDataStore by preferencesDataStore(name = "pados_desktop_prefs")

data class StoredDesktopPrefs(
    val wallpaperId: String = WallpaperOption.SEQUOIA.id,
    val darkMode: Boolean = true,
    val showWidgets: Boolean = true,
    val dockMagnification: Boolean = true,
    val showDesktopLabels: Boolean = true,
    val notesContent: String = DEFAULT_WELCOME_NOTE,
)

const val DEFAULT_WELCOME_NOTE =
    "Welcome to PadOS Desktop\n\n" +
        "Quick tips for tablet & keyboard:\n" +
        "• Drag any window title bar to reposition it.\n" +
        "• Drag the bottom-right corner grip to resize.\n" +
        "• Use the red, yellow, and green controls to close, minimize, or maximize.\n" +
        "• Use Window → Snap menu to arrange windows side by side.\n" +
        "• Long-press any Dock icon to open the context menu or launch the native Android app."

class DesktopPreferences(private val context: Context) {
    private object Keys {
        val WALLPAPER = stringPreferencesKey("wallpaper_id")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val SHOW_WIDGETS = booleanPreferencesKey("show_widgets")
        val DOCK_MAG = booleanPreferencesKey("dock_magnification")
        val SHOW_LABELS = booleanPreferencesKey("show_desktop_labels")
        val NOTES = stringPreferencesKey("notes_content")
    }

    val prefsFlow: Flow<StoredDesktopPrefs> = context.desktopDataStore.data.map { prefs ->
        StoredDesktopPrefs(
            wallpaperId = prefs[Keys.WALLPAPER] ?: WallpaperOption.SEQUOIA.id,
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            showWidgets = prefs[Keys.SHOW_WIDGETS] ?: true,
            dockMagnification = prefs[Keys.DOCK_MAG] ?: true,
            showDesktopLabels = prefs[Keys.SHOW_LABELS] ?: true,
            notesContent = prefs[Keys.NOTES] ?: DEFAULT_WELCOME_NOTE,
        )
    }

    suspend fun setWallpaper(id: String) {
        context.desktopDataStore.edit { it[Keys.WALLPAPER] = id }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.desktopDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setShowWidgets(enabled: Boolean) {
        context.desktopDataStore.edit { it[Keys.SHOW_WIDGETS] = enabled }
    }

    suspend fun setDockMagnification(enabled: Boolean) {
        context.desktopDataStore.edit { it[Keys.DOCK_MAG] = enabled }
    }

    suspend fun setShowDesktopLabels(enabled: Boolean) {
        context.desktopDataStore.edit { it[Keys.SHOW_LABELS] = enabled }
    }

    suspend fun saveNotes(content: String) {
        context.desktopDataStore.edit { it[Keys.NOTES] = content }
    }
}

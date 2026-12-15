package com.example.myspotify

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

data class AppPalette(
    val id: String, val name: String, val dark: Boolean,
    val bg: Color, val surface: Color, val accent: Color, val text: Color
)

// Добавляйте свои темы сюда
val Palettes = listOf(
    AppPalette("green", "Классика", true, Color(0xFF121212), Color(0xFF1E1E1E), Color(0xFF1DB954), Color.White),
    AppPalette("midnight", "Полночь", true, Color(0xFF0B1020), Color(0xFF161D36), Color(0xFF7C9CFF), Color(0xFFE8ECFF)),
    AppPalette("sunset", "Закат", true, Color(0xFF1C0F14), Color(0xFF2B1720), Color(0xFFFF7A59), Color(0xFFFFEDE6)),
    AppPalette("light", "Светлая", false, Color(0xFFF6F6F6), Color.White, Color(0xFF1DB954), Color(0xFF111111)),
)

class ThemeStore(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("theme", Context.MODE_PRIVATE)
    fun load(): AppPalette = Palettes.firstOrNull { it.id == prefs.getString("id", "green") } ?: Palettes[0]
    fun save(p: AppPalette) = prefs.edit().putString("id", p.id).apply()
}

@Composable
fun AppTheme(p: AppPalette, content: @Composable () -> Unit) {
    val scheme = if (p.dark)
        darkColorScheme(primary = p.accent, background = p.bg, surface = p.surface, onBackground = p.text, onSurface = p.text)
    else
        lightColorScheme(primary = p.accent, background = p.bg, surface = p.surface, onBackground = p.text, onSurface = p.text)
    MaterialTheme(colorScheme = scheme, content = content)
}

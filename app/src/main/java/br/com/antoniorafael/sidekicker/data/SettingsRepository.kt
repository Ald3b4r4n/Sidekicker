package br.com.antoniorafael.sidekicker.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Side { LEFT, RIGHT }

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Como os favoritos aparecem: A–Z (padrão) ou na ordem definida pelo usuário. */
enum class FavoritesSort { ALPHABETICAL, CUSTOM }

/** Força da vibração ao abrir a sidebar: duração (ms) e amplitude (1..255). */
enum class VibrationStrength(val durationMs: Long, val amplitude: Int) {
    LIGHT(20, 150),
    MEDIUM(35, 210),
    STRONG(55, 255),
}

/** Todas as preferências do usuário. Valores padrão = primeira execução. */
data class SidebarSettings(
    val enabled: Boolean = false,
    val side: Side = Side.RIGHT,
    /** Posição vertical da alça, 0 = topo, 1 = base. */
    val handlePosition: Float = 0.35f,
    val handleHeightDp: Int = 140,
    /** Largura da área de toque da alça. */
    val handleWidthDp: Int = 16,
    val handleOpacity: Float = 0.75f,
    val accent: Long = AccentPalette.first(),
    val columns: Int = 4,
    val showLabels: Boolean = true,
    val openOnTap: Boolean = true,
    val haptics: Boolean = true,
    val vibrationStrength: VibrationStrength = VibrationStrength.MEDIUM,
    val hideInLandscape: Boolean = false,
    /** Oculta a alça enquanto o app em uso esconde a barra de status (jogos, vídeos). */
    val hideInFullscreen: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    /** Chaves de [AppEntry.key] na ordem escolhida pelo usuário. */
    val favorites: List<String> = emptyList(),
    val favoritesSort: FavoritesSort = FavoritesSort.ALPHABETICAL,
)

/** Cores prontas da alça e do painel (o seletor de espectro permite qualquer outra). */
val AccentPalette: List<Long> = listOf(
    0xFF7C5CFF, // violeta (marca)
    0xFF6366F1, // índigo
    0xFF3B82F6, // azul
    0xFF0EA5E9, // céu
    0xFF22D3EE, // ciano
    0xFF14B8A6, // turquesa
    0xFF10B981, // esmeralda
    0xFF22C55E, // verde
    0xFF84CC16, // lima
    0xFFEAB308, // amarelo
    0xFFF59E0B, // âmbar
    0xFFF97316, // laranja
    0xFFEF4444, // vermelho
    0xFFF43F5E, // rosa
    0xFFEC4899, // pink
    0xFFD946EF, // fúcsia
    0xFFA855F7, // roxo
    0xFF8B5E3C, // marrom
    0xFF64748B, // ardósia
    0xFFE2E8F0, // gelo
    0xFFFFFFFF, // branco
    0xFF111827, // grafite
)

/** Favoritos na ordem de exibição: A–Z (ignorando acentos) ou a ordem manual do usuário. */
fun SidebarSettings.orderedFavorites(byKey: Map<String, AppEntry>): List<AppEntry> {
    val list = favorites.mapNotNull { byKey[it] }
    if (favoritesSort == FavoritesSort.CUSTOM) return list
    val collator = java.text.Collator.getInstance().apply { strength = java.text.Collator.PRIMARY }
    return list.sortedWith { a, b -> collator.compare(a.label, b.label) }
}

private val Context.dataStore by preferencesDataStore(name = "sidekicker_settings")

class SettingsRepository(private val context: Context, scope: CoroutineScope) {

    private object Keys {
        val enabled = booleanPreferencesKey("enabled")
        val side = stringPreferencesKey("side")
        val handlePosition = floatPreferencesKey("handle_position")
        val handleHeight = intPreferencesKey("handle_height")
        val handleWidth = intPreferencesKey("handle_width")
        val handleOpacity = floatPreferencesKey("handle_opacity")
        val accent = stringPreferencesKey("accent")
        val columns = intPreferencesKey("columns")
        val showLabels = booleanPreferencesKey("show_labels")
        val openOnTap = booleanPreferencesKey("open_on_tap")
        val haptics = booleanPreferencesKey("haptics")
        val vibrationStrength = stringPreferencesKey("vibration_strength")
        val hideInLandscape = booleanPreferencesKey("hide_in_landscape")
        val hideInFullscreen = booleanPreferencesKey("hide_in_fullscreen")
        val themeMode = stringPreferencesKey("theme_mode")
        val dynamicColor = booleanPreferencesKey("dynamic_color")
        val favorites = stringPreferencesKey("favorites")
        val favoritesSort = stringPreferencesKey("favorites_sort")
    }

    /**
     * Só emite valores já lidos do disco. Use este fluxo para decidir ligar/desligar a sidebar:
     * [settings] começa com os padrões (enabled = false) até o DataStore carregar.
     */
    val persisted: Flow<SidebarSettings> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map(::read)

    val settings: StateFlow<SidebarSettings> = persisted
        .stateIn(scope, SharingStarted.Eagerly, SidebarSettings())

    suspend fun update(transform: (SidebarSettings) -> SidebarSettings) {
        context.dataStore.edit { prefs -> write(prefs, transform(read(prefs))) }
    }

    fun updateAsync(scope: CoroutineScope, transform: (SidebarSettings) -> SidebarSettings) {
        scope.launch { update(transform) }
    }

    suspend fun toggleFavorite(key: String) = update { s ->
        val favs = s.favorites
        s.copy(favorites = if (key in favs) favs - key else favs + key)
    }

    suspend fun moveFavorite(key: String, delta: Int) = update { s ->
        val list = s.favorites.toMutableList()
        val from = list.indexOf(key)
        val to = (from + delta).coerceIn(0, list.lastIndex)
        if (from < 0 || from == to) return@update s
        list.add(to, list.removeAt(from))
        s.copy(favorites = list)
    }

    private fun read(p: Preferences): SidebarSettings {
        val d = SidebarSettings()
        return SidebarSettings(
            enabled = p[Keys.enabled] ?: d.enabled,
            side = p[Keys.side]?.let { runCatching { Side.valueOf(it) }.getOrNull() } ?: d.side,
            handlePosition = p[Keys.handlePosition] ?: d.handlePosition,
            handleHeightDp = p[Keys.handleHeight] ?: d.handleHeightDp,
            handleWidthDp = p[Keys.handleWidth] ?: d.handleWidthDp,
            handleOpacity = p[Keys.handleOpacity] ?: d.handleOpacity,
            accent = p[Keys.accent]?.toLongOrNull() ?: d.accent,
            columns = p[Keys.columns] ?: d.columns,
            showLabels = p[Keys.showLabels] ?: d.showLabels,
            openOnTap = p[Keys.openOnTap] ?: d.openOnTap,
            haptics = p[Keys.haptics] ?: d.haptics,
            vibrationStrength = p[Keys.vibrationStrength]?.let { runCatching { VibrationStrength.valueOf(it) }.getOrNull() }
                ?: d.vibrationStrength,
            hideInLandscape = p[Keys.hideInLandscape] ?: d.hideInLandscape,
            hideInFullscreen = p[Keys.hideInFullscreen] ?: d.hideInFullscreen,
            themeMode = p[Keys.themeMode]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: d.themeMode,
            dynamicColor = p[Keys.dynamicColor] ?: d.dynamicColor,
            favorites = p[Keys.favorites]?.split('\n')?.filter { it.isNotBlank() } ?: d.favorites,
            favoritesSort = p[Keys.favoritesSort]?.let { runCatching { FavoritesSort.valueOf(it) }.getOrNull() }
                ?: d.favoritesSort,
        )
    }

    private fun write(p: androidx.datastore.preferences.core.MutablePreferences, s: SidebarSettings) {
        p[Keys.enabled] = s.enabled
        p[Keys.side] = s.side.name
        p[Keys.handlePosition] = s.handlePosition.coerceIn(0f, 1f)
        p[Keys.handleHeight] = s.handleHeightDp
        p[Keys.handleWidth] = s.handleWidthDp
        p[Keys.handleOpacity] = s.handleOpacity.coerceIn(0f, 1f)
        p[Keys.accent] = s.accent.toString()
        p[Keys.columns] = s.columns.coerceIn(3, 6)
        p[Keys.showLabels] = s.showLabels
        p[Keys.openOnTap] = s.openOnTap
        p[Keys.haptics] = s.haptics
        p[Keys.vibrationStrength] = s.vibrationStrength.name
        p[Keys.hideInLandscape] = s.hideInLandscape
        p[Keys.hideInFullscreen] = s.hideInFullscreen
        p[Keys.themeMode] = s.themeMode.name
        p[Keys.dynamicColor] = s.dynamicColor
        p[Keys.favorites] = s.favorites.joinToString("\n")
        p[Keys.favoritesSort] = s.favoritesSort.name
    }
}

package br.com.antoniorafael.sidekicker.data

import android.content.Context
import androidx.annotation.StringRes
import androidx.core.content.edit
import br.com.antoniorafael.sidekicker.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** O que aconteceu com a sidebar. Os nomes são gravados no aparelho: não renomeie. */
enum class SidebarEvent(@param:StringRes val label: Int) {
    STARTED(R.string.event_started),
    RESTARTED_BY_SYSTEM(R.string.event_restarted),
    RESTARTED_AFTER_BOOT(R.string.event_restarted_boot),
    RESTARTED_BY_WATCHDOG(R.string.event_restarted_watchdog),
    START_BLOCKED(R.string.event_start_blocked),
    STOPPED_BY_USER(R.string.event_stopped_user),
    STOPPED_BY_SYSTEM(R.string.event_stopped_system),
    STOPPED_NO_PERMISSION(R.string.event_stopped_permission),
    PERMISSION_MISSING(R.string.event_permission_missing),
    REMOVED_FROM_RECENTS(R.string.event_removed_recents),
    WINDOW_ERROR(R.string.event_window_error),
    PANEL_STUCK(R.string.event_panel_stuck),
    HIDDEN_FULLSCREEN(R.string.event_hidden_fullscreen),
    SHOWN_FULLSCREEN(R.string.event_shown_fullscreen),
    ;

    val isFullscreen get() = this == HIDDEN_FULLSCREEN || this == SHOWN_FULLSCREEN
}

data class SidebarLogEntry(val timestamp: Long, val event: SidebarEvent)

/**
 * Diário da sidebar, só no aparelho. Complementa [ExitHistory], que enxerga apenas a morte do
 * processo: a alça também pode sumir com o app vivo (serviço parado, tela cheia, permissão).
 */
class SidebarLog(context: Context) {
    private val prefs = context.getSharedPreferences("sidebar_log", Context.MODE_PRIVATE)
    private val _entries = MutableStateFlow(load())

    /** Do mais recente para o mais antigo. */
    val entries: StateFlow<List<SidebarLogEntry>> = _entries

    @Synchronized
    fun add(event: SidebarEvent) {
        // A tentativa se repete a cada 15 minutos: registra só a primeira da sequência.
        if (event == SidebarEvent.START_BLOCKED && _entries.value.firstOrNull()?.event == event) return
        val all = listOf(SidebarLogEntry(System.currentTimeMillis(), event)) + _entries.value
        // Tela cheia é frequente: tem limite próprio para não empurrar as paradas para fora da lista.
        val (fullscreen, others) = all.partition { it.event.isFullscreen }
        val kept = (fullscreen.take(MAX_FULLSCREEN) + others.take(MAX_OTHERS)).sortedByDescending { it.timestamp }
        _entries.value = kept
        prefs.edit { putString(KEY, kept.joinToString("\n") { "${it.timestamp}|${it.event.name}" }) }
    }

    private fun load(): List<SidebarLogEntry> =
        prefs.getString(KEY, null).orEmpty().lineSequence().mapNotNull { line ->
            val time = line.substringBefore('|').toLongOrNull() ?: return@mapNotNull null
            val event = SidebarEvent.entries.find { it.name == line.substringAfter('|') } ?: return@mapNotNull null
            SidebarLogEntry(time, event)
        }.toList()

    /** Resumo para a tela; o relatório enviado leva a lista inteira. */
    fun summary(all: List<SidebarLogEntry>): List<SidebarLogEntry> {
        val (fullscreen, others) = all.partition { it.event.isFullscreen }
        return (fullscreen.take(4) + others.take(8)).sortedByDescending { it.timestamp }
    }

    private companion object {
        const val KEY = "entries"
        const val MAX_FULLSCREEN = 40
        const val MAX_OTHERS = 80
    }
}

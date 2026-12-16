package br.com.antoniorafael.sidekicker.overlay

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import br.com.antoniorafael.sidekicker.sidekicker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Religa a sidebar quando o sistema mata o processo e ignora o START_STICKY (visto no HyperOS).
 * O alarme fica com o Android, então sobrevive à morte do app. Não acorda o aparelho: com a tela
 * apagada, dispara só quando ele acordar por outro motivo.
 */
class SidebarWatchdog : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (SidebarService.running.value) return
        val app = context.sidekicker
        val pending = goAsync()
        app.appScope.launch {
            try {
                when (withTimeoutOrNull(5000) { app.settings.persisted.first().enabled }) {
                    true -> SidebarService.start(app, SidebarService.ACTION_WATCHDOG)
                    false -> cancel(app)
                    null -> Unit
                }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        fun schedule(context: Context) {
            val interval = AlarmManager.INTERVAL_FIFTEEN_MINUTES
            context.getSystemService(AlarmManager::class.java).setInexactRepeating(
                AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + interval, interval, pending(context),
            )
        }

        private fun cancel(context: Context) {
            context.getSystemService(AlarmManager::class.java).cancel(pending(context))
        }

        private fun pending(context: Context): PendingIntent = PendingIntent.getBroadcast(
            context, 10, Intent(context, SidebarWatchdog::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

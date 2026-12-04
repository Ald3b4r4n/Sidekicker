package br.com.antoniorafael.sidekicker.overlay

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import br.com.antoniorafael.sidekicker.sidekicker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** Religa a sidebar após reiniciar o aparelho ou atualizar o app, se estava ativa. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return
        val app = context.sidekicker
        val pending = goAsync()
        app.appScope.launch {
            try {
                // O DataStore pode ainda estar carregando: espera até 5 s por "enabled = true".
                val enabled = withTimeoutOrNull(5000) {
                    app.settings.settings.first { it.enabled }
                } != null
                if (enabled) SidebarService.start(app)
            } finally {
                pending.finish()
            }
        }
    }
}

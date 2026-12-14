package br.com.antoniorafael.sidekicker

import android.app.Application
import android.content.Context
import br.com.antoniorafael.sidekicker.data.AppRepository
import br.com.antoniorafael.sidekicker.data.SettingsRepository
import br.com.antoniorafael.sidekicker.data.UpdateDownloads
import br.com.antoniorafael.sidekicker.data.UpdateInstaller
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class SidekickerApp : Application() {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    lateinit var settings: SettingsRepository
        private set
    lateinit var apps: AppRepository
        private set
    val updateInstaller by lazy { UpdateInstaller(this) }
    val updateDownloads by lazy { UpdateDownloads(this, updateInstaller) }

    override fun onCreate() {
        super.onCreate()
        settings = SettingsRepository(this, appScope)
        apps = AppRepository(this, appScope)
        // APKs de atualização antigos não ficam ocupando espaço; um download em andamento é retomado.
        updateInstaller.cleanup()
        updateDownloads.restore()
    }
}

val Context.sidekicker: SidekickerApp get() = applicationContext as SidekickerApp

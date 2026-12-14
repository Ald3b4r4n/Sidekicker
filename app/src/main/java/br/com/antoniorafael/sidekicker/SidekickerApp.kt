package br.com.antoniorafael.sidekicker

import android.app.Application
import android.content.Context
import br.com.antoniorafael.sidekicker.data.AppRepository
import br.com.antoniorafael.sidekicker.data.CrashLog
import br.com.antoniorafael.sidekicker.data.SettingsRepository
import br.com.antoniorafael.sidekicker.data.SidebarLog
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
    val sidebarLog by lazy { SidebarLog(this) }
    val updateInstaller by lazy { UpdateInstaller(this) }
    val updateDownloads by lazy { UpdateDownloads(this, updateInstaller) }

    override fun onCreate() {
        super.onCreate()
        CrashLog.install(this)
        settings = SettingsRepository(this, appScope)
        apps = AppRepository(this, appScope)
        // APKs de atualização antigos não ficam ocupando espaço; um download em andamento é retomado.
        updateInstaller.cleanup()
        updateDownloads.restore()
    }

    /** O sistema está com pouca memória ou a tela do app saiu de vista: devolve o que dá para recarregar. */
    @Suppress("DEPRECATION") // os níveis RUNNING_* ainda chegam até o Android 13
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_RUNNING_LOW) apps.releaseIcons()
    }
}

val Context.sidekicker: SidekickerApp get() = applicationContext as SidekickerApp

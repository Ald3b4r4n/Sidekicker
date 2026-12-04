package br.com.antoniorafael.sidekicker

import android.app.Application
import android.content.Context
import br.com.antoniorafael.sidekicker.data.AppRepository
import br.com.antoniorafael.sidekicker.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class SidekickerApp : Application() {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    lateinit var settings: SettingsRepository
        private set
    lateinit var apps: AppRepository
        private set

    override fun onCreate() {
        super.onCreate()
        settings = SettingsRepository(this, appScope)
        apps = AppRepository(this, appScope)
    }
}

val Context.sidekicker: SidekickerApp get() = applicationContext as SidekickerApp

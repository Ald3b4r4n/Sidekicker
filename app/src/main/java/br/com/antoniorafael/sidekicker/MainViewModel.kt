package br.com.antoniorafael.sidekicker

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.antoniorafael.sidekicker.data.SidebarSettings
import br.com.antoniorafael.sidekicker.data.UpdateChecker
import br.com.antoniorafael.sidekicker.data.UpdateResult
import br.com.antoniorafael.sidekicker.overlay.SidebarService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class PermissionState(
    val overlay: Boolean = false,
    val notifications: Boolean = false,
    val batteryUnrestricted: Boolean = false,
)

sealed interface UpdateUi {
    data object Idle : UpdateUi
    data object Checking : UpdateUi
    data class Done(val result: UpdateResult) : UpdateUi
}

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val sk = app.sidekicker
    val settings: StateFlow<SidebarSettings> = sk.settings.settings
    val apps = sk.apps.apps
    val appsLoaded = sk.apps.loaded
    val serviceRunning = SidebarService.running

    private val _permissions = MutableStateFlow(PermissionState())
    val permissions: StateFlow<PermissionState> = _permissions

    private val _update = MutableStateFlow<UpdateUi>(UpdateUi.Idle)
    val update: StateFlow<UpdateUi> = _update

    fun refreshPermissions() {
        val ctx = getApplication<Application>()
        val notif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(ctx).areNotificationsEnabled()
        }
        val pm = ctx.getSystemService(PowerManager::class.java)
        _permissions.value = PermissionState(
            overlay = Settings.canDrawOverlays(ctx),
            notifications = notif,
            batteryUnrestricted = pm.isIgnoringBatteryOptimizations(ctx.packageName),
        )
        SidebarService.onAppResumed()
        // Garante que o serviço acompanhe a preferência (ex.: após conceder a permissão).
        viewModelScope.launch {
            val enabled = sk.settings.persisted.first().enabled
            if (enabled && _permissions.value.overlay && !SidebarService.running.value) {
                SidebarService.start(ctx)
            }
        }
    }

    fun setEnabled(enabled: Boolean) {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            sk.settings.update { it.copy(enabled = enabled) }
            if (enabled) SidebarService.start(ctx) else SidebarService.stop(ctx)
        }
    }

    fun update(transform: (SidebarSettings) -> SidebarSettings) {
        viewModelScope.launch { sk.settings.update(transform) }
    }

    fun toggleFavorite(key: String) {
        viewModelScope.launch { sk.settings.toggleFavorite(key) }
    }

    fun moveFavorite(key: String, delta: Int) {
        viewModelScope.launch { sk.settings.moveFavorite(key, delta) }
    }

    fun openPanelNow() {
        SidebarService.start(getApplication(), SidebarService.ACTION_OPEN)
    }

    init {
        // Checagem silenciosa ao abrir: só aparece algo se houver versão nova.
        checkForUpdates(silent = true)
    }

    fun checkForUpdates(silent: Boolean = false) {
        if (_update.value == UpdateUi.Checking) return
        if (!silent) _update.value = UpdateUi.Checking
        viewModelScope.launch {
            val result = UpdateChecker.check()
            _update.value = when {
                silent && result !is UpdateResult.Available -> UpdateUi.Idle
                else -> UpdateUi.Done(result)
            }
        }
    }
}

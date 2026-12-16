package br.com.antoniorafael.sidekicker.overlay

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import br.com.antoniorafael.sidekicker.MainActivity
import br.com.antoniorafael.sidekicker.R
import br.com.antoniorafael.sidekicker.data.AppEntry
import br.com.antoniorafael.sidekicker.data.MemorySnapshot
import br.com.antoniorafael.sidekicker.data.Side
import br.com.antoniorafael.sidekicker.data.SidebarEvent
import br.com.antoniorafael.sidekicker.data.SidebarSettings
import br.com.antoniorafael.sidekicker.sidekicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Serviço em primeiro plano que mantém a alça na borda e abre o painel por cima de qualquer app.
 * Mesma arquitetura observada nos apps de referência: Service + WindowManager + TYPE_APPLICATION_OVERLAY.
 */
class SidebarService : Service() {

    companion object {
        private const val TAG = "SidebarService"
        private const val CHANNEL_ID = "sidebar"
        private const val NOTIFICATION_ID = 4210
        /** Espera antes de mostrar a alça de novo ao sair da tela cheia (evita piscar). */
        private const val FULLSCREEN_EXIT_DELAY_MS = 300L
        /** Mantém os ícones por um tempo após fechar o painel, para reabrir na hora. */
        private const val ICON_RELEASE_DELAY_MS = 30_000L
        /** Se a animação de saída não terminar, o painel é retirado à força (senão a alça não volta). */
        private const val PANEL_CLOSE_TIMEOUT_MS = 1_500L
        private const val PERMISSION_RETRIES = 5
        private const val PERMISSION_RETRY_MS = 3_000L
        private const val RESTART_DELAY_MS = 2_000L
        /** Intervalo da conferência enquanto a alça está oculta pela tela cheia. */
        private const val FULLSCREEN_CHECK_MS = 2_000L
        private const val MEMORY_RECORD_MS = 10 * 60_000L
        const val ACTION_OPEN = "br.com.antoniorafael.sidekicker.OPEN"
        const val ACTION_STOP = "br.com.antoniorafael.sidekicker.STOP"
        const val ACTION_BOOT = "br.com.antoniorafael.sidekicker.BOOT"
        const val ACTION_WATCHDOG = "br.com.antoniorafael.sidekicker.WATCHDOG"

        /** Motivo de uma parada pedida pelo próprio app; nulo = o sistema parou o serviço. */
        @Volatile
        private var stopEvent: SidebarEvent? = null

        private val _running = MutableStateFlow(false)
        val running: StateFlow<Boolean> = _running

        fun start(context: Context, action: String? = null) {
            if (!Settings.canDrawOverlays(context)) return
            val intent = Intent(context, SidebarService::class.java).setAction(action)
            try {
                ContextCompat.startForegroundService(context, intent)
            } catch (e: Exception) {
                Log.w(TAG, "Não foi possível iniciar o serviço", e)
                context.sidekicker.sidebarLog.add(SidebarEvent.START_BLOCKED)
            }
        }

        private val appResumed = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

        /** A tela do próprio Sidekicker abriu: ela mostra a barra de status, então não há tela cheia. */
        fun onAppResumed() {
            appResumed.tryEmit(Unit)
        }

        fun stop(context: Context) {
            stopEvent = SidebarEvent.STOPPED_BY_USER
            context.stopService(Intent(context, SidebarService::class.java))
        }
    }

    private val scope = MainScope()
    private val owner = OverlayOwner()
    private lateinit var wm: WindowManager

    private var settings = SidebarSettings()
    private val settingsState = mutableStateOf(SidebarSettings())

    private var handle: EdgeHandleView? = null
    private val handleParams = WindowManager.LayoutParams()

    /** Último estado informado pelo sistema; [fullscreen] é o estado já aplicado à alça. */
    private var statusBarHidden = false
    private var fullscreen = false
    private var fullscreenExitJob: Job? = null
    private var fullscreenWatchJob: Job? = null
    /** O WindowManager já informou a barra oculta neste aparelho, então a resposta dele é confiável. */
    private var metricsTrusted = false

    private var panelRoot: PanelRootView? = null
    private var panelAttached = false
    private var iconReleaseJob: Job? = null
    private var panelCloseJob: Job? = null
    private var permissionJob: Job? = null
    private val panelState = MutableTransitionState(false)
    private val panelSession = mutableStateOf(0)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WindowManager::class.java)
        stopEvent = null
        goForeground()
        owner.create()
        _running.value = true
        SidebarWatchdog.schedule(this)
        scope.launch(Dispatchers.Default) {
            while (true) {
                MemorySnapshot.record(this@SidebarService)
                delay(MEMORY_RECORD_MS)
            }
        }

        scope.launch {
            appResumed.collect {
                if (statusBarHidden) Log.i(TAG, "Tela cheia encerrada: o Sidekicker foi aberto")
                onStatusBarHiddenChanged(false)
            }
        }

        val repo = sidekicker.settings
        settings = repo.settings.value
        settingsState.value = settings
        scope.launch {
            // Ao ser religado pelo sistema, o processo é novo e repo.settings ainda tem os padrões
            // (enabled = false); reagir a eles desligaria a sidebar sozinha.
            repo.persisted.collect { s ->
                settings = s
                settingsState.value = s
                if (!s.enabled) {
                    finish(SidebarEvent.STOPPED_BY_USER)
                } else {
                    syncHandle()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null) {
            sidekicker.sidebarLog.add(SidebarEvent.RESTARTED_BY_SYSTEM)
        } else if (startId == 1) {
            sidekicker.sidebarLog.add(
                when (intent.action) {
                    ACTION_BOOT -> SidebarEvent.RESTARTED_AFTER_BOOT
                    ACTION_WATCHDOG -> SidebarEvent.RESTARTED_BY_WATCHDOG
                    else -> SidebarEvent.STARTED
                },
            )
        }
        when (intent?.action) {
            ACTION_STOP -> {
                // Escopo do app: o do serviço é cancelado no onDestroy e a gravação se perderia.
                sidekicker.settings.updateAsync(sidekicker.appScope) { it.copy(enabled = false) }
                finish(SidebarEvent.STOPPED_BY_USER)
            }
            ACTION_OPEN -> openPanel()
        }
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        syncHandle()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        sidekicker.sidebarLog.add(SidebarEvent.REMOVED_FROM_RECENTS)
        super.onTaskRemoved(rootIntent)
    }

    private fun finish(event: SidebarEvent) {
        stopEvent = event
        stopSelf()
    }

    /** O serviço foi parado sem pedido do usuário: religa se a sidebar continua ativada. */
    private fun restartIfEnabled() {
        val app = sidekicker
        app.appScope.launch {
            delay(RESTART_DELAY_MS)
            if (!running.value && app.settings.persisted.first().enabled) start(app)
        }
    }

    override fun onDestroy() {
        _running.value = false
        val requested = stopEvent
        sidekicker.sidebarLog.add(requested ?: SidebarEvent.STOPPED_BY_SYSTEM)
        if (requested == null) restartIfEnabled()
        removePanel()
        handle?.let { runCatching { wm.removeView(it) } }
        handle = null
        owner.destroy()
        scope.cancel()
        sidekicker.apps.releaseIcons()
        super.onDestroy()
    }

    // ---------------------------------------------------------------- notificação

    private fun goForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, getString(R.string.notif_channel), NotificationManager.IMPORTANCE_MIN)
                    .apply { setShowBadge(false) },
            )
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), flags,
        )
        val openPanel = PendingIntent.getService(
            this, 1, Intent(this, SidebarService::class.java).setAction(ACTION_OPEN), flags,
        )
        val stop = PendingIntent.getService(
            this, 2, Intent(this, SidebarService::class.java).setAction(ACTION_STOP), flags,
        )
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_sidekicker)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(getString(R.string.notif_text))
            .setContentIntent(openApp)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .addAction(0, getString(R.string.notif_action_open), openPanel)
            .addAction(0, getString(R.string.notif_action_stop), stop)
            .build()
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else 0
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, type)
    }

    // ---------------------------------------------------------------- alça

    private val overlayType: Int
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

    private fun screenHeight(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            wm.currentWindowMetrics.bounds.height()
        } else {
            resources.displayMetrics.heightPixels
        }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private val handleCallbacks = object : EdgeHandleView.Callbacks {
        override fun onOpenRequested() = openPanel()
        override fun onDragStart(): Int = handleParams.y
        override fun onDrag(newY: Int) {
            val max = (screenHeight() - handleParams.height).coerceAtLeast(0)
            handleParams.y = newY.coerceIn(0, max)
            handle?.let { runCatching { wm.updateViewLayout(it, handleParams) } }
        }
        override fun onDragEnd() {
            val max = (screenHeight() - handleParams.height).coerceAtLeast(1)
            val fraction = handleParams.y.toFloat() / max
            sidekicker.settings.updateAsync(scope) { it.copy(handlePosition = fraction) }
        }
    }

    /**
     * Tela cheia = o app em uso escondeu a barra de status. O sistema repassa essa visibilidade a
     * todas as janelas visíveis, inclusive a da alça, então não é preciso permissão extra.
     */
    private fun observeFullscreen(view: View) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            view.setOnApplyWindowInsetsListener { _, insets ->
                onHandleInsets(hidden = !insets.isVisible(WindowInsets.Type.statusBars()))
                insets
            }
        } else {
            @Suppress("DEPRECATION")
            view.setOnSystemUiVisibilityChangeListener { visibility ->
                onStatusBarHiddenChanged(visibility and View.SYSTEM_UI_FLAG_FULLSCREEN != 0)
            }
        }
    }

    /**
     * A janela da alça pode ficar com um estado antigo da barra de status. Se o WindowManager, já
     * confirmado como confiável, disser que a barra está visível, confere de novo antes de ocultar.
     */
    private fun onHandleInsets(hidden: Boolean) {
        if (hidden && !statusBarHidden && metricsTrusted && statusBarHiddenNow() == false) {
            scope.launch {
                delay(FULLSCREEN_EXIT_DELAY_MS)
                if (statusBarHiddenNow() == true) onStatusBarHiddenChanged(true)
            }
            return
        }
        onStatusBarHiddenChanged(hidden)
    }

    /** Consulta o estado atual no sistema, sem depender do que a janela da alça recebeu. */
    private fun statusBarHiddenNow(): Boolean? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return runCatching {
            !wm.currentWindowMetrics.windowInsets.isVisible(WindowInsets.Type.statusBars())
        }.getOrNull()
    }

    /**
     * Com a alça oculta, o HyperOS pode não avisar que a tela cheia acabou e ela sumia de vez.
     * Enquanto estiver oculta, confere o estado real e força a janela a pedir um novo.
     */
    private fun watchFullscreen() {
        if (fullscreenWatchJob?.isActive == true) return
        val power = getSystemService(PowerManager::class.java)
        fullscreenWatchJob = scope.launch {
            while (fullscreen) {
                delay(FULLSCREEN_CHECK_MS)
                if (!fullscreen) break
                if (panelAttached || !power.isInteractive) continue
                val hiddenNow = statusBarHiddenNow()
                if (hiddenNow == true) {
                    metricsTrusted = true
                } else if (hiddenNow == false && metricsTrusted) {
                    Log.i(TAG, "Tela cheia encerrada: informado pelo WindowManager")
                    onStatusBarHiddenChanged(false)
                    continue
                }
                // Um novo layout faz o sistema devolver o estado atual das barras para a janela.
                handle?.takeIf { it.parent != null }?.let { view ->
                    runCatching { wm.updateViewLayout(view, handleParams) }
                    view.requestApplyInsets()
                }
            }
        }
    }

    private fun onStatusBarHiddenChanged(hidden: Boolean) {
        if (hidden == statusBarHidden) return
        statusBarHidden = hidden
        // Com o painel aberto o foco é nosso e a barra pode reaparecer: reavalia ao fechar.
        if (!panelAttached) applyFullscreen()
    }

    /** Oculta na hora; para mostrar de novo, espera o estado da barra estabilizar. */
    private fun applyFullscreen() {
        fullscreenExitJob?.cancel()
        if (statusBarHidden == fullscreen) return
        fullscreenExitJob = scope.launch {
            if (!statusBarHidden) delay(FULLSCREEN_EXIT_DELAY_MS)
            if (panelAttached) return@launch
            fullscreen = statusBarHidden
            Log.i(TAG, "fullscreen=$fullscreen wm=${statusBarHiddenNow()} confiável=$metricsTrusted")
            if (fullscreen) watchFullscreen()
            if (settings.hideInFullscreen) {
                sidekicker.sidebarLog.add(
                    if (fullscreen) SidebarEvent.HIDDEN_FULLSCREEN else SidebarEvent.SHOWN_FULLSCREEN,
                )
            }
            syncHandle()
        }
    }

    /**
     * A permissão pode ser negada só por um instante (o sistema consulta outro processo).
     * Parar na primeira negativa desligaria a sidebar sem motivo, então confirma antes.
     */
    private fun recheckPermission() {
        if (permissionJob?.isActive == true) return
        sidekicker.sidebarLog.add(SidebarEvent.PERMISSION_MISSING)
        permissionJob = scope.launch {
            repeat(PERMISSION_RETRIES) {
                delay(PERMISSION_RETRY_MS)
                if (Settings.canDrawOverlays(this@SidebarService)) {
                    permissionJob = null
                    syncHandle()
                    return@launch
                }
            }
            finish(SidebarEvent.STOPPED_NO_PERMISSION)
        }
    }

    private fun syncHandle() {
        if (!Settings.canDrawOverlays(this)) {
            recheckPermission()
            return
        }
        val s = settings
        val view = handle ?: EdgeHandleView(this, handleCallbacks).also {
            handle = it
            observeFullscreen(it)
        }
        view.side = s.side
        view.color = s.accent.toInt()
        view.opacity = s.handleOpacity
        view.openOnTap = s.openOnTap
        view.haptics = s.haptics
        view.vibrationStrength = s.vibrationStrength
        view.contentDescription = getString(R.string.handle_description)

        val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val hidden = (s.hideInLandscape && landscape) ||
            (s.hideInFullscreen && fullscreen) ||
            panelAttached
        // A janela da alça NUNCA sai de VISIBLE: só fica transparente e sem toque.
        // O Android publica o aviso "<app> exibido sobre outros apps" sempre que o app passa de
        // "nenhuma janela de overlay visível" para "alguma visível"; esconder a alça com GONE
        // (ou removê-la) fazia o aviso reaparecer a cada abertura/fechamento do painel.
        view.visibility = View.VISIBLE
        view.alpha = if (hidden) 0f else 1f

        handleParams.apply {
            type = overlayType
            format = PixelFormat.TRANSLUCENT
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                (if (hidden) WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE else 0)
            width = dp(s.handleWidthDp)
            height = dp(s.handleHeightDp)
            gravity = Gravity.TOP or (if (s.side == Side.RIGHT) Gravity.RIGHT else Gravity.LEFT)
            x = 0
            val max = (screenHeight() - height).coerceAtLeast(0)
            y = (max * s.handlePosition.coerceIn(0f, 1f)).toInt()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
            title = "Sidekicker handle"
        }
        try {
            // isAttachedToWindow só vira true no primeiro quadro; parent já existe logo após o addView.
            if (view.parent != null) wm.updateViewLayout(view, handleParams)
            else wm.addView(view, handleParams)
        } catch (e: Exception) {
            Log.e(TAG, "Falha ao posicionar a alça", e)
            sidekicker.sidebarLog.add(SidebarEvent.WINDOW_ERROR)
        }
    }

    // ---------------------------------------------------------------- painel

    @SuppressLint("ClickableViewAccessibility")
    private fun buildPanel(): PanelRootView {
        val root = PanelRootView(this, onBack = ::closePanel, onFocusLost = ::closePanel)
        val compose = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                SidebarPanel(
                    visibleState = panelState,
                    settings = settingsState.value,
                    session = panelSession.value,
                    onLaunch = ::launch,
                    onToggleFavorite = { entry ->
                        scope.launch { sidekicker.settings.toggleFavorite(entry.key) }
                    },
                    onAppInfo = { entry ->
                        closePanel()
                        sidekicker.apps.openAppInfo(entry)
                    },
                    onOpenSettings = {
                        closePanel()
                        startActivity(
                            Intent(this@SidebarService, MainActivity::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                        )
                    },
                    onDismiss = ::closePanel,
                    onClosed = ::removePanel,
                )
            }
        }
        root.addView(compose)
        owner.attachTo(root)
        return root
    }

    private fun openPanel() {
        if (!Settings.canDrawOverlays(this)) return
        iconReleaseJob?.cancel()
        panelCloseJob?.cancel()
        val root = panelRoot ?: buildPanel().also { panelRoot = it }
        if (!panelAttached) {
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                overlayType,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                PixelFormat.TRANSLUCENT,
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                @Suppress("DEPRECATION") // API < 30; no 30+ o Compose trata o teclado via insets
                softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    fitInsetsTypes = 0
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
                title = "Sidekicker panel"
            }
            try {
                panelSession.value += 1
                wm.addView(root, params)
                panelAttached = true
            } catch (e: Exception) {
                Log.e(TAG, "Falha ao abrir o painel", e)
                return
            }
        }
        panelState.targetState = true
        syncHandle() // alça fica transparente e sem toque enquanto o painel está aberto
    }

    private fun closePanel() {
        if (!panelAttached) return
        panelState.targetState = false
        panelCloseJob?.cancel()
        panelCloseJob = scope.launch {
            delay(PANEL_CLOSE_TIMEOUT_MS)
            if (panelAttached && !panelState.targetState) {
                sidekicker.sidebarLog.add(SidebarEvent.PANEL_STUCK)
                removePanel()
            }
        }
    }

    /** Chamado quando a animação de saída termina. */
    private fun removePanel() {
        val root = panelRoot ?: return
        val wasAttached = panelAttached
        panelAttached = false
        panelState.targetState = false
        // Primeiro a alça volta a aparecer, depois o painel sai: sempre há uma janela visível.
        syncHandle()
        if (wasAttached) runCatching { wm.removeViewImmediate(root) }
        applyFullscreen()
        scheduleIconRelease()
    }

    private fun scheduleIconRelease() {
        iconReleaseJob?.cancel()
        iconReleaseJob = scope.launch {
            delay(ICON_RELEASE_DELAY_MS)
            if (panelAttached) return@launch
            panelRoot = null // recriado na próxima abertura
            sidekicker.apps.releaseIcons()
            // Parado em segundo plano o app quase não aloca, e a coleta que devolve os ícones demoraria.
            Runtime.getRuntime().gc()
        }
    }

    private fun launch(entry: AppEntry) {
        sidekicker.apps.launch(entry)
        closePanel()
    }
}

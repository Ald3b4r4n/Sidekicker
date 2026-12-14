package br.com.antoniorafael.sidekicker.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.util.Log
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Collator
import java.util.concurrent.ConcurrentHashMap

/** Um app abrível pelo launcher, em um perfil de usuário (pessoal ou trabalho). */
data class AppEntry(
    val key: String,
    val label: String,
    val packageName: String,
    val component: ComponentName,
    val user: UserHandle,
    val isWorkProfile: Boolean,
)

/**
 * Inventário dos apps instaláveis via [LauncherApps] — a mesma API que launchers usam.
 * Suporta perfil de trabalho e se atualiza sozinho quando apps são instalados/removidos.
 */
class AppRepository(private val context: Context, private val scope: CoroutineScope) {

    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList())
    val apps: StateFlow<List<AppEntry>> = _apps

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded

    private val infos = ConcurrentHashMap<String, LauncherActivityInfo>()
    private val icons = object : LruCache<String, ImageBitmap>(64 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ImageBitmap) = value.width * value.height * 4
    }

    private val callback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) = refresh()
        override fun onPackageAdded(packageName: String, user: UserHandle) = refresh()
        override fun onPackageChanged(packageName: String, user: UserHandle) = refresh()
        override fun onPackagesAvailable(p: Array<out String>, user: UserHandle, r: Boolean) = refresh()
        override fun onPackagesUnavailable(p: Array<out String>, user: UserHandle, r: Boolean) = refresh()
    }

    init {
        launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
        refresh()
    }

    fun refresh() {
        scope.launch(Dispatchers.IO) {
            val collator = Collator.getInstance().apply { strength = Collator.PRIMARY }
            val me = Process.myUserHandle()
            val result = mutableListOf<AppEntry>()
            val profiles = runCatching { launcherApps.profiles }.getOrDefault(listOf(me))
            for (user in profiles) {
                val serial = userManager.getSerialNumberForUser(user)
                val list = runCatching { launcherApps.getActivityList(null, user) }.getOrDefault(emptyList())
                for (info in list) {
                    if (info.componentName.packageName == context.packageName && user == me) continue
                    val key = "${info.componentName.flattenToShortString()}#$serial"
                    infos[key] = info
                    result += AppEntry(
                        key = key,
                        label = info.label?.toString()?.trim().orEmpty().ifEmpty { info.componentName.packageName },
                        packageName = info.componentName.packageName,
                        component = info.componentName,
                        user = user,
                        isWorkProfile = user != me,
                    )
                }
            }
            result.sortWith { a, b -> collator.compare(a.label, b.label) }
            _apps.value = result
            _loaded.value = true
        }
    }

    fun cachedIcon(key: String, sizePx: Int): ImageBitmap? = icons.get("$key@$sizePx")

    /** Solta os ícones da memória; eles são recarregados quando voltarem a ser exibidos. */
    fun releaseIcons() = icons.evictAll()

    suspend fun icon(entry: AppEntry, sizePx: Int): ImageBitmap? = withContext(Dispatchers.IO) {
        val cacheKey = "${entry.key}@$sizePx"
        icons.get(cacheKey)?.let { return@withContext it }
        val info = infos[entry.key] ?: return@withContext null
        runCatching {
            info.getBadgedIcon(0).toBitmap(sizePx, sizePx).asImageBitmap()
        }.onFailure { Log.w(TAG, "icon ${entry.key}", it) }
            .getOrNull()
            ?.also { icons.put(cacheKey, it) }
    }

    fun launch(entry: AppEntry, bounds: Rect? = null): Boolean = try {
        launcherApps.startMainActivity(entry.component, entry.user, bounds, null)
        true
    } catch (e: Exception) {
        Log.w(TAG, "startMainActivity falhou, tentando intent", e)
        val intent = context.packageManager.getLaunchIntentForPackage(entry.packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (intent != null) runCatching { context.startActivity(intent) }.isSuccess else false
    }

    fun openAppInfo(entry: AppEntry) {
        runCatching { launcherApps.startAppDetailsActivity(entry.component, entry.user, null, null) }
    }

    private companion object {
        const val TAG = "AppRepository"
    }
}

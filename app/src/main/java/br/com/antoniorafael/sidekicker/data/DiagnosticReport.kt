package br.com.antoniorafael.sidekicker.data

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import br.com.antoniorafael.sidekicker.BuildConfig
import br.com.antoniorafael.sidekicker.overlay.SidebarService
import br.com.antoniorafael.sidekicker.sidekicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Guarda o erro completo (stack trace) quando o app quebra. Fica só no aparelho. */
object CrashLog {
    private const val MAX_CHARS = 60_000

    private fun file(context: Context) = File(context.filesDir, "crashes.txt")

    fun install(context: Context) {
        val app = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                val entry = "=== ${stamp(System.currentTimeMillis())} · v${BuildConfig.VERSION_NAME} · " +
                    "thread ${thread.name}\n${Log.getStackTraceString(error).ifBlank { error.toString() }}\n"
                // O mais recente primeiro; os antigos caem quando passa do limite.
                file(app).writeText((entry + read(app)).take(MAX_CHARS))
            }
            // O Android continua tratando o erro normalmente.
            previous?.uncaughtException(thread, error)
        }
    }

    fun read(context: Context): String =
        runCatching { file(context).takeIf(File::isFile)?.readText() }.getOrNull().orEmpty()
}

/** Relatório em texto para o usuário enviar. Só sai do aparelho se ele compartilhar. */
object DiagnosticReport {
    private const val MAX_TRACE_CHARS = 30_000
    private const val MAX_LOGCAT_LINES = 800
    /** Avisos repetidos do HyperOS que escondem as linhas úteis. */
    private val NOISE = listOf(
        "InsetsSource: Has no", "AsyncDrawableCache", "Unknown chunk type", "SKIA", "PowerHal", "perfctl", "libc    :",
        "avc:  denied", "LB      :", "RenderInspector", "TurboSchedMonitor",
    )

    suspend fun shareIntent(context: Context): Intent = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "logs").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val name = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val file = File(dir, "sidekicker-log-$name.txt").apply { writeText(build(context)) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", file)
        Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .putExtra(Intent.EXTRA_SUBJECT, file.name)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            .apply { clipData = ClipData.newRawUri(file.name, uri) }
    }

    private fun build(context: Context): String = buildString {
        section("SIDEKICKER") { device(context) }
        section("ATIVIDADE DA SIDEBAR") {
            context.sidekicker.sidebarLog.entries.value.joinToString("\n") { "${stamp(it.timestamp)} ${it.event.name}" }
        }
        section("ERROS DO APP") { CrashLog.read(context) }
        section("ENCERRAMENTOS (ANDROID)") { exits(context) }
        section("LOGCAT DO APP") { logcat() }
    }

    private fun StringBuilder.section(title: String, content: () -> String) {
        val text = runCatching(content).getOrElse { "indisponível: $it" }
        append("##### ").append(title).append('\n').append(text.ifBlank { "nenhum" }).append("\n\n")
    }

    private fun device(context: Context): String {
        val memory = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(memory)
        val power = context.getSystemService(PowerManager::class.java)
        val s = context.sidekicker.settings.settings.value
        return """
            gerado: ${stamp(System.currentTimeMillis())}
            versão: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})
            aparelho: ${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) · ${Build.DISPLAY}
            serviço ativo: ${SidebarService.running.value} · sidebar ativada: ${s.enabled}
            ocultar em tela cheia: ${s.hideInFullscreen} · ocultar na horizontal: ${s.hideInLandscape}
            permissão de sobreposição: ${Settings.canDrawOverlays(context)}
            bateria sem restrições: ${power.isIgnoringBatteryOptimizations(context.packageName)}
            memória do app (MB): ${MemorySnapshot.describe(context)}
            memória livre: ${memory.availMem / MB} de ${memory.totalMem / MB} MB · pouca memória: ${memory.lowMemory}
        """.trimIndent()
    }

    private fun exits(context: Context): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return "exige Android 11 ou superior"
        return context.getSystemService(ActivityManager::class.java)
            .getHistoricalProcessExitReasons(null, 0, 0)
            .joinToString("\n") { info ->
                val line = "${stamp(info.timestamp)} motivo=${info.reason} status=${info.status} " +
                    "importância=${info.importance} pss=${info.pss / 1024}MB rss=${info.rss / 1024}MB ${info.description.orEmpty()}" +
                    info.processStateSummary?.let { "\n    última medição: ${it.toString(Charsets.UTF_8)}" }.orEmpty()
                if (info.reason == ApplicationExitInfo.REASON_ANR) "$line\n${trace(info)}" else line
            }
    }

    private fun trace(info: ApplicationExitInfo): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return ""
        return runCatching {
            info.traceInputStream?.bufferedReader()?.use { reader ->
                val buffer = CharArray(MAX_TRACE_CHARS)
                var size = 0
                while (size < buffer.size) {
                    val n = reader.read(buffer, size, buffer.size - size)
                    if (n < 0) break
                    size += n
                }
                String(buffer, 0, size)
            }
        }.getOrNull().orEmpty()
    }

    /** Sem permissão especial, o Android só entrega as linhas do próprio app. */
    private fun logcat(): String {
        val process = ProcessBuilder(
            "logcat", "-d", "-v", "threadtime",
            // Tudo do Sidekicker; do sistema, só avisos e erros.
            "SidebarService:V", "AppRepository:V", "AndroidRuntime:V", "*:W",
        )
            .redirectErrorStream(true)
            .start()
        return try {
            process.inputStream.bufferedReader().useLines { lines ->
                lines.filter { line -> NOISE.none { it in line } }.toList().takeLast(MAX_LOGCAT_LINES).joinToString("\n")
            }
        } finally {
            process.destroy()
        }
    }

    private const val MB = 1024 * 1024
}

private fun stamp(time: Long): String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(time))

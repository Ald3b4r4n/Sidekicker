package br.com.antoniorafael.sidekicker.data

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Debug
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Uso de memória do app por tipo, em MB. */
object MemorySnapshot {
    private const val MAX_BYTES = 128 // limite do Android para o resumo do processo

    fun describe(context: Context): String {
        val info = Debug.MemoryInfo().also(Debug::getMemoryInfo)
        fun mb(key: String) = (info.getMemoryStat("summary.$key")?.toLongOrNull() ?: 0L) / 1024
        val system = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(system)
        return "total=${mb("total-pss")} java=${mb("java-heap")} nativo=${mb("native-heap")} " +
            "gráficos=${mb("graphics")} código=${mb("code")} outros=${mb("private-other")} " +
            "livre=${system.availMem / (1024 * 1024)}"
    }

    /** Entrega o resumo ao Android, que o devolve no registro de encerramento se o processo morrer. */
    fun record(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        runCatching {
            val time = SimpleDateFormat("HH:mm", Locale.US).format(Date())
            val bytes = "$time ${describe(context)}".toByteArray()
            context.getSystemService(ActivityManager::class.java)
                .setProcessStateSummary(bytes.copyOf(minOf(bytes.size, MAX_BYTES)))
        }
    }
}

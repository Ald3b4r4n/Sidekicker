package br.com.antoniorafael.sidekicker.data

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.Build
import androidx.annotation.StringRes
import br.com.antoniorafael.sidekicker.R

/** Um encerramento do app, com o motivo informado pelo Android. */
data class AppExit(val timestamp: Long, @param:StringRes val reason: Int, val detail: String?)

/** Últimos encerramentos registrados pelo sistema (Android 11+). Fica só no aparelho. */
object ExitHistory {

    fun recent(context: Context, max: Int = 3): List<AppExit> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return emptyList()
        return runCatching {
            context.getSystemService(ActivityManager::class.java)
                .getHistoricalProcessExitReasons(null, 0, max)
                .map { AppExit(it.timestamp, label(it.reason), it.description?.trim()?.takeIf(String::isNotEmpty)) }
        }.getOrDefault(emptyList())
    }

    @StringRes
    private fun label(reason: Int): Int = when (reason) {
        ApplicationExitInfo.REASON_CRASH, ApplicationExitInfo.REASON_CRASH_NATIVE -> R.string.exit_crash
        ApplicationExitInfo.REASON_ANR -> R.string.exit_anr
        ApplicationExitInfo.REASON_LOW_MEMORY -> R.string.exit_low_memory
        ApplicationExitInfo.REASON_SIGNALED -> R.string.exit_signaled
        ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> R.string.exit_resources
        ApplicationExitInfo.REASON_USER_REQUESTED, ApplicationExitInfo.REASON_USER_STOPPED -> R.string.exit_user
        ApplicationExitInfo.REASON_PERMISSION_CHANGE -> R.string.exit_permission
        else -> R.string.exit_other
    }
}

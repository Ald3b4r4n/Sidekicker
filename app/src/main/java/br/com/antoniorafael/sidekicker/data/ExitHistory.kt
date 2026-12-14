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

    fun recent(context: Context, max: Int = 10): List<AppExit> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return emptyList()
        return runCatching {
            context.getSystemService(ActivityManager::class.java)
                .getHistoricalProcessExitReasons(null, 0, max)
                .map {
                    val detail = it.description?.trim()?.takeIf(String::isNotEmpty)
                    // O texto técnico da instalação não acrescenta nada ao motivo.
                    if (isUpdate(it.reason, detail)) AppExit(it.timestamp, R.string.exit_update, null)
                    else if (detail?.contains("mem_pressure") == true) AppExit(it.timestamp, R.string.exit_low_memory, detail)
                    else AppExit(it.timestamp, label(it.reason), detail)
                }
        }.getOrDefault(emptyList())
    }

    /** O Android 14+ tem um motivo próprio; alguns aparelhos só indicam a instalação na descrição. */
    private fun isUpdate(reason: Int, detail: String?): Boolean =
        reason == ApplicationExitInfo.REASON_PACKAGE_UPDATED ||
            detail?.contains("installPackage", ignoreCase = true) == true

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

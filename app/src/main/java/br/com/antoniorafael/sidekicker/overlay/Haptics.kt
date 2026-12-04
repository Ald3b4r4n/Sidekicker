package br.com.antoniorafael.sidekicker.overlay

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Vibração curta usando o Vibrator direto.
 *
 * View.performHapticFeedback depende da opção "vibração ao toque" do sistema e, em janelas
 * de overlay, alguns sistemas (ex.: HyperOS) a ignoram ou deixam fraca demais.
 */
class Haptics(context: Context) {

    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }

    /** Toque curto e seco ao abrir a sidebar. */
    fun click() = play(
        predefined = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) VibrationEffect.EFFECT_CLICK else null,
        fallbackMs = 18,
    )

    /** Toque mais forte ao entrar no modo de arrastar a alça. */
    fun heavy() = play(
        predefined = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) VibrationEffect.EFFECT_HEAVY_CLICK else null,
        fallbackMs = 35,
    )

    private fun play(predefined: Int?, fallbackMs: Long) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            val effect = if (predefined != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                VibrationEffect.createPredefined(predefined)
            } else {
                VibrationEffect.createOneShot(fallbackMs, VibrationEffect.DEFAULT_AMPLITUDE)
            }
            v.vibrate(effect)
        }
    }
}

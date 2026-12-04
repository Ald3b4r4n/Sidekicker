package br.com.antoniorafael.sidekicker.overlay

import android.content.Context
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import br.com.antoniorafael.sidekicker.data.VibrationStrength

/**
 * Vibração ao abrir a sidebar.
 *
 * Na v1.1.1 usávamos os efeitos prontos do sistema (EFFECT_CLICK). O Android trata esses efeitos
 * curtos como "vibração ao toque", que o HyperOS e outros sistemas silenciam ou deixam quase
 * imperceptível. Agora tocamos um pulso de duração e força definidas (como o Panels, que usa
 * `vibrate(ms)`) e, no Android 13+, marcamos o uso como HARDWARE_FEEDBACK, que não depende
 * da opção "vibração ao toque" do sistema.
 */
class Haptics(context: Context) {

    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }

    /** Pulso ao abrir a sidebar. */
    fun click(strength: VibrationStrength) = pulse(strength.durationMs, strength.amplitude)

    /** Pulso mais longo ao entrar no modo de arrastar a alça. */
    fun heavy(strength: VibrationStrength) = pulse(strength.durationMs + 25, 255)

    private fun pulse(durationMs: Long, amplitude: Int) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            val amp = if (v.hasAmplitudeControl()) amplitude.coerceIn(1, 255) else VibrationEffect.DEFAULT_AMPLITUDE
            val effect = VibrationEffect.createOneShot(durationMs, amp)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                v.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_HARDWARE_FEEDBACK))
            } else {
                v.vibrate(effect)
            }
        }
    }
}

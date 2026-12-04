package br.com.antoniorafael.sidekicker.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.view.KeyEvent
import android.widget.FrameLayout
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher

/**
 * Raiz da janela do painel: fecha com o botão/gesto "voltar" e quando a janela perde o foco
 * (ex.: usuário apertou Home ou abriu a área de notificações).
 */
@SuppressLint("ViewConstructor")
class PanelRootView(
    context: Context,
    private val onBack: () -> Unit,
    private val onFocusLost: () -> Unit,
) : FrameLayout(context) {

    private var hadFocus = false
    private var backCallback: Any? = null

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_BACK) {
            if (event.action == KeyEvent.ACTION_UP) onBack()
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        hadFocus = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val cb = OnBackInvokedCallback { onBack() }
            findOnBackInvokedDispatcher()?.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_OVERLAY, cb,
            )
            backCallback = cb
        }
    }

    override fun onDetachedFromWindow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            (backCallback as? OnBackInvokedCallback)?.let {
                findOnBackInvokedDispatcher()?.unregisterOnBackInvokedCallback(it)
            }
            backCallback = null
        }
        super.onDetachedFromWindow()
    }

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        if (hasWindowFocus) {
            hadFocus = true
        } else if (hadFocus) {
            hadFocus = false
            onFocusLost()
        }
    }
}

package br.com.antoniorafael.sidekicker.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import br.com.antoniorafael.sidekicker.data.Side
import br.com.antoniorafael.sidekicker.data.VibrationStrength
import kotlin.math.abs

/**
 * A "alça": faixa fina na borda da tela. Desliza para dentro (ou toque) → abre o painel.
 * Toque longo + arrastar na vertical → reposiciona a alça.
 */
@SuppressLint("ViewConstructor")
class EdgeHandleView(
    context: Context,
    private val callbacks: Callbacks,
) : View(context) {

    interface Callbacks {
        fun onOpenRequested()
        fun onDragStart(): Int
        fun onDrag(newY: Int)
        fun onDragEnd()
    }

    var side: Side = Side.RIGHT
        set(value) { field = value; invalidate() }
    var color: Int = 0xFF7C5CFF.toInt()
        set(value) { field = value; invalidate() }
    var opacity: Float = 0.75f
        set(value) { field = value; invalidate() }
    var openOnTap = true
    var haptics = true
    var vibrationStrength = VibrationStrength.MEDIUM

    private val vibration = Haptics(context)
    private val density = resources.displayMetrics.density
    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private val longPressMs = ViewConfiguration.getLongPressTimeout().toLong()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    private var downX = 0f
    private var downY = 0f
    private var startY = 0
    private var dragging = false
    private var consumed = false
    private var movedFar = false
    private var pressed = false

    private val startDrag = Runnable {
        if (!consumed && !movedFar) {
            dragging = true
            startY = callbacks.onDragStart()
            if (haptics) vibration.heavy(vibrationStrength)
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        val thickness = (width * 0.42f).coerceAtLeast(3f * density).coerceAtMost(width.toFloat())
        val inset = 2f * density
        val left = if (side == Side.RIGHT) width - thickness - inset else inset
        rect.set(left, inset * 2, left + thickness, height - inset * 2)
        val alpha = when {
            dragging -> 1f
            pressed -> (opacity + 0.25f).coerceAtMost(1f)
            else -> opacity
        }
        paint.color = color
        paint.alpha = (alpha * 255).toInt()
        canvas.drawRoundRect(rect, thickness / 2, thickness / 2, paint)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = e.rawX; downY = e.rawY
                dragging = false; consumed = false; movedFar = false; pressed = true
                postDelayed(startDrag, longPressMs)
                invalidate()
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = e.rawX - downX
                val dy = e.rawY - downY
                if (dragging) {
                    callbacks.onDrag(startY + dy.toInt())
                    return true
                }
                if (abs(dx) > slop || abs(dy) > slop) {
                    movedFar = true
                    removeCallbacks(startDrag)
                }
                val inward = if (side == Side.RIGHT) -dx else dx
                if (!consumed && inward > slop * 1.5f && inward > abs(dy) * 0.6f) {
                    consumed = true
                    if (haptics) vibration.click(vibrationStrength)
                    callbacks.onOpenRequested()
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                removeCallbacks(startDrag)
                pressed = false
                if (dragging) {
                    dragging = false
                    callbacks.onDragEnd()
                } else if (e.actionMasked == MotionEvent.ACTION_UP && !consumed && !movedFar && openOnTap) {
                    if (haptics) vibration.click(vibrationStrength)
                    performClick()
                    callbacks.onOpenRequested()
                }
                invalidate()
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}

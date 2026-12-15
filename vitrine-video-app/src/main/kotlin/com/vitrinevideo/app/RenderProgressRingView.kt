package com.vitrinevideo.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import kotlin.math.min

/** Adaptive circular indicator. A negative percentage draws a spinner without inventing progress. */
internal class RenderProgressRingView(context: Context) : View(context) {
    private val density = resources.displayMetrics.density
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x1F14265D
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFF6A00.toInt()
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val bounds = RectF()
    private var percent: Int = -1
    private var startedAt: Long = System.currentTimeMillis()

    init {
        contentDescription = "Montage progress"
    }

    fun setProgress(value: Int) {
        percent = value.coerceIn(0, 100)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val stroke = 12f * density
        val radius = min(width, height) / 2f - stroke
        if (radius <= 0f) return
        val cx = width / 2f
        val cy = height / 2f
        bounds.set(cx - radius, cy - radius, cx + radius, cy + radius)
        trackPaint.strokeWidth = stroke
        progressPaint.strokeWidth = stroke
        canvas.drawArc(bounds, 0f, 360f, false, trackPaint)
        if (percent >= 0) {
            canvas.drawArc(bounds, -90f, 360f * percent / 100f, false, progressPaint)
        } else {
            val angle = ((System.currentTimeMillis() - startedAt) / 5L % 360L).toFloat()
            canvas.drawArc(bounds, angle, 92f, false, progressPaint)
            postInvalidateDelayed(32L)
        }
    }
}

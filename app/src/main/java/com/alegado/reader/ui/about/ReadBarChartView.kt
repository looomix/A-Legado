package com.alegado.reader.ui.about

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import com.alegado.reader.help.config.AppConfig
import java.util.Locale

/**
 * 轻量柱状图:用于阅读时长统计(最近 7 天)
 */
class ReadBarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var labels: List<String> = emptyList()
    private var values: List<Long> = emptyList()
    private val density = resources.displayMetrics.density
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 10f, resources.displayMetrics)
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 9f, resources.displayMetrics)
    }

    init {
        barPaint.color = resolveAccent()
        trackPaint.color = if (AppConfig.isNightTheme) Color.parseColor("#33FFFFFF") else Color.parseColor("#1F000000")
        textPaint.color = if (AppConfig.isNightTheme) Color.parseColor("#B3FFFFFF") else Color.parseColor("#8A000000")
        valuePaint.color = textPaint.color
    }

    private fun resolveAccent(): Int {
        val tv = TypedValue()
        if (context.theme.resolveAttribute(android.R.attr.colorAccent, tv, true)) {
            return tv.data
        }
        return Color.parseColor("#6C7A89")
    }

    fun setData(labels: List<String>, values: List<Long>) {
        this.labels = labels
        this.values = values
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val count = values.size
        if (count == 0) return
        val w = width.toFloat()
        val h = height.toFloat()
        val labelArea = 22f * density
        val valueArea = 16f * density
        val chartTop = valueArea
        val chartBottom = h - labelArea
        val chartHeight = (chartBottom - chartTop).coerceAtLeast(1f)
        val slot = w / count
        val barWidth = (slot * 0.42f).coerceAtMost(28f * density)
        val max = values.maxOrNull()?.coerceAtLeast(1L) ?: 1L
        val radius = 4f * density
        for (i in 0 until count) {
            val cx = slot * i + slot / 2f
            val left = cx - barWidth / 2f
            val right = cx + barWidth / 2f
            canvas.drawRoundRect(RectF(left, chartTop, right, chartBottom), radius, radius, trackPaint)
            val ratio = values[i].toFloat() / max
            val barTop = chartBottom - chartHeight * ratio
            if (values[i] > 0) {
                canvas.drawRoundRect(RectF(left, barTop, right, chartBottom), radius, radius, barPaint)
            }
            val minutes = values[i] / 60000f
            val valueText = if (minutes >= 1f) String.format(Locale.US, "%.0f", minutes) else ""
            if (valueText.isNotEmpty()) {
                canvas.drawText(valueText, cx, (barTop - 3f * density).coerceAtLeast(valuePaint.textSize), valuePaint)
            }
            canvas.drawText(labels.getOrElse(i) { "" }, cx, h - 6f * density, textPaint)
        }
    }
}

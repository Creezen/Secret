package com.jayce.vexis.business.history

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.jayce.vexis.R
import com.jayce.vexis.client.AndroidTool.adjustTextSize
import com.jayce.vexis.client.TLog
import com.jayce.vexis.domain.bo.TimeBO
import com.jayce.vexis.domain.enums.TimeLevel
import kotlin.math.abs
import kotlin.math.min

class TimeAxis(context: Context, attributeSet: AttributeSet) : View(context, attributeSet) {

    companion object {
        private const val MIN_UNIT = 50
    }

    var onDrawFinish: (() -> Unit)? = null
    private var maxUnitCount: Int = 0
    private var startTime: TimeBO = TimeBO.zero()
    private var endTime: TimeBO = TimeBO.now()
    private var period: Pair<TimeBO, Long> = TimeBO.zero() to 0L
    var timeLevel: TimeLevel = TimeLevel.LEVEL_TEN_MICRO_SECOND
    var unitSize: Float = 0f
    var whiteSpace: Float = 0f
    var contentHeight: Float = 0f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintBold = Paint(paint).apply {
        strokeWidth = 3f
    }
    private val textPaint = Paint(paint).apply {
        color = context.getColor(R.color.metallicGold)
    }
    private val rectPaint = Paint(paint).apply {
        color = context.getColor(R.color.paleGray)
        style = Paint.Style.FILL
    }

    fun updateTimePeriod(start: TimeBO, end: TimeBO) {
        startTime = start
        endTime = end
        invalidate()
    }

    fun addOnDrawFinish(callback: () -> Unit) {
        onDrawFinish = callback
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        initDrawLevel()
        drawAxis(canvas)
        onDrawFinish?.invoke()
    }

    private fun drawAxis(canvas: Canvas) {
        val floatHeight = height.toFloat()
        val count = timeLevel.getCountByPeriod(period).first
        unitSize = (floatHeight / count).toInt().toFloat()
        val widthUint = measuredWidth * 0.15f
        val widthUnitLong = measuredWidth * 0.3f
        contentHeight = unitSize * count
        whiteSpace = floatHeight - contentHeight
        while (unitSize < whiteSpace) {
            if (0.001 * count > whiteSpace) break
            unitSize += 0.001f
            contentHeight = unitSize * count
            whiteSpace = floatHeight - contentHeight
        }
        canvas.drawRect(0f, 0f, width.toFloat(), whiteSpace * 0.5f, rectPaint)
        canvas.drawRect(0f, height - whiteSpace * 0.5f, width.toFloat(), height.toFloat(), rectPaint)
        val startPixel = (whiteSpace * 0.5 + getStartPercent() * contentHeight).toFloat()
        val timeCopy = startTime.copy().round(timeLevel)
        for (index in 0 until count) {
            val i = startPixel + unitSize * index
            if ((i + whiteSpace * 0.5) > height) return
            val pair = timeLevel.levelTitle(timeCopy)
            val title = pair.first
            val isLevelTitle = pair.second
            val drawPaint: Paint
            val drawWidth: Float
            if (isLevelTitle) {
                drawPaint = paintBold
                drawWidth = widthUnitLong
            } else {
                drawPaint = paint
                drawWidth = widthUint
            }
            val leftWidth = min(measuredWidth * 0.4f, unitSize * 1.0f)
            textPaint.adjustTextSize(leftWidth, title)
            val margin = measuredWidth * 0.4f - textPaint.measureText(title)
            canvas.drawText(title, widthUnitLong + margin * 0.5f, i + textPaint.textSize * 0.4f, textPaint)

            canvas.drawLine(0f, i, drawWidth, i, drawPaint)
            canvas.drawLine(width - drawWidth, i, width.toFloat(), i, drawPaint)

            timeLevel.plus(timeCopy, timeLevel.plusFactor.toLong())
        }
    }

    private fun initDrawLevel() {
        timeLevel = TimeLevel.LEVEL_TEN_MICRO_SECOND
        maxUnitCount = height / MIN_UNIT
        period = endTime.diff(startTime)
        timeLevel = timeLevel.updateLevel(maxUnitCount, period)
    }

    private fun getStartPercent(): Double {
        val start = startTime.totalMilliSecond().toDouble()
        val end = endTime.totalMilliSecond().toDouble()
        val roundTime = startTime.copy().round(timeLevel).totalMilliSecond().toDouble()
        val percent = abs(roundTime - start) / abs(end - start)
        return percent
    }
}
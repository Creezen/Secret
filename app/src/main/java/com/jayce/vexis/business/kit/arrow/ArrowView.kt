package com.jayce.vexis.business.kit.arrow

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import com.jayce.vexis.business.kit.arrow.bean.ArrowCell
import kotlin.math.min
import kotlin.random.Random

class ArrowView(context: Context, attr: AttributeSet) : View(context, attr) {

    private val path = Path()
    private val paint = Paint().apply { strokeWidth = 5f }
    private val trianglePaint = Paint().apply { style = Paint.Style.FILL }
    private val grid = arrayListOf<ArrayList<ArrowCell>>().apply {
        for (i in 0 .. 30) {
            val arr = arrayListOf<ArrowCell>()
            for (j in 0 .. 30) {
                arr.add(ArrowCell(i, j,Random.nextInt() % 2, Random.nextInt() % 4))
            }
            add(arr)
        }
    }
    private var cellBorder = 0
    private var widthMargin = 0f
    private var heightMargin = 0f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val border = min(width, height)
        cellBorder = border / 30
        widthMargin = (width - cellBorder * 30) * 0.5f
        heightMargin = (height - cellBorder * 30) * 0.5f
        grid.forEach { arr ->
            arr.forEach {
                if (it.type == 0) {
                    if (it.direction % 2 == 0) {
                        canvas.drawLine(
                            widthMargin + cellBorder * it.x + cellBorder * 0.5f,
                            heightMargin + cellBorder * it.y,
                            widthMargin + cellBorder * it.x + cellBorder * 0.5f,
                            heightMargin + cellBorder * (it.y + 1),
                            paint
                        )
                    } else {
                        canvas.drawLine(
                            widthMargin + cellBorder * it.x,
                            heightMargin + cellBorder * it.y + cellBorder * 0.5f,
                            widthMargin + cellBorder * (it.x + 1),
                            heightMargin + cellBorder * it.y + cellBorder * 0.5f,
                            paint
                        )
                    }

                } else
                    drawTriangle(canvas, it.x, it.y, it.direction)
            }
        }
    }

    private fun drawTriangle(canvas: Canvas, x: Int, y: Int, direction: Int) {
        when(direction) {
            0 -> {
                val arrowX = widthMargin + cellBorder * x + cellBorder * 0.5f
                val arrowY = heightMargin + cellBorder * y + cellBorder * 0.25f
                canvas.drawLine(
                    arrowX,
                    arrowY + cellBorder * 0.25f,
                    arrowX,
                    arrowY + cellBorder * 0.75f,
                    paint
                )
                path.moveTo(arrowX, arrowY)
                path.lineTo(arrowX - cellBorder * 0.144f, arrowY + cellBorder * 0.25f)
                path.lineTo(arrowX + cellBorder * 0.144f, arrowY + cellBorder * 0.25f)
            }
            1 -> {
                val arrowX = widthMargin + cellBorder * x + cellBorder * 0.75f
                val arrowY = heightMargin + cellBorder * y + cellBorder * 0.5f
                canvas.drawLine(
                    arrowX - cellBorder * 0.75f,
                    arrowY,
                    arrowX - cellBorder * 0.25f,
                    arrowY,
                    paint
                )
                path.moveTo(arrowX, arrowY)
                path.lineTo(arrowX - cellBorder * 0.25f, arrowY - cellBorder * 0.144f)
                path.lineTo(arrowX - cellBorder * 0.25f, arrowY + cellBorder * 0.144f)
            }
            2 -> {
                val arrowX = widthMargin + cellBorder * x + cellBorder * 0.5f
                val arrowY = heightMargin + cellBorder * y + cellBorder * 0.75f
                canvas.drawLine(
                    arrowX,
                    arrowY - cellBorder * 0.75f,
                    arrowX,
                    arrowY - cellBorder * 0.25f,
                    paint
                )
                path.moveTo(arrowX, arrowY)
                path.lineTo(arrowX - cellBorder * 0.144f, arrowY - cellBorder * 0.25f)
                path.lineTo(arrowX + cellBorder * 0.144f, arrowY - cellBorder * 0.25f)
            }
            3 -> {
                val arrowX = widthMargin + cellBorder * x + cellBorder * 0.25f
                val arrowY = heightMargin + cellBorder * y + cellBorder * 0.5f
                canvas.drawLine(
                    arrowX + cellBorder * 0.25f,
                    arrowY,
                    arrowX + cellBorder * 0.75f,
                    arrowY,
                    paint
                )
                path.moveTo(arrowX, arrowY)
                path.lineTo(arrowX + cellBorder * 0.25f, arrowY - cellBorder * 0.144f)
                path.lineTo(arrowX + cellBorder * 0.25f, arrowY + cellBorder * 0.144f)
            }
        }
        path.close()
        canvas.drawPath(path, trianglePaint)
    }
}
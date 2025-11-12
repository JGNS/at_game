package com.gamexigua.watermelon.core.base.ui.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.gamexigua.watermelon.core.base.R


class ColorBarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var barColor: Int = Color.BLUE
    private var cornerRadius: Float = 20f.dp() // 默认圆角

    init {
        // 支持 xml 属性
        attrs?.let {
            val ta = context.obtainStyledAttributes(it, R.styleable.ColorBarView)
            barColor = ta.getColor(R.styleable.ColorBarView_barColor, Color.BLUE)
            cornerRadius = ta.getDimension(R.styleable.ColorBarView_cornerRadius, 20f.dp())
            ta.recycle()
        }
        paint.color = barColor
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val rect = RectF(0f, 0f, width.toFloat(), height.toFloat())
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint)
    }

    /** 动态修改颜色 */
    fun setBarColor(color: Int) {
        barColor = color
        paint.color = color
        invalidate()
    }

    /** 动态修改圆角 */
    fun setCornerRadius(radius: Float) {
        cornerRadius = radius
        invalidate()
    }

    private fun Float.dp(): Float =
        this * resources.displayMetrics.density
}

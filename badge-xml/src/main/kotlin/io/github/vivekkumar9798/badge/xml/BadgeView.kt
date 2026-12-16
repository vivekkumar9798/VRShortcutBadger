package io.github.vivekkumar9798.badge.xml

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import io.github.vivekkumar9798.badge.formatter.BadgeCountFormatter
import io.github.vivekkumar9798.badge.listener.BadgeCountListener
import io.github.vivekkumar9798.badge.listener.BadgeResultCallback
import io.github.vivekkumar9798.badge.BadgeManager
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

public class BadgeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = DEFAULT_COLOR }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
        textSize = toPixels(TypedValue.COMPLEX_UNIT_SP, 11f)
    }
    private val textPaddingHorizontal = toPixels(TypedValue.COMPLEX_UNIT_DIP, 5f)
    private val textPaddingVertical = toPixels(TypedValue.COMPLEX_UNIT_DIP, 2f)
    private val dotSize = toPixels(TypedValue.COMPLEX_UNIT_DIP, 8f)
    private val savedCountListener = BadgeCountListener { count = savedCount() }

    public var count: Int = 0
        set(value) = change(field, value.coerceAtLeast(0)) { field = it }

    public var maxCount: Int = BadgeCountFormatter.DEFAULT_MAX_COUNT
        set(value) = change(field, value.coerceAtLeast(1)) { field = it }

    public var isDotOnly: Boolean = false
        set(value) = change(field, value) { field = it }

    public var isHiddenWhenZero: Boolean = true
        set(value) = change(field, value) { field = it }

    public var isFollowingSavedCount: Boolean = false
        set(value) {
            if (field == value) return
            field = value
            if (isAttachedToWindow) if (value) startFollowing() else stopFollowing()
        }

    public var savedCountSource: String? = null
        set(value) {
            if (field == value) return
            field = value
            if (isFollowingSavedCount && isAttachedToWindow && !isInEditMode) count = savedCount()
        }

    public var badgeColor: Int
        get() = backgroundPaint.color
        set(value) {
            backgroundPaint.color = value
            invalidate()
        }

    public var badgeTextColor: Int
        get() = textPaint.color
        set(value) {
            textPaint.color = value
            invalidate()
        }

    public var badgeTextSize: Float
        get() = textPaint.textSize
        set(value) = change(textPaint.textSize, value) { textPaint.textSize = it }

    public val isShowingBadge: Boolean
        get() = count > 0 || !isHiddenWhenZero

    private val label: String
        get() = BadgeCountFormatter.format(count, maxCount)

    init {
        val values = context.obtainStyledAttributes(attrs, R.styleable.BadgeView, defStyleAttr, 0)
        try {
            count = values.getInt(R.styleable.BadgeView_cbCount, 0)
            maxCount = values.getInt(R.styleable.BadgeView_cbMaxCount, maxCount)
            badgeColor = values.getColor(R.styleable.BadgeView_cbColor, badgeColor)
            badgeTextColor = values.getColor(R.styleable.BadgeView_cbTextColor, badgeTextColor)
            badgeTextSize = values.getDimension(R.styleable.BadgeView_cbTextSize, badgeTextSize)
            isDotOnly = values.getBoolean(R.styleable.BadgeView_cbDotOnly, false)
            isHiddenWhenZero = values.getBoolean(R.styleable.BadgeView_cbHideWhenZero, true)
            savedCountSource = values.getString(R.styleable.BadgeView_cbSavedCountSource)
            isFollowingSavedCount = values.getBoolean(R.styleable.BadgeView_cbFollowSavedCount, false)
        } finally {
            values.recycle()
        }
    }

    public fun setCountAndUpdateLauncher(count: Int, callback: BadgeResultCallback? = null) {
        this.count = count
        val source = savedCountSource
        if (source == null) {
            BadgeManager.setCountAsync(context, count, callback)
        } else {
            BadgeManager.setCountAsync(context, count, source, callback)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (isFollowingSavedCount) startFollowing()
    }

    override fun onDetachedFromWindow() {
        stopFollowing()
        super.onDetachedFromWindow()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        var width = 0f
        var height = 0f
        if (isShowingBadge) {
            if (isDotOnly) {
                width = dotSize
                height = dotSize
            } else {
                height = textPaint.fontMetrics.let { it.descent - it.ascent } + 2 * textPaddingVertical
                width = max(height, textPaint.measureText(label) + 2 * textPaddingHorizontal)
            }
            width += paddingLeft + paddingRight
            height += paddingTop + paddingBottom
        }
        setMeasuredDimension(
            resolveSize(ceil(width).toInt(), widthMeasureSpec),
            resolveSize(ceil(height).toInt(), heightMeasureSpec),
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!isShowingBadge) return
        val left = paddingLeft.toFloat()
        val top = paddingTop.toFloat()
        val right = (width - paddingRight).toFloat()
        val bottom = (height - paddingBottom).toFloat()
        if (right <= left || bottom <= top) return
        val radius = min(right - left, bottom - top) / 2
        canvas.drawRoundRect(left, top, right, bottom, radius, radius, backgroundPaint)
        if (!isDotOnly) {
            val baseline = (top + bottom - textPaint.ascent() - textPaint.descent()) / 2
            canvas.drawText(label, (left + right) / 2, baseline, textPaint)
        }
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        if (contentDescription == null && isShowingBadge) {
            info.text = if (isDotOnly) {
                context.getString(R.string.badge_unread_dot)
            } else {
                context.getString(R.string.badge_unread_count, label)
            }
        }
    }

    private fun startFollowing() {
        if (isInEditMode) return
        BadgeManager.addCountListener(savedCountListener)
        count = savedCount()
    }

    private fun savedCount(): Int =
        savedCountSource?.let { BadgeManager.getCount(context, it) } ?: BadgeManager.getCount(context)

    private fun stopFollowing() = BadgeManager.removeCountListener(savedCountListener)

    private inline fun <T> change(old: T, new: T, assign: (T) -> Unit) {
        if (old == new) return
        assign(new)
        requestLayout()
        invalidate()
    }

    private fun toPixels(unit: Int, value: Float): Float =
        TypedValue.applyDimension(unit, value, resources.displayMetrics)

    private companion object {
        const val DEFAULT_COLOR = 0xFFB3261E.toInt()
    }
}

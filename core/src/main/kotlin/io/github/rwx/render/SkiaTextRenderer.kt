package io.github.rwx.render

import io.github.rwx.render.canvas.Paint
import org.jetbrains.skia.Canvas
import kotlin.math.ceil

/**
 * Text shaping, alignment, wrapping and emission for [SkiaGraphicsEngine].
 *
 * [SkiaFonts] owns the caches; this class only decides where a shaped line lands and
 * turns rows into native draw calls. Measuring and drawing keep the engine's original
 * ceil/alignment/spacing semantics.
 */
internal class SkiaTextRenderer(
    private val fonts: SkiaFonts,
    private val paints: SkiaPaintAdapter,
) {
    fun line(text: String, paint: Paint?): ShapedText = fonts.line(text, paint)

    fun lines(text: String, paint: Paint?): Sequence<ShapedText?> = fonts.shapedLines(text, paint)

    fun lineSpacing(text: String, paint: Paint?): Float = fonts.lineSpacing(text, paint)

    fun alignedX(x: Float, width: Float, paint: Paint?): Float = when (paint?.textAlign()) {
        Paint.Align.CENTER -> x - width / 2f
        Paint.Align.RIGHT -> x - width
        else -> x
    }

    /** Draws one shaped line at its alignment-adjusted origin. */
    fun drawLine(canvas: Canvas, shaped: ShapedText, x: Float, baseline: Float, paint: Paint?) {
        shaped.blob?.let {
            canvas.drawTextBlob(it, alignedX(x, shaped.width, paint), baseline, paints.configure(paint))
        }
    }

    /** Draws wrapped rows from a shared baseline, advancing by [spacing]. */
    fun drawRows(
        canvas: Canvas,
        rows: Sequence<ShapedText?>,
        left: Float,
        firstBaseline: Float,
        spacing: Float,
        paint: Paint?,
    ) {
        val nativePaint = paints.configure(paint)
        rows.forEachIndexed { index, row ->
            row?.blob?.let { canvas.drawTextBlob(it, left, firstBaseline + spacing * index, nativePaint) }
        }
    }

    /** First-row height, rounded up, matching the engine's font measurement. */
    fun measuredHeight(text: String, paint: Paint?): Int {
        val firstRow = if ('\n' in text) text.substringBefore('\n') else text
        return ceil(fonts.line(firstRow, paint).height).toInt()
    }

    /** Widest row width, rounded up. */
    fun measuredWidth(text: String, paint: Paint?): Int {
        if ('\n' !in text) return ceil(fonts.line(text, paint).width).toInt()
        return ceil(fonts.shapedLines(text, paint).maxOf { it?.width ?: 0f }).toInt()
    }
}

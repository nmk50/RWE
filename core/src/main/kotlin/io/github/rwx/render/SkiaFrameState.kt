package io.github.rwx.render

import io.github.rwx.geometry.Rect
import io.github.rwx.geometry.RectF
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.Rect as SkiaRect
import kotlin.math.cos
import kotlin.math.sin

/**
 * Logical frame state for [SkiaGraphicsEngine]: save/restore stack, pending transform
 * and clips recorded in device space.
 *
 * The borrowed-canvas path keeps a single native save level for the whole frame and
 * only rebuilds it when the logical clip list changes; moving or rotating the next
 * sprite just updates the matrix. The texture-target path installs a native save per
 * draw with a non-initial state.
 */
internal class SkiaFrameState(private val checkOpen: () -> Unit) {
    private var state = INITIAL_STATE
    private var appliedState: CanvasState? = null
    private var frameBaseMatrix = Matrix33.IDENTITY
    private var frameStateRestoreCount = 0
    private val states = ArrayDeque<CanvasState>()

    /** True while no transform or clip has been applied (reference identity). */
    val isInitial: Boolean get() = state === INITIAL_STATE

    /** Value-equal variant used by the clear/fill replacement fast path. */
    val isDefault: Boolean get() = state == INITIAL_STATE

    fun reset() {
        state = INITIAL_STATE
        appliedState = null
        states.clear()
    }

    fun clearStack() {
        states.clear()
    }

    fun beginFrame(canvas: Canvas) {
        frameBaseMatrix = canvas.localToDeviceAsMatrix33
        frameStateRestoreCount = canvas.save()
    }

    /** Borrowed-canvas path: keep the frame save level until the clip list changes. */
    fun sync(canvas: Canvas) {
        if (appliedState !== state) {
            if (appliedState?.clips === state.clips) {
                // Clips are already in device space. Moving/rotating the next
                // sprite only needs a matrix update, including a return to identity.
                canvas.setMatrix(frameBaseMatrix.makeConcat(state.matrix))
            } else {
                canvas.restoreToCount(frameStateRestoreCount)
                canvas.save()
                apply(canvas, frameBaseMatrix)
            }
            appliedState = state
        }
    }

    /** Texture-target path: save level to restore, or null for the initial state. */
    fun saveForTarget(canvas: Canvas): Int? {
        // The common terrain batch has no transforms or clips to install.
        if (state === INITIAL_STATE) return null
        return canvas.save().also { apply(canvas, canvas.localToDeviceAsMatrix33) }
    }

    fun push() {
        checkOpen(); states.addLast(state)
    }

    fun pop() {
        checkOpen(); if (states.isNotEmpty()) state = states.removeLast()
    }

    fun clip(rect: SkiaRect?) {
        checkOpen()
        state = state.copy(clips = if (rect == null) emptyList() else state.clips + Clip(rect, state.matrix))
    }

    fun concat(matrix: Matrix33) {
        checkOpen()
        if (matrix.mat === Matrix33.IDENTITY.mat) return
        state = state.copy(
            matrix = if (state.matrix.mat === Matrix33.IDENTITY.mat) matrix else state.matrix.makeConcat(matrix)
        )
    }

    fun rotate(degrees: Float, pivotX: Float, pivotY: Float) = concat(rotationMatrix(degrees, pivotX, pivotY))

    fun scale(scaleX: Float, scaleY: Float) {
        checkOpen()
        if (scaleX != 1f || scaleY != 1f) concat(Matrix33.makeScale(scaleX, scaleY))
    }

    fun scaleTranslate(scaleX: Float, scaleY: Float, translateX: Float, translateY: Float) {
        checkOpen()
        if (scaleX == 1f && scaleY == 1f && translateX.isFinite() && translateY.isFinite()) return
        concat(
            Matrix33(
                scaleX, 0f, translateX - scaleX * translateX,
                0f, scaleY, translateY - scaleY * translateY,
                0f, 0f, 1f,
            )
        )
    }

    fun translate(x: Float, y: Float) {
        checkOpen()
        if (x != 0f || y != 0f) concat(Matrix33.makeTranslate(x, y))
    }

    inline fun transformed(matrix: Matrix33, draw: () -> Unit) {
        push()
        try {
            concat(matrix); draw()
        } finally {
            pop()
        }
    }

    private fun apply(canvas: Canvas, base: Matrix33) {
        for ((rect, matrix) in state.clips) {
            canvas.setMatrix(base.makeConcat(matrix))
            canvas.clipRect(rect, false)
        }
        if (state !== INITIAL_STATE) canvas.setMatrix(base.makeConcat(state.matrix))
    }

    private data class Clip(val rect: SkiaRect, val matrix: Matrix33)
    private data class CanvasState(val matrix: Matrix33 = Matrix33.IDENTITY, val clips: List<Clip> = emptyList())

    private companion object {
        val INITIAL_STATE = CanvasState()
    }
}

internal fun Rect.toSkia() = SkiaRect(a.toFloat(), b.toFloat(), c.toFloat(), d.toFloat())
internal fun RectF.toSkia() = SkiaRect(a, b, c, d)

internal fun rotationMatrix(degrees: Float, pivotX: Float, pivotY: Float): Matrix33 {
    if (degrees == 0f && pivotX.isFinite() && pivotY.isFinite()) return Matrix33.IDENTITY
    val radians = Math.toRadians(degrees.toDouble())
    val cosine = cos(radians).toFloat()
    val sine = sin(radians).toFloat()
    return Matrix33(
        cosine, -sine, pivotX - pivotX * cosine + pivotY * sine,
        sine, cosine, pivotY - pivotY * cosine - pivotX * sine,
        0f, 0f, 1f,
    )
}

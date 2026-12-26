package io.github.eduferro26.karooscreens

import android.content.Context
import android.graphics.Paint
import kotlin.math.min
import kotlin.math.roundToInt

/** Lo común a Bloques y Cuadro: campos rectangulares pegados, separados por un hueco fino. */
abstract class GridPainter(
    context: Context,
    font: Int,
    capHeight: Float,
    private val labelSize: Float,
    private val cellSize: Float,
    private val lowCellSize: Float,
    private val balanceSize: Float,
    private val gearSize: Float,
) : StylePainter(context, font, capHeight) {
    protected abstract fun main(
        piece: Piece.Main,
        width: Float,
        height: Float,
    )

    /** El dibujo del centro del equilibrio, entre los dos números. */
    protected abstract fun balanceMark(
        center: Float,
        left: Double?,
    )

    /** Fondo de un campo normal; quien lo cambie, que cambie también [cellInk]. */
    protected open fun cellColor(metric: Metric): Int = theme.card

    /** Color de todo el texto de un campo, o null para los normales. */
    protected open fun cellInk(metric: Metric): Int? = null

    /** Dibuja un campo de otra forma y devuelve true, o false para dejarlo como los demás. */
    protected open fun special(
        metric: Metric,
        width: Float,
        height: Float,
    ): Boolean = false

    override fun paint(
        screen: Screen,
        width: Float,
        height: Float,
    ) {
        val pairs = screen.pieces.count { it is Piece.Pair }
        // La última fila es más alta: los botones del Karoo pisan sus esquinas.
        val extra = if (screen.pieces.last() is Piece.Pair) BUTTONS else 0f
        val free = height - GAP * (screen.pieces.size - 1) - screen.pieces.map(::fixedHeight).sum() - extra
        var top = 0f
        screen.pieces.forEachIndexed { index, piece ->
            val high =
                if (piece is Piece.Pair) free / pairs + (if (index == screen.pieces.lastIndex) extra else 0f) else fixedHeight(piece)
            when (piece) {
                is Piece.Main -> at(0f, top) { main(piece, width, high) }
                is Piece.Pair -> {
                    val half = (width - GAP) / 2
                    at(0f, top) { cell(piece.left, half, high) }
                    at(half + GAP, top) { cell(piece.right, half, high) }
                }
                Piece.Balance -> at(0f, top) { balance(width, high) }
                Piece.Gears -> at(0f, top) { gears(width, high) }
            }
            top += high + GAP
        }
    }

    private fun fixedHeight(piece: Piece): Float =
        when (piece) {
            is Piece.Main -> 194f
            is Piece.Pair -> 0f
            Piece.Balance -> 125f
            Piece.Gears -> 371f
        }

    protected fun background(
        width: Float,
        height: Float,
        color: Int = theme.card,
    ) = box(0f, 0f, width, height, color)

    protected fun box(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        color: Int,
    ) {
        fill.color = color
        canvas.drawRect(left, top, right, bottom, fill)
    }

    protected fun fullName(metric: Metric): String = if (metric == Metric.POWER_3S) "${name(metric)} $SMOOTHING" else name(metric)

    protected fun caption(
        value: String,
        x: Float,
        baseline: Float,
        align: Paint.Align = Paint.Align.LEFT,
        color: Int = theme.muted,
        size: Float = labelSize,
    ) = write(value, x, baseline, size, align, color)

    protected fun header(
        metric: Metric,
        width: Float,
        color: Int = theme.muted,
    ) {
        caption(fullName(metric), MARGIN, HEADER, color = color)
        caption(unit(metric), width - 16f, HEADER, Paint.Align.RIGHT, color)
    }

    private fun cell(
        metric: Metric,
        width: Float,
        height: Float,
    ) {
        background(width, height, cellColor(metric))
        if (special(metric, width, height)) return
        val ink = cellInk(metric)
        header(metric, width, ink ?: theme.muted)
        val middle = 40f + (min(height, 150f) - 54f) / 2
        if (state[metric] is Reading.Searching) {
            searching(MARGIN, middle + 16f, width - 2 * MARGIN)
            return
        }
        val number = value(metric)
        val size = fit(number, width - 30f, if (height < 130f) lowCellSize else cellSize)
        write(number, 15f, middle + digits(size) / 2, size, color = ink ?: theme.ink)
    }

    private fun balance(
        width: Float,
        height: Float,
    ) {
        background(width, height)
        val right = width - MARGIN
        val baseline = 105f
        val left = balanceLeft()
        val percent = left?.roundToInt()
        caption(string(R.string.left), MARGIN, HEADER)
        caption(SMOOTHING, width / 2, HEADER, Paint.Align.CENTER)
        caption(string(R.string.right), right, HEADER, Paint.Align.RIGHT)
        val leftText = percent?.toString() ?: Format.NO_VALUE
        write(leftText, 15f, baseline, balanceSize)
        caption("%", 15f + measure(leftText, balanceSize) + 4f, baseline)
        caption("%", right, baseline, Paint.Align.RIGHT)
        write(percent?.let { "${100 - it}" } ?: Format.NO_VALUE, right - measure("%", labelSize) - 4f, baseline, balanceSize, Paint.Align.RIGHT)
        balanceMark(width / 2, left)
    }

    private fun gears(
        width: Float,
        height: Float,
    ) {
        background(width, height)
        val right = width - MARGIN
        caption(name(Metric.FRONT_GEAR), MARGIN, HEADER)
        batteries(right, 6f)
        gear(12f, 66f + digits(gearSize), right - 12f, gearSize)
        cogs(MARGIN, right, bottom = 334f, height = 130f, radius = 0f)
    }

    protected companion object {
        const val GAP = 5f
        const val MARGIN = 18f
        const val HEADER = 32f
        const val BUTTONS = 18f

        /** El hueco entre los dos números del equilibrio es estrecho: el tope está en 45 y 55 %. */
        const val BALANCE_LIMIT = 5
    }
}

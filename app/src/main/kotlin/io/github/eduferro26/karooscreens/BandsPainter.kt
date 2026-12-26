package io.github.eduferro26.karooscreens

import android.content.Context
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/** Estilo Franjas: fondo liso y franjas separadas por líneas de puntos. */
class BandsPainter(
    context: Context,
) : StylePainter(context, R.font.franjas, capHeight = 0.7f) {
    private val dots =
        Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            pathEffect = DashPathEffect(floatArrayOf(2f, 2f), 0f)
        }
    private var width = 0f
    private var right = 0f

    init {
        // Cifras del mismo ancho, para que los números no bailen.
        text.fontFeatureSettings = "tnum"
    }

    override fun theme(night: Boolean) = if (night) Theme.BANDS_NIGHT else Theme.BANDS_DAY

    override fun paint(
        screen: Screen,
        width: Float,
        height: Float,
    ) {
        this.width = width
        right = width - MARGIN
        dots.color = theme.line
        val pairs = screen.pieces.count { it is Piece.Pair }
        val pairHeight = (HEIGHT - screen.pieces.map(::fixedHeight).sum()) / pairs
        var top = 0f
        screen.pieces.forEachIndexed { index, piece ->
            if (index > 0) canvas.drawLine(MARGIN, top, right, top, dots)
            at(0f, top) {
                when (piece) {
                    is Piece.Main -> main(piece)
                    is Piece.Pair -> {
                        cell(piece.left, MARGIN, width / 2, pairHeight)
                        cell(piece.right, width / 2 + 16f, right, pairHeight)
                    }
                    Piece.Balance -> balance()
                    Piece.Gears -> gears()
                }
            }
            top += if (piece is Piece.Pair) pairHeight else fixedHeight(piece)
        }
    }

    /** Las parejas de datos se reparten lo que dejan libre las demás piezas. */
    private fun fixedHeight(piece: Piece): Float =
        when (piece) {
            is Piece.Main -> 200f
            is Piece.Pair -> 0f
            Piece.Balance -> 164f
            Piece.Gears -> 312f
        }

    private fun main(piece: Piece.Main) {
        label(name(piece.average).uppercase(), MARGIN, 32f)
        write(value(piece.average), MARGIN, 80f, 52f)
        label(name(piece.max).uppercase(), right, 32f, Paint.Align.RIGHT)
        write(value(piece.max), right, 80f, 52f, Paint.Align.RIGHT)
        val smoothing = if (piece.metric == Metric.POWER_3S) "$SMOOTHING " else ""
        val unit = unit(piece.metric)
        val left = width / 2 - (measure(smoothing, LABEL) + measure(unit, LABEL)) / 2
        write(smoothing, left, 32f, LABEL, color = Theme.WARNING)
        label(unit, left + measure(smoothing, LABEL), 32f)
        val room = width - 2 * 132f
        if (state[piece.metric] is Reading.Searching) {
            searching(width / 2, 118f, room, Paint.Align.CENTER)
        } else {
            val number = value(piece.metric)
            write(number, width / 2, 135f, fit(number, room, 126f), Paint.Align.CENTER)
        }
        ladder(piece.metric, 139f)
    }

    private fun cell(
        metric: Metric,
        left: Float,
        end: Float,
        height: Float,
    ) {
        val maxSize = min(96f, (height - 58f) / 0.7f)
        val gap = 11f + (maxSize - 74f) * 0.15f
        val top = (height - LABEL_HEIGHT - gap - digits(maxSize)) / 2 - 1f
        val baseline = top + LABEL_HEIGHT + gap + digits(maxSize)
        title(metric, left, top + LABEL_HEIGHT)
        if (state[metric] is Reading.Searching) {
            searching(left, baseline - 3f, end - left)
            return
        }
        val number = value(metric)
        val unit = unit(metric)
        val size = fit(number, end - left - measure(unit, LABEL) - 7f, maxSize)
        write(number, left - 3f, baseline, size)
        label(unit, left - 3f + measure(number, size) + 7f, baseline)
    }

    private fun balance() {
        val left = balanceLeft()
        label(string(R.string.left), MARGIN, 36f)
        label(string(R.string.right), right, 36f, Paint.Align.RIGHT)
        write(SMOOTHING, width / 2, 36f, LABEL, Paint.Align.CENTER, Theme.WARNING)
        val percent = left?.roundToInt()
        val leftText = percent?.toString() ?: Format.NO_VALUE
        write(leftText, MARGIN - 2f, 102f, 76f)
        label("%", MARGIN + measure(leftText, 76f) + 5f, 102f)
        write(percent?.let { "${100 - it}" } ?: Format.NO_VALUE, right - measure("%", LABEL) - 5f, 102f, 76f, Paint.Align.RIGHT)
        label("%", right, 102f, Paint.Align.RIGHT)

        slanted(MARGIN, 122f, right - MARGIN, SEGMENT, theme.off)
        if (left != null) {
            val shift = balanceShift(left) * (right - MARGIN) / 2
            slanted(min(width / 2, width / 2 + shift), 122f, abs(shift), SEGMENT, theme.active)
        }
        fill.color = theme.ink
        canvas.drawRect(width / 2 - 2f, 115f, width / 2 + 2f, 151f, fill)
    }

    private fun gears() {
        label(name(Metric.FRONT_GEAR), MARGIN, 38f)
        batteries(right, 8f)
        gear(MARGIN - 4f, 166f, right - MARGIN, 140f)
        cogs(MARGIN, right, bottom = 306f, height = 108f, radius = 0f)
    }

    private fun ladder(
        metric: Metric,
        y: Float,
    ) {
        val limits = state.profile.zones(metric.kind)
        if (limits.isEmpty()) return
        val value = state.value(metric)
        val active = value?.let { Format.zone(it, limits) }
        val big = if (active == null) 0f else if (limits.size > 5) 96f else 118f
        val others = if (active == null) limits.size else (limits.size - 1).coerceAtLeast(1)
        val small = (right - MARGIN - big - 5f * (limits.size - 1)) / others
        var x = MARGIN
        limits.indices.forEach { zone ->
            if (zone != active) {
                slanted(x, y + 11f, small, SEGMENT, Theme.zoneColor(zone))
                x += small + 5f
                return@forEach
            }
            val shape = slanted(x, y, big, 44f, Theme.zoneColor(zone))
            theme.zoneOutline?.let {
                stroke.color = it
                stroke.strokeWidth = 3f
                canvas.drawPath(shape, stroke)
            }
            text.textSkewX = -0.25f
            write("Z${zone + 1}", x + big / 2, y + 36f, 38f, Paint.Align.CENTER, Theme.zoneTextColor(zone))
            text.textSkewX = 0f
            pointer(x + big * Format.zoneProgress(value, limits), y + 47f)
            x += big + 5f
        }
    }

    private fun pointer(
        x: Float,
        y: Float,
    ) {
        fill.color = theme.ink
        val shape = Path()
        shape.moveTo(x, y)
        shape.lineTo(x + 9f, y + 11f)
        shape.lineTo(x - 9f, y + 11f)
        shape.close()
        canvas.drawPath(shape, fill)
    }

    private fun slanted(
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        color: Int,
    ): Path {
        val lean = height * SLANT / 2
        val shape = Path()
        shape.moveTo(x + lean, y)
        shape.lineTo(x + width + lean, y)
        shape.lineTo(x + width - lean, y + height)
        shape.lineTo(x - lean, y + height)
        shape.close()
        fill.color = color
        canvas.drawPath(shape, fill)
        return shape
    }

    private companion object {
        /** Los botones del Karoo pisan las esquinas a partir de 623. */
        const val HEIGHT = 620f
        const val MARGIN = 18f
        const val LABEL_HEIGHT = 19f
        const val SEGMENT = 22f
        const val SLANT = 0.249f
    }
}

package io.github.eduferro26.karooscreens

import android.content.Context
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/** Estilo Tarjetas: cada dato en su recuadro redondeado, sobre el gris del Karoo. */
class CardsPainter(
    context: Context,
) : StylePainter(context, R.font.tarjetas, capHeight = 0.731f) {
    override fun theme(night: Boolean) = if (night) Theme.CARDS_NIGHT else Theme.CARDS_DAY

    override fun paint(
        screen: Screen,
        width: Float,
        height: Float,
    ) {
        val free = height - GAP * (screen.pieces.size + 1)
        val total = screen.pieces.map(::weight).sum()
        var top = GAP
        screen.pieces.forEachIndexed { index, piece ->
            val high = free * weight(piece) / total
            // Los botones del Karoo pisan las esquinas inferiores.
            val inset = if (index == screen.pieces.lastIndex) BUTTON_INSET else BOTTOM_PADDING
            val wide = width - 2 * GAP
            when (piece) {
                is Piece.Main -> card(GAP, top, wide, high) { main(piece, wide, high) }
                is Piece.Pair -> {
                    val half = (wide - GAP) / 2
                    card(GAP, top, half, high) { cell(piece.left, half, high - inset) }
                    card(GAP + half + GAP, top, half, high) { cell(piece.right, half, high - inset) }
                }
                Piece.Balance -> card(GAP, top, wide, high) { balance(wide, high) }
                Piece.Gears -> card(GAP, top, wide, high) { gears(wide, high - inset) }
            }
            top += high + GAP
        }
    }

    /** Reparto de la altura entre las piezas. */
    private fun weight(piece: Piece): Float =
        when (piece) {
            is Piece.Main -> 1.75f
            is Piece.Pair -> 1f
            Piece.Balance -> 1.1f
            Piece.Gears -> 2f
        }

    private fun card(
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        draw: () -> Unit,
    ) = at(left, top) {
        fill.color = theme.card
        canvas.drawRoundRect(0f, 0f, width, height, CARD_RADIUS, CARD_RADIUS, fill)
        draw()
    }

    private fun main(
        piece: Piece.Main,
        width: Float,
        height: Float,
    ) {
        val right = width - PADDING
        title(piece.metric, PADDING, HEADER_BASELINE)
        val ladderTop = height - 9f - PILL_HEIGHT
        ladder(piece.metric, RectF(PADDING, ladderTop, right, ladderTop + PILL_HEIGHT))

        // Media y máximo, uno encima del otro, con su nombre a la izquierda.
        val sideLeft = right - 150f
        listOf(piece.average to 52f, piece.max to 112f).forEach { (metric, baseline) ->
            label(name(metric), sideLeft, baseline)
            val number = value(metric)
            write(number, right, baseline, fit(number, 82f, 52f), Paint.Align.RIGHT)
        }

        val room = sideLeft - PADDING - 12f
        val bottom = ladderTop - 9f
        if (state[piece.metric] is Reading.Searching) {
            searching(PADDING, bottom - 22f, room)
            return
        }
        val number = value(piece.metric)
        val unit = unit(piece.metric)
        val size = fit(number, room - measure(unit, LABEL) - 7f, 126f, bottom - HEADER)
        write(number, PADDING, bottom, size)
        label(unit, PADDING + measure(number, size) + 7f, bottom)
    }

    private fun cell(
        metric: Metric,
        width: Float,
        bottom: Float,
    ) {
        title(metric, PADDING, HEADER_BASELINE)
        label(unit(metric), width - PADDING, HEADER_BASELINE, Paint.Align.RIGHT)
        val room = width - 2 * PADDING
        val middle = (HEADER + bottom) / 2
        if (state[metric] is Reading.Searching) {
            searching(PADDING, middle + 16f, room)
            return
        }
        val number = value(metric)
        val size = fit(number, room, 110f, bottom - HEADER)
        write(number, PADDING, middle + digits(size) / 2, size)
    }

    private fun balance(
        width: Float,
        height: Float,
    ) {
        val right = width - PADDING
        val left = balanceLeft()
        label(string(R.string.left), PADDING, HEADER_BASELINE)
        label(string(R.string.right), right, HEADER_BASELINE, Paint.Align.RIGHT)
        write(SMOOTHING, width / 2, HEADER_BASELINE, LABEL, Paint.Align.CENTER, Theme.WARNING)
        val barTop = height - 20f - DOT_HEIGHT
        val baseline = barTop - 17f
        val percent = left?.roundToInt()
        val leftText = percent?.toString() ?: Format.NO_VALUE
        write(leftText, PADDING, baseline, 84f)
        label("%", PADDING + measure(leftText, 84f) + 5f, baseline)
        write(percent?.let { "${100 - it}" } ?: Format.NO_VALUE, right - measure("%", LABEL) - 5f, baseline, 84f, Paint.Align.RIGHT)
        label("%", right, baseline, Paint.Align.RIGHT)

        dot(PADDING, right, barTop, theme.off)
        if (left != null) {
            val shift = balanceShift(left) * (right - PADDING) / 2
            fill.color = theme.active
            val start = min(width / 2, width / 2 + shift)
            canvas.drawRect(start, barTop, start + abs(shift), barTop + DOT_HEIGHT, fill)
        }
        fill.color = theme.ink
        canvas.drawRoundRect(width / 2 - 3f, barTop - 7f, width / 2 + 3f, barTop + DOT_HEIGHT + 7f, 3f, 3f, fill)
    }

    private fun gears(
        width: Float,
        bottom: Float,
    ) {
        val right = width - PADDING
        title(Metric.FRONT_GEAR, PADDING, HEADER_BASELINE + 4f)
        batteries(right, 10f)
        gear(PADDING, 164f, right - PADDING, 138f)
        cogs(PADDING, right, bottom - 6f, height = bottom - 192f, radius = 6f)
    }

    private fun ladder(
        metric: Metric,
        box: RectF,
    ) {
        val limits = state.profile.zones(metric.kind)
        if (limits.isEmpty()) return
        val active = state.value(metric)?.let { Format.zone(it, limits) }
        val pill = if (active == null) 0f else 84f
        val dots = if (active == null) limits.size else (limits.size - 1).coerceAtLeast(1)
        val dotWidth = (box.width() - pill - 6f * (limits.size - 1)) / dots
        var x = box.left
        limits.indices.forEach { zone ->
            if (zone == active) {
                pill(zone, RectF(x, box.top, x + pill, box.bottom))
                x += pill + 6f
            } else {
                dot(x, x + dotWidth, box.centerY() - DOT_HEIGHT / 2, theme.off)
                x += dotWidth + 6f
            }
        }
    }

    private fun dot(
        left: Float,
        right: Float,
        top: Float,
        color: Int,
    ) {
        fill.color = color
        canvas.drawRoundRect(left, top, right, top + DOT_HEIGHT, DOT_HEIGHT / 2, DOT_HEIGHT / 2, fill)
    }

    private fun pill(
        zone: Int,
        box: RectF,
    ) {
        val radius = box.height() / 2
        fill.color = Theme.zoneColor(zone)
        canvas.drawRoundRect(box, radius, radius, fill)
        theme.zoneOutline?.let {
            stroke.color = it
            stroke.strokeWidth = 3f
            canvas.drawRoundRect(box, radius, radius, stroke)
        }
        write("Z${zone + 1}", box.centerX(), box.centerY() + digits(PILL_TEXT) / 2, PILL_TEXT, Paint.Align.CENTER, Theme.zoneTextColor(zone))
    }

    private companion object {
        const val GAP = 7f
        const val PADDING = 18f
        const val CARD_RADIUS = 24f
        const val HEADER = 40f
        const val HEADER_BASELINE = 32f
        const val BOTTOM_PADDING = 12f
        const val BUTTON_INSET = 18f
        const val PILL_HEIGHT = 44f
        const val PILL_TEXT = 38f
        const val DOT_HEIGHT = 22f
    }
}

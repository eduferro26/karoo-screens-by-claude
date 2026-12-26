package io.github.eduferro26.karooscreens

import android.content.Context
import android.graphics.Paint

/** Estilo Bloques: el fondo de la potencia y del pulso es el color de la zona. */
class BlocksPainter(
    context: Context,
) : GridPainter(
        context,
        R.font.bloques,
        capHeight = 0.698f,
        labelSize = 25f,
        cellSize = 100f,
        lowCellSize = 78f,
        balanceSize = 84f,
        gearSize = 142f,
    ) {
    override fun theme(night: Boolean) = if (night) Theme.GRID_NIGHT else Theme.GRID_DAY

    /** En esta pantalla solo la potencia y el pulso llevan color. */
    private fun zone(metric: Metric): Int? = if (metric == Metric.POWER_3S || metric == Metric.HEART_RATE) state.steadyZone(metric) else null

    override fun cellColor(metric: Metric): Int = zone(metric)?.let(theme::zoneColor) ?: theme.card

    override fun cellInk(metric: Metric): Int? = zone(metric)?.let(Theme::zoneTextColor)

    override fun main(
        piece: Piece.Main,
        width: Float,
        height: Float,
    ) {
        val metric = piece.metric
        val soft = cellInk(metric) ?: theme.muted
        val ink = cellInk(metric) ?: theme.ink
        val right = width - MARGIN
        background(width, height, cellColor(metric))
        caption("${fullName(metric)} · ${unit(metric)}", MARGIN, 33f, color = soft, size = LABEL)
        listOf(piece.average to 33f, piece.max to 122f).forEach { (side, baseline) ->
            caption(name(side), right, baseline, Paint.Align.RIGHT, soft, LABEL)
            val number = value(side)
            write(number, right, baseline + 45f, fit(number, 110f, 50f), Paint.Align.RIGHT, ink)
        }
        val middle = height / 2 + 20f
        if (state[metric] is Reading.Searching) {
            searching(MARGIN, middle + 16f, 300f)
            return
        }
        val number = value(metric)
        val size = fit(number, 300f, 170f)
        write(number, 14f, middle + digits(size) / 2, size, color = ink)
    }

    /** Una barra que se desplaza hacia la pierna que más empuja. */
    override fun balanceMark(
        center: Float,
        left: Double?,
    ) {
        box(center - 1.5f, 44f, center + 1.5f, 106f, theme.off)
        if (left == null) return
        val x = center + balanceShift(left, BALANCE_LIMIT.toFloat()) * 66f
        box(x - 8f, 44f, x + 8f, 106f, theme.active)
    }
}

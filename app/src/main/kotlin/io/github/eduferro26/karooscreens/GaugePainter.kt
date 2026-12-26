package io.github.eduferro26.karooscreens

import android.content.Context
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/** Estilo Cuadro: como un cuadro de mandos digital, con barras cada vez más altas que se encienden. */
class GaugePainter(
    context: Context,
) : GridPainter(
        context,
        R.font.cuadro,
        capHeight = 0.688f,
        labelSize = 27f,
        cellSize = 112f,
        lowCellSize = 86f,
        balanceSize = 92f,
        gearSize = 164f,
    ) {
    override fun theme(night: Boolean) = if (night) Theme.GAUGE_NIGHT else Theme.GAUGE_DAY

    override fun main(
        piece: Piece.Main,
        width: Float,
        height: Float,
    ) {
        val metric = piece.metric
        background(width, height)
        ramp(metric, 16f, width - 16f, bottom = height - 10f, bars = 28, low = 14f, high = height - 22f, curve = 2.6f)
        val name = fullName(metric)
        caption(name, MARGIN, 30f)
        caption(unit(metric), MARGIN + measure(name, LABEL) + 10f, 30f)
        listOf(piece.average to 34f, piece.max to 71f).forEach { (side, baseline) ->
            caption(name(side), 252f, baseline, size = 24f)
            write(value(side), 315f, baseline, 38f)
        }
        val middle = 36f + (height - 86f) / 2
        if (state[metric] is Reading.Searching) {
            searching(MARGIN, middle + 16f, 232f)
            return
        }
        val number = value(metric)
        val size = fit(number, 232f, 146f)
        write(number, 13f, middle + digits(size) / 2, size)
    }

    /** Si el campo es alto, la cadencia y la potencia llevan también sus barras. */
    override fun special(
        metric: Metric,
        width: Float,
        height: Float,
    ): Boolean {
        if (height < 130f || (metric != Metric.CADENCE && metric != Metric.POWER_3S)) return false
        ramp(metric, 16f, width - 16f, bottom = height - 8f, bars = 16, low = 6f, high = height - 53f, curve = 4f)
        header(metric, width)
        if (state[metric] is Reading.Searching) {
            searching(MARGIN, 90f, 140f)
        } else {
            val number = value(metric)
            write(number, 14f, 106f, fit(number, 125f, 90f))
        }
        return true
    }

    /** Barras encendidas hasta el valor, cada una más alta que la anterior y con el color de su zona. */
    private fun ramp(
        metric: Metric,
        left: Float,
        right: Float,
        bottom: Float,
        bars: Int,
        low: Float,
        high: Float,
        curve: Float,
    ) {
        val limits = state.profile.zones(metric.kind)
        val scale = Scale.of(metric.kind, limits)
        val step = (scale.high - scale.low) / bars
        val bar = (right - left - (bars - 1) * BAR_SPACE) / bars
        val value = state.value(metric)
        repeat(bars) { index ->
            val from = scale.low + index * step
            val color =
                when {
                    value == null || value <= from -> theme.off
                    else -> Format.zone(min(from + step / 2, value), limits)?.let(theme::zoneColor) ?: theme.active
                }
            val x = left + index * (bar + BAR_SPACE)
            val height = low + (high - low) * (index / (bars - 1f)).pow(curve)
            box(x, bottom - height, x + bar, bottom, color)
        }
    }

    /** Del centro hacia fuera, una barra encendida por cada 1 % de más en esa pierna. */
    override fun balanceMark(
        center: Float,
        left: Double?,
    ) {
        val lean = left?.let { 50 - it.roundToInt() } ?: 0
        for (step in 1..BALANCE_LIMIT) {
            for (side in listOf(-1, 1)) {
                val x = center + side * (2f + step * 15f)
                val lit = lean * side >= step
                box(x - 5.5f, 91f - step * 9f, x + 5.5f, 109f, if (lit) theme.active else theme.off)
            }
        }
        box(center - 2f, 44f, center + 2f, 109f, theme.muted)
    }

    private companion object {
        const val BAR_SPACE = 4f
    }
}

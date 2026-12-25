package io.github.eduferro26.karooscreens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Dibuja una [Screen]: fondo liso y franjas separadas por líneas de puntos.
 *
 * Las medidas están en píxeles del Karoo 3, donde el hueco del campo es de 480x641. Si el Karoo
 * da otro tamaño, todo se escala.
 */
class ScreenRenderer(
    private val context: Context,
) {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val outline =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
    private val dots =
        Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            pathEffect = DashPathEffect(floatArrayOf(2f, 2f), 0f)
        }
    private val text =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = context.resources.getFont(R.font.franjas)
            // Cifras del mismo ancho, para que los números no bailen.
            fontFeatureSettings = "tnum"
        }

    fun render(
        screen: Screen,
        state: RideState,
        night: Boolean,
        width: Int,
        height: Int,
    ): Bitmap {
        // RGB_565 ocupa la mitad: la imagen viaja a la app del Karoo una vez por segundo.
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        val canvas = Canvas(bitmap)
        val scale = min(width / REF_WIDTH, height / REF_HEIGHT)
        canvas.scale(scale, scale)
        val theme = if (night) Theme.NIGHT else Theme.DAY
        canvas.drawColor(theme.background)
        dots.color = theme.line
        val right = width / scale
        var top = 0f
        screen.bands.forEachIndexed { index, band ->
            if (index > 0) canvas.drawLine(MARGIN, top, right - MARGIN, top, dots)
            Frame(canvas, state, theme, right, top).draw(band)
            top += band.height
        }
        return bitmap
    }

    private inner class Frame(
        private val canvas: Canvas,
        private val state: RideState,
        private val theme: Theme,
        private val width: Float,
        private val top: Float,
    ) {
        private val right = width - MARGIN

        fun draw(band: Band) =
            when (band) {
                is Band.Main -> main(band)
                is Band.Wide -> wide(band)
                is Band.Pair -> {
                    cell(band.left, MARGIN, width / 2)
                    cell(band.right, width / 2 + 16f, right)
                }
                Band.Balance -> balance()
                Band.Gears -> gears()
            }

        private fun main(band: Band.Main) {
            label(name(band.average).uppercase(), MARGIN, 32f)
            write(value(band.average), MARGIN, 80f, 52f)
            label(name(band.max).uppercase(), right, 32f, Paint.Align.RIGHT)
            write(value(band.max), right, 80f, 52f, Paint.Align.RIGHT)
            val smoothing = if (band.metric == Metric.POWER_3S) "3s " else ""
            val unit = Format.unit(band.metric.kind, state.profile)
            val left = width / 2 - (measure(smoothing, LABEL) + measure(unit, LABEL)) / 2
            write(smoothing, left, 32f, LABEL, color = Theme.WARNING)
            label(unit, left + measure(smoothing, LABEL), 32f)
            val room = width - 2 * 132f
            if (state[band.metric] is Reading.Searching) {
                searching(width / 2, 118f, room, Paint.Align.CENTER)
            } else {
                val number = value(band.metric)
                write(number, width / 2, 135f, fit(number, room, 126f), Paint.Align.CENTER)
            }
            ladder(band.metric, 139f)
        }

        private fun wide(band: Band.Wide) {
            val sideLabels = width - 84f
            listOf(band.average to 52f, band.max to 99f).forEach { (metric, baseline) ->
                write(value(metric), sideLabels - 8f, baseline, 42f, Paint.Align.RIGHT)
                label(name(metric).uppercase(), sideLabels, baseline)
            }
            if (state[band.metric] is Reading.Searching) {
                searching(MARGIN, 80f, 250f)
            } else {
                val number = value(band.metric)
                write(number, MARGIN - 4f, 108f, 120f)
                label(Format.unit(band.metric.kind, state.profile), MARGIN + measure(number, 120f) + 10f, 96f)
            }
        }

        private fun cell(
            metric: Metric,
            left: Float,
            end: Float,
        ) {
            label(name(metric), left, 32f)
            if (state[metric] is Reading.Searching) {
                searching(left, 92f, end - left)
                return
            }
            val number = value(metric)
            val unit = Format.unit(metric.kind, state.profile)
            val size = fit(number, end - left - measure(unit, LABEL) - 7f, 74f)
            write(number, left - 3f, 95f, size)
            label(unit, left - 3f + measure(number, size) + 7f, 95f)
        }

        private fun balance() {
            val left = state.value(Metric.BALANCE_LEFT_3S)?.takeIf { it in 0.0..100.0 }
            label(context.getString(R.string.left), MARGIN, 33f)
            label(context.getString(R.string.right), right, 33f, Paint.Align.RIGHT)
            write("3s", width / 2, 33f, LABEL, Paint.Align.CENTER, Theme.WARNING)
            val percent = left?.roundToInt()
            val unitWidth = measure("%", LABEL)
            val leftText = percent?.toString() ?: Format.NO_VALUE
            write(leftText, MARGIN - 2f, 90f, 64f)
            label("%", MARGIN + measure(leftText, 64f) + 5f, 90f)
            write(percent?.let { "${100 - it}" } ?: Format.NO_VALUE, right - unitWidth - 5f, 90f, 64f, Paint.Align.RIGHT)
            label("%", right, 90f, Paint.Align.RIGHT)

            slanted(MARGIN, 104f, right - MARGIN, SEGMENT, theme.off)
            if (left != null) {
                val shift = (50 - left).toFloat().coerceIn(-BALANCE_RANGE, BALANCE_RANGE) / BALANCE_RANGE * (right - MARGIN) / 2
                slanted(min(width / 2, width / 2 + shift), 104f, abs(shift), SEGMENT, theme.active)
            }
            fill.color = theme.ink
            canvas.drawRect(width / 2 - 2f, top + 97f, width / 2 + 2f, top + 133f, fill)
        }

        private fun gears() {
            label(name(Metric.FRONT_GEAR), MARGIN, 34f)
            val front = teeth(Metric.FRONT_TEETH, Metric.FRONT_GEAR)
            val rear = teeth(Metric.REAR_TEETH, Metric.REAR_GEAR)
            write(front, MARGIN - 3f, 120f, 100f)
            var x = MARGIN - 3f + measure(front, 100f) + 8f
            write("×", x, 120f, 60f, color = theme.muted)
            x += measure("×", 60f) + 8f
            write(rear, x, 120f, 100f)
            battery(right - 158f)

            bars(MARGIN, state.value(Metric.FRONT_GEAR), count(Metric.FRONT_GEARS, 2)) { 0.7f + 0.3f * it }
            val sprockets = count(Metric.REAR_GEARS, 12)
            val rearWidth = sprockets * (BAR + BAR_GAP) - BAR_GAP
            bars(right - rearWidth, state.value(Metric.REAR_GEAR), sprockets) { 1f - 0.7f * it }
        }

        /** Los dientes si el cambio los da; si no, la posición. */
        private fun teeth(
            teeth: Metric,
            gear: Metric,
        ): String = value(if (state.value(teeth) != null) teeth else gear)

        private fun count(
            metric: Metric,
            default: Int,
        ): Int = state.value(metric)?.roundToInt()?.takeIf { it in 1..13 } ?: default

        private fun bars(
            left: Float,
            active: Double?,
            count: Int,
            heightAt: (Float) -> Float,
        ) {
            repeat(count) { index ->
                val x = left + index * (BAR + BAR_GAP)
                val height = BARS_HEIGHT * heightAt(if (count == 1) 1f else index / (count - 1f))
                fill.color = if (active?.roundToInt() == index + 1) theme.active else theme.off
                canvas.drawRect(x, top + BARS_BOTTOM - height, x + BAR, top + BARS_BOTTOM, fill)
            }
        }

        private fun battery(left: Float) {
            val names = context.resources.getStringArray(R.array.battery_levels)
            val status = state.value(Metric.SHIFTING_BATTERY)?.roundToInt()?.takeIf { it in names.indices }
            val level = if (status == null) 0 else names.size - status
            val color =
                when (level) {
                    1 -> Theme.CRITICAL
                    2 -> Theme.WARNING
                    else -> theme.good
                }
            label(name(Metric.SHIFTING_BATTERY), left, 34f)
            names.indices.forEach { slanted(left + 2f + it * 27f, 48f, 23f, SEGMENT, if (it < level) color else theme.off) }
            write(status?.let { names[it] } ?: Format.NO_VALUE, left, 112f, 36f)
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
                    outline.color = it
                    canvas.drawPath(shape, outline)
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
            shape.moveTo(x, top + y)
            shape.lineTo(x + 9f, top + y + 11f)
            shape.lineTo(x - 9f, top + y + 11f)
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
            shape.moveTo(x + lean, top + y)
            shape.lineTo(x + width + lean, top + y)
            shape.lineTo(x + width - lean, top + y + height)
            shape.lineTo(x - lean, top + y + height)
            shape.close()
            fill.color = color
            canvas.drawPath(shape, fill)
            return shape
        }

        private fun name(metric: Metric): String = context.getString(metric.label)

        private fun value(metric: Metric): String =
            state.value(metric)?.let { Format.value(metric.kind, it, state.profile, Locale.getDefault()) } ?: Format.NO_VALUE

        private fun searching(
            x: Float,
            baseline: Float,
            room: Float,
            align: Paint.Align = Paint.Align.LEFT,
        ) {
            val message = context.getString(R.string.searching)
            write(message, x, baseline, fit(message, room, 44f), align, theme.muted)
        }

        private fun label(
            value: String,
            x: Float,
            baseline: Float,
            align: Paint.Align = Paint.Align.LEFT,
        ) = write(value, x, baseline, LABEL, align, theme.muted)

        private fun write(
            value: String,
            x: Float,
            baseline: Float,
            size: Float,
            align: Paint.Align = Paint.Align.LEFT,
            color: Int = theme.ink,
        ) {
            text.textAlign = align
            text.textSize = size
            text.color = color
            canvas.drawText(value, x, top + baseline, text)
        }
    }

    private fun measure(
        value: String,
        size: Float,
    ): Float {
        text.textSize = size
        return text.measureText(value)
    }

    private fun fit(
        value: String,
        room: Float,
        maxSize: Float,
    ): Float = min(maxSize, room * 100f / measure(value, 100f))

    private companion object {
        const val REF_WIDTH = 480f
        const val REF_HEIGHT = 641f
        const val MARGIN = 18f
        const val LABEL = 27f
        const val SEGMENT = 22f
        const val SLANT = 0.249f
        const val BAR = 24f
        const val BAR_GAP = 5f
        const val BARS_HEIGHT = 88f
        const val BARS_BOTTOM = 232f

        /** La barra va de 40 a 60 %: con la escala completa, un 48/52 no se notaría. */
        const val BALANCE_RANGE = 10f
    }
}

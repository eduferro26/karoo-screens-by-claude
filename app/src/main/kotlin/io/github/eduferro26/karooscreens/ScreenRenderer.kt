package io.github.eduferro26.karooscreens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import java.util.Locale
import kotlin.math.min

/**
 * Dibuja una [Screen]. Aquí está el tema de tarjetas; el de franjas, en [BandPainter].
 *
 * Las medidas están en píxeles del Karoo 3, donde el hueco del campo es de 480x641. Si el Karoo
 * da otro tamaño, todo se escala.
 */
class ScreenRenderer(
    private val context: Context,
) {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = context.resources.getFont(R.font.tarjetas) }

    private val bands = BandPainter(context)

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
        when (screen) {
            is CardScreen -> Frame(canvas, state, if (night) Theme.NIGHT else Theme.DAY).draw(screen, width / scale, height / scale)
            is BandScreen -> bands.draw(canvas, screen, state, if (night) BandTheme.NIGHT else BandTheme.DAY, width / scale)
        }
        return bitmap
    }

    private inner class Frame(
        private val canvas: Canvas,
        private val state: RideState,
        private val theme: Theme,
    ) {
        fun draw(
            screen: CardScreen,
            width: Float,
            height: Float,
        ) {
            canvas.drawColor(theme.background)
            val rowsHeight = height - 2 * GAP - GAP * (screen.rows.size - 1)
            val totalWeight = screen.rows.map { it.weight }.sum()
            var top = GAP
            screen.rows.forEachIndexed { index, row ->
                val rowHeight = rowsHeight * row.weight / totalWeight
                val cardWidth = (width - GAP * (row.cards.size + 1)) / row.cards.size
                // Los botones del Karoo pisan las esquinas inferiores.
                val inset = if (index == screen.rows.lastIndex) BUTTON_INSET else BOTTOM_PADDING
                row.cards.forEachIndexed { column, card ->
                    val left = GAP + column * (cardWidth + GAP)
                    card(card, RectF(left, top, left + cardWidth, top + rowHeight), inset)
                }
                top += rowHeight + GAP
            }
        }

        private fun card(
            card: Card,
            box: RectF,
            inset: Float,
        ) {
            fill.color = theme.card
            canvas.drawRoundRect(box, CARD_RADIUS, CARD_RADIUS, fill)
            val inner = RectF(box.left + PADDING, box.top + HEADER, box.right - PADDING, box.bottom - inset)
            when (card) {
                is Card.Value -> {
                    header(card.metric, box)
                    number(card.metric, inner)
                }
                is Card.Zoned -> {
                    header(card.metric, box)
                    val ladder = RectF(inner.left, box.bottom - LADDER_BOTTOM - PILL_HEIGHT, inner.right, box.bottom - LADDER_BOTTOM)
                    ladder(card.metric, ladder)
                    number(card.metric, RectF(inner.left, inner.top, inner.right, ladder.top - 9f))
                }
                is Card.Double -> {
                    header(card.main, box)
                    val line = inner.top + (inner.bottom - inner.top) * 0.6f
                    number(card.main, RectF(inner.left, inner.top, inner.right, line - COMMA_ROOM), MAX_DOUBLE_SIZE)
                    fill.color = theme.off
                    canvas.drawRect(inner.left, line, inner.right, line + 3f, fill)
                    secondary(card.secondary, RectF(inner.left, line + 10f, inner.right, inner.bottom))
                }
            }
        }

        private fun header(
            metric: Metric,
            box: RectF,
        ) {
            label(context.getString(metric.label), box.left + PADDING, box.top + LABEL_BASELINE, Paint.Align.LEFT)
            label(Format.unit(metric.kind, state.profile), box.right - PADDING, box.top + LABEL_BASELINE, Paint.Align.RIGHT)
        }

        private fun label(
            value: String,
            x: Float,
            baseline: Float,
            align: Paint.Align,
            size: Float = LABEL_SIZE,
        ) = write(value, x, baseline, align, size, theme.muted)

        private fun write(
            value: String,
            x: Float,
            baseline: Float,
            align: Paint.Align,
            size: Float,
            color: Int,
        ) {
            text.textAlign = align
            text.textSize = size
            text.color = color
            canvas.drawText(value, x, baseline, text)
        }

        private fun number(
            metric: Metric,
            box: RectF,
            maxSize: Float = MAX_SIZE,
        ) {
            val reading = state[metric]
            if (reading is Reading.Searching) {
                val message = context.getString(R.string.searching)
                val size = fitSize(message, box.width(), box.height(), SEARCHING_SIZE)
                label(message, box.left, box.centerY() + size * CAP_HEIGHT / 2, Paint.Align.LEFT, size)
                return
            }
            val value = valueText(metric)
            val size = fitSize(value, box.width(), box.height(), maxSize)
            write(value, box.left, box.centerY() + size * CAP_HEIGHT / 2, Paint.Align.LEFT, size, theme.ink)
        }

        private fun secondary(
            metric: Metric,
            box: RectF,
        ) {
            val name = context.getString(metric.label)
            text.textSize = LABEL_SIZE
            val free = box.width() - text.measureText(name) - 10f
            val value = valueText(metric)
            val size = fitSize(value, free, box.height(), MAX_SECONDARY_SIZE)
            val baseline = box.centerY() + size * CAP_HEIGHT / 2
            label(name, box.left, baseline, Paint.Align.LEFT)
            write(value, box.right, baseline, Paint.Align.RIGHT, size, theme.ink)
        }

        private fun valueText(metric: Metric): String =
            when (val reading = state[metric]) {
                is Reading.Value -> Format.value(metric.kind, reading.value, state.profile, Locale.getDefault())
                else -> Format.NO_VALUE
            }

        private fun ladder(
            metric: Metric,
            box: RectF,
        ) {
            val limits = state.profile.zones(metric.kind)
            if (limits.isEmpty()) return
            val active = (state[metric] as? Reading.Value)?.let { Format.zone(it.value, limits) }
            val gap = if (box.width() > 300f) 6f else 4f
            val pill = if (active == null) 0f else if (box.width() > 300f) 84f else 76f
            val dots = if (active == null) limits.size else limits.size - 1
            val dotWidth = if (dots == 0) 0f else (box.width() - pill - gap * (limits.size - 1)) / dots
            var x = box.left
            limits.indices.forEach { zone ->
                val width = if (zone == active) pill else dotWidth
                if (zone == active) {
                    pill(zone, RectF(x, box.top, x + width, box.bottom))
                } else {
                    fill.color = theme.off
                    val dot = RectF(x, box.centerY() - DOT_HEIGHT / 2, x + width, box.centerY() + DOT_HEIGHT / 2)
                    canvas.drawRoundRect(dot, DOT_HEIGHT / 2, DOT_HEIGHT / 2, fill)
                }
                x += width + gap
            }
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
            val baseline = box.centerY() + PILL_TEXT * CAP_HEIGHT / 2
            write("Z${zone + 1}", box.centerX(), baseline, Paint.Align.CENTER, PILL_TEXT, Theme.zoneTextColor(zone))
        }
    }

    /**
     * Mayor tamaño con el que [value] cabe en el hueco. Mide con ceros, la cifra más ancha, para
     * que el número no cambie de tamaño a cada segundo. El 1 inicial es mucho más estrecho y se
     * mide tal cual.
     */
    internal fun fitSize(
        value: String,
        width: Float,
        height: Float,
        maxSize: Float,
    ): Float {
        val template = value.mapIndexed { i, c -> if (c.isDigit() && !(i == 0 && c == '1')) '0' else c }.joinToString("")
        text.textSize = 100f
        val widthAt100 = text.measureText(template)
        return minOf(maxSize, height / CAP_HEIGHT, width * 100f / widthAt100)
    }

    internal fun measure(
        value: String,
        size: Float,
    ): Float {
        text.textSize = size
        return text.measureText(value)
    }

    private companion object {
        const val REF_WIDTH = 480f
        const val REF_HEIGHT = 641f
        const val GAP = 7f
        const val PADDING = 18f
        const val CARD_RADIUS = 24f
        const val HEADER = 42f
        const val LABEL_BASELINE = 32f
        const val LABEL_SIZE = 27f
        const val BOTTOM_PADDING = 14f
        const val BUTTON_INSET = 24f
        const val LADDER_BOTTOM = 11f
        const val PILL_HEIGHT = 50f
        const val PILL_TEXT = 42f
        const val DOT_HEIGHT = 22f
        const val COMMA_ROOM = 16f
        const val MAX_SIZE = 172f
        const val MAX_DOUBLE_SIZE = 106f
        const val MAX_SECONDARY_SIZE = 60f
        const val SEARCHING_SIZE = 44f

        /** Alto de las cifras respecto al tamaño de letra. */
        const val CAP_HEIGHT = 0.731f
    }
}

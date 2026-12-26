package io.github.eduferro26.karooscreens

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

/** Lo que comparten los estilos: escribir textos, y dibujar los piñones y las baterías. */
abstract class StylePainter(
    private val context: Context,
    font: Int,
    /** Alto de las cifras respecto al tamaño de letra. */
    private val capHeight: Float,
) {
    protected val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    protected val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    protected val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = context.resources.getFont(font) }

    protected lateinit var canvas: Canvas
    protected lateinit var state: RideState
    protected lateinit var theme: Theme

    fun paint(
        canvas: Canvas,
        screen: Screen,
        state: RideState,
        night: Boolean,
        width: Float,
        height: Float,
    ) {
        this.canvas = canvas
        this.state = state
        theme = theme(night)
        canvas.drawColor(theme.background)
        paint(screen, width, height)
    }

    protected abstract fun theme(night: Boolean): Theme

    protected abstract fun paint(
        screen: Screen,
        width: Float,
        height: Float,
    )

    /** Dibuja con el origen en [left], [top]. */
    protected fun at(
        left: Float,
        top: Float,
        draw: () -> Unit,
    ) {
        val saved = canvas.save()
        canvas.translate(left, top)
        draw()
        canvas.restoreToCount(saved)
    }

    protected fun string(id: Int): String = context.getString(id)

    protected fun name(metric: Metric): String = string(metric.label)

    protected fun unit(metric: Metric): String = Format.unit(metric.kind, state.profile)

    protected fun value(metric: Metric): String =
        state.value(metric)?.let { Format.value(metric.kind, it, state.profile, Locale.getDefault()) } ?: Format.NO_VALUE

    protected fun write(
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
        canvas.drawText(value, x, baseline, text)
    }

    protected fun label(
        value: String,
        x: Float,
        baseline: Float,
        align: Paint.Align = Paint.Align.LEFT,
    ) = write(value, x, baseline, LABEL, align, theme.muted)

    /** El nombre del dato, con el «3s» detrás si es una media de 3 segundos. */
    protected fun title(
        metric: Metric,
        x: Float,
        baseline: Float,
    ) {
        label(name(metric), x, baseline)
        if (metric == Metric.POWER_3S) {
            write(SMOOTHING, x + measure(name(metric), LABEL) + 7f, baseline, LABEL, color = Theme.WARNING)
        }
    }

    protected fun searching(
        x: Float,
        baseline: Float,
        room: Float,
        align: Paint.Align = Paint.Align.LEFT,
    ) {
        val message = string(R.string.searching)
        write(message, x, baseline, min(44f, room * 100f / measure(message, 100f)), align, theme.muted)
    }

    protected fun measure(
        value: String,
        size: Float,
    ): Float {
        text.textSize = size
        return text.measureText(value)
    }

    protected fun digits(size: Float): Float = size * capHeight

    /**
     * Mayor tamaño con el que [value] cabe en el hueco. Mide con ceros, la cifra más ancha, para
     * que el número no cambie de tamaño a cada segundo. El 1 inicial es más estrecho y se mide tal cual.
     */
    protected fun fit(
        value: String,
        width: Float,
        maxSize: Float,
        height: Float = Float.MAX_VALUE,
    ): Float {
        val template = value.mapIndexed { i, c -> if (c.isDigit() && !(i == 0 && c == '1')) '0' else c }.joinToString("")
        return minOf(maxSize, height / capHeight, width * 100f / measure(template, 100f))
    }

    /** Porcentaje de la pierna izquierda, o null si no se pedalea. */
    protected fun balanceLeft(): Double? = state.value(Metric.BALANCE_LEFT_3S)?.takeIf { it in 0.0..100.0 }

    /** Hacia dónde y cuánto se va el reparto, de -1 (izquierda) a 1 (derecha). */
    protected fun balanceShift(
        left: Double,
        range: Float = BALANCE_RANGE,
    ): Float = ((50 - left).toFloat() / range).coerceIn(-1f, 1f)

    /** La marcha, por ejemplo 50×17, al mayor tamaño que quepa. */
    protected fun gear(
        x: Float,
        baseline: Float,
        room: Float,
        maxSize: Float,
    ) {
        val front = teeth(Metric.FRONT_TEETH, Metric.FRONT_GEAR)
        val rear = teeth(Metric.REAR_TEETH, Metric.REAR_GEAR)

        fun wide(size: Float) = measure(front, size) + measure("×", size * TIMES) + measure(rear, size) + 2 * TIMES_GAP
        val size = min(maxSize, maxSize * room / wide(maxSize))
        write(front, x, baseline, size)
        val times = x + measure(front, size) + TIMES_GAP
        write("×", times, baseline, size * TIMES, color = theme.muted)
        write(rear, times + measure("×", size * TIMES) + TIMES_GAP, baseline, size)
    }

    /** Los dientes si el cambio los da; si no, la posición. */
    private fun teeth(
        teeth: Metric,
        gear: Metric,
    ): String = value(if (state.value(teeth) != null) teeth else gear)

    /** Platos a la izquierda y piñones a la derecha, con el que va puesto resaltado. */
    protected fun cogs(
        left: Float,
        right: Float,
        bottom: Float,
        height: Float,
        radius: Float,
    ) {
        val sprockets = count(Metric.REAR_GEARS, 12)
        bars(left, bottom, height, radius, state.value(Metric.FRONT_GEAR), count(Metric.FRONT_GEARS, 2)) { 0.7f + 0.3f * it }
        val rearWidth = sprockets * (BAR + BAR_GAP) - BAR_GAP
        bars(right - rearWidth, bottom, height, radius, state.value(Metric.REAR_GEAR), sprockets) { 1f - 0.7f * it }
    }

    private fun count(
        metric: Metric,
        default: Int,
    ): Int = state.value(metric)?.roundToInt()?.takeIf { it in 1..13 } ?: default

    private fun bars(
        left: Float,
        bottom: Float,
        maxHeight: Float,
        radius: Float,
        active: Double?,
        count: Int,
        heightAt: (Float) -> Float,
    ) = repeat(count) { index ->
        val x = left + index * (BAR + BAR_GAP)
        val height = maxHeight * heightAt(if (count == 1) 1f else index / (count - 1f))
        fill.color = if (active?.roundToInt() == index + 1) theme.active else theme.off
        canvas.drawRoundRect(x, bottom - height, x + BAR, bottom, radius, radius, fill)
    }

    private class Charge(
        val level: Float,
        val color: Int,
    )

    /**
     * Las baterías del cambio, como en el manillar: maneta izquierda, principal y maneta derecha.
     * Las de las manetas solo salen si Ki2 las da.
     */
    protected fun batteries(
        right: Float,
        top: Float,
    ) {
        val leftShifter = state.value(Metric.LEFT_SHIFTER_BATTERY)
        val rightShifter = state.value(Metric.RIGHT_SHIFTER_BATTERY)
        val shifters = leftShifter != null || rightShifter != null
        val mainRight = if (shifters) right - COIN - 14f else right
        mainBattery(mainRight, top + (COIN - MAIN_HEIGHT) / 2)
        if (shifters) {
            coin(right - COIN, top, shifterCharge(rightShifter))
            coin(mainRight - MAIN_WIDTH - 20f - COIN, top, shifterCharge(leftShifter))
        }
    }

    /** `BatteryStatus` del Karoo: de 0 (llena) a 4 (crítica). */
    private fun mainCharge(): Charge? =
        when (state.value(Metric.SHIFTING_BATTERY)?.roundToInt()) {
            0 -> Charge(1f, theme.good)
            1 -> Charge(0.8f, theme.good)
            2 -> Charge(0.55f, theme.good)
            3 -> Charge(0.35f, Theme.WARNING)
            4 -> Charge(0.2f, theme.critical)
            else -> null
        }

    /** Ki2 da 1 (baja), 2 (media) o 3 (alta); 0 es sin dato. */
    private fun shifterCharge(level: Double?): Charge? =
        when (level?.roundToInt()) {
            1 -> Charge(0.35f, theme.critical)
            2 -> Charge(0.6f, Theme.WARNING)
            3 -> Charge(1f, theme.good)
            else -> null
        }

    private fun mainBattery(
        right: Float,
        top: Float,
    ) {
        val left = right - MAIN_WIDTH
        val charge = mainCharge()
        pick(charge)
        val body = RectF(left + 2f, top + 2f, right - 8f, top + MAIN_HEIGHT - 2f)
        canvas.drawRoundRect(body, 4f, 4f, stroke)
        canvas.drawRect(right - 6f, top + 11f, right, top + MAIN_HEIGHT - 11f, fill)
        charge?.let { canvas.drawRect(left + 8f, top + 8f, left + 8f + 62f * it.level, top + MAIN_HEIGHT - 8f, fill) }
    }

    private fun coin(
        left: Float,
        top: Float,
        charge: Charge?,
    ) {
        pick(charge)
        canvas.drawCircle(left + COIN / 2, top + COIN / 2, COIN / 2 - 2f, stroke)
        if (charge == null) return
        val saved = canvas.save()
        canvas.clipRect(left, top + 7f + (COIN - 14f) * (1 - charge.level), left + COIN, top + COIN)
        canvas.drawCircle(left + COIN / 2, top + COIN / 2, COIN / 2 - 7f, fill)
        canvas.restoreToCount(saved)
    }

    private fun pick(charge: Charge?) {
        fill.color = charge?.color ?: theme.muted
        stroke.color = fill.color
        stroke.strokeWidth = 4f
    }

    protected companion object {
        const val LABEL = 27f
        const val SMOOTHING = "3s"

        /** La barra va de 40 a 60 %: con la escala completa, un 48/52 no se notaría. */
        const val BALANCE_RANGE = 10f
        const val TIMES = 0.6f
        const val TIMES_GAP = 7f
        const val BAR = 24f
        const val BAR_GAP = 5f
        const val COIN = 42f
        const val MAIN_WIDTH = 84f
        const val MAIN_HEIGHT = 36f
    }
}

package io.github.eduferro26.karooscreens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import kotlin.math.min

/** Convierte una [Screen] en imagen con el [Style] elegido. */
class ScreenRenderer(
    private val context: Context,
) {
    private val painters = mutableMapOf<Style, StylePainter>()

    fun render(
        screen: Screen,
        style: Style,
        state: RideState,
        night: Boolean,
        width: Int,
        height: Int,
    ): Bitmap {
        // RGB_565 ocupa la mitad: la imagen viaja a la app del Karoo una vez por segundo.
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        val canvas = Canvas(bitmap)
        // Los estilos dibujan en píxeles del Karoo 3. Si el hueco tiene otro tamaño, todo se escala.
        val scale = min(width / REF_WIDTH, height / REF_HEIGHT)
        canvas.scale(scale, scale)
        painters.getOrPut(style) { style.painter(context) }.paint(canvas, screen, state, night, width / scale, height / scale)
        return bitmap
    }

    private companion object {
        const val REF_WIDTH = 480f
        const val REF_HEIGHT = 641f
    }
}

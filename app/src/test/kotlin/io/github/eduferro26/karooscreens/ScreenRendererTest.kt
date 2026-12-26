package io.github.eduferro26.karooscreens

import android.graphics.Bitmap
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Dibuja la pantalla con el motor gráfico real de Android y guarda las imágenes en build/capturas. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es")
class ScreenRendererTest {
    private val renderer = ScreenRenderer(RuntimeEnvironment.getApplication())
    private val preview = RideState.PREVIEW

    @Test
    fun `todas las pantallas en todos los estilos`() {
        val empty = RideState(profile = preview.profile)
        val searching =
            preview.copy(readings = listOf(Metric.POWER_3S, Metric.HEART_RATE, Metric.CADENCE, Metric.SPEED).associateWith { Reading.Searching })
        val long =
            preview.copy(
                readings =
                    preview.readings +
                        mapOf(
                            Metric.POWER_3S to 1042.0,
                            Metric.AVERAGE_POWER to 288.0,
                            Metric.MAX_POWER to 1388.0,
                            Metric.HEART_RATE to 98.0,
                            Metric.SPEED to 102.8 / 3.6,
                            Metric.AVERAGE_SPEED to 28.8 / 3.6,
                            Metric.TIME to 45_240_000.0,
                            Metric.NORMALIZED_POWER to 288.0,
                            Metric.ENERGY to 8888.0,
                            Metric.DISTANCE to 284_800.0,
                            Metric.ASCENT to 13_888.0,
                            Metric.CADENCE to 108.0,
                            Metric.INTENSITY_FACTOR to 1.08,
                            Metric.TRAINING_LOAD to 388.0,
                            Metric.BALANCE_LEFT_3S to 64.0,
                            Metric.REAR_GEAR to 1.0,
                            Metric.REAR_TEETH to 34.0,
                            Metric.SHIFTING_BATTERY to 3.0,
                            Metric.LEFT_SHIFTER_BATTERY to 1.0,
                            Metric.RIGHT_SHIFTER_BATTERY to 2.0,
                        ).mapValues { Reading.Value(it.value) },
            )
        val oldKi2 = preview.copy(readings = preview.readings - Metric.LEFT_SHIFTER_BATTERY - Metric.RIGHT_SHIFTER_BATTERY)
        val states =
            listOf("ejemplo" to preview, "largos" to long, "buscando" to searching, "vacia" to empty, "sin_perfil" to RideState(), "sin_manetas" to oldKi2)
        for (style in Style.entries) {
            for (screen in Screens.ALL) {
                val prefix = "${style.name.lowercase()}_${screen.typeId}"
                states.forEach { (name, state) ->
                    val day = save("${prefix}_${name}_dia", screen, style, state, false)
                    val night = save("${prefix}_${name}_noche", screen, style, state, true)
                    assertTrue(day.getPixel(5, 5) != night.getPixel(5, 5))
                }
                save("${prefix}_bajo", screen, style, preview, false, 480, 590)
            }
        }
    }

    @Test
    fun `las franjas acaban antes de los botones del Karoo`() {
        Screens.ALL.forEach { screen ->
            val image = renderer.render(screen, Style.BANDS, preview, false, 480, 641)
            val background = image.getPixel(1, 639)
            for (y in 624 until 641) for (x in 0 until 480) assertTrue("${screen.typeId} $x,$y", image.getPixel(x, y) == background)
        }
    }

    private fun save(
        name: String,
        screen: Screen,
        style: Style,
        state: RideState,
        night: Boolean,
        width: Int = 480,
        height: Int = 641,
    ): Bitmap {
        val bitmap = renderer.render(screen, style, state, night, width, height)
        val file = File("build/capturas/$name.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return bitmap
    }
}

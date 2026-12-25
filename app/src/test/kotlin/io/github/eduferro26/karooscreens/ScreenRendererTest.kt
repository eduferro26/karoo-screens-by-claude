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
    fun franjas() {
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
                            Metric.DISTANCE to 284_800.0,
                            Metric.ASCENT to 13_888.0,
                            Metric.CADENCE to 108.0,
                            Metric.INTENSITY_FACTOR to 1.08,
                            Metric.TRAINING_LOAD to 388.0,
                            Metric.BALANCE_LEFT_3S to 64.0,
                            Metric.REAR_GEAR to 1.0,
                            Metric.REAR_TEETH to 34.0,
                            Metric.SHIFTING_BATTERY to 4.0,
                        ).mapValues { Reading.Value(it.value) },
            )
        Screens.ALL.forEach { screen ->
            listOf("ejemplo" to preview, "largos" to long, "buscando" to searching, "vacia" to empty, "sin_perfil" to RideState()).forEach { (name, state) ->
                val day = save("${screen.typeId}_${name}_dia", state, false, screen = screen)
                val night = save("${screen.typeId}_${name}_noche", state, true, screen = screen)
                assertTrue(day.getPixel(5, 5) != night.getPixel(5, 5))
            }
            save("${screen.typeId}_bajo", preview, false, 480, 590, screen)
        }
    }

    @Test
    fun `las franjas acaban antes de los botones del Karoo`() {
        Screens.ALL.forEach { screen ->
            assertTrue(screen.bands.map { it.height }.sum() <= 623f)
        }
    }

    private fun save(
        name: String,
        state: RideState,
        night: Boolean,
        width: Int = 480,
        height: Int = 641,
        screen: Screen,
    ): Bitmap {
        val bitmap = renderer.render(screen, state, night, width, height)
        val file = File("build/capturas/$name.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return bitmap
    }
}

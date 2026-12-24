package io.github.eduferro26.karooscreens

import android.graphics.Bitmap
import org.junit.Assert.assertEquals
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
    fun `dia y noche`() {
        val day = save("dia", preview, false)
        val night = save("noche", preview, true)
        assertEquals(480, day.width)
        assertEquals(641, day.height)
        assertTrue(day.getPixel(240, 100) != night.getPixel(240, 100))
    }

    @Test
    fun `valores largos, unidades imperiales y sin sensores`() {
        val long =
            preview.copy(
                readings =
                    mapOf(
                        Metric.POWER_3S to Reading.Value(1042.0),
                        Metric.HEART_RATE to Reading.Value(98.0),
                        Metric.SPEED to Reading.Value(102.8 / 3.6),
                        Metric.AVERAGE_SPEED to Reading.Value(28.8 / 3.6),
                        Metric.DISTANCE to Reading.Value(284_800.0),
                        Metric.ASCENT to Reading.Value(3888.0),
                    ),
            )
        save("largos", long, false)
        val imperial = preview.profile.copy(imperialDistance = true, imperialElevation = true)
        save("imperial", preview.copy(profile = imperial), true)
        val searching = mapOf(Metric.POWER_3S to Reading.Searching, Metric.HEART_RATE to Reading.Searching)
        save("sin_sensores", preview.copy(readings = searching), false)
        save("sin_perfil", RideState(), false)
    }

    @Test
    fun `se adapta a otro tamano`() {
        save("bajo", preview, false, 480, 590)
    }

    @Test
    fun `cualquier numero cabe en su hueco`() {
        listOf("0,0", "8,8", "19,9", "42,6", "88,8", "188,8", "888,8", "8", "88", "188", "888", "1888", "8888", "18888").forEach {
            val size = renderer.fitSize(it, 191f, 103f, 172f)
            assertTrue("$it no cabe", renderer.measure(it, size) <= 191.5f)
        }
    }

    @Test
    fun `el tamano no baila con cada cambio de cifra`() {
        val sizes = (200..999).map { renderer.fitSize("$it", 191f, 103f, 172f) }.toSet()
        assertEquals(1, sizes.size)
    }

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
        listOf(Screens.BANDS, Screens.BANDS_GEARS).forEach { screen ->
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
        listOf(Screens.BANDS, Screens.BANDS_GEARS).forEach { screen ->
            assertTrue(screen.bands.map { it.height }.sum() <= 623f)
        }
    }

    private fun save(
        name: String,
        state: RideState,
        night: Boolean,
        width: Int = 480,
        height: Int = 641,
        screen: Screen = Screens.BASIC,
    ): Bitmap {
        val bitmap = renderer.render(screen, state, night, width, height)
        val file = File("build/capturas/$name.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return bitmap
    }
}

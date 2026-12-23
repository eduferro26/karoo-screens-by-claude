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
        val day = save("dia", preview, Theme.DAY)
        val night = save("noche", preview, Theme.NIGHT)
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
        save("largos", long, Theme.DAY)
        val imperial = preview.profile.copy(imperialDistance = true, imperialElevation = true)
        save("imperial", preview.copy(profile = imperial), Theme.NIGHT)
        val searching = mapOf(Metric.POWER_3S to Reading.Searching, Metric.HEART_RATE to Reading.Searching)
        save("sin_sensores", preview.copy(readings = searching), Theme.DAY)
        save("sin_perfil", RideState(), Theme.DAY)
    }

    @Test
    fun `se adapta a otro tamano`() {
        save("bajo", preview, Theme.DAY, 480, 590)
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

    private fun save(
        name: String,
        state: RideState,
        theme: Theme,
        width: Int = 480,
        height: Int = 641,
    ): Bitmap {
        val bitmap = renderer.render(Screens.BASIC, state, theme, width, height)
        val file = File("build/capturas/$name.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return bitmap
    }
}

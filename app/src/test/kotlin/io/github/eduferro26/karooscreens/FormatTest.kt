package io.github.eduferro26.karooscreens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class FormatTest {
    private val metric = Profile()
    private val imperial = Profile(imperialDistance = true, imperialElevation = true)
    private val es = Locale.forLanguageTag("es-ES")

    @Test
    fun `convierte segun las unidades del perfil`() {
        assertEquals("31,4", Format.value(Kind.SPEED, 31.4 / 3.6, metric, es))
        assertEquals("19,5", Format.value(Kind.SPEED, 31.4 / 3.6, imperial, es))
        assertEquals("42,6", Format.value(Kind.DISTANCE, 42_600.0, metric, es))
        assertEquals("26,5", Format.value(Kind.DISTANCE, 42_600.0, imperial, es))
        assertEquals("1184", Format.value(Kind.ELEVATION, 1184.0, metric, es))
        assertEquals("3885", Format.value(Kind.ELEVATION, 1184.0, imperial, es))
    }

    @Test
    fun `distancia y altitud tienen unidades independientes`() {
        val mixed = Profile(imperialDistance = false, imperialElevation = true)
        assertEquals("km", Format.unit(Kind.DISTANCE, mixed))
        assertEquals("ft", Format.unit(Kind.ELEVATION, mixed))
    }

    @Test
    fun `la zona cambia justo en el limite`() {
        val limits = RideState.PREVIEW.profile.powerZones
        assertEquals(0, Format.zone(0.0, limits))
        assertEquals(0, Format.zone(137.0, limits))
        assertEquals(1, Format.zone(138.0, limits))
        assertEquals(5, Format.zone(375.0, limits))
        assertEquals(6, Format.zone(1200.0, limits))
        assertNull(Format.zone(200.0, emptyList()))
    }

    @Test
    fun `por debajo de la primera zona cuenta como Z1`() {
        assertEquals(0, Format.zone(40.0, listOf(60, 141, 158)))
    }
}

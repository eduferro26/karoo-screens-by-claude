package io.github.eduferro26.karooscreens

import io.hammerhead.karooext.models.DataPoint
import io.hammerhead.karooext.models.DataType
import io.hammerhead.karooext.models.StreamState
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
    fun `el tiempo llega en milisegundos y se escribe en horas y minutos`() {
        assertEquals("0:00", Format.value(Kind.DURATION, 59_000.0, metric, es))
        assertEquals("1:32", Format.value(Kind.DURATION, 5_520_000.0, metric, es))
        assertEquals("12:34", Format.value(Kind.DURATION, 45_299_999.0, metric, es))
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

    @Test
    fun `posicion dentro de la zona`() {
        val limits = listOf(0, 100, 200)
        assertEquals(0f, Format.zoneProgress(100.0, limits))
        assertEquals(0.5f, Format.zoneProgress(150.0, limits))
        assertEquals(0.5f, Format.zoneProgress(250.0, limits))
        assertEquals(1f, Format.zoneProgress(900.0, limits))
        assertEquals(0f, Format.zoneProgress(150.0, emptyList()))
    }

    @Test
    fun `lee cada campo de un dato con varios valores`() {
        val values = mapOf(DataType.Field.SHIFTING_FRONT_GEAR to 2.0, DataType.Field.SHIFTING_REAR_GEAR to 7.0)
        val state = StreamState.Streaming(DataPoint(DataType.Type.SHIFTING_GEARS, values))
        assertEquals(Reading.Value(7.0), state.toReading(Metric.REAR_GEAR))
        assertEquals(Reading.None, state.toReading(Metric.REAR_TEETH))
        assertEquals(Reading.Searching, StreamState.Searching.toReading(Metric.SPEED))
    }
}

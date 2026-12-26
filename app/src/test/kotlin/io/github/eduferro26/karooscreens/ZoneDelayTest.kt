package io.github.eduferro26.karooscreens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ZoneDelayTest {
    private val delay = ZoneDelay(1900)
    private val profile = RideState.PREVIEW.profile

    /** Z4 empieza en 263 W y Z5 en 301 (contando desde Z1, son las posiciones 4 y 5). */
    private fun zone(
        second: Int,
        watts: Double?,
    ): Int? {
        val readings = if (watts == null) emptyMap() else mapOf(Metric.POWER_3S to Reading.Value(watts))
        return delay.apply(RideState(readings, profile), second * 1000L).steadyZone(Metric.POWER_3S)
    }

    @Test
    fun `en el limite el color no parpadea`() {
        assertEquals(listOf(4, 4, 4, 4, 4), listOf(295.0, 303.0, 299.0, 305.0, 298.0).mapIndexed(::zone))
    }

    @Test
    fun `cambia al llevar dos segundos fuera, y a la zona en la que este`() {
        assertEquals(listOf(4, 4, 4, 6), listOf(295.0, 310.0, 340.0, 400.0).mapIndexed(::zone))
    }

    @Test
    fun `sin dato se apaga y al volver sale al momento`() {
        assertEquals(4, zone(0, 295.0))
        assertNull(zone(1, null))
        assertEquals(1, zone(2, 150.0))
    }
}

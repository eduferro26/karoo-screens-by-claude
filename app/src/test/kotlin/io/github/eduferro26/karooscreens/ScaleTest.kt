package io.github.eduferro26.karooscreens

import org.junit.Assert.assertEquals
import org.junit.Test

class ScaleTest {
    @Test
    fun `sale de las zonas del perfil`() {
        val profile = RideState.PREVIEW.profile
        assertEquals(Scale(0.0, 451.0), Scale.of(Kind.POWER, profile.powerZones))
        assertEquals(Scale(84.0, 198.0), Scale.of(Kind.HEART_RATE, profile.heartRateZones))
    }

    @Test
    fun `sin zonas, o con zonas raras, tiene una de reserva`() {
        assertEquals(Scale(0.0, 400.0), Scale.of(Kind.POWER, emptyList()))
        assertEquals(Scale(80.0, 200.0), Scale.of(Kind.HEART_RATE, listOf(0, 0, 0)))
    }
}

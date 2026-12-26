package io.github.eduferro26.karooscreens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Ki2Test {
    private fun slot(
        slot: Int,
        side: Int,
        level: Int,
    ) = mapOf("FIELD_DI2_WIRELESS_SWITCH_${slot}_SIDE" to side.toDouble(), "FIELD_DI2_WIRELESS_SWITCH_${slot}_BATTERY" to level.toDouble())

    @Test
    fun `cada maneta va a su lado, sea cual sea su orden`() {
        val values = slot(1, Ki2.RIGHT, 3) + slot(2, Ki2.LEFT, 1)
        assertEquals(1.0, Ki2.shifterBattery(values, Ki2.LEFT))
        assertEquals(3.0, Ki2.shifterBattery(values, Ki2.RIGHT))
    }

    @Test
    fun `sin dato no hay bateria`() {
        assertNull(Ki2.shifterBattery(mapOf("FIELD_DI2_BATTERY" to 80.0), Ki2.LEFT))
        assertNull(Ki2.shifterBattery(slot(1, Ki2.LEFT, 0), Ki2.LEFT))
        assertEquals("TYPE_EXT::ki2::TYPE_DI2", Ki2.DI2)
    }
}

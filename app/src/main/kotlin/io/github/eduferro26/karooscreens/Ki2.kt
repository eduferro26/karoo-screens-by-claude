package io.github.eduferro26.karooscreens

import io.hammerhead.karooext.models.DataType

/** Lo que la extensión Ki2 comparte del Di2 y el Karoo no da: la batería de cada maneta. */
object Ki2 {
    val DI2 = DataType.dataTypeId("ki2", "TYPE_DI2")
    const val LEFT = 1
    const val RIGHT = 2

    private val SLOTS = 1..4

    /**
     * Nivel de la maneta de ese lado: 1 (bajo), 2 (medio) o 3 (alto). Null si Ki2 no lo da, como
     * en las versiones anteriores al cambio 394. Si hay varios mandos en un lado, el más bajo.
     */
    fun shifterBattery(
        values: Map<String, Double>,
        side: Int,
    ): Double? =
        SLOTS
            .filter { values["FIELD_DI2_WIRELESS_SWITCH_${it}_SIDE"]?.toInt() == side }
            .mapNotNull { values["FIELD_DI2_WIRELESS_SWITCH_${it}_BATTERY"] }
            .filter { it > 0 }
            .minOrNull()
}

package io.github.eduferro26.karooscreens

data class Theme(
    val background: Int,
    /** Fondo de cada tarjeta. En Franjas no hay tarjetas y es el mismo fondo. */
    val card: Int,
    val ink: Int,
    val muted: Int,
    val line: Int,
    val off: Int,
    val active: Int,
    val good: Int,
    val critical: Int,
    /** Borde de la zona activa; de noche evita que Z6 y Z7 se pierdan en el fondo. */
    val zoneOutline: Int?,
) {
    companion object {
        /** Fondo liso y líneas finas. */
        val BANDS_DAY =
            Theme(
                background = rgb(0xFFFFFF),
                card = rgb(0xFFFFFF),
                ink = rgb(0x0B0B0B),
                muted = rgb(0x565656),
                line = rgb(0x9A9A9A),
                off = rgb(0xC4C4C4),
                active = rgb(0x0B62D6),
                good = rgb(0x0B810B),
                critical = rgb(0xB10E40),
                zoneOutline = null,
            )
        val BANDS_NIGHT =
            Theme(
                background = rgb(0x000000),
                card = rgb(0x000000),
                ink = rgb(0xF2F2F2),
                muted = rgb(0xA8A8A8),
                line = rgb(0x5C5C5C),
                off = rgb(0x4A4A4A),
                active = rgb(0x5AA9FF),
                good = rgb(0x2FAE2F),
                critical = rgb(0xFF3B63),
                zoneOutline = rgb(0xFFFFFF),
            )

        /** Tarjetas azuladas sobre el gris de fondo del Karoo, medido en capturas. */
        val CARDS_DAY =
            BANDS_DAY.copy(background = rgb(0xDDDDDD), ink = rgb(0x071D3A), muted = rgb(0x38506E), off = rgb(0xC8D3E0))
        val CARDS_NIGHT =
            BANDS_NIGHT.copy(background = rgb(0x484848), ink = rgb(0xFFFFFF), muted = rgb(0xA9C2E2), off = rgb(0x3A4656))

        val WARNING = rgb(0xCA6A15)

        private val ZONES = listOf(0x0B816B, 0x0B810B, 0xCAA315, 0xCA6A15, 0xB10E40, 0x5731A4, 0x484154).map(::rgb)
        private val DARK_TEXT_ZONES = setOf(2, 3)

        fun zoneColor(zone: Int): Int = ZONES[zone.coerceIn(ZONES.indices)]

        fun zoneTextColor(zone: Int): Int = rgb(if (zone in DARK_TEXT_ZONES) 0x000000 else 0xFFFFFF)

        private fun rgb(value: Int): Int = value or (0xFF shl 24)
    }
}

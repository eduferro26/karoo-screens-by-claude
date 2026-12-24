package io.github.eduferro26.karooscreens

/** Tema de tarjetas sobre el gris de fondo del Karoo (medido en capturas). Cambiar los colores de todas las pantallas es cambiar esto. */
data class Theme(
    val background: Int,
    val card: Int,
    val ink: Int,
    val muted: Int,
    val off: Int,
    /** Borde de la píldora de zona; de noche evita que Z6 y Z7 se pierdan en el fondo. */
    val zoneOutline: Int?,
) {
    companion object {
        val DAY = Theme(rgb(0xDDDDDD), rgb(0xFFFFFF), rgb(0x071D3A), rgb(0x38506E), rgb(0xC8D3E0), null)
        val NIGHT = Theme(rgb(0x484848), rgb(0x000000), rgb(0xFFFFFF), rgb(0xA9C2E2), rgb(0x3A4656), rgb(0xFFFFFF))

        private val ZONES = listOf(0x0B816B, 0x0B810B, 0xCAA315, 0xCA6A15, 0xB10E40, 0x5731A4, 0x484154).map(::rgb)
        private val DARK_TEXT_ZONES = setOf(2, 3)

        fun zoneColor(zone: Int): Int = ZONES[zone.coerceIn(ZONES.indices)]

        fun zoneTextColor(zone: Int): Int = rgb(if (zone in DARK_TEXT_ZONES) 0x000000 else 0xFFFFFF)

        fun rgb(value: Int): Int = value or (0xFF shl 24)
    }
}

/** Tema de franjas: fondo liso y líneas finas. */
data class BandTheme(
    val background: Int,
    val ink: Int,
    val muted: Int,
    val line: Int,
    val off: Int,
    val active: Int,
    val good: Int,
    val zoneOutline: Int?,
) {
    companion object {
        private val rgb = Theme.Companion::rgb
        val DAY =
            BandTheme(rgb(0xFFFFFF), rgb(0x0B0B0B), rgb(0x565656), rgb(0x9A9A9A), rgb(0xC4C4C4), rgb(0x0B62D6), rgb(0x0B810B), null)
        val NIGHT =
            BandTheme(rgb(0x000000), rgb(0xF2F2F2), rgb(0xA8A8A8), rgb(0x5C5C5C), rgb(0x4A4A4A), rgb(0x5AA9FF), rgb(0x2FAE2F), rgb(0xFFFFFF))
        val WARNING = rgb(0xCA6A15)
        val CRITICAL = rgb(0xB10E40)
    }
}

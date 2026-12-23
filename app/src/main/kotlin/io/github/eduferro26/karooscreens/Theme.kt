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

        private fun rgb(value: Int): Int = value or (0xFF shl 24)
    }
}

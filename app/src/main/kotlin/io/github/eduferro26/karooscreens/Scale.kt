package io.github.eduferro26.karooscreens

/** Entre qué valores se mueven las barras de un dato. */
data class Scale(
    val low: Double,
    val high: Double,
) {
    companion object {
        /**
         * Sale de las zonas del perfil: la última, que no tiene límite, ocupa lo mismo que la
         * anterior. En el pulso, la Z1 se queda con la mitad de las barras: lo de abajo no se usa.
         */
        fun of(
            kind: Kind,
            limits: List<Int>,
        ): Scale {
            val zoned = limits.size >= 3 && limits.zipWithNext().all { (a, b) -> b > a }
            val top = if (zoned) (2 * limits.last() - limits[limits.lastIndex - 1]).toDouble() else 0.0
            return when (kind) {
                Kind.HEART_RATE -> if (zoned) Scale(2 * limits[1] - top, top) else Scale(80.0, 200.0)
                Kind.CADENCE -> Scale(40.0, 120.0)
                else -> if (zoned) Scale(0.0, top) else Scale(0.0, 400.0)
            }
        }
    }
}

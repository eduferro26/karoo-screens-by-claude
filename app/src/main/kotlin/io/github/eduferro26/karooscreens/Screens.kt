package io.github.eduferro26.karooscreens

/** Una pieza de pantalla, a todo lo ancho. Dice qué datos lleva; cómo se dibujan lo decide el [Style]. */
sealed class Piece(val metrics: List<Metric>) {
    /** Dato protagonista con su media, su máximo y la barra de zonas. */
    data class Main(val metric: Metric, val average: Metric, val max: Metric) : Piece(listOf(metric, average, max))

    data class Pair(val left: Metric, val right: Metric) : Piece(listOf(left, right))

    /** Reparto entre las dos piernas. El Karoo solo da la izquierda. */
    data object Balance : Piece(listOf(Metric.BALANCE_LEFT_3S))

    /** Marcha, dibujo de platos y piñones, y baterías del cambio. */
    data object Gears : Piece(
        listOf(
            Metric.FRONT_GEAR,
            Metric.FRONT_TEETH,
            Metric.FRONT_GEARS,
            Metric.REAR_GEAR,
            Metric.REAR_TEETH,
            Metric.REAR_GEARS,
            Metric.SHIFTING_BATTERY,
            Metric.LEFT_SHIFTER_BATTERY,
            Metric.RIGHT_SHIFTER_BATTERY,
        ),
    )
}

data class Screen(val typeId: String, val pieces: List<Piece>) {
    val metrics: Set<Metric>
        get() = pieces.flatMap { it.metrics }.toSet()
}

/**
 * Las pantallas de la extensión. Cada una necesita además su DataType en extension_info.xml.
 * Los typeId no se cambian aunque cambie el nombre: son los que guardan las páginas ya montadas.
 */
object Screens {
    val RIDE =
        Screen(
            typeId = "franjas",
            pieces =
                listOf(
                    Piece.Main(Metric.POWER_3S, Metric.AVERAGE_POWER, Metric.MAX_POWER),
                    Piece.Main(Metric.HEART_RATE, Metric.AVERAGE_HEART_RATE, Metric.MAX_HEART_RATE),
                    Piece.Pair(Metric.SPEED, Metric.CADENCE),
                    Piece.Pair(Metric.DISTANCE, Metric.TIME),
                ),
        )

    val PEDALING =
        Screen(
            typeId = "franjas-cambio",
            pieces = listOf(Piece.Pair(Metric.CADENCE, Metric.POWER_3S), Piece.Balance, Piece.Gears),
        )

    val SUMMARY =
        Screen(
            typeId = "resumen",
            pieces =
                listOf(
                    Piece.Pair(Metric.DISTANCE, Metric.TIME),
                    Piece.Pair(Metric.AVERAGE_SPEED, Metric.ASCENT),
                    Piece.Pair(Metric.INTENSITY_FACTOR, Metric.TRAINING_LOAD),
                    Piece.Pair(Metric.NORMALIZED_POWER, Metric.ENERGY),
                ),
        )

    val ALL = listOf(RIDE, PEDALING, SUMMARY)
}

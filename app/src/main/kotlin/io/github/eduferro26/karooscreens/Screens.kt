package io.github.eduferro26.karooscreens

/** Una franja horizontal de la pantalla. [height] está en píxeles del Karoo 3. */
sealed class Band(val height: Float, val metrics: List<Metric>) {
    /** Dato protagonista centrado, con media y máximo a los lados y la barra de zonas. */
    data class Main(val metric: Metric, val average: Metric, val max: Metric) : Band(200f, listOf(metric, average, max))

    /** Dato grande a la izquierda, con media y máximo a la derecha. */
    data class Wide(val metric: Metric, val average: Metric, val max: Metric) : Band(122f, listOf(metric, average, max))

    data class Pair(val left: Metric, val right: Metric) : Band(110f, listOf(left, right))

    /** Reparto entre las dos piernas. El Karoo solo da la izquierda. */
    data object Balance : Band(142f, listOf(Metric.BALANCE_LEFT_3S))

    data object Gears : Band(
        236f,
        listOf(
            Metric.FRONT_GEAR,
            Metric.FRONT_TEETH,
            Metric.FRONT_GEARS,
            Metric.REAR_GEAR,
            Metric.REAR_TEETH,
            Metric.REAR_GEARS,
            Metric.SHIFTING_BATTERY,
        ),
    )
}

data class Screen(val typeId: String, val bands: List<Band>) {
    val metrics: Set<Metric>
        get() = bands.flatMap { it.metrics }.toSet()
}

/** Las pantallas de la extensión. Cada una necesita además su DataType en extension_info.xml. */
object Screens {
    val MAIN =
        Screen(
            typeId = "franjas",
            bands =
                listOf(
                    Band.Main(Metric.POWER_3S, Metric.AVERAGE_POWER, Metric.MAX_POWER),
                    Band.Main(Metric.HEART_RATE, Metric.AVERAGE_HEART_RATE, Metric.MAX_HEART_RATE),
                    Band.Pair(Metric.SPEED, Metric.AVERAGE_SPEED),
                    Band.Pair(Metric.DISTANCE, Metric.ASCENT),
                ),
        )

    val GEARS =
        Screen(
            typeId = "franjas-cambio",
            bands =
                listOf(
                    Band.Pair(Metric.INTENSITY_FACTOR, Metric.TRAINING_LOAD),
                    Band.Balance,
                    Band.Wide(Metric.CADENCE, Metric.AVERAGE_CADENCE, Metric.MAX_CADENCE),
                    Band.Gears,
                ),
        )

    val ALL = listOf(MAIN, GEARS)
}

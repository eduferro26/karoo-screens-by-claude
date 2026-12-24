package io.github.eduferro26.karooscreens

/** Piezas con las que se compone una pantalla. */
sealed interface Card {
    /** Nombre, unidad y número. */
    data class Value(val metric: Metric) : Card

    /** Como [Value], con la escalera de zonas debajo. */
    data class Zoned(val metric: Metric) : Card

    /** Dos datos de la misma unidad: uno grande y otro pequeño debajo. */
    data class Double(val main: Metric, val secondary: Metric) : Card
}

/** Fila de tarjetas de igual ancho. [weight] reparte la altura entre las filas. */
data class Row(val weight: Float, val cards: List<Card>)

/** Una franja horizontal del tema Franjas. [height] está en píxeles del Karoo 3. */
sealed class Band(val height: Float, val metrics: List<Metric>) {
    /** Dato protagonista centrado, con media y máximo a los lados y la barra de zonas. */
    data class Main(val metric: Metric, val average: Metric, val max: Metric) : Band(226f, listOf(metric, average, max))

    /** Dato grande a la izquierda, con media y máximo a la derecha. Lleva barra de zonas si [zoned]. */
    data class Wide(val metric: Metric, val average: Metric, val max: Metric, val zoned: Boolean) :
        Band(if (zoned) 174f else 122f, listOf(metric, average, max))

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

sealed interface Screen {
    val typeId: String
    val metrics: Set<Metric>
}

data class BandScreen(override val typeId: String, val bands: List<Band>) : Screen {
    override val metrics: Set<Metric>
        get() = bands.flatMap { it.metrics }.toSet()
}

data class CardScreen(override val typeId: String, val rows: List<Row>) : Screen {
    override val metrics: Set<Metric>
        get() =
            rows
                .flatMap { it.cards }
                .flatMap {
                    when (it) {
                        is Card.Value -> listOf(it.metric)
                        is Card.Zoned -> listOf(it.metric)
                        is Card.Double -> listOf(it.main, it.secondary)
                    }
                }.toSet()
}

/** Las pantallas de la extensión. Cada una necesita además su DataType en extension_info.xml. */
object Screens {
    val BASIC =
        CardScreen(
            typeId = "basica",
            rows =
                listOf(
                    Row(232f, listOf(Card.Zoned(Metric.POWER_3S))),
                    Row(212f, listOf(Card.Zoned(Metric.HEART_RATE), Card.Double(Metric.SPEED, Metric.AVERAGE_SPEED))),
                    Row(169f, listOf(Card.Value(Metric.DISTANCE), Card.Value(Metric.ASCENT))),
                ),
        )

    val BANDS =
        BandScreen(
            typeId = "franjas",
            bands =
                listOf(
                    Band.Main(Metric.POWER_3S, Metric.AVERAGE_POWER, Metric.MAX_POWER),
                    Band.Wide(Metric.HEART_RATE, Metric.AVERAGE_HEART_RATE, Metric.MAX_HEART_RATE, zoned = true),
                    Band.Pair(Metric.SPEED, Metric.AVERAGE_SPEED),
                    Band.Pair(Metric.DISTANCE, Metric.ASCENT),
                ),
        )

    val BANDS_GEARS =
        BandScreen(
            typeId = "franjas-cambio",
            bands =
                listOf(
                    Band.Pair(Metric.INTENSITY_FACTOR, Metric.TRAINING_LOAD),
                    Band.Balance,
                    Band.Wide(Metric.CADENCE, Metric.AVERAGE_CADENCE, Metric.MAX_CADENCE, zoned = false),
                    Band.Gears,
                ),
        )

    val ALL = listOf(BASIC, BANDS, BANDS_GEARS)
}

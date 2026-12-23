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

data class Screen(val typeId: String, val rows: List<Row>) {
    val metrics: Set<Metric>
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
        Screen(
            typeId = "basica",
            rows =
                listOf(
                    Row(232f, listOf(Card.Zoned(Metric.POWER_3S))),
                    Row(212f, listOf(Card.Zoned(Metric.HEART_RATE), Card.Double(Metric.SPEED, Metric.AVERAGE_SPEED))),
                    Row(169f, listOf(Card.Value(Metric.DISTANCE), Card.Value(Metric.ASCENT))),
                ),
        )

    val ALL = listOf(BASIC)
}

package io.github.eduferro26.karooscreens

import io.hammerhead.karooext.models.DataType

/** Cómo se convierte y se escribe un dato. El Karoo entrega metros y metros por segundo. */
enum class Kind { POWER, HEART_RATE, SPEED, DISTANCE, ELEVATION }

/** Un dato del Karoo. Para usar uno nuevo en una pantalla basta con añadirlo aquí. */
enum class Metric(
    val dataTypeId: String,
    val label: Int,
    val kind: Kind,
) {
    POWER_3S(DataType.Type.SMOOTHED_3S_AVERAGE_POWER, R.string.power, Kind.POWER),
    HEART_RATE(DataType.Type.HEART_RATE, R.string.heart_rate, Kind.HEART_RATE),
    SPEED(DataType.Type.SPEED, R.string.speed, Kind.SPEED),
    AVERAGE_SPEED(DataType.Type.AVERAGE_SPEED, R.string.average, Kind.SPEED),
    DISTANCE(DataType.Type.DISTANCE, R.string.distance, Kind.DISTANCE),
    ASCENT(DataType.Type.ELEVATION_GAIN, R.string.ascent, Kind.ELEVATION),
}

sealed interface Reading {
    data class Value(val value: Double) : Reading

    data object Searching : Reading

    data object None : Reading
}

/** Lo que interesa del perfil del Karoo: unidades y límite inferior de cada zona. */
data class Profile(
    val imperialDistance: Boolean = false,
    val imperialElevation: Boolean = false,
    val powerZones: List<Int> = emptyList(),
    val heartRateZones: List<Int> = emptyList(),
) {
    fun zones(kind: Kind): List<Int> =
        when (kind) {
            Kind.POWER -> powerZones
            Kind.HEART_RATE -> heartRateZones
            else -> emptyList()
        }
}

data class RideState(
    val readings: Map<Metric, Reading> = emptyMap(),
    val profile: Profile = Profile(),
) {
    operator fun get(metric: Metric): Reading = readings[metric] ?: Reading.None

    companion object {
        /** Datos de ejemplo para el editor de páginas. */
        val PREVIEW =
            RideState(
                readings =
                    mapOf(
                        Metric.POWER_3S to Reading.Value(312.0),
                        Metric.HEART_RATE to Reading.Value(176.0),
                        Metric.SPEED to Reading.Value(31.4 / 3.6),
                        Metric.AVERAGE_SPEED to Reading.Value(27.8 / 3.6),
                        Metric.DISTANCE to Reading.Value(42_600.0),
                        Metric.ASCENT to Reading.Value(1184.0),
                    ),
                profile =
                    Profile(
                        powerZones = listOf(0, 138, 188, 226, 263, 301, 376),
                        heartRateZones = listOf(0, 141, 158, 172, 185),
                    ),
            )
    }
}

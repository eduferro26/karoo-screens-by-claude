package io.github.eduferro26.karooscreens

import io.hammerhead.karooext.models.DataType

/** Cómo se convierte y se escribe un dato. El Karoo entrega metros, metros por segundo y milisegundos. */
enum class Kind { POWER, HEART_RATE, SPEED, DISTANCE, ELEVATION, CADENCE, INTENSITY, LOAD, PERCENT, COUNT, DURATION, ENERGY }

/**
 * Un dato del Karoo. Para usar uno nuevo en una pantalla basta con añadirlo aquí.
 * [field] solo hace falta cuando el tipo de dato trae varios valores, y [read], cuando además hay
 * que buscar entre ellos.
 */
enum class Metric(
    val dataTypeId: String,
    val label: Int,
    val kind: Kind,
    val field: String? = null,
    val read: ((Map<String, Double>) -> Double?)? = null,
) {
    POWER_3S(DataType.Type.SMOOTHED_3S_AVERAGE_POWER, R.string.power, Kind.POWER),
    HEART_RATE(DataType.Type.HEART_RATE, R.string.heart_rate, Kind.HEART_RATE),
    SPEED(DataType.Type.SPEED, R.string.speed, Kind.SPEED),
    AVERAGE_SPEED(DataType.Type.AVERAGE_SPEED, R.string.average_speed, Kind.SPEED),
    DISTANCE(DataType.Type.DISTANCE, R.string.distance, Kind.DISTANCE),
    ASCENT(DataType.Type.ELEVATION_GAIN, R.string.ascent, Kind.ELEVATION),
    AVERAGE_POWER(DataType.Type.AVERAGE_POWER, R.string.average, Kind.POWER),
    MAX_POWER(DataType.Type.MAX_POWER, R.string.max, Kind.POWER),
    AVERAGE_HEART_RATE(DataType.Type.AVERAGE_HR, R.string.average, Kind.HEART_RATE),
    MAX_HEART_RATE(DataType.Type.MAX_HR, R.string.max, Kind.HEART_RATE),
    CADENCE(DataType.Type.CADENCE, R.string.cadence, Kind.CADENCE),

    /** Tiempo grabando, sin las pausas. */
    TIME(DataType.Type.ELAPSED_TIME, R.string.time, Kind.DURATION),
    NORMALIZED_POWER(DataType.Type.NORMALIZED_POWER, R.string.normalized_power, Kind.POWER),
    ENERGY(DataType.Type.ENERGY_OUTPUT, R.string.energy, Kind.ENERGY),
    INTENSITY_FACTOR(DataType.Type.INTENSITY_FACTOR, R.string.intensity, Kind.INTENSITY),
    TRAINING_LOAD(DataType.Type.TRAINING_STRESS_SCORE, R.string.load, Kind.LOAD),
    BALANCE_LEFT_3S(
        DataType.Type.SMOOTHED_3S_AVERAGE_PEDAL_POWER_BALANCE,
        R.string.left,
        Kind.PERCENT,
        DataType.Field.PEDAL_POWER_BALANCE_LEFT,
    ),
    FRONT_GEAR(DataType.Type.SHIFTING_GEARS, R.string.gear, Kind.COUNT, DataType.Field.SHIFTING_FRONT_GEAR),
    FRONT_TEETH(DataType.Type.SHIFTING_GEARS, R.string.gear, Kind.COUNT, DataType.Field.SHIFTING_FRONT_GEAR_TEETH),
    FRONT_GEARS(DataType.Type.SHIFTING_GEARS, R.string.gear, Kind.COUNT, DataType.Field.SHIFTING_FRONT_GEAR_MAX),
    REAR_GEAR(DataType.Type.SHIFTING_GEARS, R.string.gear, Kind.COUNT, DataType.Field.SHIFTING_REAR_GEAR),
    REAR_TEETH(DataType.Type.SHIFTING_GEARS, R.string.gear, Kind.COUNT, DataType.Field.SHIFTING_REAR_GEAR_TEETH),
    REAR_GEARS(DataType.Type.SHIFTING_GEARS, R.string.gear, Kind.COUNT, DataType.Field.SHIFTING_REAR_GEAR_MAX),

    /** Posición en `BatteryStatus` del SDK: de 0 (llena) a 4 (crítica); 5 es no válida. */
    SHIFTING_BATTERY(DataType.Type.SHIFTING_BATTERY, R.string.battery, Kind.COUNT, DataType.Field.SHIFTING_BATTERY_STATUS),
    LEFT_SHIFTER_BATTERY(Ki2.DI2, R.string.battery, Kind.COUNT, read = { Ki2.shifterBattery(it, Ki2.LEFT) }),
    RIGHT_SHIFTER_BATTERY(Ki2.DI2, R.string.battery, Kind.COUNT, read = { Ki2.shifterBattery(it, Ki2.RIGHT) }),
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
    /** Zonas ya suavizadas por [ZoneDelay]; las que falten se calculan al momento. */
    val steadyZones: Map<Metric, Int> = emptyMap(),
) {
    operator fun get(metric: Metric): Reading = readings[metric] ?: Reading.None

    fun value(metric: Metric): Double? = (this[metric] as? Reading.Value)?.value

    fun zone(metric: Metric): Int? = value(metric)?.let { Format.zone(it, profile.zones(metric.kind)) }

    fun steadyZone(metric: Metric): Int? = steadyZones[metric] ?: zone(metric)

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
                        Metric.AVERAGE_POWER to Reading.Value(238.0),
                        Metric.MAX_POWER to Reading.Value(416.0),
                        Metric.AVERAGE_HEART_RATE to Reading.Value(136.0),
                        Metric.MAX_HEART_RATE to Reading.Value(182.0),
                        Metric.CADENCE to Reading.Value(88.0),
                        Metric.TIME to Reading.Value(5_520_000.0),
                        Metric.NORMALIZED_POWER to Reading.Value(251.0),
                        Metric.ENERGY to Reading.Value(1314.0),
                        Metric.INTENSITY_FACTOR to Reading.Value(0.82),
                        Metric.TRAINING_LOAD to Reading.Value(96.0),
                        Metric.BALANCE_LEFT_3S to Reading.Value(48.0),
                        Metric.FRONT_GEAR to Reading.Value(2.0),
                        Metric.FRONT_TEETH to Reading.Value(50.0),
                        Metric.FRONT_GEARS to Reading.Value(2.0),
                        Metric.REAR_GEAR to Reading.Value(7.0),
                        Metric.REAR_TEETH to Reading.Value(17.0),
                        Metric.REAR_GEARS to Reading.Value(12.0),
                        Metric.SHIFTING_BATTERY to Reading.Value(1.0),
                        Metric.LEFT_SHIFTER_BATTERY to Reading.Value(3.0),
                        Metric.RIGHT_SHIFTER_BATTERY to Reading.Value(3.0),
                    ),
                profile =
                    Profile(
                        powerZones = listOf(0, 138, 188, 226, 263, 301, 376),
                        heartRateZones = listOf(0, 141, 158, 172, 185),
                    ),
            )
    }
}

package io.github.eduferro26.karooscreens

import java.util.Locale
import kotlin.math.roundToInt

object Format {
    const val NO_VALUE = "--"

    private const val METERS_PER_MILE = 1609.344
    private const val FEET_PER_METER = 3.28084
    private const val SECONDS_PER_HOUR = 3600.0

    fun value(
        kind: Kind,
        raw: Double,
        profile: Profile,
        locale: Locale = Locale.getDefault(),
    ): String {
        val metersPerUnit = if (profile.imperialDistance) METERS_PER_MILE else 1000.0
        return when (kind) {
            Kind.POWER, Kind.HEART_RATE -> raw.roundToInt().toString()
            Kind.SPEED -> String.format(locale, "%.1f", raw * SECONDS_PER_HOUR / metersPerUnit)
            Kind.DISTANCE -> String.format(locale, "%.1f", raw / metersPerUnit)
            Kind.ELEVATION -> (if (profile.imperialElevation) raw * FEET_PER_METER else raw).roundToInt().toString()
        }
    }

    fun unit(
        kind: Kind,
        profile: Profile,
    ): String =
        when (kind) {
            Kind.POWER -> "W"
            Kind.HEART_RATE -> "ppm"
            Kind.SPEED -> if (profile.imperialDistance) "mph" else "km/h"
            Kind.DISTANCE -> if (profile.imperialDistance) "mi" else "km"
            Kind.ELEVATION -> if (profile.imperialElevation) "ft" else "m"
        }

    /** Zona (desde 0) según los límites inferiores del perfil, o null si no hay zonas. */
    fun zone(
        raw: Double,
        lowerLimits: List<Int>,
    ): Int? {
        if (lowerLimits.isEmpty()) return null
        val rounded = raw.roundToInt()
        return lowerLimits.indexOfLast { rounded >= it }.coerceAtLeast(0)
    }
}

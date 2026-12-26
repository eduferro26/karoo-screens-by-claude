package io.github.eduferro26.karooscreens

/**
 * Retrasa el cambio de zona, para que un fondo de color no parpadee al ir justo en el límite: la
 * zona nueva solo cuenta cuando se lleva [delayMs] fuera de la anterior. El número no se retrasa.
 */
class ZoneDelay(
    private val delayMs: Long,
) {
    private class Shown(
        val zone: Int,
        val leftAt: Long?,
    )

    private val shown = mutableMapOf<Metric, Shown>()

    fun apply(
        state: RideState,
        now: Long,
    ): RideState {
        for (metric in METRICS) {
            val zone = state.zone(metric)
            val before = shown[metric]
            when {
                zone == null -> shown.remove(metric)
                before == null || zone == before.zone -> shown[metric] = Shown(zone, null)
                before.leftAt == null -> shown[metric] = Shown(before.zone, now)
                now - before.leftAt >= delayMs -> shown[metric] = Shown(zone, null)
            }
        }
        return state.copy(steadyZones = shown.mapValues { it.value.zone })
    }

    private companion object {
        val METRICS = listOf(Metric.POWER_3S, Metric.HEART_RATE)
    }
}

package io.github.eduferro26.karooscreens

import android.content.Context
import android.content.res.Configuration
import android.os.SystemClock
import android.widget.RemoteViews
import io.hammerhead.karooext.KarooSystemService
import io.hammerhead.karooext.extension.DataTypeImpl
import io.hammerhead.karooext.internal.ViewEmitter
import io.hammerhead.karooext.models.DataPoint
import io.hammerhead.karooext.models.OnStreamState
import io.hammerhead.karooext.models.StreamState
import io.hammerhead.karooext.models.UpdateGraphicConfig
import io.hammerhead.karooext.models.UserProfile
import io.hammerhead.karooext.models.ViewConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Campo gráfico que ocupa la página entera y dibuja una [Screen]. */
class ScreenDataType(
    private val karoo: KarooSystemService,
    extension: String,
    private val screen: Screen,
) : DataTypeImpl(extension, screen.typeId) {
    override fun startView(
        context: Context,
        config: ViewConfig,
        emitter: ViewEmitter,
    ) {
        emitter.onNext(UpdateGraphicConfig(showHeader = false))

        val state = MutableStateFlow(if (config.preview) RideState.PREVIEW else RideState())
        val consumers = if (config.preview) emptyList() else subscribe(state)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        scope.launch {
            val renderer = ScreenRenderer(context)
            val (width, height) = config.viewSize
            val preference = StylePreference(context)
            val zones = ZoneDelay(ZONE_DELAY_MS)
            var drawn: Triple<RideState, Boolean, Style>? = null
            while (isActive) {
                val next = Triple(zones.apply(state.value, SystemClock.elapsedRealtime()), isNight(context), preference.style)
                if (next != drawn) {
                    val views = RemoteViews(context.packageName, R.layout.screen)
                    views.setImageViewBitmap(R.id.screen, renderer.render(screen, next.third, next.first, next.second, width, height))
                    emitter.updateView(views)
                    drawn = next
                }
                delay(UPDATE_MS)
            }
        }
        emitter.setCancellable {
            scope.cancel()
            consumers.forEach(karoo::removeConsumer)
        }
    }

    private fun subscribe(state: MutableStateFlow<RideState>): List<String> {
        val streams =
            screen.metrics.groupBy { it.dataTypeId }.map { (dataTypeId, metrics) ->
                karoo.addConsumer(OnStreamState.StartStreaming(dataTypeId)) { event: OnStreamState ->
                    val readings = metrics.associateWith { event.state.toReading(it) }
                    state.update { it.copy(readings = it.readings + readings) }
                }
            }
        val profile =
            karoo.addConsumer { user: UserProfile ->
                state.update { it.copy(profile = user.toProfile()) }
            }
        return streams + profile
    }

    private fun isNight(context: Context): Boolean {
        val mode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return mode == Configuration.UI_MODE_NIGHT_YES
    }

    private companion object {
        /** El SDK descarta las actualizaciones a más de una por segundo. */
        const val UPDATE_MS = 1000L

        /** Algo menos de dos segundos, para que cuente dos vueltas de [UPDATE_MS] aunque una se adelante. */
        const val ZONE_DELAY_MS = 1900L
    }
}

internal fun StreamState.toReading(metric: Metric): Reading =
    when (this) {
        is StreamState.Streaming -> metric.from(dataPoint)?.let { Reading.Value(it) } ?: Reading.None
        StreamState.Searching -> Reading.Searching
        else -> Reading.None
    }

private fun Metric.from(point: DataPoint): Double? =
    when {
        read != null -> read.invoke(point.values)
        field != null -> point.values[field]
        else -> point.singleValue
    }

private fun UserProfile.toProfile() =
    Profile(
        imperialDistance = preferredUnit.distance == UserProfile.PreferredUnit.UnitType.IMPERIAL,
        imperialElevation = preferredUnit.elevation == UserProfile.PreferredUnit.UnitType.IMPERIAL,
        powerZones = powerZones.map { it.min },
        heartRateZones = heartRateZones.map { it.min },
    )

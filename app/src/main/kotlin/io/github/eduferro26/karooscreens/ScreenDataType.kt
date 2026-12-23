package io.github.eduferro26.karooscreens

import android.content.Context
import android.content.res.Configuration
import android.widget.RemoteViews
import io.hammerhead.karooext.KarooSystemService
import io.hammerhead.karooext.extension.DataTypeImpl
import io.hammerhead.karooext.internal.ViewEmitter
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
            var drawn: Pair<RideState, Boolean>? = null
            while (isActive) {
                val next = state.value to isNight(context)
                if (next != drawn) {
                    val theme = if (next.second) Theme.NIGHT else Theme.DAY
                    val views = RemoteViews(context.packageName, R.layout.screen)
                    views.setImageViewBitmap(R.id.screen, renderer.render(screen, next.first, theme, width, height))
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
            screen.metrics.map { metric ->
                karoo.addConsumer(OnStreamState.StartStreaming(metric.dataTypeId)) { event: OnStreamState ->
                    val reading = event.state.toReading()
                    state.update { it.copy(readings = it.readings + (metric to reading)) }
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
    }
}

private fun StreamState.toReading(): Reading =
    when (this) {
        is StreamState.Streaming -> dataPoint.singleValue?.let { Reading.Value(it) } ?: Reading.None
        StreamState.Searching -> Reading.Searching
        else -> Reading.None
    }

private fun UserProfile.toProfile() =
    Profile(
        imperialDistance = preferredUnit.distance == UserProfile.PreferredUnit.UnitType.IMPERIAL,
        imperialElevation = preferredUnit.elevation == UserProfile.PreferredUnit.UnitType.IMPERIAL,
        powerZones = powerZones.map { it.min },
        heartRateZones = heartRateZones.map { it.min },
    )

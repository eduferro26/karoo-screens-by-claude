package io.github.eduferro26.karooscreens

import android.content.Context

/** Los estilos que se pueden elegir. Uno nuevo se añade aquí, con su [StylePainter]. */
enum class Style(
    val label: Int,
    val description: Int,
    val painter: (Context) -> StylePainter,
) {
    BANDS(R.string.style_bands, R.string.style_bands_desc, ::BandsPainter),
    CARDS(R.string.style_cards, R.string.style_cards_desc, ::CardsPainter),
    BLOCKS(R.string.style_blocks, R.string.style_blocks_desc, ::BlocksPainter),
    GAUGE(R.string.style_gauge, R.string.style_gauge_desc, ::GaugePainter),
}

/** El estilo elegido, el mismo para todas las pantallas. */
class StylePreference(
    context: Context,
) {
    private val preferences = context.getSharedPreferences("ajustes", Context.MODE_PRIVATE)

    var style: Style
        get() = Style.entries.find { it.name == preferences.getString(KEY, null) } ?: Style.BANDS
        set(value) = preferences.edit().putString(KEY, value.name).apply()

    private companion object {
        const val KEY = "estilo"
    }
}

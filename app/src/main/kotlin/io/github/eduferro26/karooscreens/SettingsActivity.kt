package io.github.eduferro26.karooscreens

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView

/** Elegir el estilo. Se guarda al tocar y las pantallas lo cogen al momento. */
class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.settings)
        val list = findViewById<ViewGroup>(R.id.styles)
        val preference = StylePreference(this)
        val renderer = ScreenRenderer(this)
        val width = resources.getDimensionPixelSize(R.dimen.sample_width)
        val height = resources.getDimensionPixelSize(R.dimen.sample_height)

        fun mark() = Style.entries.forEachIndexed { index, style -> list.getChildAt(index).isActivated = style == preference.style }

        Style.entries.forEach { style ->
            val card = layoutInflater.inflate(R.layout.style_card, list, false)
            card.findViewById<TextView>(R.id.name).setText(style.label)
            card.findViewById<TextView>(R.id.description).setText(style.description)
            card.findViewById<ImageView>(R.id.sample).setImageBitmap(
                renderer.render(Screens.RIDE, style, RideState.PREVIEW, night = false, width, height),
            )
            card.setOnClickListener {
                preference.style = style
                mark()
            }
            list.addView(card)
        }
        mark()
        findViewById<TextView>(R.id.version).text = getString(R.string.settings_version, BuildConfig.VERSION_NAME)
        findViewById<View>(R.id.back).setOnClickListener { finish() }
    }
}

package io.github.eduferro26.karooscreens

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.TextView

/** Versión instalada y cómo añadir la pantalla a un perfil. */
class AboutActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.about)
        findViewById<TextView>(R.id.version).text = getString(R.string.about_version, BuildConfig.VERSION_NAME)
        findViewById<View>(R.id.back).setOnClickListener { finish() }
    }
}

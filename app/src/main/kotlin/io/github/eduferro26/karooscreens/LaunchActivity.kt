package io.github.eduferro26.karooscreens

import android.app.Activity
import android.os.Bundle

/** Se cierra al abrirse: solo existe para que la instalación termine. */
class LaunchActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        finish()
    }
}

package io.github.eduferro26.karooscreens

import io.hammerhead.karooext.KarooSystemService
import io.hammerhead.karooext.extension.KarooExtension

class ScreensExtension : KarooExtension("karoo-screens", BuildConfig.VERSION_NAME) {
    private val karoo by lazy { KarooSystemService(applicationContext) }

    override val types by lazy { Screens.ALL.map { ScreenDataType(karoo, extension, it) } }

    override fun onCreate() {
        super.onCreate()
        karoo.connect()
    }

    override fun onDestroy() {
        karoo.disconnect()
        super.onDestroy()
    }
}

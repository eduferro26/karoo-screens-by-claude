package io.github.eduferro26.karooscreens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w256dp-h426dp-300dpi")
class SettingsActivityTest {
    @Test
    fun `la app se puede abrir desde el menu`() {
        val app = RuntimeEnvironment.getApplication()
        assertNotNull(app.packageManager.getLaunchIntentForPackage(app.packageName))
    }

    @Test
    fun `sin elegir nada son franjas y al tocar se guarda`() {
        val app = RuntimeEnvironment.getApplication()
        assertEquals(Style.BANDS, StylePreference(app).style)

        val activity = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val list = activity.findViewById<ViewGroup>(R.id.styles)
        save(activity.findViewById(android.R.id.content), "ajustes_franjas")
        list.getChildAt(Style.CARDS.ordinal).performClick()
        save(activity.findViewById(android.R.id.content), "ajustes_tarjetas")
        (list.parent.parent as View).scrollTo(0, list.getChildAt(Style.BLOCKS.ordinal).top)
        save(activity.findViewById(android.R.id.content), "ajustes_abajo")

        assertEquals(Style.CARDS, StylePreference(app).style)
        assertEquals(Style.entries.map { it == Style.CARDS }, Style.entries.indices.map { list.getChildAt(it).isActivated })
    }

    @Test
    fun `el boton vuelve atras`() {
        val activity = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        activity.findViewById<View>(R.id.back).performClick()
        assertTrue(activity.isFinishing)
    }

    private fun save(
        root: View,
        name: String,
    ) {
        val bitmap = Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(root.context.getColor(R.color.band))
        root.draw(canvas)
        val file = File("build/capturas/$name.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}

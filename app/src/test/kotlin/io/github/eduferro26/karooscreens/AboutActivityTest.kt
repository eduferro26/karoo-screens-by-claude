package io.github.eduferro26.karooscreens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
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
class AboutActivityTest {
    @Test
    fun `la app se puede abrir desde el menu`() {
        val app = RuntimeEnvironment.getApplication()
        assertNotNull(app.packageManager.getLaunchIntentForPackage(app.packageName))
    }

    @Test
    fun `se dibuja y el boton vuelve atras`() {
        val activity = Robolectric.buildActivity(AboutActivity::class.java).setup().get()
        val root = activity.findViewById<View>(android.R.id.content)
        val bitmap = Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888)
        root.draw(Canvas(bitmap))
        val file = File("build/capturas/acerca_de.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }

        activity.findViewById<View>(R.id.back).performClick()
        assertTrue(activity.isFinishing)
    }
}

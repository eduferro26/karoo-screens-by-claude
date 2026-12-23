package io.github.eduferro26.karooscreens

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LaunchActivityTest {
    @Test
    fun `la app se puede abrir y se cierra sola`() {
        val app = RuntimeEnvironment.getApplication()
        assertNotNull(app.packageManager.getLaunchIntentForPackage(app.packageName))
        assertTrue(Robolectric.buildActivity(LaunchActivity::class.java).create().get().isFinishing)
    }
}

package app.pumpling

import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import app.pumpling.domain.Pets
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A pet stands on the lowest pixels of its picture, so nothing stray may be left under its feet (#53). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = android.app.Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PetArtTest {
    @Test fun petsStandOnTheirFeet() {
        val res = ApplicationProvider.getApplicationContext<android.app.Application>()
        val floating = ArrayList<String>()
        var seen = 0
        // the hop (4) leaves the ground on purpose, with lines of speed under it
        for (sp in Pets.all) for (frame in listOf(0, 1, 2, 3, 5)) {
            val name = "pet_${sp.id}_$frame"
            val id = res.resources.getIdentifier(name, "drawable", res.packageName)
            if (id == 0) continue
            val b = BitmapFactory.decodeResource(res.resources, id, BitmapFactory.Options().apply { inScaled = false })
            seen++
            val full = (0 until b.height).map { y -> (0 until b.width).any { x -> (b.getPixel(x, y) ushr 24) > 60 } }
            val last = full.lastIndexOf(true)
            if ((b.height / 2..last).any { !full[it] }) floating += name
        }
        assertEquals(Pets.all.size * 5, seen)
        assertEquals(emptyList<String>(), floating)
    }
}

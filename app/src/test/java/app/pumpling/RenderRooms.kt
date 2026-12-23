package app.pumpling

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.activity.ComponentActivity
import app.pumpling.data.Pet
import app.pumpling.domain.Lang
import app.pumpling.domain.Muscle
import app.pumpling.domain.Place
import app.pumpling.domain.Shop
import app.pumpling.ui.art.GymScene
import app.pumpling.ui.art.Pose
import app.pumpling.ui.components.BodyArt
import app.pumpling.ui.components.BodyMap
import app.pumpling.ui.theme.PumpTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Every place with everything put out (#52), and both figures (#51). Not a test: `-Prender --tests '*RenderRooms*'`, into build/art/rooms. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w840dp-h900dp-xhdpi", application = android.app.Application::class)
class RenderRooms {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    @Test fun render() {
        Lang.ru = true
        val out = File(System.getProperty("render.out") ?: "build/art", "rooms").apply { mkdirs() }
        val teams = listOf(listOf("otter", "hedgehog", "fox"), listOf("bull", "cat", "owl"), listOf("fox", "crab", "penguin"))
            .map { t -> t.mapIndexed { i, s -> Pet(id = i + 1L, species = s, name = s, nature = "steady", found = 0, hatched = 1, slot = i) } }
        val all = Shop.all.map { it.id }.toSet()
        val scenes = listOf(Place.HOME to null, Place.HOME to "attic", Place.HOME to "scandi", Place.STREET to null, Place.STREET to "stadium", Place.STREET to "beach", Place.GYM to null, Place.GROUP to null)
        var page by mutableIntStateOf(0)
        rule.mainClock.autoAdvance = false
        rule.setContent { PumpTheme(false) { key(page) {
            if (page < 2) Column { scenes.drop(page * 4).take(4).chunked(2).forEach { r -> Row { r.forEachIndexed { i, (p, b) ->
                GymScene(teams[(i + page) % 3], all, Pose.IDLE, Modifier.width(418.dp), place = p, backdrop = b) } } } }
            else Column { BodyArt.female = page == 3
                BodyMap(Muscle.entries.withIndex().associate { (i, m) -> m to (i % 4) / 3.0 }, h = 420.dp) }
        } } }
        for (n in 0..3) {
            rule.runOnUiThread { page = n }
            repeat(5) { rule.mainClock.advanceTimeBy(400); Thread.sleep(120); org.robolectric.shadows.ShadowLooper.idleMainLooper() }
            val v = rule.activity.window.decorView; val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            rule.runOnUiThread { v.draw(android.graphics.Canvas(b)) }
            File(out, "$n.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        BodyArt.female = false
    }
}

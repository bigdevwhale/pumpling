package app.pumpling

import app.pumpling.data.Backup
import app.pumpling.data.Pet
import app.pumpling.domain.Catalog
import app.pumpling.domain.Lang
import app.pumpling.domain.Place
import app.pumpling.domain.Rooms
import app.pumpling.domain.Shop
import app.pumpling.domain.things
import app.pumpling.domain.withThing
import app.pumpling.domain.Supersets
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File

/** The real database and settings: a workout from start to finish, then out to a backup and back. One test, as the settings store lives once per process. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class DataTest {
    private lateinit var c: AppContainer

    @Before fun up() { Lang.ru = true; Catalog.load(File("src/main/assets/exercises.tsv").readLines()); c = AppContainer(RuntimeEnvironment.getApplication()) }
    @After fun down() { c.db.close() }

    @Test fun aWeightSetBeforehandWinsOverLastTime() = runBlocking {
        // last time: squats at 60 (written straight in: finish() would pay plates into settings other tests share)
        val first = c.dao.insert(app.pumpling.data.Workout(start = 1_000, end = 2_000_000))
        c.dao.insertSets((0..1).map { app.pumpling.data.WSet(workoutId = first, exId = "squat", block = 0, idx = it, weight = 60.0, reps = 5, done = true, doneAt = 1_000_000) })
        // the plan: squats 65, 70 and one left empty set beforehand, bench left empty, and a saved day's weight that last time beats
        val r = app.pumpling.data.Routine(id = 1, name = "R", items = Plan.join(listOf(Plan("squat", 3, 5, 50.0, 0, kgs = listOf(65.0, 70.0, 0.0)), Plan("bench", 2, 8, 40.0, 0))))
        val id = c.start(r)
        val sets = c.dao.setsOfNow(id)
        assertEquals(listOf(65.0, 70.0, 60.0), sets.filter { it.exId == "squat" }.map { it.weight })   // the empty one: last time's
        assertEquals(listOf(40.0, 40.0), sets.filter { it.exId == "bench" }.map { it.weight })   // never done: the plan's fallback
        c.dao.deleteSetsOf(id); c.dao.deleteWorkout(id)
        // without a weight set beforehand, last time wins over the saved one, as before
        val id2 = c.start(r.copy(items = Plan.join(listOf(Plan("squat", 2, 5, 50.0, 0)))))
        assertEquals(listOf(60.0, 60.0), c.dao.setsOfNow(id2).map { it.weight })
    }

    @Test fun anExerciseIsReplaced() = runBlocking {
        // #28: live, with a set of squats done – it stays, the unticked ones go, leg press comes right after, bench moves down
        val id = c.dao.insert(app.pumpling.data.Workout(start = 1_000))
        c.addExercise(id, "squat"); c.addExercise(id, "bench")
        c.dao.setsOfNow(id).first { it.exId == "squat" }.let { c.dao.update(it.copy(done = true, doneAt = 2_000)) }
        c.replaceExercise(id, 0, "leg_press")
        val l = c.dao.setsOfNow(id)
        assertEquals(listOf("squat"), l.filter { it.block == 0 }.map { it.exId })
        assertTrue(l.filter { it.block == 1 }.let { b -> b.isNotEmpty() && b.all { it.exId == "leg_press" && !it.done } })
        assertTrue(l.filter { it.block == 2 }.all { it.exId == "bench" })
        // nothing done yet: the new one takes the block's place
        c.replaceExercise(id, 2, "dip")
        assertTrue(c.dao.setsOfNow(id).filter { it.block == 2 }.let { b -> b.isNotEmpty() && b.all { it.exId == "dip" } })
        // editing a finished workout: the sets keep their numbers under the other exercise
        c.replaceExercise(id, 0, "hack_squat", edit = true)
        assertEquals("hack_squat", c.dao.setsOfNow(id).single { it.block == 0 }.exId)
        c.dao.deleteSetsOf(id); c.dao.deleteWorkout(id)
    }

    @Test fun stretchingIsLoggedInOneGo() = runBlocking {
        val s0 = c.settings.now()
        val end = 50_000_000L
        val (id, out) = c.logDone("stretch", 10, "home", end)!!
        c.settings.update { it.copy(plates = s0.plates, achieved = s0.achieved) }   // settings are shared between tests
        val w = c.dao.workout(id)!!
        assertEquals(end, w.end); assertEquals(end - 600_000, w.start)
        assertEquals("Растяжка", w.title); assertEquals("home", w.place); assertTrue(w.manual)
        val sets = c.dao.setsOfNow(id)
        assertEquals(1, sets.size); assertEquals(600, sets.single().secs); assertTrue(sets.single().done)
        assertTrue(out.food > 0)   // the pets ate
        // a workout going on: nothing is logged over it
        val live = c.start()
        assertNull(c.logDone("yoga", 15, "", end + 1_000_000))
        c.dao.deleteWorkout(live)
    }

    @Test fun weightsSetBeforehandAreUsedUpByTheWorkout() = runBlocking {
        val rid = c.dao.insert(app.pumpling.data.Routine(name = "R", items = Plan.join(listOf(Plan("squat", 2, 5, 0.0, 0, kgs = listOf(70.0, 75.0)), Plan("bench", 2, 5, 0.0, 0, kgs = listOf(50.0, 50.0))))))
        val id = c.start(c.dao.routineList().single { it.id == rid })
        // squats done, bench skipped today
        c.dao.updateSets(c.dao.setsOfNow(id).filter { it.exId == "squat" }.map { it.copy(done = true, doneAt = System.currentTimeMillis()) })
        val plates = c.settings.now().plates
        c.finish(id, "", "", 0)
        c.settings.update { it.copy(plates = plates, achieved = emptySet()) }   // settings are shared between tests
        val after = Plan.parse(c.dao.routineList().single { it.id == rid }.items)
        assertEquals(emptyList<Double>(), after.single { it.exId == "squat" }.kgs)            // last time's from now on: 70, 75
        assertEquals(listOf(50.0, 50.0), after.single { it.exId == "bench" }.kgs)             // not done: still waiting
        val next = c.start(c.dao.routineList().single { it.id == rid })
        assertEquals(listOf(70.0, 75.0), c.dao.setsOfNow(next).filter { it.exId == "squat" }.map { it.weight })
    }

    @Test fun workoutFinishesOnceAndABackupBringsItBack() = runBlocking {
        c.dao.insert(Pet(species = "bull", name = "B", nature = "steady", found = 0, hatched = 1, slot = 0))
        val id = c.start()
        c.addExercise(id, "squat"); c.addExercise(id, "bench")
        c.link(id, 0, true)
        val live = c.dao.setsOfNow(id)
        assertTrue("both exercises share a superset", live.all { it.superset > 0 } && live.map { it.superset }.distinct().size == 1)
        assertTrue(Supersets.linked(live.groupBy { it.block }.toSortedMap().values.map { it.first().superset }, 0))
        c.dao.updateSets(live.map { it.copy(weight = 60.0, reps = 8, done = true, doneAt = System.currentTimeMillis()) })

        val out = c.finish(id, "Legs", "", 4)
        assertNotNull(out); out!!
        val fed = c.dao.petList().single()
        assertTrue(fed.belly > 0)
        assertTrue(c.dao.workout(id)!!.end > 0)
        assertEquals(out.plates, c.settings.now().plates)
        assertTrue("the first workout is an achievement", out.achievements.any { it.first.id == "workouts" && it.second == 1 })
        assertTrue("workouts:1" in c.settings.now().achieved)

        // a second «Finish» for the same workout feeds nobody and pays nothing
        assertNull(c.finish(id, "Legs", "", 4))
        assertEquals(fed.belly, c.dao.petList().single().belly, 1e-9)
        assertEquals(out.plates, c.settings.now().plates)
        // and the daily housekeeping doesn't pay an achievement twice
        c.tick()
        assertEquals(out.plates, c.settings.now().plates)

        // out to a backup…
        val file = ByteArrayOutputStream().also { Backup.write(c, it, "test") }.toByteArray()
        val sets = c.dao.setList(); val pets = c.dao.petList(); val settings = c.settings.now()

        // a file that isn't a backup changes nothing
        val junk = runCatching { Backup.read(c, ByteArrayInputStream("not a backup".toByteArray())) }
        assertTrue(junk.exceptionOrNull() is Backup.Unreadable)
        assertEquals(sets, c.dao.setList())

        // …everything is lost…
        c.deleteWorkout(id)
        c.settings.update { it.copy(plates = 0, achieved = emptySet(), rest = 0) }
        assertTrue(c.dao.workoutList().isEmpty() && c.dao.setList().isEmpty())

        // …and it comes back as it was
        Backup.read(c, ByteArrayInputStream(file))
        assertEquals(sets, c.dao.setList())
        assertEquals(pets, c.dao.petList())
        assertEquals("Legs", c.dao.workout(id)!!.title)
        assertEquals(settings.plates, c.settings.now().plates)
        assertEquals(settings.achieved, c.settings.now().achieved)
        assertEquals(settings.rest, c.settings.now().rest)
    }

    @Test fun thingsStandInSeveralPlaces() = runBlocking {
        // #52: settings saved before this version – everything stays as it was, in the gym only
        val old = app.pumpling.data.Settings.of(org.json.JSONObject("""{"items":["plant","rack","lights"],"hidden":["rack"],"sex":"f"}"""))
        assertEquals(setOf("plant", "lights"), old.things(Place.GYM))
        assertTrue(old.things(Place.HOME).isEmpty() && old.things(Place.STREET).isEmpty())
        // at home too, and still in the gym; put away from the gym, it stays at home
        val s = old.withThing("plant", Place.HOME, true).withThing("lights", Place.STREET, true)
        assertEquals(setOf("plant", "lights"), s.things(Place.GYM)); assertEquals(setOf("plant"), s.things(Place.HOME)); assertEquals(setOf("lights"), s.things(Place.STREET))
        assertEquals(setOf("plant"), s.withThing("plant", Place.GYM, false).things(Place.HOME))
        // no spot, or not bought: nothing changes
        assertEquals(s, s.withThing("rack", Place.HOME, true)); assertEquals(s, s.withThing("poster", Place.HOME, true))
        assertEquals(s, app.pumpling.data.Settings.of(s.json()))
        // every look of a place has the same spots, so nothing vanishes with a new one
        val all = Shop.all.map { it.id }.toSet()
        for (p in Rooms.places) for (b in listOf<String?>(null) + app.pumpling.domain.Backdrops.all.filter { it.place == p }.map { it.id }) {
            val shown = Rooms.shown(all, p, b)
            assertEquals("$p $b", all.filter { it != Rooms.LIGHTS && Rooms.fits(it, p) }.toSet(), shown.map { it.first }.toSet())
            assertTrue("$p $b", shown.all { (_, at) -> at.x - at.w / 2 >= 0 && at.x + at.w / 2 <= 1 && at.y in 0f..1f })
        }
        assertTrue(Rooms.shown(all, Place.GROUP, null).isEmpty())
    }

    @Test fun aThingIsBoughtForThePlaceTheTeamLivesIn() = runBlocking {
        val s0 = c.settings.now()
        c.settings.update { it.copy(plates = 100_000, items = emptySet(), hidden = emptySet(), put = emptySet()) }
        assertTrue(c.buy("plant", Place.HOME)); assertTrue(c.buy("rack", Place.HOME))
        val s = c.settings.now()
        assertEquals(setOf("plant"), s.things(Place.HOME)); assertEquals(setOf("rack"), s.things(Place.GYM))   // the rack has no spot at home
        assertEquals(false, c.buy("plant", Place.GYM))   // never paid twice
        assertEquals(s.plates, c.settings.now().plates)
        c.settings.update { s0 }
    }

    @Test fun theFigureFollowsTheStandardsUntilChosen() {
        val s = app.pumpling.data.Settings()
        assertEquals(false, s.femaleFigure); assertTrue(s.copy(sex = "f").femaleFigure)
        assertEquals(false, s.copy(sex = "f", figure = "m").femaleFigure); assertTrue(s.copy(sex = "m", figure = "f").femaleFigure)
        // the female body has every muscle the male one has, inside the same box
        val ctx = RuntimeEnvironment.getApplication(); val art = app.pumpling.ui.components.BodyArt
        val m = art.parts(ctx, false); val f = art.parts(ctx, true)
        assertEquals(m.mapNotNull { it.muscle }.toSet(), f.mapNotNull { it.muscle }.toSet())
        for (front in listOf(true, false)) assertEquals(1, f.count { it.front == front && it.slug == "outline" })
        val r = android.graphics.RectF()
        for (p in f) { p.path.computeBounds(r, true); assertTrue("${p.slug} $r", r.left >= -1 && r.right <= 725 && r.top >= -1 && r.bottom <= 1449) }
    }
}

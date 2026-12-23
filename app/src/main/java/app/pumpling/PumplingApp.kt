package app.pumpling

import app.pumpling.domain.Backdrops
import app.pumpling.domain.ONE_SIDED
import app.pumpling.domain.Place
import android.app.Application
import android.content.Context
import app.pumpling.data.Body
import app.pumpling.data.Outside
import app.pumpling.data.OutsideSource
import app.pumpling.data.Db
import app.pumpling.data.OwnEx
import app.pumpling.data.Pet
import app.pumpling.data.Routine
import app.pumpling.data.SettingsStore
import app.pumpling.data.WSet
import app.pumpling.data.Workout
import androidx.room.withTransaction
import app.pumpling.data.Health
import app.pumpling.domain.AchData
import app.pumpling.domain.Achievements
import app.pumpling.domain.Best
import app.pumpling.domain.Supersets
import app.pumpling.domain.tr
import app.pumpling.domain.Catalog
import app.pumpling.domain.Cat
import app.pumpling.domain.Engine
import app.pumpling.domain.Equip
import app.pumpling.domain.Ex
import app.pumpling.domain.Kind
import app.pumpling.domain.Lang
import app.pumpling.domain.Muscle
import app.pumpling.domain.Nature
import app.pumpling.domain.Outcome
import app.pumpling.domain.Pets
import app.pumpling.domain.Quests
import app.pumpling.domain.Records
import app.pumpling.domain.Rec
import app.pumpling.domain.Rooms
import app.pumpling.domain.withThing
import app.pumpling.domain.Shop
import app.pumpling.domain.Tally
import app.pumpling.domain.Units
import app.pumpling.domain.Week
import app.pumpling.domain.dayOf
import app.pumpling.domain.today
import app.pumpling.domain.weekStart
import app.pumpling.work.Remind
import app.pumpling.work.Rest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import kotlin.random.Random

/**
 * One planned exercise of a routine. [weight] is only a fallback for a first time: a routine saved
 * from a workout keeps that day's weight there, and last time's sets win over it. [kgs] are weights
 * the user set beforehand for the next workout, set by set (#18): one there wins over last time, a 0
 * or a missing one leaves that set to last time. The workout from the routine uses them up.
 */
data class Plan(val exId: String, val sets: Int, val reps: Int, val weight: Double, val secs: Int, val sup: Int = 0, val kgs: List<Double> = emptyList()) {
    /** The weight set beforehand for set [i], 0 when none. */
    fun kg(i: Int) = kgs.getOrNull(i) ?: 0.0
    val planned get() = kgs.any { it > 0 }
    /** [sup] – the superset group, see [app.pumpling.domain.Supersets] – and [kgs] are written only when there are, so plans without them read as before. */
    fun code() = "$exId|$sets|$reps|$weight|$secs" + (if (sup > 0 || planned) "|$sup" else "") + if (planned) "|" + kgs.joinToString("/") else ""
    /** [n] sets: a new set takes the weight of the one before it. */
    fun withSets(n: Int) = copy(sets = n, kgs = if (!planned) emptyList() else List(n) { kgs.getOrNull(it) ?: kgs.last() })
    companion object {
        fun parse(items: String): List<Plan> = items.split(';').filter { it.isNotBlank() }.map { val c = it.split('|')
            Plan(c[0], c.getOrNull(1)?.toIntOrNull() ?: 3, c.getOrNull(2)?.toIntOrNull() ?: 0, c.getOrNull(3)?.toDoubleOrNull() ?: 0.0, c.getOrNull(4)?.toIntOrNull() ?: 0, c.getOrNull(5)?.toIntOrNull() ?: 0,
                c.getOrNull(6)?.split('/')?.map { k -> k.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0 }?.takeIf { l -> l.any { k -> k > 0 } } ?: emptyList()) }
        fun join(l: List<Plan>) = l.joinToString(";") { it.code() }
    }
}

class AppContainer(context: Context) {
    val app: Context = context.applicationContext
    val db = Db.create(app)
    val dao = db.dao()
    val settings = SettingsStore(app)
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val news = MutableSharedFlow<String>(extraBufferCapacity = 8)
    private val lock = Mutex()
    val photos: File get() = File(app.filesDir, "photos").apply { mkdirs() }

    fun write(block: suspend AppContainer.() -> Unit) { scope.launch { block() } }
    fun say(s: String) { news.tryEmit(s) }

    suspend fun loadOwn() { Catalog.own = dao.ownExList().filter { !it.archived }.map { it.toEx() } }

    // ---------- the workout ----------
    suspend fun start(routine: Routine? = null, at: Long = System.currentTimeMillis()): Long {
        dao.liveNow()?.let { return it.id }
        val id = dao.insert(Workout(start = at, title = routine?.name.orEmpty(), routineId = routine?.id ?: 0, place = placeFor(routine?.id ?: 0, "")))
        if (routine != null) {
            val last = lastSets()
            val sets = Plan.parse(routine.items).flatMapIndexed { b, p ->
                val prev = last[p.exId].orEmpty().filter { !it.warmup }
                if (prev.any { it.side != 0 } || prev.isEmpty() && p.exId in ONE_SIDED) {
                    // done left and right last time: each planned set is a pair again
                    val l = prev.filter { it.side != 2 }; val r = prev.filter { it.side == 2 }
                    (0 until p.sets).flatMap { i -> listOf(1 to (l.getOrNull(i) ?: l.lastOrNull()), 2 to (r.getOrNull(i) ?: r.lastOrNull() ?: l.lastOrNull())).mapIndexed { k, (side, pv) ->
                        WSet(workoutId = id, exId = p.exId, block = b, idx = i * 2 + k, weight = if (p.kg(i) > 0) p.kg(i) else pv?.weight ?: p.weight, reps = pv?.reps ?: p.reps, secs = pv?.secs ?: p.secs, meters = pv?.meters ?: 0.0, side = side, superset = p.sup) } }
                } else (0 until p.sets).map { i -> val pv = prev.getOrNull(i) ?: prev.lastOrNull()
                    WSet(workoutId = id, exId = p.exId, block = b, idx = i, weight = if (p.kg(i) > 0) p.kg(i) else pv?.weight ?: p.weight, reps = pv?.reps ?: p.reps, secs = pv?.secs ?: p.secs, meters = pv?.meters ?: 0.0, superset = p.sup) }
            }
            dao.insertSets(sets)
        }
        return id
    }

    /** A group class: a workout with one timed «set» of [exId], filled in when it ends (#10). */
    suspend fun startClass(exId: String, title: String, at: Long = System.currentTimeMillis()): Long {
        dao.liveNow()?.let { return it.id }
        val id = dao.insert(Workout(start = at, title = title.trim(), classOf = exId, place = placeFor(0, exId)))
        dao.insertSets(listOf(WSet(workoutId = id, exId = exId, block = 0, idx = 0)))
        return id
    }

    /**
     * Something already done, logged in one go (#22): [mins] of [exId] that ended just now, as a finished workout
     * with one timed set – no live screen, no ticking. Returns the workout and what it brought, or null.
     */
    suspend fun logDone(exId: String, mins: Int, place: String, end: Long = System.currentTimeMillis()): Pair<Long, Outcome>? {
        if (dao.liveNow() != null) return null
        val secs = mins.coerceIn(1, 720) * 60
        val id = dao.insert(Workout(start = end - secs * 1000L, manual = true, place = place))
        dao.insertSets(listOf(WSet(workoutId = id, exId = exId, block = 0, idx = 0, secs = secs, done = true, doneAt = end)))
        return finish(id, Catalog.of(exId).name, "", 0, end, place)?.let { id to it }
    }

    /** Where a new workout probably is (#13): where this routine or class was last time, else where the last workout was. */
    private suspend fun placeFor(routineId: Long, classOf: String): String {
        val done = dao.workoutList().filter { it.end > 0 && Place.of(it.place) != null }   // newest first
        return (done.firstOrNull { (routineId != 0L && it.routineId == routineId) || (classOf.isNotEmpty() && it.classOf == classOf) } ?: done.firstOrNull())?.place.orEmpty()
    }

    /** Writes how a class went into its timed set and the workout, before [finish]. */
    suspend fun closeClass(workoutId: Long, hard: Int, muscles: List<app.pumpling.domain.Muscle>, end: Long) {
        val w = dao.workout(workoutId) ?: return
        val secs = ((end - w.start) / 1000).toInt().coerceAtLeast(60)
        dao.setsOfNow(workoutId).firstOrNull { it.exId == w.classOf && it.block == 0 }?.let { s ->
            dao.update(s.copy(secs = secs, rpe = hard, done = true, doneAt = end)) }
        dao.update(w.copy(muscles = muscles.joinToString(",") { it.id }))
    }

    /** Sets of the last finished workout that had each exercise, to show as the ghost and fill new sets. */
    suspend fun lastSets(): Map<String, List<WSet>> {
        val ws = dao.workoutList().filter { it.end > 0 }.sortedByDescending { it.start }
        val sets = dao.setList().filter { it.done }.groupBy { it.workoutId }
        val out = HashMap<String, List<WSet>>()
        for (w in ws) for ((ex, l) in sets[w.id].orEmpty().groupBy { it.exId }) if (ex !in out) out[ex] = l.sortedBy { it.idx }
        return out
    }

    /** A new exercise at the end of the workout, or at [at] (a block already free) in superset group [superset]. */
    suspend fun addExercise(workoutId: Long, exId: String, at: Int? = null, superset: Int = 0) {
        val cur = dao.setsOfNow(workoutId); val block = at ?: ((cur.maxOfOrNull { it.block } ?: -1) + 1)
        val prev = lastSets()[exId].orEmpty().filter { !it.warmup }
        val ex = Catalog.of(exId)
        val n = if (prev.isNotEmpty()) prev.size.coerceAtMost(if (prev.any { it.side != 0 }) 12 else 6) else if (ex.kind.timed && ex.kind != Kind.HOLD) 1 else 3
        // never done yet and one-sided: left and right from the start (#43)
        if (prev.isEmpty() && exId in ONE_SIDED) {
            dao.insertSets((0 until n * 2).map { i -> WSet(workoutId = workoutId, exId = exId, block = block, idx = i, side = 1 + i % 2, superset = superset) })
            return
        }
        dao.insertSets((0 until n).map { i -> val p = prev.getOrNull(i)
            WSet(workoutId = workoutId, exId = exId, block = block, idx = i, weight = p?.weight ?: 0.0, reps = p?.reps ?: 0, secs = p?.secs ?: 0, meters = p?.meters ?: 0.0, side = p?.side ?: 0, superset = superset) })
    }

    /**
     * Another exercise in place of [block] (#28). Editing a finished workout, its sets just change exercise.
     * Live, the sets done stay with the old one and the new one comes right after it, filled from its last time;
     * with nothing done yet, the new one takes the block's place. A superset stays one.
     */
    suspend fun replaceExercise(workoutId: Long, block: Int, exId: String, edit: Boolean = false) {
        val all = dao.setsOfNow(workoutId); val l = all.filter { it.block == block }; if (l.isEmpty() || l.first().exId == exId) return
        if (edit) { dao.updateSets(l.map { it.copy(exId = exId, pr = "") }); return }
        val sup = l.first().superset
        l.filter { !it.done }.forEach { dao.deleteSet(it.id) }
        if (l.none { it.done }) { addExercise(workoutId, exId, block, sup); return }
        dao.updateSets(all.filter { it.block > block }.map { it.copy(block = it.block + 1) })
        addExercise(workoutId, exId, block + 1, sup)
    }

    /** A new set at the end of [block]; in a block done left and right, a new pair. */
    suspend fun addSet(workoutId: Long, block: Int, warmup: Boolean = false) {
        val l = dao.setsOfNow(workoutId).filter { it.block == block }.sortedBy { it.idx }; val last = l.lastOrNull() ?: return
        val idx = l.maxOf { it.idx } + 1
        fun fresh(from: WSet, i: Int, side: Int) = from.copy(id = 0, idx = i, done = false, doneAt = 0, pr = "", warmup = warmup, rpe = 0, side = side)
        if (l.any { it.side != 0 } && !warmup) {
            val left = l.lastOrNull { it.side != 2 && !it.warmup } ?: last; val right = l.lastOrNull { it.side == 2 && !it.warmup } ?: left
            dao.insertSets(listOf(fresh(left, idx, 1), fresh(right, idx + 1, 2)))
        } else dao.insert(fresh(last, idx, 0))
    }

    /**
     * Splits [block] into left and right sets – each set becomes a pair – or, with [on] false,
     * joins the pairs back keeping the left set of each.
     */
    suspend fun split(workoutId: Long, block: Int, on: Boolean) {
        val l = dao.setsOfNow(workoutId).filter { it.block == block }.sortedBy { it.idx }
        if (on) {
            var i = 0; val upd = ArrayList<WSet>(); val add = ArrayList<WSet>()
            for (x in l) {
                if (x.side != 0 || x.warmup) { upd += x.copy(idx = i++); continue }
                upd += x.copy(idx = i++, side = 1)
                add += x.copy(id = 0, idx = i++, side = 2, done = false, doneAt = 0, pr = "", rpe = 0)
            }
            dao.updateSets(upd); dao.insertSets(add)
        } else {
            l.filter { it.side == 2 }.forEach { dao.deleteSet(it.id) }
            dao.updateSets(l.filter { it.side != 2 }.mapIndexed { i, x -> x.copy(idx = i, side = 0) })
        }
    }

    private class Finished(val w: Workout, val sets: List<WSet>, val out: Outcome, val week: Long, val questIds: List<String>, val doneBefore: Set<String>)

    suspend fun finish(workoutId: Long, title: String, note: String, feel: Int, end: Long = System.currentTimeMillis(), place: String = "", kcal: Int = 0): Outcome? = lock.withLock {
        val s = settings.now()
        // Everything in the database changes together or not at all: pets fed without the workout closed would be fed again.
        val f = db.withTransaction {
            val w = dao.workout(workoutId) ?: return@withTransaction null
            if (w.end > 0) return@withTransaction null
            val mine = dao.setsOfNow(workoutId)
            // sets never ticked are dropped; an empty workout is thrown away
            mine.filter { !it.done }.forEach { dao.deleteSet(it.id) }
            val done = mine.filter { it.done }
            if (done.isEmpty()) { dao.deleteWorkout(workoutId); return@withTransaction null }
            val all = dao.workoutList().filter { it.end > 0 && it.id != workoutId }
            val before = all.filter { it.start < w.start }
            val beforeIds = before.map { it.id }.toSet()
            val allSets = dao.setList()
            val beforeSets = allSets.filter { it.workoutId in beforeIds && it.done }
            val marks = Records.mark(Records.bests(beforeSets), done)
            val marked = done.map { it.copy(pr = marks[it.id]?.joinToString(",") { r -> r.id }.orEmpty()) }
            dao.updateSets(marked)
            val pets = dao.petList()
            val (out0, fed) = Engine.feed(w.copy(place = place.trim()), marked, before, beforeSets, pets, s)
            dao.updatePets(fed)
            val leader = Engine.team(fed).firstOrNull()?.species.orEmpty()
            val finished = w.copy(end = maxOf(end, w.start + 60_000), title = title.trim(), note = note.trim(), feel = feel, place = place.trim(), kcal = kcal,
                food = out0.food, prs = out0.records.map { it.first.exId to it.second }.distinct().size, leader = leader)
            // eggs found
            val tally = Tally(all + finished, allSets.filter { it.workoutId != workoutId && it.workoutId in (all.map { it.id }.toSet()) } + marked, s)
            val eggs = Engine.finds(tally, fed.map { it.species }.toSet())
            val freeSlots = (0..2).filter { sl -> fed.none { it.slot == sl } }.toMutableList()
            for (e in eggs) dao.insert(newPet(e, freeSlots.removeFirstOrNull() ?: -1).copy(found = dayOf(finished.start)))   // the day of that workout
            // quests
            val week = weekStart(today())
            val wk = weekData(week, all + finished, allSets.filter { it.workoutId != workoutId } + marked)
            val questIds = if (s.questWeek == week) s.quests else Quests.deal(week)
            val doneBefore = if (s.questWeek == week) s.questsDone else emptySet()
            val newQuests = questIds.mapNotNull { Quests.byId[it] }.filter { it.id !in doneBefore && it.progress(wk) >= it.need }
            // achievements this workout reached
            val ach = Achievements.fresh(AchData(tally, dao.petList(), s, dao.bodyList().size), s.achieved)
            val plates = out0.plates + newQuests.sumOf { it.plates } + ach.sumOf { Achievements.plates(it.second) }
            val saved = finished.copy(plates = plates)
            dao.update(saved)
            // weights set beforehand were for this workout: from now on last time's – this one's – fill the routine again (#18).
            // An exercise skipped today keeps them for the next time.
            if (w.routineId != 0L) dao.routineList().firstOrNull { it.id == w.routineId }?.let { r ->
                val did = marked.map { it.exId }.toSet(); val ps = Plan.parse(r.items)
                if (ps.any { it.planned && it.exId in did }) dao.update(r.copy(items = Plan.join(ps.map { if (it.exId in did) it.copy(kgs = emptyList()) else it }))) }
            Finished(saved, marked, out0.copy(plates = plates, eggs = eggs, quests = newQuests, achievements = ach), week, questIds, doneBefore)
        } ?: return null
        val out = f.out
        settings.update { it.copy(plates = it.plates + out.plates, questWeek = f.week, quests = f.questIds, questsDone = f.doneBefore + out.quests.map { q -> q.id },
            achieved = it.achieved + out.achievements.map { (a, l) -> Achievements.key(a, l) },
            inbox = it.inbox + out.eggs.map { e -> "egg:$e" } + out.hatched.map { p -> "hatch:${p.id}" }) }
        if (s.health) scope.launch(Dispatchers.IO) { Health.write(app, listOf(f.w to f.sets)) }
        return out
    }

    /**
     * Marks the records again in every finished workout from [from] on, after a past workout was
     * changed: a record there may have moved, and later sets may now break it or not.
     */
    suspend fun remark(from: Long) {
        val ws = dao.workoutList().filter { it.end > 0 }.sortedBy { it.start }
        val sets = dao.setList().filter { it.done }.groupBy { it.workoutId }
        val bests = HashMap<String, Best>()
        for (w in ws) {
            var mine = sets[w.id].orEmpty()
            if (w.start >= from) {
                val marks = Records.mark(bests, mine)
                val marked = mine.map { it.copy(pr = marks[it.id]?.joinToString(",") { r -> r.id }.orEmpty()) }
                val changed = marked.filterIndexed { i, x -> x.pr != mine[i].pr }
                if (changed.isNotEmpty()) dao.updateSets(changed)
                val prs = marked.flatMap { x -> x.pr.split(',').mapNotNull { Rec.of(it) }.map { x.exId to it } }.distinct().size
                if (prs != w.prs) dao.update(w.copy(prs = prs))
                mine = marked
            }
            for (x in mine) if (!x.warmup) bests.getOrPut(x.exId) { Best() }.add(Catalog.of(x.exId), x)
        }
    }

    /**
     * Ends the editing of a finished workout: unticked sets go, the details are saved and records are
     * marked again. What the pets ate stays as it was. Returns false when no set is left and the workout is deleted.
     */
    suspend fun saveEdit(workoutId: Long, title: String, note: String, feel: Int, start: Long, end: Long, place: String? = null, kcal: Int? = null): Boolean = lock.withLock {
        val kept = db.withTransaction {
            val w = dao.workout(workoutId) ?: return@withTransaction null
            val mine = dao.setsOfNow(workoutId)
            mine.filter { !it.done }.forEach { dao.deleteSet(it.id) }
            if (mine.none { it.done }) { dao.deleteWorkout(workoutId); remark(w.start); return@withTransaction null }
            val now = w.copy(title = title.trim(), note = note.trim(), feel = feel, place = place?.trim() ?: w.place, kcal = kcal ?: w.kcal, start = start, end = maxOf(end, start + 60_000))
            dao.update(now)
            remark(minOf(w.start, start))
            now
        }
        if (settings.now().health) scope.launch(Dispatchers.IO) {
            if (kept == null) Health.delete(app, workoutId) else Health.write(app, listOf(kept to dao.setsOfNow(workoutId))) }
        return kept != null
    }

    /** Deletes a finished workout with its sets; records after it are marked again. What the pets ate stays. */
    suspend fun deleteWorkout(workoutId: Long) = lock.withLock {
        db.withTransaction {
            val w = dao.workout(workoutId) ?: return@withTransaction
            dao.deleteSetsOf(workoutId); dao.deleteWorkout(workoutId)
            if (w.end > 0) remark(w.start)
        }
        if (settings.now().health) scope.launch(Dispatchers.IO) { Health.delete(app, workoutId) }
    }

    /** Ties exercise [block] to the next one as a superset, or cuts them apart. */
    suspend fun link(workoutId: Long, block: Int, on: Boolean) = db.withTransaction {
        val all = dao.setsOfNow(workoutId); val order = all.map { it.block }.distinct().sorted()
        val now = Supersets.link(order.map { b -> all.first { it.block == b }.superset }, order.indexOf(block), on)
        dao.updateSets(all.mapNotNull { x -> val g = now[order.indexOf(x.block)]; if (g != x.superset) x.copy(superset = g) else null })
    }

    /** Starts [w] over: the same exercises in the same supersets, sets and weights as last time. */
    /** Workout [workoutId] to do again on [day] (#31); plans for days gone by are dropped on the way. */
    suspend fun plan(workoutId: Long, day: Long) = settings.update { s ->
        s.copy(planned = (s.plans(today()).filter { it != day to workoutId } + (day to workoutId)).sortedBy { it.first }.map { "${it.first}:${it.second}" }) }
    suspend fun unplan(day: Long, workoutId: Long) = settings.update { s -> s.copy(planned = s.planned - "$day:$workoutId") }

    suspend fun again(w: Workout): Long {
        val nid = start(null)
        dao.workout(nid)?.let { dao.update(it.copy(title = w.title)) }
        val old = dao.setsOfNow(w.id)
        old.map { it.exId }.distinct().forEach { addExercise(nid, it) }
        val sup = old.groupBy { it.exId }.mapValues { it.value.first().superset }
        dao.updateSets(dao.setsOfNow(nid).filter { (sup[it.exId] ?: 0) > 0 }.map { it.copy(superset = sup.getValue(it.exId)) })
        return nid
    }

    suspend fun weekData(monday: Long, ws: List<Workout>? = null, ss: List<WSet>? = null): Week {
        val workouts = (ws ?: dao.workoutList()).filter { it.end > 0 }
        val sets = ss ?: dao.setList()
        val inWeek = workouts.filter { dayOf(it.start) >= monday }.map { it.id }.toSet()
        val beforeIds = workouts.filter { dayOf(it.start) < monday }.map { it.id }.toSet()
        return Week(workouts.filter { it.id in inWeek }, sets.filter { it.workoutId in inWeek }, sets.filter { it.workoutId in beforeIds && it.done }, dao.bodyList(), monday, settings.now().bodyweight)
    }

    /** Daily housekeeping: digest past days, deal this week's quests. */
    suspend fun tick() = lock.withLock {
        val s = settings.now(); val t = today()
        val days = dao.workoutList().filter { it.end > 0 }.map { dayOf(it.start) }.toSet()
        val from = if (s.digested == 0L) t - 1 else s.digested
        if (from < t - 1) {
            val (pets, news) = Engine.digest(dao.petList(), from, t, days, s)
            dao.updatePets(pets)
            settings.update { it.copy(digested = t - 1, inbox = it.inbox + news) }
        } else if (s.digested == 0L) settings.update { it.copy(digested = t - 1) }
        val week = weekStart(t)
        if (settings.now().questWeek != week) settings.update { it.copy(questWeek = week, quests = Quests.deal(week), questsDone = emptySet()) }
        // Quests already met by this week's finished workouts but not paid (a rule changed in an update, #9): pay now.
        val now = settings.now()
        val wk = weekData(week)
        val met = now.quests.mapNotNull { Quests.byId[it] }.filter { it.id !in now.questsDone && it.progress(wk) >= it.need }
        if (met.isNotEmpty()) settings.update { it.copy(plates = it.plates + met.sumOf { q -> q.plates }, questsDone = it.questsDone + met.map { q -> q.id }) }
        // Achievements reached outside a workout – a pet grew up, a thing was bought, the app was updated – are paid here.
        val cur = settings.now()
        val done = dao.workoutList().filter { it.end > 0 }; val ids = done.map { it.id }.toSet()
        val ach = Achievements.fresh(AchData(Tally(done, dao.setList().filter { it.workoutId in ids }, cur), dao.petList(), cur, dao.bodyList().size), cur.achieved)
        if (ach.isNotEmpty()) {
            val plates = ach.sumOf { Achievements.plates(it.second) }
            settings.update { it.copy(plates = it.plates + plates, achieved = it.achieved + ach.map { (a, l) -> Achievements.key(a, l) }) }
            say(if (ach.size == 1) tr("Достижение «${ach[0].first.label}»: +$plates блинов", "Achievement «${ach[0].first.label}»: +$plates plates")
                else tr("Новых достижений: ${ach.size}, +$plates блинов", "${ach.size} new achievements, +$plates plates"))
        }
    }

    /** After a backup was read back: everything kept in memory follows the new data. */
    suspend fun restored() {
        loadOwn(); val s = settings.now(); Units.lb = s.lb
        Rest.stop(app); Remind.schedule(app, s)
        tick()
    }

    fun newPet(species: String, slot: Int, hatched: Long = 0, nature: Nature? = null): Pet {
        val sp = Pets.of(species); val names = if (Lang.ru) sp.names else sp.namesEn
        return Pet(species = species, name = names.random(), nature = (nature ?: Nature.entries.random()).id, found = today(), hatched = hatched,
            slot = slot, shiny = Random.nextInt(16) == 0)
    }

    suspend fun setSlot(p: Pet, slot: Int) {
        val pets = dao.petList()
        val other = pets.firstOrNull { it.slot == slot && it.id != p.id }
        if (other != null) dao.update(other.copy(slot = p.slot))
        dao.update(p.copy(slot = slot))
    }

    /** Buys a thing and puts it out in [place] – in the gym if it has no spot there (#52). */
    suspend fun buy(id: String, place: Place = Place.GYM): Boolean {
        val it = Shop.byId[id] ?: return false; val s = settings.now()
        if (s.plates < it.price || id in s.items) return false
        val at = if (Rooms.fits(id, place)) place else Place.GYM
        settings.update { st -> st.copy(plates = st.plates - it.price, items = st.items + id).withThing(id, Place.GYM, at == Place.GYM).withThing(id, at, true) }
        return true
    }

    /** Buys another look for a place (#30) and puts it up straight away. */
    suspend fun buyBackdrop(id: String): Boolean {
        val b = Backdrops.byId[id] ?: return false; val s = settings.now()
        if (s.plates < b.price || id in s.backdrops) return false
        settings.update { st -> st.copy(plates = st.plates - b.price, backdrops = st.backdrops + id) }
        useBackdrop(b.place, id)
        return true
    }

    /** Puts up a bought look for [place], or its own one with [id] empty. */
    suspend fun useBackdrop(place: Place, id: String) = settings.update { st ->
        st.copy(backdrop = st.backdrop.filter { Backdrops.byId[it]?.place != place } + listOfNotNull(id.takeIf { it in st.backdrops }))
    }

    suspend fun saveOwn(e: OwnEx): String {
        val id = if (e.id == 0L) dao.insert(e) else { dao.update(e); e.id }
        loadOwn(); return "u$id"
    }

    /** Fetches the weather for the window when it is older than half an hour; guesses the town from the time zone once. */
    suspend fun refreshOutside(force: Boolean = false) = kotlinx.coroutines.withContext(Dispatchers.IO) { runCatching {
        var s = settings.now()
        if (!s.weather) return@runCatching   // the window shows only the time of day; nothing goes online
        if (s.lat.isNaN() && !s.guessed) {
            val t = OutsideSource.guess(Lang.ru)
            settings.update { it.copy(guessed = true, town = t?.name ?: it.town, lat = t?.lat ?: it.lat, lon = t?.lon ?: it.lon) }
            s = settings.now()
        }
        if (s.lat.isNaN()) return@runCatching
        val old = Outside.of(s.outside)
        if (!force && old != null && System.currentTimeMillis() - old.at < 30 * 60_000L) return@runCatching
        val o = OutsideSource.fetch(s.lat, s.lon)
        settings.update { it.copy(outside = o.json()) }
    } }

    suspend fun addBody(b: Body) { val old = dao.bodyList().firstOrNull { it.day == b.day }
        if (old != null) dao.update(b.copy(id = old.id, photo = b.photo.ifEmpty { old.photo })) else dao.insert(b)
        if (b.weight > 0) settings.update { it.copy(bodyweight = b.weight) } }
}

fun OwnEx.toEx() = Ex("u$id", name, name, Kind.of(kind.firstOrNull() ?: 'W'), primary.split(',').mapNotNull { Muscle.of(it) },
    secondary.split(',').mapNotNull { Muscle.of(it) }, if (equip.startsWith(OWN_GEAR)) Equip.OTHER else Equip.of(equip), Cat.of(cat), own = true,
    gear = if (equip.startsWith(OWN_GEAR)) equip.removePrefix(OWN_GEAR) else "")

/** OwnEx.equip of the user's own equipment: «own:Тренажёр Смита». */
const val OWN_GEAR = "own:"

class PumplingApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        Lang.ru = resources.configuration.locales[0].language == "ru"
        container = AppContainer(this)
        app.pumpling.work.Rest.restore(this)
        container.scope.launch(Dispatchers.Default) { Catalog.builtin(this@PumplingApp); container.loadOwn()
            val s = container.settings.now(); Units.lb = s.lb
            app.pumpling.work.Remind.schedule(this@PumplingApp, s) }
    }
}

val Context.container: AppContainer get() = (applicationContext as PumplingApp).container


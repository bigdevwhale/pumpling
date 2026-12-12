package app.pumpling.domain

import app.pumpling.data.Body
import app.pumpling.data.WSet
import app.pumpling.data.Workout

/** A small task for the week, paid in plates. [progress] gives done/needed over this week's data. */
class Quest(val id: String, val ru: String, val en: String, val plates: Int, val need: Double, val progress: (Week) -> Double) {
    val label get() = tr(ru, en)
}

/** This week's workouts and sets, and everything done before it. [savedWeight] is the settings' body weight (0 if unset). */
class Week(val workouts: List<Workout>, val sets: List<WSet>, val beforeSets: List<WSet>, val bodies: List<Body>, val start: Long, savedWeight: Double = 0.0) {
    val work = sets.filter { it.done && !it.warmup }
    /** Body weight as the journal takes it: the latest weigh-in, else the settings, else 70 kg. */
    val bw: Double = bodies.firstOrNull { it.weight > 0 }?.weight ?: savedWeight.takeIf { it > 0 } ?: 70.0
    /** Kilograms lifted, counted exactly like «поднято» in the journal (own-weight exercises too) (#9). */
    val tonnage: Double get() = work.sumOf { Tonnage.of(it, bw) }
    fun catSets(c: Cat) = work.count { Catalog.of(it.exId).cat == c }.toDouble()
}

/**
 * Kilograms moved in a set: weight × reps; with your own weight, 70% of it plus what's added (or minus the assist).
 * The weight of a dumbbell exercise is one dumbbell's: done with two, both count (#34). Stretching in motion lifts nothing (#35).
 */
object Tonnage {
    /** Dumbbell exercises done with one dumbbell: its weight counts once. */
    val ONE_DB = setOf("db_row", "pullover", "oh_ext", "concentration_curl", "tri_kickback", "single_leg_rdl", "db_snatch")
    /** Is [ex] done with a dumbbell in each hand, so the weight written is one of two? */
    fun pair(ex: Ex) = ex.kind == Kind.WEIGHT && ex.equip == Equip.DB && ex.id !in ONE_DB
    /** How many times the weight of set [x] is lifted at once: twice for a pair of dumbbells, once for a left or a right set. */
    fun hands(ex: Ex, x: WSet) = if (pair(ex) && x.side == 0) 2 else 1
    fun of(x: WSet, bw: Double): Double { val ex = Catalog.of(x.exId)
        return when (ex.kind) {
            Kind.WEIGHT -> x.weight * x.reps * hands(ex, x)
            Kind.BODY -> if (ex.cat == Cat.FLEX) 0.0 else (bw * .7 + x.weight) * x.reps
            Kind.ASSIST -> kotlin.math.max(0.0, bw * .7 - x.weight) * x.reps
            else -> 0.0
        } }
}

object Quests {
    val all = listOf(
        Quest("new", "Попробовать новое упражнение", "Try a new exercise", 20, 1.0) { w ->
            val old = w.beforeSets.map { it.exId }.toSet(); w.work.map { it.exId }.distinct().count { it !in old }.toDouble() },
        Quest("pr", "Поставить рекорд", "Set a record", 25, 1.0) { w -> w.work.count { it.pr.isNotEmpty() }.toDouble() },
        Quest("cardio20", "20 минут кардио за раз", "20 minutes of cardio in one go", 20, 1.0) { w ->
            if (w.work.any { Catalog.of(it.exId).kind == Kind.CARDIO && it.secs >= 1200 }) 1.0 else 0.0 },
        Quest("legs", "10 подходов на ноги", "10 sets for legs", 20, 10.0) { w -> w.catSets(Cat.LEGS) },
        Quest("pull", "10 подходов тяг", "10 pulling sets", 20, 10.0) { w -> w.catSets(Cat.PULL) },
        Quest("push", "10 подходов жимов", "10 pressing sets", 20, 10.0) { w -> w.catSets(Cat.PUSH) },
        Quest("core", "6 подходов на кор", "6 core sets", 20, 6.0) { w -> w.catSets(Cat.CORE) },
        Quest("flex", "15 минут растяжки", "15 minutes of stretching", 20, 15.0) { w ->
            w.work.filter { Catalog.of(it.exId).cat == Cat.FLEX }.sumOf { it.secs } / 60.0 },
        Quest("early", "Тренировка до 9 утра", "A workout before 9 am", 20, 1.0) { w -> w.workouts.count { hourOf(it.start) < 9 }.toDouble() },
        Quest("rpe", "Отметить RPE в 10 подходах", "Note RPE on 10 sets", 15, 10.0) { w -> w.work.count { it.rpe > 0 }.toDouble() },
        Quest("long", "Тренировка дольше часа", "A workout over an hour", 20, 1.0) { w -> w.workouts.count { it.end - it.start >= 3600_000 }.toDouble() },
        Quest("volume", "Поднять 5 тонн за неделю", "Lift 5 tonnes this week", 25, 5000.0) { w -> w.tonnage },
        Quest("weigh", "Взвеситься", "Weigh in", 10, 1.0) { w -> w.bodies.count { it.day >= w.start && it.weight > 0 }.toDouble() },
        Quest("routine", "Тренировка по программе", "A workout from a routine", 15, 1.0) { w -> w.workouts.count { it.routineId > 0 }.toDouble() },
        Quest("variety", "Три семейства упражнений за одну тренировку", "Three exercise families in one workout", 20, 1.0) { w ->
            if (w.work.groupBy { it.workoutId }.values.any { l -> l.map { Catalog.of(it.exId).cat }.toSet().size >= 3 }) 1.0 else 0.0 },
        Quest("holds", "3 минуты планки за неделю", "3 minutes of planks this week", 20, 180.0) { w ->
            w.work.filter { Catalog.of(it.exId).kind == Kind.HOLD }.sumOf { it.secs }.toDouble() },
        Quest("three", "Три тренировки за неделю", "Three workouts this week", 25, 3.0) { w -> w.workouts.size.toDouble() },
        Quest("five", "5 разных упражнений за одну тренировку", "5 different exercises in one workout", 20, 5.0) { w ->
            (w.work.groupBy { it.workoutId }.values.maxOfOrNull { l -> l.map { it.exId }.distinct().size } ?: 0).toDouble() },
        Quest("pr2", "Рекорды в двух упражнениях", "Records in two exercises", 35, 2.0) { w -> w.work.filter { it.pr.isNotEmpty() }.map { it.exId }.distinct().size.toDouble() },
        Quest("cardio60", "Час кардио за неделю", "An hour of cardio this week", 25, 60.0) { w ->
            w.work.filter { Catalog.of(it.exId).kind == Kind.CARDIO }.sumOf { it.secs } / 60.0 },
        Quest("km10", "10 километров за неделю", "10 kilometres this week", 30, 10.0) { w -> w.work.sumOf { it.meters } / 1000 },
        Quest("superset", "Сделать суперсет", "Do a superset", 15, 1.0) { w -> if (w.work.any { it.superset > 0 }) 1.0 else 0.0 },
        Quest("class", "Сходить на групповое занятие", "Go to a group class", 15, 1.0) { w -> w.workouts.count { it.classOf.isNotEmpty() || it.place == Place.GROUP.code }.toDouble() },   // «Группа» as the place counts too (#41)
        Quest("sets40", "40 рабочих подходов за неделю", "40 working sets this week", 25, 40.0) { w -> w.work.count { it.side != 2 }.toDouble() },
        Quest("pullups", "30 подтягиваний за неделю", "30 pull-ups this week", 20, 30.0) { w -> w.work.filter { it.exId in Tally.PULLUPS }.sumOf { it.reps }.toDouble() },
        Quest("weekend", "Тренировка в выходной", "A workout at the weekend", 15, 1.0) { w ->
            w.workouts.count { java.time.LocalDate.ofEpochDay(dayOf(it.start)).dayOfWeek.value >= 6 }.toDouble() },
        Quest("bal", "Упражнение на баланс", "A balance exercise", 15, 1.0) { w -> w.catSets(Cat.BAL) },
        Quest("jump", "5 подходов прыжков или ударов", "5 sets of jumps or strikes", 20, 5.0) { w -> w.catSets(Cat.JUMP) },
    )
    val byId = all.associateBy { it.id }

    /** Three quests for the week starting [monday], the same for everyone on that week. */
    fun deal(monday: Long): List<String> {
        val r = Rand(hash("week$monday"))
        return all.map { it.id }.sortedBy { r.next() }.take(3)
    }
}

/** Something to buy for the gym with plates. [x],[y] place it in the room (0..1 of the scene); [w] its width. */
class Item(val id: String, val ru: String, val en: String, val price: Int, val cell: Int, val x: Float, val y: Float, val w: Float, val wall: Boolean = false) {
    val name get() = tr(ru, en)
}

object Shop {
    // cell = place on art/sheets/items.png (4×4). Floor things stand on y (their bottom), wall things hang with y their centre.
    val all = listOf(
        Item("mat", "Коврик и ролл", "Mat and roller", 40, 11, 0.62f, 0.75f, 0.1f),
        Item("plant", "Монстера", "Monstera", 60, 4, 0.05f, 0.83f, 0.1f),
        Item("poster", "Постер с горой", "Mountain poster", 60, 5, 0.24f, 0.4f, 0.13f, wall = true),
        Item("boombox", "Магнитофон", "Boombox", 80, 6, 0.53f, 0.7f, 0.09f),
        Item("lights", "Гирлянда", "Fairy lights", 80, 7, 0.5f, 0.12f, 0.42f, wall = true),
        Item("fan", "Вентилятор", "Fan", 90, 13, 0.29f, 0.74f, 0.08f),
        Item("cooler", "Кулер с водой", "Water cooler", 110, 12, 0.75f, 0.74f, 0.075f),
        Item("bench", "Скамья с гантелями", "Bench and dumbbells", 140, 15, 0.7f, 0.81f, 0.16f),
        Item("kettle", "Стойка с гирями", "Kettlebell rack", 150, 10, 0.4f, 0.78f, 0.12f),
        Item("mirror", "Зеркало", "Mirror", 160, 9, 0.09f, 0.47f, 0.09f, wall = true),
        Item("neon", "Неоновое сердце", "Neon heart", 180, 14, 0.64f, 0.42f, 0.09f, wall = true),
        Item("trophies", "Полка с кубками", "Trophy shelf", 220, 8, 0.8f, 0.33f, 0.13f, wall = true),
        Item("bag", "Боксёрский мешок", "Punching bag", 240, 3, 0.955f, 0.42f, 0.07f, wall = true),
        Item("rower", "Гребной тренажёр", "Rowing machine", 300, 2, 0.31f, 0.83f, 0.2f),
        Item("treadmill", "Беговая дорожка", "Treadmill", 360, 1, 0.88f, 0.81f, 0.2f),
        Item("rack", "Силовая рама", "Squat rack", 420, 0, 0.17f, 0.79f, 0.19f),
    )
    val byId = all.associateBy { it.id }
}

/** Another look for a place (#30), bought with plates: [id] is its picture, scene_<id>. */
class Backdrop(val id: String, val place: Place, private val ru: String, private val en: String, val price: Int) {
    val name get() = tr(ru, en)
}

object Backdrops {
    val all = listOf(
        Backdrop("loft", Place.GYM, "Лофт", "Loft", 260),
        Backdrop("chalet", Place.GYM, "Шале в горах", "Mountain chalet", 340),
        Backdrop("attic", Place.HOME, "Мансарда", "Attic", 220),
        Backdrop("scandi", Place.HOME, "Светлая гостиная", "Bright living room", 260),
        Backdrop("stadium", Place.STREET, "Стадион", "Stadium", 300),
        Backdrop("beach", Place.STREET, "Пляж", "Beach", 340),
    )
    val byId = all.associateBy { it.id }
    /** The backdrop chosen for [place], if one was bought and chosen. */
    fun of(chosen: List<String>, place: Place): Backdrop? = chosen.firstNotNullOfOrNull { c -> byId[c]?.takeIf { it.place == place } }
}

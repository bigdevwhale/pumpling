package app.pumpling.domain

import android.content.Context

/** How an exercise is written down. */
enum class Kind(val code: Char) {
    WEIGHT('W'),   // weight × reps
    BODY('B'),     // own weight, reps; a belt or vest adds weight
    ASSIST('A'),   // a machine helps: the weight is taken off
    HOLD('T'),     // seconds (plus weight for a farmer's walk)
    CARDIO('C'),   // minutes and kilometres
    MINUTES('M');  // just minutes: yoga, a match, a class
    val name1: String get() = when (this) {
        WEIGHT -> tr("Вес × повторы", "Weight × reps"); BODY -> tr("Свой вес, повторы", "Bodyweight reps"); ASSIST -> tr("С помощью (гравитрон)", "Assisted")
        HOLD -> tr("Удержание, время", "Hold, time"); CARDIO -> tr("Кардио: время и дистанция", "Cardio: time and distance"); MINUTES -> tr("Только минуты", "Minutes only")
    }
    val timed get() = this == HOLD || this == CARDIO || this == MINUTES
    /**
     * How a set of this kind is written, with an example. The example names [ex] when given,
     * so a mountain climber's card doesn't talk about pull-ups.
     */
    fun help(ex: Ex? = null): String {
        val n = ex?.name?.let { "«$it»" }
        return when (this) {
            WEIGHT -> if (ex != null && Tonnage.pair(ex)) tr("Пишете вес одной гантели и сколько раз подняли: $n 12 кг × 10. В «поднято» посчитаются обе гантели. Если делаете по одной руке – разделите подходы на левую и правую в меню «⋯».",
                    "Write one dumbbell's weight and how many times you lifted it: $n 12 kg × 10. «Lifted» counts both dumbbells. One arm at a time? Split the sets into left and right in the «⋯» menu.")
                else tr("Пишете вес снаряда и сколько раз подняли: ${n ?: "жим"} 60 кг × 8. Для штанги, гантелей, гирь и тренажёров.",
                "Write the weight and how many times you lifted it: ${n ?: "a press"} 60 kg × 8. For barbells, dumbbells, kettlebells and machines.")
            BODY -> if (ex?.cat == Cat.FLEX) tr("Это растяжка в движении: пишите, сколько раз повторили, на каждую сторону – $n × 5. Не секунды: растяжки на время – это позы вроде «Поза голубя» или «Растяжка бицепса бедра», там поле в секундах. Вес оставьте пустым.",
                    "This is a stretch in motion: write how many times you did it, each side – $n × 5. Not seconds: timed stretches are poses like «Pigeon pose» or «Hamstring stretch», which take seconds. Leave the weight empty.")
                else tr("Только повторы: ${n ?: "отжимания"} × 10. Поле веса оставьте пустым. Если добавляете груз (блин на поясе, жилет) – впишите его вес, он прибавится к вашему.",
                "Just the reps: ${n ?: "push-ups"} × 10. Leave the weight empty. With an added load (a plate on a belt, a vest), write its weight – it adds to yours.")
            ASSIST -> tr("Гравитрон или резинка помогают. Пишете, сколько килограммов помощи выставили, и повторы: ${n ?: "подтягивания"}, помощь 20 кг × 8. Чем меньше помощь, тем вы сильнее – когда она уменьшится, будет рекорд.",
                "An assisted machine or band helps you. Write how many kilos of help you set and the reps: ${n ?: "pull-ups"}, help 20 kg × 8. Less help means stronger – when it drops, that's a record.")
            HOLD -> tr("Сколько секунд продержались: ${n ?: "планка"} 60 с. Если держите груз – впишите и вес.",
                "How many seconds you held: ${n ?: "a plank"}, 60 s. If you hold a load, add the weight too.")
            CARDIO -> if (ex?.floors == true) tr("Этажи и минуты: ${n ?: "подъём по лестнице"} 12 этажей за 4 мин.", "Floors and minutes: ${n ?: "stair climbing"}, 12 floors in 4 min.") else tr("Километры и минуты: ${n ?: "бег"} 5 км за 30 мин. Темп и лучшее время посчитаются сами. Если дистанции нет – только минуты.",
                "Kilometres and minutes: ${n ?: "a run"}, 5 km in 30 min. Pace and best times are worked out for you. No distance? Just minutes.")
            MINUTES -> if (ex?.cat == Cat.FLEX) tr("Всё занятие целиком, в минутах: $n 15 мин. Отдельные позы на время – «Поза голубя», «Растяжка бицепса бедра» – это свои упражнения, в секундах.",
                    "The whole session, in minutes: $n, 15 min. Single timed poses – «Pigeon pose», «Hamstring stretch» – are exercises of their own, in seconds.")
                else tr("Только время: ${n ?: "йога"} 30 мин. Подходит для занятий, где подходов нет.",
                "Just the time: ${n ?: "yoga"}, 30 min. For activities without sets.")
        }
    }
    companion object { fun of(c: Char) = entries.firstOrNull { it.code == c } ?: WEIGHT }
}

/** What a pet likes: the family an exercise belongs to. */
/** Done one arm or one leg at a time: their sets start split into left and right (#43). */
val ONE_SIDED = setOf("db_row", "bulgarian", "pistol", "side_plank", "single_leg_rdl", "single_leg_press", "glute_kickback", "glute_machine",
    "single_leg_bridge", "single_calf", "tri_kickback", "concentration_curl", "suitcase_carry", "pigeon", "hamstring_stretch", "worlds_greatest", "single_leg_stand")

enum class Cat(val id: String, val ru: String, val en: String, val color: Long) {
    LEGS("legs", "Ноги", "Legs", 0xFFE0703C), PUSH("push", "Жимы", "Push", 0xFFD2484E), PULL("pull", "Тяги", "Pull", 0xFF6B5BD2),
    CORE("core", "Кор", "Core", 0xFF3E9C6A), CARDIO("cardio", "Кардио", "Cardio", 0xFF2F8FD0), FLEX("flex", "Гибкость", "Flexibility", 0xFFB461C7),
    JUMP("jump", "Прыжки и удары", "Jumps & strikes", 0xFFE5A21E), HIIT("hiit", "Интервалы", "Intervals", 0xFFE04C8A), BAL("bal", "Баланс", "Balance", 0xFF2AA8A0);
    val label get() = tr(ru, en)
    companion object { fun of(id: String) = entries.firstOrNull { it.id == id } ?: PUSH }
}

enum class Muscle(val id: String, val ru: String, val en: String, val upper: Boolean, val front: Boolean) {
    CHEST("chest", "Грудь", "Chest", true, true), DELTS("delts", "Плечи", "Shoulders", true, true), TRI("tri", "Трицепс", "Triceps", true, false),
    BI("bi", "Бицепс", "Biceps", true, true), FORE("fore", "Предплечья", "Forearms", true, true), LATS("lats", "Широчайшие", "Lats", true, false),
    UPPER("upper", "Верх спины", "Upper back", true, false), LOWER("lower", "Поясница", "Lower back", false, false), ABS("abs", "Пресс", "Abs", false, true),
    GLUTES("glutes", "Ягодицы", "Glutes", false, false), QUADS("quads", "Квадрицепсы", "Quads", false, true), HAMS("hams", "Бицепс бедра", "Hamstrings", false, false),
    CALVES("calves", "Икры", "Calves", false, false);
    val label get() = tr(ru, en)
    /** Push muscles against pull muscles, for the balance chart; null for neither. */
    val push: Boolean? get() = when (this) { CHEST, DELTS, TRI -> true; LATS, UPPER, BI -> false; else -> null }
    companion object { fun of(id: String) = entries.firstOrNull { it.id == id } }
}

enum class Equip(val id: String, val ru: String, val en: String) {
    BAR("bar", "Штанга", "Barbell"), DB("db", "Гантели", "Dumbbells"), KB("kb", "Гиря", "Kettlebell"), MACH("mach", "Тренажёр", "Machine"),
    CABLE("cable", "Блок", "Cable"), EZ("ez", "EZ-гриф", "EZ bar"), BW("bw", "Свой вес", "Bodyweight"), BAND("band", "Резинка", "Band"),
    CARDIO("cardio", "Кардио", "Cardio"), OTHER("other", "Другое", "Other");
    val label get() = tr(ru, en)
    companion object { fun of(id: String) = entries.firstOrNull { it.id == id } ?: OTHER }
}

/** One exercise from the catalogue or made by the user (id starts with «u»). */
data class Ex(
    val id: String, val ru: String, val en: String, val kind: Kind, val primary: List<Muscle>, val secondary: List<Muscle>,
    val equip: Equip, val cat: Cat, val own: Boolean = false,
    val gear: String = "",   // the user's own equipment by name; empty for the built-in kinds
    val aliases: String = "", // other names people search by
) {
    val name get() = if (own) ru else tr(ru, en)
    /** The equipment as shown: the user's own name or the built-in kind. */
    val equipLabel get() = gear.ifEmpty { equip.label }
    val muscles get() = primary + secondary
    /** Does a search query match: name in either language, synonyms, muscles or equipment; «ё» counts as «е». */
    fun matches(q: String): Boolean {
        val n = norm(q); if (n.isEmpty()) return true
        val hay = norm(listOf(ru, en, aliases, gear, equip.ru, equip.en, cat.ru, cat.en).joinToString(" ") + " " + muscles.joinToString(" ") { it.ru + " " + it.en })
        return n.split(' ').filter { it.isNotBlank() }.all { w -> hay.contains(w) }
    }
    /** «Подтягивания», «отжимания» and the like count your own weight into the tonnage. */
    val bodyweight get() = kind == Kind.BODY || kind == Kind.ASSIST
    /** Stairs count floors, not kilometres (#50): kept in a set's reps. */
    val floors get() = id == "stair_walk" || id == "stairs"
    /** How to do it, in a few sentences; empty for the user's own exercises. */
    val how: String get() = Catalog.how(id)
}

object Catalog {
    @Volatile private var builtin: List<Ex>? = null
    @Volatile var own: List<Ex> = emptyList()

    fun builtin(ctx: Context): List<Ex> = builtin ?: synchronized(this) {
        builtin ?: ctx.assets.open("exercises.tsv").bufferedReader().readLines().filter { it.isNotBlank() && !it.startsWith("#") }.map { line ->
            val c = line.split('\t')
            fun ms(s: String) = s.split(',').mapNotNull { Muscle.of(it.trim()) }
            Ex(c[0], c[1], c[2], Kind.of(c[3][0]), ms(c[4]), ms(c.getOrElse(5) { "" }), Equip.of(c.getOrElse(6) { "" }), Cat.of(c.getOrElse(7) { "" }), aliases = c.getOrElse(8) { "" })
        }.also { builtin = it; runCatching { loadHow(ctx.assets.open("howto.tsv").bufferedReader().readLines()) } }
    }

    /** How each built-in exercise is done: id → (ru, en), from assets/howto.tsv. */
    @Volatile private var howTo: Map<String, Pair<String, String>> = emptyMap()
    fun how(id: String): String = howTo[id]?.let { tr(it.first, it.second) }.orEmpty()
    fun loadHow(lines: List<String>) {
        howTo = lines.filter { it.isNotBlank() && !it.startsWith("#") }.mapNotNull { val c = it.split('	'); if (c.size >= 3) c[0] to (c[1] to c[2]) else null }.toMap()
    }

    /** For tests and renders: a catalogue read from a file. */
    fun load(lines: List<String>) {
        builtin = lines.filter { it.isNotBlank() && !it.startsWith("#") }.map { line ->
            val c = line.split('\t')
            fun ms(s: String) = s.split(',').mapNotNull { Muscle.of(it.trim()) }
            Ex(c[0], c[1], c[2], Kind.of(c[3][0]), ms(c[4]), ms(c.getOrElse(5) { "" }), Equip.of(c.getOrElse(6) { "" }), Cat.of(c.getOrElse(7) { "" }), aliases = c.getOrElse(8) { "" })
        }
    }

    fun all(): List<Ex> = (builtin ?: emptyList()) + own
    private var index: Map<String, Ex> = emptyMap(); private var indexed: Pair<List<Ex>?, List<Ex>>? = null
    fun byId(id: String): Ex? {
        val key = builtin to own
        if (indexed?.first !== key.first || indexed?.second !== key.second) { index = all().associateBy { it.id }; indexed = key }
        return index[id]
    }
    fun of(id: String): Ex = byId(id) ?: Ex(id, id, id, Kind.WEIGHT, emptyList(), emptyList(), Equip.OTHER, Cat.PUSH)
}

fun norm(s: String) = s.lowercase().replace('ё', 'е').replace(Regex("[^\\p{L}\\p{N} ]"), " ").replace(Regex(" +"), " ").trim()

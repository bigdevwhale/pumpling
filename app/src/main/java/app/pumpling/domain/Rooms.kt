package app.pumpling.domain

import app.pumpling.data.Settings

/** Where a thing stands in one scene, in parts of the picture: floor things stand on [y], wall things hang with y their centre; [w] its width. */
class Spot(val x: Float, val y: Float, val w: Float, val wall: Boolean = false)

/** The wire of the fairy lights in one scene: from [x0] to [x1], hung at [y]. */
class Wire(val x0: Float, val x1: Float, val y: Float)

/**
 * The things in every place (#52). The gym takes them all; home and outside take the ones that suit them. Every
 * picture of a place has its own window and furniture, so every one has its own spots, between the pets and above them.
 */
object Rooms {
    private fun home(floor: Float, vararg own: Pair<String, Spot>) = mapOf(
        "plant" to Spot(.285f, floor, .09f), "fan" to Spot(.725f, floor, .07f),
        "mat" to Spot(.285f, .99f, .09f), "boombox" to Spot(.715f, .99f, .085f)) + own
    private fun street(floor: Float) = mapOf(
        "cooler" to Spot(.22f, floor, .06f), "bench" to Spot(.71f, floor, .13f), "mat" to Spot(.29f, floor + .05f, .09f),
        "boombox" to Spot(.285f, .99f, .085f), "kettle" to Spot(.715f, .99f, .095f))
    private fun wall(x: Float, y: Float, w: Float) = Spot(x, y, w, true)

    private val spots = mapOf(
        "home" to home(.69f, "poster" to wall(.237f, .3f, .085f), "neon" to wall(.237f, .155f, .06f), "mirror" to wall(.755f, .33f, .065f), "trophies" to wall(.93f, .15f, .11f)),
        "attic" to home(.755f, "poster" to wall(.325f, .46f, .1f), "neon" to wall(.8f, .41f, .08f), "mirror" to wall(.69f, .46f, .07f), "trophies" to wall(.2f, .47f, .12f)),
        "scandi" to home(.75f, "poster" to wall(.1f, .27f, .1f), "neon" to wall(.92f, .16f, .08f), "mirror" to wall(.79f, .33f, .07f), "trophies" to wall(.2f, .45f, .11f)),
        "street" to street(.66f), "stadium" to street(.68f), "beach" to street(.7f))
    private val gym = Shop.all.filter { it.id != LIGHTS }.associate { it.id to Spot(it.x, it.y, it.w, it.wall) }
    private val wires = mapOf("home" to Wire(.14f, .86f, .06f), "attic" to Wire(.17f, .83f, .235f), "scandi" to Wire(.14f, .86f, .01f),
        "street" to Wire(.17f, .8f, .14f), "stadium" to Wire(.05f, .95f, .2f), "beach" to Wire(.1f, .9f, .17f))

    const val LIGHTS = "lights"
    /** The places that can be furnished; a class is held in someone else's room. */
    val places = listOf(Place.GYM, Place.HOME, Place.STREET)

    /** Whether [id] has a spot in [place]. */
    fun fits(id: String, place: Place) = when (place) { Place.GYM -> true; Place.GROUP -> false; else -> id == LIGHTS || id in spots.getValue(place.code) }

    /** The things of [ids] with their spots, from the back to the front; the lights hang apart, see [wire]. */
    fun shown(ids: Set<String>, place: Place, backdrop: String?): List<Pair<String, Spot>> {
        val at = when (place) { Place.GYM -> gym; Place.GROUP -> emptyMap(); else -> spots[backdrop] ?: spots.getValue(place.code) }
        val l = Shop.all.mapNotNull { i -> at[i.id]?.takeIf { i.id in ids }?.let { i.id to it } }
        return if (place == Place.GYM) l.sortedBy { if (it.second.wall) 0 else 1 } else l.sortedBy { if (it.second.wall) 0f else it.second.y }
    }

    fun wire(place: Place, backdrop: String?): Wire = wires[backdrop] ?: wires[place.code] ?: Wire(.14f, .86f, .06f)
}

/** The bought things put out in [place]. */
fun Settings.things(place: Place): Set<String> = if (place == Place.GYM) items - hidden
    else items.filter { "${place.code}:$it" in put && Rooms.fits(it, place) }.toSet()

/** [id] put out in [place], or put away from it. */
fun Settings.withThing(id: String, place: Place, on: Boolean): Settings = when {
    id !in items || !Rooms.fits(id, place) -> this
    place == Place.GYM -> copy(hidden = if (on) hidden - id else hidden + id)
    else -> "${place.code}:$id".let { k -> copy(put = if (on) put + k else put - k) }
}

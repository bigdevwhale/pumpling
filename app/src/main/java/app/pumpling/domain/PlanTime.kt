package app.pumpling.domain

import app.pumpling.Plan

/**
 * About how long a plan takes (#49): the work itself plus rests, not a flat 2.5 minutes a set.
 * Timed work counts its seconds; a set of reps about four seconds a rep with a weight, three on your own.
 * Weights rest 90 s between sets, bodyweight sets and timed holds 45 and 30 s, stretches only the moment
 * to change sides; moving to the next exercise takes 20 s.
 */
fun planSeconds(l: List<Plan>): Int = l.sumOf { p ->
    val ex = Catalog.of(p.exId)
    val sets = p.sets.coerceAtLeast(1)
    when (ex.kind) {
        Kind.CARDIO, Kind.MINUTES -> p.secs.coerceAtLeast(60) * sets
        Kind.HOLD -> p.secs.coerceAtLeast(10) * sets + (sets - 1) * (if (ex.cat == Cat.FLEX) 10 else 30)
        Kind.BODY -> maxOf(20, p.reps * 3) * sets + (sets - 1) * 45
        else -> maxOf(30, p.reps * 4) * sets + (sets - 1) * 90
    }
} + (l.size - 1).coerceAtLeast(0) * 20

fun planMinutes(l: List<Plan>): Int = if (l.isEmpty()) 0 else maxOf(1, (planSeconds(l) + 30) / 60)

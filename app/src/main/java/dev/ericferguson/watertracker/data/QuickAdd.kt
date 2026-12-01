package dev.ericferguson.watertracker.data

/**
 * The quick-add buttons on Today, as amounts in ml. Stored as a comma-separated list so the
 * count can change; anything unreadable falls back to the unit's defaults.
 */
object QuickAdd {
    const val MIN_BUTTONS = 2
    const val MAX_BUTTONS = 5

    fun defaultsMl(unit: VolumeUnit): List<Int> = unit.quickAdd.map(unit::toMl)

    fun encode(amountsMl: List<Int>): String = amountsMl.joinToString(",")

    /** The saved amounts, or null if they're missing or not a valid 2–5 positive amounts. */
    fun decode(saved: String?): List<Int>? {
        if (saved.isNullOrBlank()) return null
        val amounts = saved.split(',').map { it.trim().toIntOrNull() ?: return null }
        return amounts.takeIf { it.size in MIN_BUTTONS..MAX_BUTTONS && it.all { ml -> ml > 0 } }
    }

    /** [amountsMl] with the button at [index] changed to [ml], kept smallest first. */
    fun replace(amountsMl: List<Int>, index: Int, ml: Int): List<Int> =
        amountsMl.toMutableList().also { it[index] = ml }.sorted()

    /** [amountsMl] with [ml] added, unless it already has the most buttons allowed. */
    fun add(amountsMl: List<Int>, ml: Int): List<Int> =
        if (amountsMl.size >= MAX_BUTTONS) amountsMl else (amountsMl + ml).sorted()

    /** [amountsMl] without the button at [index], unless it already has the fewest allowed. */
    fun remove(amountsMl: List<Int>, index: Int): List<Int> =
        if (amountsMl.size <= MIN_BUTTONS) amountsMl else amountsMl.filterIndexed { i, _ -> i != index }
}

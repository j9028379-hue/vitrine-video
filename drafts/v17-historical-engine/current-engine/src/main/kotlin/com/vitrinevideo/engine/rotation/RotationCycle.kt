package com.vitrinevideo.engine.rotation

/**
 * What a template has already used in its current lap (montages 1-12 or songs 1-30).
 * Pure value: the same rules serve both lists, and SQLite only stores the result.
 */
data class RotationCycle(
    val number: Int = 1,
    val used: List<String> = emptyList(),
    /** Unreadable songs passed over in this lap. They are never counted as heard. */
    val skipped: List<String> = emptyList()
) {
    private val consumed: Set<String> get() = (used + skipped).toSet()

    /** First item of the list not consumed yet; the list restarts at 1 once it is finished. */
    fun next(items: List<String>): String {
        require(items.isNotEmpty()) { "Liste de rotation vide" }
        return items.firstOrNull { it !in consumed } ?: items.first()
    }

    /** After a verified video only: [skippedItems] could not be read, [item] was really used. */
    fun afterVerifiedVideo(items: List<String>, item: String, skippedItems: List<String> = emptyList()): RotationCycle {
        require(item in items) { "Élément utilisé absent de la liste" }
        return skippedItems.filter { it in items && it != item }
            .fold(this) { state, broken -> state.consume(items, broken, isUsed = false) }
            .consume(items, item, isUsed = true)
    }

    private fun consume(items: List<String>, item: String, isUsed: Boolean): RotationCycle {
        val lap = if (item in consumed) RotationCycle(number + 1) else this
        val after = if (isUsed) lap.copy(used = lap.used + item) else lap.copy(skipped = lap.skipped + item)
        return if (items.all { it in after.consumed }) RotationCycle(after.number + 1) else after
    }

    /** Keeps the memory when the list itself changes, without replaying what was already used. */
    fun onNewList(items: List<String>): RotationCycle {
        val kept = copy(used = used.filter { it in items }, skipped = skipped.filter { it in items })
        return if (items.all { it in kept.consumed }) RotationCycle(number + 1) else kept
    }

    companion object {
        /** Songs tried between the reserved one and the one really used, in the 1-30-1 order. */
        fun passedOver(items: List<String>, reserved: String, used: String): List<String> {
            val from = items.indexOf(reserved)
            require(from >= 0 && used in items) { "Titre absent du cycle musical" }
            return generateSequence(from) { (it + 1) % items.size }.map { items[it] }.takeWhile { it != used }.toList()
        }
    }
}

/** Readable memory of one template: what was used, what was passed over and what comes next. */
data class RotationUsage(
    val montage: RotationCycle,
    val nextMontage: String,
    val music: RotationCycle,
    val nextMusic: String
)

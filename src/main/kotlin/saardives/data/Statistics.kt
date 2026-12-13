package saardives.data

import saardives.enums.GarbageType

/**
 * The garbage collected during one simulation run, for the statistics at its end.
 */
class Statistics(corporationIds: Collection<Int>) {
    private val collectedByCorporation = corporationIds.associateWith { 0 }.toSortedMap()
    private val collectedByType = GarbageType.entries.associateWith { 0 }.toMutableMap()

    /** Amount collected by each corporation, in order of corporation ID. */
    val corporations: Map<Int, Int> get() = collectedByCorporation

    /** Records that a ship of the corporation with ID [corporationId] collected [amount] of garbage of [type]. */
    fun recordCollection(corporationId: Int, type: GarbageType, amount: Int) {
        collectedByCorporation.merge(corporationId, amount, Int::plus)
        collectedByType.merge(type, amount, Int::plus)
    }

    /** Total amount of garbage of [type] collected by all corporations. */
    fun collected(type: GarbageType): Int = collectedByType.getValue(type)
}

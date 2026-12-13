package saardives.data

import saardives.enums.GarbageType
import saardives.enums.RewardType

/**
 * The Reward class
 */
data class Reward(
    val id: Int,
    val type: RewardType,
    val visibilityRange: Int?,
    val capacity: Int?,
    val garbageType: GarbageType?
)

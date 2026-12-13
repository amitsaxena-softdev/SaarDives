package saardives.data

import saardives.enums.GarbageType
/**
 * This class represents the Unloading Station of a harbor
 * */
class UnloadingStation(
    val unloadReturn: Int,
    val garbageTypes: List<GarbageType>
) : Station()

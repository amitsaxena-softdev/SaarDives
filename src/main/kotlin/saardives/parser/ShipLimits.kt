package saardives.parser

import saardives.enums.GarbageType
import saardives.enums.ShipType

/**
 * The values that the corporations file allows for the properties of one ship type.
 */
internal data class ShipLimits(
    val maxVelocity: IntRange,
    val acceleration: IntRange,
    val fuelCapacity: IntRange,
    val fuelConsumption: IntRange,
    val visibilityRange: IntRange,
)

/**
 * The limits for ships of this type, or null for refueling ships. Those are only bought at a shipyard: the
 * corporations file cannot list them, and the harbors in the map file give their properties.
 */
internal val ShipType.limits: ShipLimits?
    get() = when (this) {
        ShipType.SCOUTING -> ShipLimits(
            maxVelocity = 10..100,
            acceleration = 5..25,
            fuelCapacity = 3000..10_000,
            fuelConsumption = 7..10,
            visibilityRange = 2..5,
        )
        ShipType.COORDINATING -> ShipLimits(
            maxVelocity = 10..50,
            acceleration = 5..15,
            fuelCapacity = 3000..5000,
            fuelConsumption = 5..7,
            visibilityRange = 1..1,
        )
        ShipType.COLLECTING -> ShipLimits(
            maxVelocity = 10..50,
            acceleration = 5..10,
            fuelCapacity = 3000..5000,
            fuelConsumption = 5..9,
            visibilityRange = 0..0,
        )
        ShipType.REFUELING -> null
    }

/**
 * The capacity that the corporations file allows for a collecting ship of this garbage type.
 */
internal val GarbageType.capacityLimits: IntRange
    get() = when (this) {
        GarbageType.PLASTIC -> IntRange(start = 1000, endInclusive = 5000)
        GarbageType.OIL -> IntRange(start = 50_000, endInclusive = 100_000)
        GarbageType.CHEMICALS -> IntRange(start = 1000, endInclusive = 10_000)
    }

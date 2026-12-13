package saardives.data
/**
 * This class represents the Shipyard Station of a harbor
 * */
class ShipyardStation(
    val repairCost: Int,
    val shipCost: Int,
    val deliveryTime: Int,
    val shipProp: ShipProp
) : Station()

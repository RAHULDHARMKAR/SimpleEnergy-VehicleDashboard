package rahuldharmkar.simpleEnergy.domain

import java.time.Instant

/** Last reported telemetry; connectivity does not imply telemetry freshness. */
data class Vehicle(
    val id: String,
    val name: String,
    val model: String,
    val battery: Int,
    val rangeKm: Int,
    val speedKph: Int,
    val odometerKm: Int,
    val online: Boolean,
    val updatedAt: Instant,
) {
    init {
        require(id.isNotBlank()) { "Vehicle ID must not be blank" }
        require(name.isNotBlank()) { "Vehicle name must not be blank" }
        require(model.isNotBlank()) { "Vehicle model must not be blank" }
        require(battery in 0..100) { "Battery must be between 0 and 100" }
        require(rangeKm >= 0) { "Range must not be negative" }
        require(speedKph >= 0) { "Speed must not be negative" }
        require(odometerKm >= 0) { "Odometer must not be negative" }
    }
}

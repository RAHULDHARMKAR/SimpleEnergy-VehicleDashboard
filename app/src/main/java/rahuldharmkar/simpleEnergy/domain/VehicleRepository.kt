package rahuldharmkar.simpleEnergy.domain

/** Returns validated telemetry or throws [VehicleFailure]. Cancellation propagates. */
interface VehicleRepository {
    suspend fun list(): List<Vehicle>
    suspend fun detail(id: String): Vehicle
}

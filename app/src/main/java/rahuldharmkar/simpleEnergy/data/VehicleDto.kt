package rahuldharmkar.simpleEnergy.data

import rahuldharmkar.simpleEnergy.domain.Vehicle
import java.time.Instant

internal data class VehicleDto(val id: String?, val name: String?, val model: String?, val battery: Int?, val rangeKm: Int?, val speedKph: Int?, val odometerKm: Int?, val online: Boolean?, val updatedAt: String?) {
 fun toDomain() = Vehicle(requireNotNull(id), requireNotNull(name), requireNotNull(model), requireNotNull(battery), requireNotNull(rangeKm), requireNotNull(speedKph), requireNotNull(odometerKm), requireNotNull(online), Instant.parse(requireNotNull(updatedAt)))
}

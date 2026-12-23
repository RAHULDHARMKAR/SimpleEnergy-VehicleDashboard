package rahuldharmkar.simpleEnergy.domain

sealed class VehicleFailure(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class Connection(cause: Throwable) : VehicleFailure("Connection unavailable", cause)
    class NotFound(cause: Throwable) : VehicleFailure("Vehicle not found", cause)
    class Service(cause: Throwable) : VehicleFailure("Service request failed", cause)
    class InvalidData(cause: Throwable) : VehicleFailure("Invalid vehicle data", cause)
    class InvalidRequest : VehicleFailure("Invalid vehicle ID")
}

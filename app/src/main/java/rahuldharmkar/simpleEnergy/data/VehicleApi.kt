package rahuldharmkar.simpleEnergy.data

import retrofit2.http.GET
import retrofit2.http.Path

internal interface VehicleApi {
 @GET("vehicles") suspend fun list(): List<VehicleDto?>
 @GET("vehicles/{id}") suspend fun detail(@Path("id") id: String): VehicleDto
}

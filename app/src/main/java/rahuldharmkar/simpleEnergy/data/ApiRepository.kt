package rahuldharmkar.simpleEnergy.data

import rahuldharmkar.simpleEnergy.domain.Vehicle
import rahuldharmkar.simpleEnergy.domain.VehicleFailure
import rahuldharmkar.simpleEnergy.domain.VehicleRepository
import javax.inject.Inject
import java.io.IOException
import java.time.format.DateTimeParseException
import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import retrofit2.HttpException
import kotlinx.coroutines.CancellationException

internal class ApiRepository @Inject constructor(
    private val api: VehicleApi,
) : VehicleRepository {
    override suspend fun list(): List<Vehicle> = request {
        val ids = HashSet<String>()
        api.list().map { dto ->
            requireNotNull(dto).toDomain().also { vehicle ->
                require(ids.add(vehicle.id)) { "Duplicate vehicle ID" }
            }
        }
    }

    override suspend fun detail(id: String): Vehicle {
        if (id.isBlank()) throw VehicleFailure.InvalidRequest()
        return request {
            api.detail(id).toDomain().also {
                require(it.id == id) { "Unexpected vehicle ID" }
            }
        }
    }

    private suspend fun <T> request(block: suspend () -> T): T = try {
        block()
    } catch (error: CancellationException) {
        throw error
    } catch (error: HttpException) {
        throw if (error.code() == 404) VehicleFailure.NotFound(error)
        else VehicleFailure.Service(error)
    } catch (error: java.io.EOFException) {
        throw VehicleFailure.InvalidData(error)
    } catch (error: MalformedJsonException) {
        throw VehicleFailure.InvalidData(error)
    } catch (error: IOException) {
        throw VehicleFailure.Connection(error)
    } catch (error: JsonParseException) {
        throw VehicleFailure.InvalidData(error)
    } catch (error: DateTimeParseException) {
        throw VehicleFailure.InvalidData(error)
    } catch (error: IllegalArgumentException) {
        throw VehicleFailure.InvalidData(error)
    } catch (error: IllegalStateException) {
        throw VehicleFailure.InvalidData(error)
    }
}

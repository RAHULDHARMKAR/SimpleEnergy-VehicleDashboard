package rahuldharmkar.simpleEnergy.data

import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import rahuldharmkar.simpleEnergy.domain.VehicleFailure
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.SocketTimeoutException

class ApiRepositoryTest {
    private fun repository(client: OkHttpClient): ApiRepository = ApiRepository(
        Retrofit.Builder().baseUrl("https://mock.invalid/")
            .client(client).addConverterFactory(GsonConverterFactory.create())
            .build().create(VehicleApi::class.java)
    )

    private fun fixture() = repository(OkHttpClient.Builder()
        .addInterceptor(MockVehicleInterceptor()).build())

    private fun response(code: Int, json: String) = repository(OkHttpClient.Builder()
        .addInterceptor { chain ->
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                .code(code).message("Test response")
                .body(json.toResponseBody("application/json".toMediaType())).build()
        }.build())

    private suspend inline fun <reified T : Throwable> expectFailure(crossinline block: suspend () -> Unit) {
        try { block(); fail("Expected ${T::class.java.simpleName}") }
        catch (error: Exception) { assertTrue("Unexpected failure: $error", error is T) }
    }

    @Test fun listAndDetailAgree() = runTest {
        val repo = fixture()
        val vehicles = repo.list()
        assertEquals(2, vehicles.size)
        assertEquals(vehicles.first(), repo.detail(vehicles.first().id))
        assertFalse(vehicles.last().online)
    }

    @Test fun unknownVehicleMapsToNotFound() = runTest {
        expectFailure<VehicleFailure.NotFound> { fixture().detail("unknown") }
    }

    @Test fun serverFailureIsTyped() = runTest {
        expectFailure<VehicleFailure.Service> { response(503, "{}").list() }
    }

    @Test fun emptyListIsValid() = runTest {
        assertTrue(response(200, "[]").list().isEmpty())
    }

    @Test fun missingFieldsAreRejected() = runTest {
        expectFailure<VehicleFailure.InvalidData> { response(200, "[{}]").list() }
    }

    @Test fun timeoutMapsToConnection() = runTest {
        val repo = repository(OkHttpClient.Builder().addInterceptor {
            throw SocketTimeoutException("Simulated timeout")
        }.build())
        expectFailure<VehicleFailure.Connection> { repo.list() }
    }

    @Test fun blankIdIsRejectedBeforeRequest() = runTest {
        val repo = repository(OkHttpClient.Builder().addInterceptor {
            throw AssertionError("Unexpected request")
        }.build())
        expectFailure<VehicleFailure.InvalidRequest> { repo.detail(" ") }
    }
    @Test fun nullListEntryIsRejected() = runTest {
        expectFailure<VehicleFailure.InvalidData> { response(200, "[null]").list() }
    }

    @Test fun duplicateIdsAreRejected() = runTest {
        val vehicle = """{"id":"1","name":"City","model":"One","battery":50,"rangeKm":80,"speedKph":0,"odometerKm":10,"online":true,"updatedAt":"2026-12-23T10:00:00Z"}"""
        expectFailure<VehicleFailure.InvalidData> { response(200, "[$vehicle,$vehicle]").list() }
    }

    @Test fun mismatchedDetailIdIsRejected() = runTest {
        val vehicle = """{"id":"2","name":"City","model":"One","battery":50,"rangeKm":80,"speedKph":0,"odometerKm":10,"online":true,"updatedAt":"2026-12-23T10:00:00Z"}"""
        expectFailure<VehicleFailure.InvalidData> { response(200, vehicle).detail("1") }
    }
}

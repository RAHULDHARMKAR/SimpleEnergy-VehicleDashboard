package rahuldharmkar.simpleEnergy.data

import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody

/** Terminal mock transport: requests never leave the device. */
internal class MockVehicleInterceptor : Interceptor {
    private val vehicles = mapOf(
        "1" to """{"id":"1","name":"City commuter","model":"Simple One","battery":82,"rangeKm":145,"speedKph":0,"odometerKm":1240,"online":true,"updatedAt":"2026-12-23T10:00:00Z"}""",
        "2" to """{"id":"2","name":"Weekend ride","model":"Simple One","battery":24,"rangeKm":42,"speedKph":0,"odometerKm":890,"online":false,"updatedAt":"2026-12-22T09:00:00Z"}""",
    )
    private val listBody = vehicles.values.joinToString(",", "[", "]")

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val segments = request.url.pathSegments
        val body = when {
            request.method != "GET" -> null
            segments == listOf("vehicles") -> listBody
            segments.size == 2 && segments.first() == "vehicles" -> vehicles[segments[1]]
            else -> null
        }
        val code = when {
            request.method != "GET" -> 405
            body == null -> 404
            else -> 200
        }
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(when (code) { 200 -> "OK"; 405 -> "Method not allowed"; else -> "Not found" })
            .body((body ?: "{}").toResponseBody(JSON))
            .build()
    }

    private companion object {
        val JSON = "application/json".toMediaType()
    }
}

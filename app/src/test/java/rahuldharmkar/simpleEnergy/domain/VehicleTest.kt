package rahuldharmkar.simpleEnergy.domain

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class VehicleTest {
    private val vehicle = Vehicle("1", "Commuter", "Simple One", 80, 100, 0, 500, true, Instant.EPOCH)

    @Test fun acceptsBatteryBoundaries() {
        assertEquals(0, vehicle.copy(battery = 0).battery)
        assertEquals(100, vehicle.copy(battery = 100).battery)
    }

    @Test fun rejectsBatteryOutsideBounds() {
        assertThrows(IllegalArgumentException::class.java) { vehicle.copy(battery = -1) }
        assertThrows(IllegalArgumentException::class.java) { vehicle.copy(battery = 101) }
    }

    @Test fun rejectsNegativeTelemetry() {
        assertThrows(IllegalArgumentException::class.java) { vehicle.copy(rangeKm = -1) }
        assertThrows(IllegalArgumentException::class.java) { vehicle.copy(speedKph = -1) }
        assertThrows(IllegalArgumentException::class.java) { vehicle.copy(odometerKm = -1) }
    }

    @Test fun rejectsBlankIdentity() {
        assertThrows(IllegalArgumentException::class.java) { vehicle.copy(id = " ") }
        assertThrows(IllegalArgumentException::class.java) { vehicle.copy(name = "") }
        assertThrows(IllegalArgumentException::class.java) { vehicle.copy(model = " ") }
    }

    @Test fun offlineVehicleRetainsLastReportedTelemetry() {
        val offline = vehicle.copy(online = false)
        assertFalse(offline.online)
        assertEquals(vehicle.battery, offline.battery)
        assertEquals(vehicle.updatedAt, offline.updatedAt)
    }
}

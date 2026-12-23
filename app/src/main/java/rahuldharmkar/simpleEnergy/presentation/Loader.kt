package rahuldharmkar.simpleEnergy.presentation

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import rahuldharmkar.simpleEnergy.domain.VehicleFailure

internal class Loader<T : Any>(private val fetch: suspend () -> T) {
    private val mutable = MutableStateFlow(LoadState<T>())
    val state: StateFlow<LoadState<T>> = mutable.asStateFlow()
    private val requestMutex = Mutex()

    suspend fun load() {
        // Drop overlapping refreshes instead of queuing redundant requests.
        if (!requestMutex.tryLock()) return
        val previous = mutable.value
        try {
            mutable.value = previous.copy(loading = true, error = null)
            val result = fetch()
            currentCoroutineContext().ensureActive()
            mutable.value = LoadState(data = result, loading = false)
        } catch (error: CancellationException) {
            mutable.value = previous.copy(loading = false)
            throw error
        } catch (error: VehicleFailure) {
            mutable.value = previous.copy(loading = false, error = error.toLoadError())
        } finally {
            // Also clear progress if an unexpected programming exception propagates.
            if (mutable.value.loading) mutable.value = previous.copy(loading = false)
            requestMutex.unlock()
        }
    }
}

private fun VehicleFailure.toLoadError(): LoadError = when (this) {
    is VehicleFailure.Connection -> LoadError.CONNECTION
    is VehicleFailure.NotFound -> LoadError.NOT_FOUND
    is VehicleFailure.Service -> LoadError.SERVICE
    is VehicleFailure.InvalidRequest -> LoadError.INVALID_REQUEST
    is VehicleFailure.InvalidData -> LoadError.INVALID_DATA
}

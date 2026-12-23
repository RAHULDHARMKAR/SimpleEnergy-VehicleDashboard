package rahuldharmkar.simpleEnergy.presentation
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancelAndJoin
import org.junit.Test
import org.junit.Assert.*
import java.io.IOException
import rahuldharmkar.simpleEnergy.domain.VehicleFailure
import kotlinx.coroutines.CancellationException
import app.cash.turbine.test

class LoaderTest {
 @Test fun successPublishesData() = runTest {
  val loader = Loader { listOf("vehicle") }
  loader.state.test { assertTrue(awaitItem().loading); loader.load(); assertEquals(LoadState(listOf("vehicle"), false), awaitItem()) }
 }
 @Test fun failedRefreshRetainsPreviousData() = runTest {
  var fail = false
  val loader = Loader { if(fail) throw VehicleFailure.Connection(IOException()); 42 }
  loader.load(); fail = true; loader.load()
  assertEquals(42, loader.state.value.data); assertFalse(loader.state.value.loading); assertEquals(LoadError.CONNECTION, loader.state.value.error)
 }
 @Test fun retryClearsError() = runTest {
  var fail = true
  val loader = Loader { if(fail) throw VehicleFailure.Connection(IOException()); 42 }
  loader.load(); assertEquals(LoadError.CONNECTION, loader.state.value.error); fail = false; loader.load(); assertNull(loader.state.value.error); assertEquals(42, loader.state.value.data)
 }
 @Test fun cancellationIsNotConvertedToError() = runTest {
  val loader = Loader<Int> { throw CancellationException() }
  try { loader.load(); fail("Expected cancellation") } catch (_: CancellationException) { assertNull(loader.state.value.error); assertFalse(loader.state.value.loading) }
 }

 @Test fun overlappingRefreshIsDropped() = runTest {
  val entered = CompletableDeferred<Unit>()
  val release = CompletableDeferred<Unit>()
  var calls = 0
  val loader = Loader { calls++; entered.complete(Unit); release.await(); 42 }
  val first = launch { loader.load() }
  entered.await()
  loader.load()
  assertEquals(1, calls)
  release.complete(Unit)
  first.join()
  assertEquals(42, loader.state.value.data)
 }

 @Test fun cancelledRefreshRestoresDataAndAllowsRetry() = runTest {
  val entered = CompletableDeferred<Unit>()
  var block = false
  val loader = Loader {
   if (block) { entered.complete(Unit); CompletableDeferred<Unit>().await() }
   42
  }
  loader.load()
  block = true
  val refresh = launch { loader.load() }
  entered.await()
  assertTrue(loader.state.value.loading)
  assertEquals(42, loader.state.value.data)
  refresh.cancelAndJoin()
  assertEquals(LoadState(42, false), loader.state.value)
  block = false
  loader.load()
  assertEquals(LoadState(42, false), loader.state.value)
 }

 @Test fun emptyListIsSuccessfulContent() = runTest {
  val loader = Loader { emptyList<String>() }
  loader.load()
  assertEquals(LoadState(emptyList<String>(), false), loader.state.value)
 }
}

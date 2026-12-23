# Vehicle Dashboard
Android technical assignment — Rahul Kumar Dharmkar.

## Build and run
Install JDK 17, Android SDK 35 and Gradle 8.10.2. Open the root in Android Studio (Ladybug Feature Drop or newer). Generate the standard wrapper using `gradle wrapper --gradle-version 8.10.2`, then sync and run app on API 26+. Run `./gradlew testDebugUnitTest lintDebug assembleDebug`. The wrapper binary is not included in this archive; commit the generated wrapper before submission.

## Architecture
Single Gradle module with domain, data, DI and presentation packages. Domain owns the repository contract and validated vehicle model. Retrofit DTOs are mapped at the data boundary. Hilt provides dependencies. Screen-scoped ViewModels expose read-only StateFlow, with lifecycle-aware collection. Navigation passes only an ID. Refresh retains the last successful result, and duplicate refreshes are suppressed while a job is active. Cancellation is propagated. No database is necessary for the small fixture dataset.

## Mock API
GET /vehicles and GET /vehicles/{id}. A terminal OkHttp interceptor returns deterministic JSON and 404 for unknown routes. No live backend, credentials or network permission required. Refresh re-reads the fixture; it does not simulate live telemetry. Timestamps are fixed sample data, displayed in the device timezone. Offline means vehicle connectivity, not phone connectivity. Replacing the mock requires a real base URL, removing the interceptor, and adding internet permission.

## Tests
Loader tests cover successful state, failed refresh retaining data, retry and cancellation. Run tests and lint locally before submission; this archive was not compiled in an Android SDK environment.

## Submission
Create a private GitHub repository, commit source and generated wrapper, and grant reviewer access as appropriate. Do not include the confidential assignment PDF. Add screenshots after running the app.

## Phase 2 — Domain validation
Pure Kotlin domain models and repository contract; typed domain failures isolate presentation from Retrofit. Invalid telemetry is rejected rather than silently clamped. Offline telemetry is retained. Five domain tests cover battery boundaries, negative metrics, blank identity and offline snapshots. Repository validates unique IDs and detail identity. Full Android build and JUnit execution remain pending.

## Phase 3 — API integration
The API contract, DTO, repository and terminal mock transport are separate files. Hilt shares one configured OkHttp client and Retrofit service. Connection/read/call timeouts are configured for a future real transport; the immediate mock does not exercise real network timing. Seven repository tests use real Retrofit/Gson conversion with in-process OkHttp responses, covering list/detail consistency, 404, 503, empty data, missing fields, simulated timeout and invalid request. No additional dependencies are required. Full Android compilation and test execution remain unverified.

## Phase 4 — State management
The shared loader owns immutable state and a coroutine Mutex with non-queuing tryLock. Concurrent refreshes are dropped, existing content remains visible, and cancellation restores the previous settled state and releases the lock. Only expected domain failures are translated into UI messages; unexpected programming errors propagate. Separate screen ViewModels use viewModelScope and the detail ViewModel validates missing IDs without crashing. Three additional loader tests cover overlapping requests, cancelled refresh recovery and empty results. Android build and JUnit execution remain pending.

### Phase 5 — Vehicle list UI
The list is a stateless Compose screen with keyed lazy items, a bounded content width, system-aware Material 3 colors, resource-backed labels, and reusable battery/connectivity components. Initial loading uses a progress indicator; refresh and failure preserve existing content. Detail-screen styling and localization of domain error messages remain future work. Android build and visual validation are required locally.

## Phase 6: Vehicle details

The stateless details screen displays charge, range, speed, odometer, connectivity and the last reported timestamp in the device locale and time zone. Refresh retains existing telemetry; offline vehicles are explicitly labelled. Metrics stack on narrow screens or with enlarged text. Mock telemetry remains deterministic. Android build and device validation are still required.

## Phase 7 — Engineering audit
UI errors now use typed presentation codes mapped to Android string resources. Null entries in JSON arrays are explicitly rejected; regression tests cover null entries, duplicate IDs and mismatched detail IDs. There are 22 test methods; Android compilation and test execution are not verified. Before submission run `./gradlew assembleDebug testDebugUnitTest lintDebug`, then check both screens in light/dark mode, landscape, large font, refresh and back navigation. No performance benchmark has been run.

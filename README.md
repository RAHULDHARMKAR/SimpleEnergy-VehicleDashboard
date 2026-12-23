# Simple Energy – Vehicle Dashboard

An Android application for displaying electric vehicle information and telemetry, built using Kotlin and Jetpack Compose.

## Features

### Vehicle List
- Vehicle name and model
- Battery percentage
- Estimated range
- Online/offline connectivity status
- Navigation to vehicle details

### Vehicle Details
- Vehicle name and model
- Battery percentage
- Estimated range
- Current speed
- Odometer reading
- Connectivity status
- Last updated timestamp
- Manual refresh

### UI and State Management
- Adaptive layouts for phones and tablets
- Light and dark theme support
- Loading, empty, error and success states
- Error recovery and retry functionality

## Technology Stack

| Component | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | Clean Architecture, MVVM |
| Dependency Injection | Hilt |
| Networking | Retrofit, OkHttp |
| Asynchronous Operations | Kotlin Coroutines |
| State Management | StateFlow |
| Navigation | Jetpack Navigation Compose |
| Testing | JUnit, Kotlin Coroutines Test |

## Architecture

The application follows Clean Architecture with three layers:

- **Presentation:** Compose screens, ViewModels and UI state management.
- **Domain:** Vehicle models, repository contracts and business rules.
- **Data:** API interfaces, DTO mapping, repository implementation and mock API responses.

The presentation layer observes immutable UI state exposed through StateFlow using lifecycle-aware collection.

Dependency injection is managed through Hilt. Repository interfaces separate business logic from data source implementations.

## API Integration

Retrofit is used to define REST API endpoints:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/vehicles` | Retrieve vehicle list |
| GET | `/vehicles/{id}` | Retrieve vehicle details |

An OkHttp interceptor provides simulated API responses, allowing the application to operate without an external backend.

The application handles network failures, invalid responses, missing vehicles and concurrent refresh requests.

## Build and Run

### Prerequisites

- Android Studio compatible with Android Gradle Plugin 8.8.2
- JDK 17
- Android SDK 35
- Minimum supported Android version: API 26

### Setup

1. Clone the repository.
2. Open the project in Android Studio.
3. Configure Gradle JDK to Java 17.
4. Sync the project with Gradle.
5. Select an Android emulator or connected device.
6. Run the application.

To build using the terminal:

```bash
./gradlew assembleDebug
```

## Testing

Unit tests cover:

- Vehicle model validation
- Repository response mapping
- Invalid API responses
- Error handling
- UI state transitions
- Concurrent refresh protection
- Coroutine cancellation

Run unit tests:

```bash
./gradlew testDebugUnitTest
```

Run Android Lint:

```bash
./gradlew lintDebug
```

## Assumptions and Limitations

- Vehicle information and telemetry are simulated using a mock REST API.
- The application does not connect to physical vehicles or a production backend.
- Telemetry is updated through manual refresh rather than real-time streaming.
- Persistent offline storage is outside the current implementation scope.
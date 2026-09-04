# DHIS2 Patient App

A modern Android application for capturing and managing patient data using the **DHIS2 Android SDK**.

The application is designed to provide an offline-friendly patient registration and management experience while integrating directly with a DHIS2 instance.

## ✨ Features

- 🔐 DHIS2 user authentication
- 📋 Browse available DHIS2 programs
- 🏥 Select organisation units
- 👤 Register tracked entity instances (patients/clients)
- 📝 Dynamic registration forms based on DHIS2 program metadata
- 📋 View registered clients
- 💾 Store data locally using the DHIS2 Android SDK
- 🔄 Support for DHIS2 data synchronization
- 🎨 Modern UI built with Jetpack Compose
- 🧩 Reusable UI components using DHIS2 Mobile UI
- 🏗️ MVVM and Repository-based architecture

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | User interface |
| DHIS2 Android SDK | DHIS2 data and metadata management |
| DHIS2 Mobile UI | Reusable DHIS2 UI components |
| StateFlow | UI state management |
| Kotlin Coroutines | Asynchronous operations |
| Navigation Compose | Application navigation |
| MVVM | Application architecture |
| Repository Pattern | Data access abstraction |

## 🏗️ Architecture

The application follows an **MVVM + Repository** architecture.

```text
                    ┌─────────────────────┐
                    │     DHIS2 Server    │
                    └──────────┬──────────┘
                               │
                               │ Sync / API
                               ▼
                    ┌─────────────────────┐
                    │   DHIS2 Android     │
                    │        SDK          │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │     Repository      │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │      ViewModel      │
                    │    + StateFlow      │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │    Compose UI       │
                    └─────────────────────┘
```

## 🔄 Application Flow

```text
Application Startup
        │
        ▼
Initialize DHIS2 SDK
        │
        ▼
Authentication
        │
        ▼
Metadata Synchronization
        │
        ▼
Organisation Unit Selection
        │
        ▼
Program Selection
        │
        ▼
Program Details
        │
        ├───────────────┐
        ▼               ▼
Registered Clients   Register Client
                        │
                        ▼
                 Dynamic Form
                        │
                        ▼
                 Create TEI
                        │
                        ▼
                  Create Enrollment
```

## 📁 Project Structure

```text
app/
└── src/main/java/com/example/dhis2patientapp/
    ├── data/
    │   └── dhis2/
    │       ├── D2Initializer.kt
    │       ├── AuthRepository.kt
    │       ├── ProgramRepository.kt
    │       └── MetadataRepository.kt
    │
    ├── model/
    │   ├── ProgramModel.kt
    │   ├── RegistrationField.kt
    │   └── RegisteredClient.kt
    │
    ├── ui/
    │   ├── login/
    │   ├── programs/
    │   ├── registration/
    │   ├── clients/
    │   └── organisationunits/
    │
    ├── navigation/
    │   └── AppNavigation.kt
    │
    ├── configuration/
    │   └── AppConfig.kt
    │
    └── DHIS2Application.kt
```

## 🔐 Authentication

Authentication is handled through the DHIS2 Android SDK.

```kotlin
d2.userModule().blockingLogIn(
    username,
    password,
    AppConfig.SERVER_URL
)
```

## 🧭 Navigation

Navigation is handled using Navigation Compose.

Example:

```kotlin
NavHost(
    navController = navController,
    startDestination = "splash"
) {
    composable("login") {
        LoginScreen(...)
    }

    composable("programs") {
        ProgramsScreen(...)
    }

    composable("program/{programId}") { backStackEntry ->
        val programId =
            backStackEntry.arguments
                ?.getString("programId")

        ProgramDetailsScreen(
            programId = programId ?: ""
        )
    }
}
```

## 💉 Dependency Management

The application currently uses manual dependency injection.

Repositories are created at application startup:

```kotlin
class DHIS2Application : Application() {

    lateinit var d2: D2
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var programRepository: ProgramRepository
        private set

    override fun onCreate() {
        super.onCreate()

        d2 = D2Initializer.init(this)
            ?: throw IllegalStateException(
                "Unable to initialize DHIS2 SDK"
            )

        authRepository = AuthRepository(d2)
        programRepository = ProgramRepository(d2)
    }
}
```

## ⚙️ Configuration

Update the DHIS2 server configuration in `AppConfig.kt`:

```kotlin
object AppConfig {

    const val SERVER_URL =
        "https://play.im.dhis2.org/stable-2-43-1"

    const val APP_NAME =
        "DHIS2 Patient App"

    const val APP_VERSION =
        "1.0"
}
```

## 🚀 Getting Started

### Prerequisites

Make sure you have:

- Android Studio
- JDK compatible with the project's Gradle configuration
- Android SDK
- A reachable DHIS2 instance
- Valid DHIS2 user credentials

### Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/YOUR_REPOSITORY.git
cd YOUR_REPOSITORY
```

### Open the project

Open the project in Android Studio and allow Gradle to synchronize the dependencies.

### Configure DHIS2

Update `AppConfig.kt` with your DHIS2 instance URL.

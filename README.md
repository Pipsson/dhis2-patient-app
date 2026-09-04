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

The application follows a **MVVM + Repository** architecture.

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

##  Application Flow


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

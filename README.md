# Remember

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0%2B-7F52FF?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Hilt](https://img.shields.io/badge/Hilt-DI-orange?logo=android)](https://dagger.dev/hilt/)
[![Room](https://img.shields.io/badge/Room-SQLCipher-green?logo=android)](https://developer.android.com/training/data-storage/room)
[![License](https://img.shields.io/badge/License-MIT-green)](LICENSE)
[![Gradle](https://img.shields.io/badge/Gradle-KTS-02303A?logo=gradle)](https://gradle.org)

Android app for personal knowledge management — Kotlin + Jetpack Compose + MVVM + Clean Architecture + Hilt + Room/SQLCipher.

## Architecture

- **UI Layer** — Jetpack Compose, Material 3, StateFlow
- **Domain Layer** — UseCases, Repository interfaces, Entities
- **Data Layer** — Room (SQLCipher), Retrofit, DataStore
- **DI** — Hilt
- **Async** — Coroutines + Flow

## Features (Planned / In Progress)

- [ ] Encrypted local database (SQLCipher)
- [ ] Markdown note editor with preview
- [ ] Tag-based organization
- [ ] Full-text search
- [ ] Obsidian vault sync (import/export markdown + frontmatter)
- [ ] Biometric unlock
- [ ] Widget for quick capture
- [ ] Backup/restore to cloud

## Project Structure

```
Remember/
├── app/
│   ├── src/main/java/com/aaronsoto/remember/
│   │   ├── data/           # Data layer (Room, Repository impl)
│   │   ├── domain/         # Domain layer (Entities, UseCases, Repository interfaces)
│   │   ├── presentation/   # Presentation layer (ViewModels, Screens, Navigation)
│   │   └── di/             # Hilt modules
│   └── build.gradle.kts
├── build-logic/            # Convention plugins
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## Build

```bash
# Requires Android SDK + JDK 17+
./gradlew assembleDebug
```

## Tech Stack

- **Kotlin** 2.0+
- **Jetpack Compose** (Material 3)
- **Hilt** (DI)
- **Room** + **SQLCipher** (encrypted DB)
- **Coroutines** + **Flow**
- **Retrofit** + **OkHttp**
- **DataStore** (preferences)
- **Coil** (images)

## License

MIT

# Remember

Android app for personal knowledge management — Kotlin + Jetpack Compose + MVVM + Clean Architecture + Hilt + Room/SQLCipher.

## Stack

- **Language**: Kotlin 2.0+
- **UI**: Jetpack Compose (Material 3)
- **Architecture**: MVVM + Clean Architecture (Domain/Data/Presentation)
- **DI**: Hilt
- **Database**: Room + SQLCipher (encrypted)
- **Async**: Coroutines + Flow
- **Navigation**: Compose Navigation (type-safe)
- **Build**: Gradle KTS + Convention plugins

## Features (Planned)

- Encrypted local notes with SQLCipher
- Obsidian vault sync (markdown + frontmatter)
- Voice notes → text (Whisper on-device)
- Tag-based organization
- Full-text search
- Backup/restore encrypted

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
./gradlew assembleDebug
```

## License

MIT

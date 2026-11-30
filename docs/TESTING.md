# Testing strategy

- **Unit tests** (`app/src/test`): pure Kotlin logic — repositories with fake DAOs, use cases.
- **Instrumentation tests** (`app/src/androidTest`): Room DAOs with `inMemoryDatabaseBuilder`.
  See `RequestDaoTest.kt` for an example asserting that a resident only sees their own requests.
- **Compose UI tests**: add `androidx.compose.ui:ui-test-junit4` and exercise critical screens
  (RequestEditor draft → submit, ReviewerDecide escalate-without-reason validation).

Run instrumentation tests on an emulator: `./gradlew connectedAndroidTest`.

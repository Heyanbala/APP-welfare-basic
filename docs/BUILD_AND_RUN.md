# Build & run

## Requirements
- Android Studio Hedgehog (2023.1) or newer
- JDK 17 (bundled with Android Studio)
- Android emulator or device with API 24+

## Steps
1. Unzip the project and open the `welfare-request-app/` folder in Android Studio
   (`File → Open…`, select the folder containing `settings.gradle.kts`).
2. Let Gradle sync. KSP will generate Room code on first build.
3. Pick an emulator (Pixel 6, API 34 recommended) and press **Run ▶**.
4. The app seeds itself on first launch — sign in with any account from `SEED_ACCOUNTS.md`.

## Notes
- The Gradle wrapper JAR isn't included in the zip (binary). Android Studio will offer to
  download it automatically the first time you sync, or run `gradle wrapper` locally.
- Schema is exported to `app/schemas/` because `exportSchema = true` is set on `@Database`.

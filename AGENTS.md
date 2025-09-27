# Repository Guidelines

## Project Structure & Module Organization
Keep application code inside `app/`. Compose UI and ViewModel logic live under `app/src/main/java/com/example/arithmiticpracticecodex`, divided into `domain` for generation rules, `data` for persistence, `model` for value objects, and `ui` for screens, components, and theme. Shared state classes sit in `ui/state`, while navigation targets are defined in `ui/navigation`. Unit tests go in `app/src/test/java`, and instrumentation tests in `app/src/androidTest/java`; mirror package paths when adding files.

## Build, Test, and Development Commands
Run Gradle from the repository root: `./gradlew` on macOS/Linux or `gradlew.bat` on Windows. Use `./gradlew assembleDebug` to build a debuggable APK, `./gradlew testDebugUnitTest` to execute JVM tests, and `./gradlew connectedDebugAndroidTest` for device or emulator runs. Lint Compose layouts and resources with `./gradlew lintDebug`. When switching branches or SDK versions, `./gradlew clean` clears stale intermediates.

## Coding Style & Naming Conventions
Follow Kotlin official style: 4-space indentation, trailing commas where Kotlin allows them, and meaningful property names in camelCase. Keep Composable function names in UpperCamelCase with a noun phrase (e.g., `LevelProgressRing`). Screen files end with `Screen.kt`, state holders with `UiState`, and repositories with `Repository`. Prefer immutable data classes in `model`, and expose state via `StateFlow` from `viewmodel`. Before committing, format with Android Studio's "Reformat Code" and optimize imports.

## Testing Guidelines
Write focused JUnit tests beside the code they exercise under `app/src/test`. Name test classes after the subject plus `Test`, and use Arrange-Act-Assert blocks or helper functions where clarity improves. Instrumentation tests should validate navigation and Compose interactions via Espresso in `androidTest`. Add regression coverage for new question-generation rules and repository behaviors; strive to replace brittle UI assertions with semantics tags. Record flaky tests in the pull request discussion.

## Commit & Pull Request Guidelines
This repository lacks recorded Git history, so adopt Conventional Commits (e.g., `feat: add mastery grid`) in the present tense to keep future automation simple. Keep messages under 72 characters for the subject and add detail in the body when needed. Pull requests should describe the user-facing change, list testing evidence (`testDebugUnitTest`, emulator screenshots), and reference tracking issues or design docs. Request a review from another contributor and wait for CI green before merging.

## Configuration & Environment Tips
Store local SDK paths in `local.properties`; never commit credentials or keystore files. Gradle settings and version catalogs live in `gradle/` and `gradle.properties`; update them via the wrapper to keep builds reproducible. When adding assets to `app/src/main/res`, respect Android resource qualifiers and avoid hardcoding dimensions; place reusable values in `res/values` XML files.

never run powershell -Command ".\\gradlew testDebugUnitTest"
# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

AppDummy v1: a single-module (`:app`) Android personal-library app written entirely in Jetpack Compose + Material 3. It is a coursework project focused on Compose fundamentals. Code identifiers, UI strings and the README are in **Spanish**, so keep new code consistent with that (e.g. `PantallaX`, `libro`, `autor`, `esFavorito`).

- Package / applicationId: `edu.martinez1Adrian.appdummy`
- minSdk 29, compile/targetSdk 37, Java 11 bytecode, AGP 9.x, Kotlin 2.2 with the Compose compiler plugin
- Dependencies live in the version catalog `gradle/libs.versions.toml`; add new ones there and reference them via `libs.*` in `app/build.gradle.kts`. When a dependency or permission is added, the README's "Dependencias añadidas" / "Permisos declarados" tables are expected to be updated too.

## Commands

Run from the repo root (use `./gradlew` in Git Bash, `.\gradlew.bat` in PowerShell):

```bash
./gradlew assembleDebug                 # build debug APK
./gradlew installDebug                  # install on connected device/emulator
./gradlew lint                          # Android lint
./gradlew testDebugUnitTest             # JVM unit tests (app/src/test)
./gradlew connectedDebugAndroidTest     # instrumented tests (needs a device)

# single test
./gradlew testDebugUnitTest --tests "edu.martinez1Adrian.appdummy.ExampleUnitTest"
./gradlew connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=edu.martinez1Adrian.appdummy.ExampleInstrumentedTest
```

Only the template example tests exist so far.

## Architecture

Deliberately minimal: no ViewModel, no Jetpack Navigation, no persistence. All state is Compose state held inside composables and is lost when the app process dies.

- **Navigation** is a hand-rolled `String` state (`"bienvenida"` → `"listado"` ↔ `"permisos"`) in `MainActivity`'s `setContent`, switched with a `when`. The FABs that move between listado and permisos are overlaid in `MainActivity` (inside a `Box`), not in the screens themselves. Adding a screen means adding a branch there.
- **Screens** (`Pantalla*.kt`) each own a `Scaffold` + `TopAppBar` using `primaryContainer` colours and expose a `@Preview` wrapped in `AppDummyv1Theme`.
  - `PantallaBienvenida` uses `rememberSaveable` so the name input survives rotation (intentional; see README "Decisiones propias").
  - `PantallaListado` holds the mutable book list plus search text and selected author; the filtered list is derived on each recomposition, and author chips are computed with `remember(librosIniciales) { ...distinct() }`. Favourite/read toggles are done by copying `LibroUI` in this list and passed down to `ItemLibro` as callbacks (state hoisting).
  - `PantallaGestionPermisos` models the CAMERA permission as a `sealed class EstadoPermiso` (Pendiente / Concedido / Denegado / DenegadoPermanentemente). "Permanently denied" is inferred from a local rejection counter (≥2), not from `shouldShowRequestPermissionRationale`; in that state it offers an `ACTION_APPLICATION_DETAILS_SETTINGS` intent.
- **Data**: `LibroUI` (immutable data class) and the hardcoded sample list `librosDeEjemplo` in `LibroUI.kt`. Covers are remote URLs loaded with Coil 3 `AsyncImage` (requires the `coil-network-okhttp` artifact and the `INTERNET` permission).
- **ItemLibro** also fires an implicit `ACTION_SEND` share intent via `Intent.createChooser`.
- **Manifest**: declares `INTERNET` and `CAMERA`; `android.hardware.camera` is `required="false"` on purpose so devices without a camera can still install.
- **Theme** in `ui/theme/` uses dynamic colour on Android 12+, falling back to the static purple schemes. Prefer `MaterialTheme.colorScheme` / typography tokens over hard-coded colours.

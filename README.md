# USSD Mobile Simulator

A native Android tool for developers and testers to debug USSD workflows locally.
It mimics a real subscriber's cellular interaction with a USSD gateway and pairs it
with a developer observability console.

## Screenshots

| Dialer | Environment | Network trace | Macros |
| :---: | :---: | :---: | :---: |
| <img src="docs/Screenshot_20260604_093151.png" width="200" alt="Idle dialer with active config pill" /> | <img src="docs/Screenshot_20260604_093244.png" width="200" alt="Environment tab: protocol, endpoint, identity" /> | <img src="docs/Screenshot_20260604_093335.png" width="200" alt="Network trace log with a failed request" /> | <img src="docs/Screenshot_20260604_093303.png" width="200" alt="Saved macros and recorder" /> |

## Features

- **Three protocol engines** (Strategy pattern): Africa's Talking (form-encoded,
  cumulative `*`-separated text), MTN Direct (JSON), Airtel Direct (JSON), plus a
  configurable custom JSON/regex mapper.
- **High-fidelity USSD dialog** that swaps between `CON` (input) and `END` (final)
  states in real time, driven purely by the gateway payload.
- **Zero-crash network layer** — every `500`, bad payload, timeout or socket drop is
  caught and surfaced as an in-app warning, never a crash.
- **Network interceptor** — synthetic latency (0–8000 ms) and HTTP/socket fault
  injection for resilience testing.
- **Developer HUD** — real-time trace log with copyable request/response frames,
  environment configs, and saved automation macros.
- **Time-travel debugging** — rewind to any prior step and branch with a new input.
- **Local persistence** (Room) for target URLs, mock profiles and macros; the live
  configuration is remembered across launches.

## Tech stack

Kotlin · Jetpack Compose · MVVM + UDF · StateFlow / Coroutines · Koin (DI) ·
Room · OkHttp · Gson.

## Getting started

```bash
# Build the debug APK
./gradlew assembleDebug

# Run the unit tests
./gradlew testDebugUnitTest
```

Or open the project in Android Studio and run the `app` configuration.

Point the simulator at your gateway from the **Developer HUD → Environment** tab
(`http://10.0.2.2:8000/ussd` reaches your host machine from the emulator).

## Architecture

```
domain/model      Immutable state (UssdUiState), settings, protocol enums
data/parser       UssdResponseParser strategy + per-gateway implementations
data/network      Resilient OkHttp client (never throws) + fault injection
data/local        Room database, DAOs, settings store
data/repository   Step orchestration + config CRUD
ui                Single ViewModel → StateFlow<UssdUiState>; Compose UI
di                Koin module
```

## Releasing

CI builds and tests every push (`.github/workflows/ci.yml`). Pushing a `v*` tag
builds a signed AAB and uploads it to Google Play
(`.github/workflows/release.yml`). See **[docs/RELEASING.md](docs/RELEASING.md)**
for keystore generation, Play Console setup and the required GitHub secrets, and
**[docs/PLAY_STORE_LISTING.md](docs/PLAY_STORE_LISTING.md)** for ready-made
answers to the Play data-safety, content-rating and app-content questionnaires.
The privacy policy is hosted on the `gh-pages` branch.

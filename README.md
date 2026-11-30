# USSD Mobile Simulator

A native Android tool for developers and testers to debug USSD workflows locally.
It mimics a real subscriber's cellular interaction with a USSD gateway and pairs it
with a developer observability console.

## Screenshots

| Dial | Session | Logs | Settings |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/dial-light.png" width="200" alt="Dialer with service code, Dial button and saved flows" /> | <img src="docs/screenshots/session-light.png" width="200" alt="Live USSD session showing a CON menu with a reply field" /> | <img src="docs/screenshots/logs-light.png" width="200" alt="Logs tab with an expanded request and response" /> | <img src="docs/screenshots/settings-light.png" width="200" alt="Settings: endpoint, protocol and subscriber" /> |

| Session end | Dark mode | Dark session |
| :---: | :---: | :---: |
| <img src="docs/screenshots/end-light.png" width="200" alt="END screen with Save flow and Done" /> | <img src="docs/screenshots/dial-dark.png" width="200" alt="Dialer in dark mode" /> | <img src="docs/screenshots/session-dark.png" width="200" alt="USSD session in dark mode" /> |

## Features

- **Three protocol engines** (Strategy pattern): Africa's Talking (form-encoded,
  cumulative `*`-separated text), MTN Direct (JSON), Airtel Direct (JSON), plus a
  configurable custom JSON/regex mapper.
- **Inline USSD session** that switches between `CON` (reply) and `END` (final)
  states, driven purely by the gateway payload.
- **Zero-crash network layer** — every `500`, bad payload, timeout or socket drop is
  caught and shown in-app, never a crash.
- **Logs** — every request/response with headers, bodies and errors, copyable.
- **Saved flows** — save a finished session's replies and replay them with one tap.
- **Material 3 Expressive UI** with a consistent brand colour scheme in light and dark mode.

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

Point the simulator at your gateway from the **Settings** tab
(`http://10.0.2.2:8000/ussd` reaches your host machine from the emulator).

## Architecture

```
domain/model      Immutable state (UssdUiState), settings, protocol enums
data/parser       UssdResponseParser strategy + per-gateway implementations
data/network      Resilient OkHttp client (never throws)
data/local        Room database (saved flows), settings store
data/repository   Step orchestration + saved flows
ui                Single ViewModel → StateFlow<UssdUiState>; Dial / Logs / Settings tabs
di                Koin module
```

## Releasing

CI builds and tests every push (`.github/workflows/ci.yml`). Pushing a version tag
(`git tag v1.2.0 && git push origin v1.2.0`) builds a signed AAB + APK, uploads the
AAB to Google Play, and publishes a GitHub Release with both files attached
(`.github/workflows/release.yml`). Versions come from the tag; see
[docs/RELEASING.md](docs/RELEASING.md). The privacy policy is hosted on the `gh-pages`
branch.

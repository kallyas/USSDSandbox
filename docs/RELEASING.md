# Releasing to Google Play

This guide covers everything needed to ship the app: creating a signing key,
configuring Google Play + a service account, and the GitHub secrets the release
workflow consumes.

App ID: **`com.iden.ussdsandbox`** — keep this in sync with `applicationId` in
`app/build.gradle.kts` and `packageName` in `.github/workflows/release.yml`.

---

## 1. Generate an upload keystore

The keystore signs your uploads. Create it **once** and keep it safe — losing it
(if you don't use Play App Signing) means you can never update the app.

```bash
keytool -genkeypair -v \
  -keystore upload-keystore.jks \
  -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000
```

You'll be prompted for a store password, a key password and your details. Remember:

- the **store password**
- the **key password**
- the **alias** (`upload` above)

> Store `upload-keystore.jks` outside the repo. It is gitignored, but never commit it.

---

## 2. Build a signed release locally (optional)

Create `keystore.properties` in the repo root (copy from
`keystore.properties.example`):

```properties
storeFile=/absolute/path/to/upload-keystore.jks
storePassword=********
keyAlias=upload
keyPassword=********
```

Then:

```bash
./gradlew bundleRelease     # -> app/build/outputs/bundle/release/app-release.aab
./gradlew assembleRelease   # -> a signed APK, if you need one
```

If no keystore is configured the release build stays unsigned (debug builds are
unaffected), so contributors without the key can still build.

---

## 3. Create the app in Google Play Console

1. Go to <https://play.google.com/console> and create the app.
2. Set the package name to `com.iden.ussdsandbox`.
3. Keep **Play App Signing** enabled (the default). Your keystore from step 1 is
   then the *upload key*; Google holds the actual *app signing key*. This is the
   recommended setup and protects you if the upload key is ever lost.
4. Complete the one-time store listing / content rating / data-safety forms.
5. **Upload the first release manually** for the chosen track (e.g. Internal
   testing). The Play API can update an existing app but cannot bootstrap the very
   first release — after one manual upload, the workflow takes over.

---

## 4. Create a service account for the Play API

The release workflow uploads via the Google Play Android Developer API, which
authenticates with a service-account JSON key.

1. In **Play Console → Setup → API access**, link a Google Cloud project (or let
   Play create one).
2. In **Google Cloud Console → IAM & Admin → Service Accounts**, create a service
   account and generate a **JSON key** (download it).
3. Back in **Play Console → Users and permissions**, invite the service account's
   email and grant it at least: *Release to testing tracks* and *Release to
   production* (or scope to the tracks you need), for this app.
4. Enable the **Google Play Android Developer API** in the Cloud project if it
   isn't already.

Keep the downloaded JSON — its contents go into a GitHub secret (step 5).

---

## 5. Add GitHub secrets

Repo → **Settings → Secrets and variables → Actions → New repository secret**:

| Secret | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64 of `upload-keystore.jks` (see below) |
| `KEYSTORE_PASSWORD` | The store password from step 1 |
| `KEY_ALIAS` | `upload` |
| `KEY_PASSWORD` | The key password from step 1 |
| `PLAY_SERVICE_ACCOUNT_JSON` | Full contents of the service-account JSON file |

Base64-encode the keystore:

```bash
# macOS
base64 -i upload-keystore.jks | pbcopy
# Linux
base64 -w0 upload-keystore.jks
```

---

## 6. Cut a release

You don't edit versions by hand: the workflow derives them from the tag.
`v1.2.3` becomes `versionName = "1.2.3"` and `versionCode = 10203`
(`major*10000 + minor*100 + patch`), so every higher tag gets a higher code.
Tags must look like `vMAJOR.MINOR.PATCH`.

Then either:

- **Tag a release** — the usual path:
  ```bash
  git tag v1.1.0 && git push origin v1.1.0
  ```
  This builds a signed AAB + APK, uploads the AAB to the closed testing track
  (`alpha`), and publishes a **GitHub Release** named after the
  version with both files attached and auto-generated release notes.
- **Run manually** — Actions → *Release* → *Run workflow*, and optionally override
  the track: `internal`, `alpha`, `beta` or `production`. The Play API only
  accepts these names, not the numeric track IDs shown in Play Console. Run it from a tag to get the tag's version and a GitHub
  Release; from a branch it uses `0.0.<run number>`, which Play will reject once a
  tagged release with a higher code exists.

The Play upload and the GitHub Release are separate jobs, so a Play failure
doesn't block the GitHub Release (re-run just the failed job).

---

## Troubleshooting

- **`Package not found` / first upload fails** — you haven't done the manual first
  upload (step 3.5), or the package name doesn't match.
- **`The caller does not have permission`** — the service account isn't invited in
  Play Console, or lacks release permission for this app/track.
- **`APK signed with the wrong key` / `versionCode already used`** — push a higher
  version tag; ensure the same upload key is used every time.
- **Keystore errors in CI** — re-check the five secrets; the base64 must be the raw
  `.jks` with no line wrapping (`-w0` on Linux).
- **Minification:** R8 is disabled for release in this project, so no ProGuard keep
  rules are required for the Gson/Room/Koin reflection paths. If you enable it
  later, add keep rules for the serialised model classes.

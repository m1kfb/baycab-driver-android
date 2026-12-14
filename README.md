# BayCab Driver (Android)

Kotlin + Jetpack Compose driver app for the [BayCab](https://github.com/m1kfb/baycab) Laravel API (Morecambe Bay).

## What it covers

| Screen | Backend |
| --- | --- |
| Sign in / sign out | `POST /api/v1/driver/login`, `POST /api/v1/logout`, `GET /api/v1/me` |
| Online / offline | `PATCH /api/v1/driver/presence` (`is_online`, optional `lat`/`lng`/`current_vehicle_id`) |
| Jobs list | `GET /api/v1/driver/trips` (open offers + your active trip) |
| Trip detail | `GET /api/v1/driver/trips/{id}`, accept / decline / status transitions |
| Navigation | External maps via `geo:` intent (no in-app Mapbox SDK) |

Auth is **email + password** with a Sanctum bearer token stored in DataStore.

## API environments (product flavors)

Retrofit uses `BuildConfig.API_BASE_URL` (see `ApiClientFactory`). Flavors install side by side:

| Flavor | Application ID | App label | Default API base |
| --- | --- | --- | --- |
| `local` | `uk.co.baycab.driver.local` | BayCab Driver (Local) | `http://10.0.2.2:8000/` |
| `staging` (`APP_ENV=testing`) | `uk.co.baycab.driver.testing` | BayCab Driver (Testing) | `https://baycab.previewmysite.uk/` |
| `prod` | `uk.co.baycab.driver` | BayCab Driver | `https://baycab.uk/` |

Paths are under `api/v1/…` on that host root (same layout as the rider app).

Only the **local** flavor allows cleartext HTTP (`app/src/local/res/xml/network_security_config.xml`). Staging and prod require HTTPS.

### Override API URLs

Set in `local.properties`, `gradle.properties`, environment variables, or Gradle `-P` flags (see `prop()` in `app/build.gradle.kts`):

```
API_BASE_URL_LOCAL=http://10.0.2.2:8000/
API_BASE_URL_TESTING=https://baycab.previewmysite.uk/
API_BASE_URL_PROD=https://baycab.uk/
```

Use a trailing slash.

## Build

Requirements: **JDK 17+**, Android SDK with **platform 36** / **build-tools 36.0.0** (Google Play [target API level](https://developer.android.com/google/play/requirements/target-sdk) for new apps from 31 Aug 2026: API 36). `minSdk` is 26.

```bash
# Debug installs
./gradlew installLocalDebug
./gradlew installStagingDebug
./gradlew assembleProdDebug

# Unit tests (JVM)
./gradlew testStagingDebugUnitTest

# Release bundle (unsigned without keystore; signed when configured)
./gradlew bundleStagingRelease
./gradlew bundleProdRelease
```

In Android Studio: **Build Variants** → e.g. `stagingDebug`, `prodRelease`.

### Release signing

Copy `keystore.properties.example` → `keystore.properties` (git-ignored) or set:

- `BAYCAB_DRIVER_UPLOAD_STORE_FILE`
- `BAYCAB_DRIVER_UPLOAD_STORE_PASSWORD`
- `BAYCAB_DRIVER_UPLOAD_KEY_ALIAS`
- `BAYCAB_DRIVER_UPLOAD_KEY_PASSWORD`

When signing secrets are missing, release builds still compile but produce an **unsigned** bundle/APK.

### Local SDK path

Copy `local.properties.example` → `local.properties` and set `sdk.dir=…`.

Debug non-prod builds show a small banner with env name and API base URL.
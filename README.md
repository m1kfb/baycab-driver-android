# BayCab driver (Android)

Kotlin + Jetpack Compose driver app for the [BayCab](https://github.com/m1kfb/baycab) Laravel API (Morecambe Bay).

## What it covers

| Screen | Backend |
| --- | --- |
| Sign in / sign out | `POST /api/v1/driver/login`, `POST /api/v1/logout` (Sanctum token in DataStore) |
| Dispatch home | `PATCH /api/v1/driver/presence` (online/offline), `GET /api/v1/driver/trips` (poll while online) |
| Trip detail | `GET /api/v1/driver/trips/{id}`, accept/decline, status transitions, external maps navigation |

There is no driver self-registration endpoint; use an existing `account_type=driver` user from the BayCab admin/back office.

## API environments (product flavors)

Retrofit uses `BuildConfig.API_BASE_URL` (see `ApiClientFactory`). Pick an **`env`** flavor:

| Flavor | Application ID | App label | Default API base |
| --- | --- | --- | --- |
| `local` | `uk.co.baycab.driver.local` | BayCab Driver (Local) | `http://10.0.2.2:8000/` |
| `staging` (`APP_ENV=testing`) | `uk.co.baycab.driver.testing` | BayCab Driver (Testing) | `https://api-testing.example.invalid/` (placeholder) |
| `prod` | `uk.co.baycab.driver` | BayCab Driver | `https://baycab.uk/` |

Only **local** allows cleartext HTTP (`10.0.2.2`, `localhost`, `127.0.0.1`). Staging and prod require HTTPS.

### Override API URLs

Set in `local.properties`, `gradle.properties`, env vars, or `-P` flags (`prop()` in `app/build.gradle.kts`):

```
API_BASE_URL_LOCAL=http://10.0.2.2:8000/
API_BASE_URL_TESTING=https://your-staging-host/
API_BASE_URL_PROD=https://baycab.uk/
```

## Build

Requirements: **JDK 17+**, Android SDK **API 36** (compile/target; see [Google Play target API level](https://developer.android.com/google/play/requirements/target-sdk)), `minSdk` 26.

```bash
./gradlew installLocalDebug          # emulator → host API
./gradlew installStagingDebug
./gradlew assembleProdRelease
./gradlew testStagingDebugUnitTest assembleStagingDebug bundleStagingRelease
```

Android Studio: **Build Variants** → e.g. `stagingDebug`, `prodRelease`.

Debug builds show a banner with env name and API base URL.

### Signed release bundle (Play internal testing)

1. Create an upload keystore (keep it out of git).
2. Copy `keystore.properties.example` → `keystore.properties`, or set:

   - `BAYCAB_DRIVER_UPLOAD_STORE_FILE`
   - `BAYCAB_DRIVER_UPLOAD_STORE_PASSWORD`
   - `BAYCAB_DRIVER_UPLOAD_KEY_ALIAS`
   - `BAYCAB_DRIVER_UPLOAD_KEY_PASSWORD`

3. Build: `./gradlew bundleProdRelease` (or `bundleStagingRelease` for the testing package id).

Unsigned release bundles still build when no keystore is configured.
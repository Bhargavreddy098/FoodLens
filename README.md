# FoodLens

**Scan smarter. Eat better.**

FoodLens is a native Android application built with Kotlin, Jetpack Compose, and Material Design 3 that helps everyday consumers understand packaged food nutrition, ingredients, allergens, food processing (NOVA), and comparable alternatives.

## Architecture

FoodLens follows a pragmatic MVVM + Clean Architecture layout inside `app/src/main/java/com/example/`:

- `core/common/` — shared `UiState` contracts
- `core/designsystem/` — Material 3 theme (light & dark), bundled `Plus Jakarta Sans` + `Inter` fonts, Nutri-Score & NOVA badges, reusable cards/thumbnails
- `core/database/` — Room database (`cached_products`, `local_history`, `local_favorites`, `ai_explanation_cache`)
- `core/firebase/` — `configureAppCheck(context, intent)` and structured JSON `handleFirestoreError(...)`
- `core/navigation/` — Navigation Compose route definitions
- `core/utilities/` — `BarcodeValidator` (EAN-8, UPC-E, UPC-A, EAN-13, GTIN-14) and on-device `NutritionLabelParser`
- `data/remote/` — Open Food Facts v2 Retrofit API, Firestore user repository, Gemini (`Firebase.ai`) explanation service
- `data/local/` — DataStore preferences
- `data/mapper/` — API/Room/Domain mappers (never replacing missing values with zero)
- `data/repository/` — cache-first `ProductRepository`
- `domain/model/` — normalized domain models and `@Keep` / `@IgnoreExtraProperties` Firestore DTOs
- `domain/nutrition/` — deterministic `NutritionAnalysisEngine` (UK FSA thresholds) and `IngredientKnowledgeBase`
- `feature/` — `onboarding`, `authentication`, `home`, `scanner`, `labelscanner`, `product`, `comparison`, `alternatives`, `history`, `favorites`, `profile`, `settings`
- `di/AppContainer.kt` — lightweight constructor-injection container (used instead of Hilt Gradle plugin to stay strictly compatible with AGP 9.1.1 built-in Kotlin 2.4.21 and multi-account `ViewModel` scoping)

### Backend files at project root
- `firebase-blueprint.json` — Firestore schema blueprint
- `firestore.rules` — zero-trust hardened security rules
- `firestore.indexes.json` — composite indexes
- `storage.rules` — default-deny storage rules
- `firebase.json` — single-database Firestore emulator config (port `8085`)
- `firestore.test.js` — `@firebase/rules-unit-testing` suite
- `functions/` — TypeScript Cloud Function (`deleteAccountData`)

## Key Integrations

- **Open Food Facts API** (`https://world.openfoodfacts.org/`): free, public ODbL database. Sends a descriptive `User-Agent` and requests only needed fields.
- **CameraX + ML Kit Barcode Scanning**: on-device scanning for EAN-13, EAN-8, UPC-A, UPC-E with torch, gallery Photo Picker, haptic feedback, and duplicate-frame locking.
- **ML Kit Text Recognition (OCR)**: on-device nutrition label parsing when a barcode is missing. Confirmed items stay private by default.
- **Firebase Auth & Cloud Firestore**: Google Sign-In via Jetpack Credential Manager (`GetSignInWithGoogleOption` + silent `GetGoogleIdOption`). Local barcode scanning works without mandatory sign-in; cloud sync is strictly gated behind Google Sign-In. Email/Password and Anonymous Firebase Auth are intentionally omitted because this environment provisions Google Sign-In exclusively (enable manually in Firebase Console if desired).
- **Firebase AI Logic (Gemini)**: optional "Explain with AI" using `gemini-4-hydrogen` (`ThinkingLevel.LOW`) with automatic failover to `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`), structured JSON schema, App Check, and Room caching. No client-side `GEMINI_API_KEY` is required.

## Required Permissions

- `INTERNET`, `ACCESS_NETWORK_STATE` — Open Food Facts lookups and optional Firebase sync
- `CAMERA` — runtime-requested for real-time barcode scanning and nutrition label OCR
- `VIBRATE` — subtle haptic feedback on successful barcode detection
- Gallery selection uses the zero-permission Android Photo Picker (`PickVisualMedia`).

## Testing Instructions

- **Unit tests (JVM)**: `./gradlew :app:testDebugUnitTest`
- **Firestore rules tests (Emulator port 8085)**:
  ```bash
  FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
  ```

## Known Limitations & Cost Considerations

- Barcode scanning, OCR, Room caching, and deterministic nutrition analysis incur **$0** backend cost.
- Gemini AI explanations are triggered only on explicit tap ("Explain with AI") and cached per barcode/data version/language/prompt version.
- Cloud Functions deployment requires the Firebase Blaze plan.
- Firebase Storage and Crashlytics require manual activation in the Firebase Console if desired beyond the provisioned Firestore/Auth/AI Logic setup.

## Building an APK & Releases

- **Debug APK (recommended, no release keystore needed):**
  ```bash
  ./gradlew :app:assembleDebug
  ```
  Output: `app/build/outputs/apk/debug/app-debug.apk`
  *(If `debug.keystore` is missing locally, decode `debug.keystore.base64` into `debug.keystore` or generate one with `keytool`.)*

- **Release APK:**
  ```bash
  ./gradlew :app:assembleRelease
  ```
  Output: `app/build/outputs/apk/release/app-release.apk`

- **Google Play App Bundle (.aab):**
  ```bash
  ./gradlew :app:bundleRelease
  ```

### Release Signing Requirements
Release builds (`assembleRelease` and `bundleRelease`) use the `release` signing configuration in `app/build.gradle.kts` and require a valid upload keystore plus these environment variables:
- `KEYSTORE_PATH` (defaults to `./my-upload-key.jks`)
- `STORE_PASSWORD`
- `KEY_PASSWORD`

### Download APK from GitHub
Every push to `main` (or `master`), or manual run from the **Actions** tab, executes `.github/workflows/build-apk.yml`, which:
1. Sets up JDK 17 and uses the runner's preinstalled Android SDK (`platforms;android-37.0` and `build-tools;37.0.0`).
2. Prepares `debug.keystore` (decoding `debug.keystore.base64` or generating a temporary debug keystore).
3. Runs `./gradlew :app:assembleDebug --no-daemon`.
4. Uploads **`FoodLens.apk`** as a downloadable **GitHub Actions** artifact (`FoodLens-apk`) and publishes it directly under **Releases** (`latest`).

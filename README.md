<p align="center">
  <img src="docs/assets/bharat-logo.jpg" alt="Bharat Browser Logo" width="240" />
</p>

# 🦚 Bharat Browser

> **Apni Bhasha, Apna Internet** — India's Language. India's Internet. One Browser.

**Bharat Browser** is a 100% free, privacy-first, lightweight Android web browser built with Kotlin and Jetpack Compose for Indian smartphone users. It combines a security-hardened WebView engine, configurable on-device ad & tracker blocking, multi-language support, and dedicated hubs for citizens, students, and farmers — with **no subscriptions, no paywalls, no AI bloat, and no VPN placeholders**.

---

## ✨ Key Features

- **🇮🇳 Multi-language Support**: Localized UI resources for English, Hindi (`हिन्दी`), Bengali (`বাংলা`), Marathi (`मराठी`), Tamil (`தமிழ்`), and Telugu (`తెలుగు`), plus Bhojpuri (`भोजपुरी`) and Maithili (`मैथिली`) selections with explicit Hindi UI fallback.
- **🛡️ Hardened WebView & Privacy**: Blocks dangerous URI schemes (`javascript:`, `data:`, `file:`, `content:`, `intent:` redirection), disables file/universal access from file URLs, enforces `MIXED_CONTENT_NEVER_ALLOW`, enables Safe Browsing, supports Incognito mode with no-cache & cleanup on exit, and includes a granular Clear Browsing Data screen.
- **🚫 On-Device Ad & Tracker Blocking**: Local request interception via `AdBlockEngine` in `BharatWebViewClient.shouldInterceptRequest`, with 120+ known ad/tracker domains, master toggle, session block counter, and Room-persisted per-site allowlist exceptions.
- **🏛️ Government Hub**: Curated, categorized directory of verified official Indian portals (`*.gov.in`, `*.nic.in`, etc.) including Aadhaar, DigiLocker, PAN, IRCTC, Passport Seva, UPSC, SSC, NTA, PM-Kisan, Scholarships, and more.
- **📚 Student Mode**: Subject folders, Room-persisted local study notes with editor & share/export, exam preparation shortcuts (UPSC, SSC, Railway, Banking, NEET, JEE), saved study pages, and Reader Mode.
- **🌾 Farmer Mode**: State & District selector covering all 28 States + 8 Union Territories, weather & mandi price cards (clearly marked sample/demo data until live API keys are connected), and official Kisan scheme portals.
- **⚡ Data Saver & Core Browsing**: Multi-tab grid & session management, Bookmarks with search & swipe-to-delete, Date-grouped History, Android `DownloadManager` integration, Voice Search, Desktop Site, Find in Page, and Light/Dark/System themes.

---

## 📊 Feature Status

| Module / Capability | Status | Implementation Notes |
| :--- | :--- | :--- |
| **App Icon & Brand Assets** | ✅ Implemented | Peacock & Chakra icon (`ic_launcher.jpg`) and full logo (`bharat_logo.jpg`) |
| **Core Browser & Hardened WebView** | ✅ Implemented | `WebViewFactory`, `BharatWebViewClient`, `BharatWebChromeClient`, `BrowserScreen`, `UrlValidator` |
| **Multi-Tab & Incognito Mode** | ✅ Implemented | `TabsScreen`, `TabsViewModel`, `TabDao`, `TabManager`, isolated incognito session cleanup |
| **Bookmarks, History & Downloads** | ✅ Implemented | Room persistence (`BharatDatabase`), `DownloadManager` integration, swipe-to-delete, date grouping |
| **On-Device Ad & Tracker Blocking** | ✅ Implemented | `AdBlockEngine`, `AdBlockScreen`, per-site Room exceptions, live counter |
| **Multi-Language Localization** | ✅ Implemented | 6 `strings.xml` locales (`en`, `hi`, `bn`, `mr`, `ta`, `te`) + `LocaleHelper` with `bho`/`mai` fallback |
| **Government Hub** | ✅ Implemented | `GovernmentScreen`, 24 official portals across 6 categories, non-affiliation disclaimer |
| **Student Mode & Notes** | ✅ Implemented | `StudentScreen`, `NotesScreen`, Room `NoteDao`, exam portals, Reader Mode |
| **Farmer Mode** | ✅ Implemented | `FarmerScreen`, 36 states/UTs (`IndianStatesData`), sample weather/mandi cards, official schemes |
| **CI Pipeline & Unit Tests** | ✅ Implemented | GitHub Actions CI + JUnit 4 unit tests (`UrlValidatorTest`, `AdBlockEngineTest`, `DataAndSearchTest`) |

---

## 🛠️ Tech Stack

- **Language**: Kotlin (`1.9.22`)
- **UI**: Jetpack Compose (BOM `2024.02.00`), Material 3, Material Components (`1.11.0`), Navigation Compose (`2.7.7`)
- **Architecture**: MVVM + Repository pattern, Hilt (`2.50`) DI, Kotlin Coroutines & Flow (`1.7.3`)
- **Persistence**: Room (`2.6.1` with KSP), Preferences DataStore (`1.0.0`)
- **Web Engine**: Android `WebView` + `androidx.webkit:webkit` (`1.10.0`)
- **Networking & Images**: Retrofit (`2.9.0`), OkHttp (`4.12.0`), Coil Compose (`2.6.0`)
- **Android SDK**: `minSdk = 24` (Android 7.0), `targetSdk = 35`, `compileSdk = 35`, Java/JVM `17`

---

## 🚀 Build Instructions

### Prerequisites

- **JDK 17**
- **Android SDK** (Platform 35, Build-Tools 35.0.0)
- **Android Studio** (Hedgehog / Iguana or newer) or **Gradle 8.5**

### Clone & Build (PC / Android Studio)

```bash
git clone https://github.com/spidertox/Bharat-Browser-.git
cd Bharat-Browser-

# If gradlew is not generated yet, initialize wrapper or open directly in Android Studio
gradle wrapper --gradle-version 8.5

# Run Android Lint
./gradlew lint

# Run Unit Tests
./gradlew testDebugUnitTest

# Assemble Debug APK
./gradlew assembleDebug
```

### Automated CI APK Builds

Every push to `main` automatically triggers [Android CI](.github/workflows/android-ci.yml) on GitHub Actions (`ubuntu-latest`), which runs `lint`, `testDebugUnitTest`, `assembleDebug`, and uploads `bharat-browser-debug-apk` as a downloadable build artifact.

### Termux (Android/ARM) Notes

On-device ARM Termux environments generally lack full x86/ARM Android SDK build-tools and NDK support for Gradle Android builds. Use GitHub Actions CI or a desktop Android Studio setup to compile the APK.

---

## 📁 Project Structure

```text
Bharat-Browser-/
├── .github/workflows/
│   └── android-ci.yml              # GitHub Actions CI (lint, test, debug APK)
├── docs/
│   ├── assets/                     # Brand logo & icon previews
│   ├── ARCHITECTURE.md             # MVVM & package architecture overview
│   ├── SECURITY.md                 # WebView, URL, and Intent hardening
│   ├── PRIVACY.md                  # Zero-telemetry local privacy policy
│   ├── AD_BLOCKING.md              # Request interception & exception design
│   ├── DATA_SOURCES.md             # Government portals & agricultural sources
│   └── TEST_PLAN.md                # Unit, instrumentation, and manual QA plan
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/bharat/browser/
│       │   │   ├── app/            # Application, MainActivity, Navigation
│       │   │   ├── core/           # Common, Room DB, DataStore, Design, Security, WebView
│       │   │   ├── data/           # Curated local datasets
│       │   │   ├── di/             # Hilt DI modules
│       │   │   ├── domain/         # Domain models
│       │   │   └── feature/        # Home, Browser, Tabs, Bookmarks, History, Downloads,
│       │   │                       # AdBlock, Languages, Govt, Student, Farmer, Settings, Onboarding
│       │   └── res/                # Multi-language strings, themes, drawables, mipmaps
│       └── test/                   # JVM unit tests
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── LICENSE
└── README.md
```

---

## 📄 License

Distributed under the **MIT License**. See [LICENSE](LICENSE) for more information.

---

<p align="center">
  <strong>Made in India 🇮🇳</strong>
</p>

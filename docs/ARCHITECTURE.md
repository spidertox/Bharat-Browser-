# Bharat Browser — Architecture Overview

## 1. Architectural Pattern

Bharat Browser follows a layered **MVVM (Model–View–ViewModel)** architecture built on **Jetpack Compose**, **Kotlin Coroutines & StateFlow**, **Room**, **Preferences DataStore**, and **Hilt** dependency injection.

```text
┌─────────────────────────────────────────────────────────────┐
│                   Presentation Layer (UI)                   │
│   Jetpack Compose Screens + Material 3 + Navigation Compose │
│   Observes immutable StateFlow<UiState> from ViewModels     │
└──────────────────────────────┬──────────────────────────────┘
                               │ StateFlow / Events
┌──────────────────────────────▼──────────────────────────────┐
│                     ViewModel Layer                         │
│   Hilt-injected ViewModels (@HiltViewModel)                 │
│   Coordinates TabManager, AdBlockEngine, & Repositories     │
└──────────────────────────────┬──────────────────────────────┘
                               │ Suspend / Flow<Result<T>>
┌──────────────────────────────▼──────────────────────────────┐
│                  Domain / Core Services                     │
│   UrlValidator • WebViewFactory • BharatWebViewClient       │
│   BharatWebChromeClient • TabManager • AdBlockEngine        │
└──────────────────────────────┬──────────────────────────────┘
                               │
┌──────────────────────────────▼──────────────────────────────┐
│                      Data Layer                             │
│   Room (BharatDatabase) • DataStore (PreferencesManager)    │
│   SharedPreferencesTabSessionStorage • Retrofit / OkHttp    │
└─────────────────────────────────────────────────────────────┘
```

---

## 2. Package & Module Structure

All core infrastructure lives under `com.bharat.browser.core`:

| Package | Key Components | Responsibility |
| :--- | :--- | :--- |
| `core.common` | `Constants`, `Result`, `Extensions` | App-wide constants, search engines, 13 supported Indian language options, sealed result wrappers, and utility extensions. |
| `core.design` | `Color`, `Type`, `Theme`, `Components` | Material 3 color schemes (`BharatLightColorScheme`, `BharatDarkColorScheme`), typography, shapes, and shared Compose UI primitives. |
| `core.database` | `BharatDatabase`, DAOs, Entities | Local SQLite persistence via Room (`bharat_browser.db`). |
| `core.datastore` | `PreferencesManager` | Reactive user preferences via Jetpack Preferences DataStore (`bharat_browser_preferences`). |
| `core.security` | `UrlValidator` | Scheme allowlisting, obfuscation defense, omnibox search vs URL classification, and `.gov.in` domain validation. |
| `core.webview` | `WebViewFactory`, `BharatWebViewClient`, `BharatWebChromeClient`, `TabManager`, `TabState` | Hardened WebView creation/teardown, request interception, permission dialogs, and multi-tab lifecycle management. |

---

## 3. Data Persistence Layer

### Room Database (`BharatDatabase`)

`BharatDatabase` (version 1) manages six entities:

1. `BookmarkEntity` (`bookmarks`) — Saved URLs, titles, favicons, folder IDs, and ordering positions.
2. `HistoryEntity` (`history`) — Visited page URLs, titles, and timestamps (never written for Incognito tabs).
3. `TabEntity` (`tabs`) — Persisted tab metadata in Room.
4. `DownloadEntity` (`downloads`) — File downloads tracked with `DownloadStatus` (`PENDING`, `DOWNLOADING`, `COMPLETED`, `FAILED`, `PAUSED`).
5. `NoteEntity` (`notes`) — Student Mode study notes stored locally.
6. `AdBlockExceptionEntity` (`ad_block_exceptions`) — User-configured domain allowlist entries for the ad blocker.

### Preferences DataStore (`PreferencesManager`)

Stores reactive `Flow` settings for:
- `selected_language` (default `"en"`)
- `theme_mode` (`"light"`, `"dark"`, `"system"`)
- `search_engine` (default Google HTTPS search URL)
- `is_ad_block_enabled` (default `true`)
- `is_data_saver_enabled` (default `false`)
- `is_incognito_mode` (default `false`)
- `homepage_url` (default `"about:blank"`)
- `is_first_launch` (default `true`)
- `font_size` (default `100`)

### Tab Session Storage (`TabManager`)

`TabManager` exposes `tabs`, `activeTabId`, and `activeTab` as `StateFlow`s synchronized with an internal lock:
- Associates each `TabState` with its `WebView` via `WeakReference<WebView>` to avoid memory leaks.
- Pauses inactive `WebView` instances on tab switch (`onPause()` / `onResume()`).
- Persists regular tabs via `TabSessionStorage` (`SharedPreferencesTabSessionStorage`), strictly excluding incognito tabs and re-validating restored URLs through `UrlValidator`.

---

## 4. WebView Lifecycle & Callbacks

1. `WebViewFactory.create(context, WebViewConfig)` instantiates and configures a hardened `WebView` based on incognito, data saver, desktop mode, and cookie flags.
2. `BharatWebViewClient` connects WebView navigation events to the UI/ViewModel layer through `BharatWebViewCallbacks` (`onPageStarted`, `onPageFinished`, `onSaveHistory`, `onAdBlocked`, `onPageError`, `onHttpError`, `onSslError`, `onExternalNavigation`).
3. `BharatWebChromeClient` reports progress, title, and favicon updates via `BharatWebChromeCallbacks` and delegates file choosers, runtime permissions, and user-initiated popup windows.
4. On tab closure, `WebViewFactory.destroyWebView(webView, clearPrivateData)` stops loading, detaches clients, optionally clears history/form data/cache, removes the view from its parent, and invokes `webView.destroy()`.

# Bharat Browser — Testing Plan & QA Checklist

This document outlines the testing strategy across unit tests, Android instrumentation tests, security verification, localization validation, and manual QA.

---

## 1. Automated Test Commands

```bash
# Static analysis & resource checks (missing translations, invalid XML, security lints)
./gradlew lint

# JVM unit tests
./gradlew testDebugUnitTest

# Instrumented UI & Room tests (requires emulator or connected device)
./gradlew connectedDebugAndroidTest
```

---

## 2. Unit Testing Scope (`app/src/test`)

### 2.1 `UrlValidator` Security & Parsing Tests
- **Valid URLs**: `https://india.gov.in`, schemeless `example.com`, IPv4 (`192.168.1.1`), IPv6 (`[::1]`), `localhost:8080`, `about:blank`, IDN/punycode domains.
- **Dangerous Schemes Rejected (`isSafeUrl == false`, `sanitizeUrl == "about:blank"`)**:
  - `javascript:alert(1)`
  - `java\tscript:alert(1)`, `java%73cript:alert(1)`, `\u200Bjavascript:alert(1)`
  - `data:text/html,<script>alert(1)</script>`
  - `file:///etc/passwd`, `content://...`, `vbscript:...`, `intent://...`
  - Malformed prefix `http:javascript:alert(1)`
- **Search Query Classification (`isSearchQuery`)**:
  - Multi-word phrases (`"bharat browser"`) → `true`
  - `?query` → `true`
  - Search operators (`site:gov.in`) → `true`
  - Valid domains (`ncert.nic.in`) → `false`
- **Government Domain Verification (`isGovernmentUrl`)**:
  - `https://www.digilocker.gov.in`, `https://ncert.nic.in`, `https://mygov.in` → `true`
  - `https://india.gov.in@evil.com` (userinfo spoofing) → `false`
  - `https://gov.in.evil.com` → `false`
  - `https://fake-gov.in` → `false`

### 2.2 `TabManager` Lifecycle & Session Tests
- Create, switch, and close tabs; verify `activeTab` shifts to adjacent tab when active tab is closed.
- Verify `closeAllTabs(incognitoOnly = true)` destroys only incognito tabs and preserves regular tabs.
- Verify `saveSession()` excludes incognito tabs and `restoreSession()` sanitizes unsafe persisted URLs to `""`.

### 2.3 `PreferencesManager` DataStore Tests
- Default emissions (`selectedLanguage == "en"`, `themeMode == "system"`, `isAdBlockEnabled == true`, `fontSize == 100`).
- Invalid `setThemeMode("invalid")` falls back to `"system"`.
- `clearAll()` resets preferences to defaults.

### 2.4 `AdBlockEngine` Tests (when implemented)
- Blocks known ad/tracker host and subdomains while allowing main-frame navigations.
- Honors domains present in `AdBlockExceptionEntity`.

---

## 3. Instrumentation & Database Tests (`app/src/androidTest`)

- **Room (`BharatDatabase`)**:
  - In-memory database tests for `BookmarkDao`, `HistoryDao`, `TabDao`, `DownloadDao`, `NoteDao`, and `AdBlockExceptionDao`.
  - Verify `DownloadStatus` `TypeConverter` handles unknown enum values safely (`DownloadStatus.PENDING`).
- **WebView Hardening (`WebViewFactory`)**:
  - Assert `allowFileAccess == false`, `allowContentAccess == false`, `allowFileAccessFromFileURLs == false`, `allowUniversalAccessFromFileURLs == false`.
  - Assert `mixedContentMode == WebSettings.MIXED_CONTENT_NEVER_ALLOW`.
  - Assert Incognito config sets `LOAD_NO_CACHE`, disables geolocation, and blocks third-party cookies.
- **Compose UI**:
  - Verify `BharatBrowserTheme` renders light and dark schemes cleanly.

---

## 4. Security & Penetration Checklist

- [ ] Confirm `javascript:` and `data:text/html` links inside web pages are blocked by `BharatWebViewClient.shouldOverrideUrlLoading`.
- [ ] Confirm `intent://` links cannot launch internal unexported components (`component == null`, `selector == null`, package != self) and strip URI permission grant flags.
- [ ] Confirm `onReceivedSslError` defaults to **Go Back** (`handler.cancel()`) and fails closed when no `Activity` exists.
- [ ] Confirm `onPermissionRequest` denies camera/microphone requests from plain `http://` origins (except `localhost` / `127.0.0.1`).
- [ ] Confirm Incognito tabs never write to `history` table or `TabSessionStorage`.
- [ ] Verify `FileProvider` only exposes `Download/` and `cache/` paths defined in `res/xml/file_paths.xml`.

---

## 5. Localization & Resource Checklist

- [ ] `./gradlew lint` reports **0** `MissingTranslation` or `ExtraTranslation` errors across `values`, `values-hi`, `values-bn`, `values-mr`, `values-ta`, and `values-te`.
- [ ] All parameterized strings (`%1$d`, `%1$s`) match identically across all 6 `strings.xml` files.
- [ ] Verify no text truncation or overlapping labels in Hindi, Bengali, Marathi, Tamil, and Telugu at default and 130% font scaling.
- [ ] Verify dark and light themes maintain readable contrast with `colors.xml` palette (`#FF0A1628`, `#FFFF6B00`, `#FF138808`).

---

## 6. Manual End-to-End Release Checklist

- [ ] Cold start → Onboarding flow → Language selection → Home screen loads smoothly.
- [ ] Omnibox search query opens selected search engine; domain input opens HTTPS site.
- [ ] Multiple tabs + Incognito tab switching, closing, and app restart session restore (regular tabs restored, incognito cleared).
- [ ] Bookmarks add/edit/delete and History date grouping (`Today`, `Yesterday`, `This week`, `Older`) & clear all.
- [ ] File download completes, opens via `FileProvider`, and shares cleanly.
- [ ] Government Hub, Student Mode, and Farmer Mode portals load and display disclaimers accurately.

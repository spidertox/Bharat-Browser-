# Bharat Browser — Privacy Policy

**Effective Date:** January 1, 2026  
**Applies to:** Bharat Browser Android Application (`com.bharat.browser`)

Bharat Browser is built on a simple principle: **your browsing belongs to you.** We do not collect, sell, rent, or transmit your personal browsing activity to any developer-controlled server.

---

## 1. Zero Telemetry & No Data Collection

Bharat Browser operates **without analytics SDKs, crash-reporting trackers, advertising identifiers, or user accounts**:

- We do **not** collect your browsing history, search queries, bookmarks, or downloaded file lists.
- We do **not** transmit device identifiers, IP logs, or usage telemetry to Bharat Browser servers.
- All ad & tracker filtering runs **locally on your device** without sending visited URLs to remote filtering services.

---

## 2. Data Stored Locally on Your Device

To provide core browser features, Bharat Browser stores the following data **strictly on your device** inside private app storage (`BharatDatabase` and `PreferencesManager` DataStore):

| Data Type | Purpose | Storage Location |
| :--- | :--- | :--- |
| **Bookmarks** | One-tap access to saved sites | Local Room DB (`bookmarks`) |
| **Browsing History** | Revisit recently opened pages | Local Room DB (`history`) |
| **Open Tabs** | Restore regular browsing sessions | Local Room DB / SharedPreferences |
| **Downloads Metadata** | Track downloaded files and status | Local Room DB (`downloads`) |
| **Study Notes** | Student Mode personal notes | Local Room DB (`notes`) |
| **Ad-Block Exceptions** | Sites where ad blocking is paused | Local Room DB (`ad_block_exceptions`) |
| **App Preferences** | Language, theme, font size, search engine, Data Saver, Ad-Block toggle | Local Preferences DataStore |

You can clear history, cookies, cache, form data, or reset preferences directly from **Settings → Privacy & Security → Clear browsing data**, or by uninstalling the app.

---

## 3. Incognito Mode

When browsing in an **Incognito Tab**:

- **No History Saved**: `BharatWebViewClient` skips `onSaveHistory` when `isIncognito` is `true`.
- **No Disk Tab Persistence**: `TabManager.saveSession()` explicitly filters out incognito tabs (`filterNot { it.isIncognito }`).
- **No Cache & No Third-Party Cookies**: `WebViewFactory` configures `WebSettings.LOAD_NO_CACHE` and disables third-party cookies and geolocation retention.
- **Automatic Cleanup on Close**: Closing an incognito tab invokes `WebViewFactory.destroyWebView(webView, clearPrivateData = true)`, clearing WebView history, form data, and cache.

---

## 4. Permissions & Why They Are Requested

- **Internet / Network State**: Required to load web pages and check connectivity.
- **Microphone (`RECORD_AUDIO`)**: Used only when you initiate Voice Search or grant a trusted HTTPS site microphone access via prompt.
- **Location (`ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`)**: Disabled in WebView by default; requested only when you explicitly approve a site geolocation prompt or use location-based weather in Farmer Mode.
- **Legacy Storage (`WRITE_EXTERNAL_STORAGE`, maxSdkVersion 28)**: Used only on Android 9 and below to save downloaded files to the public `Download/` directory.

---

## 5. Third-Party Websites & Services

When you visit websites, use your chosen search engine (Google, DuckDuckGo, Bing, or Startpage), or open links in Government Hub / Farmer Mode, those external sites operate under their own privacy policies. Bharat Browser blocks third-party cookies by default and enables Android Safe Browsing where supported.

---

## 6. Contact & Transparency

Bharat Browser is open source under the MIT License. You can audit all data handling, storage schemas, and network calls directly in the source repository.

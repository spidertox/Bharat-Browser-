# Bharat Browser — Ad & Tracker Blocking Design

Bharat Browser includes an on-device ad and tracker blocking architecture designed to speed up page loads, reduce mobile data consumption, and protect user privacy without relying on any remote proxy or cloud filtering server.

---

## 1. Interception Architecture

Request filtering is integrated directly into `BharatWebViewClient.shouldInterceptRequest(view, request)`:

```text
WebView Subresource Request (script, image, xhr, iframe)
        │
        ▼
BharatWebViewClient.shouldInterceptRequest()   [Background Thread]
        │
        ├── request.isForMainFrame == true ──► Allow (never block top-level navigation)
        │
        └── subresource request
                │
                ▼
        AdBlockEngine.shouldBlock(requestUrl, currentPageUrl)
                │
                ├── false (allowed or exception site) ──► super.shouldInterceptRequest()
                │
                └── true (matched ad/tracker rule)
                        ├── mainHandler.post { callbacks.onAdBlocked(requestUrl) }
                        └── return AdBlockEngine.createBlockedResponse()
```

### Key Thread-Safety & Correctness Rules

1. **Background-Thread Execution**: `shouldInterceptRequest` executes on WebView's network/IO thread. `BharatWebViewClient` tracks `currentPageUrl` in a `@Volatile` field rather than calling `view.url` on a background thread (which would violate Android WebView threading rules).
2. **Main-Frame Bypass**: Requests where `req.isForMainFrame == true` are never blocked by `AdBlockEngine` so users can explicitly navigate to any URL they type or tap.
3. **Empty Response Substitution**: `AdBlockEngine.createBlockedResponse()` returns a zero-byte `WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))`, cleanly terminating the blocked subresource load without triggering network errors on the host page.
4. **Main-Thread UI Metrics**: Blocked event notifications (`callbacks.onAdBlocked(requestUrl)`) are dispatched onto `Handler(Looper.getMainLooper())` to safely update blocked counters in the UI/ViewModel.

---

## 2. Contract & Persistence

### `AdBlockEngine` Interface (`BharatWebViewClient.kt`)

```kotlin
interface AdBlockEngine {
    fun shouldBlock(requestUrl: String, pageUrl: String?): Boolean

    fun createBlockedResponse(): WebResourceResponse =
        WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
}
```

### User Toggle (`PreferencesManager`)

- `PreferencesManager.isAdBlockEnabled: Flow<Boolean>` (enabled by default: `true`).
- Toggled in **Settings → Privacy & Security / Ad Blocker**.

### Per-Site Exceptions (`AdBlockExceptionEntity` & `AdBlockExceptionDao`)

Users can allow ads on trusted sites via the `ad_block_exceptions` Room table:

| Column | Type | Purpose |
| :--- | :--- | :--- |
| `id` | `Long` (auto-generated PK) | Unique row identifier |
| `domain` | `String` | Normalized host/domain (e.g., `example.com`) |
| `isAllowed` | `Boolean` (default `true`) | Indicates the domain is exempted from blocking |
| `addedAt` | `Long` | Unix timestamp when the exception was created |

---

## 3. Recommended Rule-Matching Pipeline (Implementation Guide)

When implementing `AdBlockEngine` on top of the existing `BharatWebViewClient` and `AdBlockExceptionDao` hooks:

1. **Global Toggle Check**: If `isAdBlockEnabled` is `false`, return `false` immediately.
2. **Exception Lookup**: Extract `pageHost = UrlValidator.extractDomain(pageUrl)` and check against an in-memory `Set<String>` synced from `AdBlockExceptionDao` (matching exact host or parent domain). If exempted, return `false`.
3. **Host Extraction & Suffix Matching**: Extract `requestHost = UrlValidator.extractDomain(requestUrl)`. Check `requestHost` and its parent domain suffixes (e.g., `ads.tracker.example.com` → `tracker.example.com` → `example.com`) in $O(k)$ hash lookups (where $k$ is the number of DNS labels) against a preloaded blocklist `HashSet<String>`.
4. **First-Party Preservation**: Optionally allow first-party same-domain assets unless explicitly matched by tracker path/script rules so core site functionality does not break.
5. **Zero Network Overhead**: Load the bundled host blocklist once on `Dispatchers.IO` into an immutable in-memory set at startup.

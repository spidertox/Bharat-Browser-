# Bharat Browser — Security Architecture

Bharat Browser treats every loaded web page and external link as untrusted input. Security controls are enforced across URL parsing, WebView configuration, navigation interception, SSL handling, and Android Intent dispatch.

---

## 1. URL & Scheme Validation (`UrlValidator`)

All omnibox inputs, restored tab URLs, and navigation targets pass through `com.bharat.browser.core.security.UrlValidator`:

- **Allowlisted Web Schemes**: Only `http`, `https`, and exact `about:blank` are permitted for WebView navigation.
- **Dangerous Scheme Blocking**: Explicitly rejects `javascript:`, `vbscript:`, `data:`, `file:`, `content:`, `blob:`, `jar:`, `view-source:`, `ftp:`, `ftps:`, `chrome:`, `intent:`, `android-app:`, and other non-web schemes.
- **Obfuscation Defense**: Strips ASCII control characters (`\u0000`–`\u001F`, `\u007F`) and zero-width characters (`\u200B`–`\u200D`, `\uFEFF`), collapses whitespace, and URL-decodes scheme prefixes to defeat bypasses such as `java\tscript:` or `java%73cript:`.
- **Malformed Scheme Rejection**: Rejects scheme-relative anomalies such as `http:javascript:alert(1)` by requiring `//` after `http:` or `https:`.
- **Host & IDN Validation**: Validates IPv4/IPv6 literals, `localhost`, and punycode-normalized DNS labels (`IDN.toASCII`).
- **Government Domain Verification (`isGovernmentUrl`)**:
  - Matches strictly at exact domain or subdomain boundaries against `gov.in`, `nic.in`, `mil.in`, `mygov.in`, `sansad.in`, and `gov`.
  - Rejects URLs containing `userInfo` (`@`) to prevent credential-spoofing phishing links like `https://india.gov.in@evil.com`.

---

## 2. Hardened `WebView` Defaults (`WebViewFactory`)

Every `WebView` created via `WebViewFactory.create` / `configure` applies the following baseline:

| Setting | Configured Value | Security Purpose |
| :--- | :--- | :--- |
| `allowFileAccess` | `false` | Prevents web pages from reading local device files (`file://`). |
| `allowContentAccess` | `false` | Blocks `content://` provider access from WebView content. |
| `allowFileAccessFromFileURLs` | `false` | Disables cross-file reads from file origins. |
| `allowUniversalAccessFromFileURLs` | `false` | Prevents local file origins from making cross-origin requests. |
| `mixedContentMode` | `MIXED_CONTENT_NEVER_ALLOW` | Blocks insecure HTTP subresources on HTTPS pages. |
| `safeBrowsingEnabled` | `true` (Android 8.0+) | Enables Google Safe Browsing checks on supported devices. |
| `javaScriptCanOpenWindowsAutomatically` | `false` | Blocks unprompted pop-up windows from scripts. |
| `mediaPlaybackRequiresUserGesture` | `true` | Prevents unsolicited autoplay media. |
| `setGeolocationEnabled` | `false` by default (always `false` in Incognito) | Requires explicit user consent and runtime permission. |
| `setAcceptThirdPartyCookies` | `false` by default (`blockThirdPartyCookies = true`) | Reduces cross-site tracking across domains. |

---

## 3. Navigation, SSL & Intent Redirection Protection (`BharatWebViewClient`)

- **Main-Frame & Subresource Filtering**: `shouldOverrideUrlLoading` validates `http`/`https` URLs via `UrlValidator.isSafeUrl` and blocks unrecognized schemes.
- **External Schemes (`tel:`, `mailto:`)**: Only honored when `isForMainFrame || hasGesture()`, preventing background iframes from triggering dialers or mail clients.
- **Intent URI Hardening (`handleIntentScheme`)**:
  - Clears `component` and `selector` on parsed `Intent`s to prevent Intent Redirection attacks against internal or unexported app components.
  - Strips URI grant flags (`FLAG_GRANT_READ_URI_PERMISSION`, `FLAG_GRANT_WRITE_URI_PERMISSION`, `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`, `FLAG_GRANT_PREFIX_URI_PERMISSION`).
  - Verifies the resolved target package is not Bharat Browser itself (`packageName != context.packageName`) before launching.
  - Falls back to `browser_fallback_url` only if it passes `UrlValidator.isSafeUrl`.
- **SSL Error Handling (`onReceivedSslError`)**:
  - Fails closed (`handler.cancel()`) when no live `Activity` context is available.
  - Presents a clear warning dialog identifying the failing domain and specific `SslError` reason, defaulting to **Go Back** (`handler.cancel()`).
- **Safe HTML Error Pages**: Escapes all dynamic text (`&`, `<`, `>`, `"`, `'`) and sanitizes retry links before rendering local error HTML.

---

## 4. Permission & Dialog Isolation (`BharatWebChromeClient`)

- **Secure Origin Check for Camera/Mic**: `showSitePermissionDialog` denies `PermissionRequest` automatically unless the origin is `https://` (or `http://localhost` / `http://127.0.0.1`) and only permits explicit capture/DRM resources (`RESOURCE_VIDEO_CAPTURE`, `RESOURCE_AUDIO_CAPTURE`, `RESOURCE_PROTECTED_MEDIA_ID`).
- **Runtime Permission Verification**: Checks and requests Android runtime permissions (`CAMERA`, `RECORD_AUDIO`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`) before granting WebView access.
- **Gesture-Gated Popups**: `onCreateWindow` rejects popup creation unless `isUserGesture == true`.
- **File Chooser Hygiene**: Clears stale `ValueCallback<Array<Uri>>` references so web file inputs cannot lock up.

---

## 5. Network & File Sharing Configuration

- **Network Security (`res/xml/network_security_config.xml`)**: Configured with `cleartextTrafficPermitted="true"` and system trust anchors so standard `http://` public websites can still load in WebView when visited by the user, while `WebViewFactory` strictly enforces `MIXED_CONTENT_NEVER_ALLOW` on HTTPS pages and validates URLs before loading.
- **Scoped File Sharing (`res/xml/file_paths.xml`)**: `FileProvider` exposes only `Download/` on external storage and the app cache directory, with `exported="false"` and `grantUriPermissions="true"`.

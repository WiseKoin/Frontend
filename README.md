# WiseKoin Android App

Jetpack Compose mobile application for the WiseKoin financial management platform.

[![Latest release](https://img.shields.io/github/v/release/WiseKoin/Frontend?label=release&color=16684F)](https://github.com/WiseKoin/Frontend/releases/latest)
[![Android CI](https://github.com/WiseKoin/Frontend/actions/workflows/ci.yml/badge.svg)](https://github.com/WiseKoin/Frontend/actions/workflows/ci.yml)
[![Downloads](https://img.shields.io/github/downloads/WiseKoin/Frontend/total?label=downloads&color=16684F)](https://github.com/WiseKoin/Frontend/releases)
[![License: MIT](https://img.shields.io/badge/license-MIT-16684F.svg)](LICENSE)
![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)

## Download

**[Download WiseKoin v1.0.1 (APK)](https://github.com/WiseKoin/Frontend/releases/download/v1.0.1/WiseKoin-v1.0.1.apk)** for Android 7.0 or later.
See all versions and release notes on the [Releases page](https://github.com/WiseKoin/Frontend/releases), or visit the [website](https://wisekoin.pages.dev).

1. Download the `.apk` on your phone and open it. If Android asks, allow installs from your browser or file manager.
2. Optionally verify the file against `SHA256SUMS.txt` on the release page.
3. Future versions install over this one and keep your account.

The `.aab` file on the release page is for app stores and cannot be installed directly.

## Project Title

**WiseKoin** — Financial Tracking and Planning Mobile Application

## Demo Video

[Demo Video](#) <!-- Replace with actual link -->

## Tech Stack

- **Language:** Kotlin 2.1.0
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 36
- **UI Framework:** Jetpack Compose (Compose BOM 2025.02.00)
- **Navigation:** Jetpack Navigation Compose 2.8.7
- **Architecture:** MVVM (Model-View-ViewModel)
- **Networking:** Retrofit 2.11.0 + OkHttp 4.12.0
- **Image Loading:** Coil 2.7.0
- **Camera:** CameraX 1.3.4
- **Observability:** Sentry Android error monitoring and tracing
- **Local Storage:** Android Keystore-backed encrypted session storage (TokenManager)
- **Build Tool:** Gradle 9.2.1 (AGP 9.2.1)

## Screens

| Screen                 | Route                  | Description                                      |
|------------------------|------------------------|--------------------------------------------------|
| Login                  | `login`                | Email/password login                             |
| Register               | `register`             | New user registration                            |
| Overview               | `overview`             | Dashboard with wallet balance and recent activity|
| Expenses               | `expenses`             | Transaction list with filters and monthly stats  |
| Savings Goals          | `savings`              | List of savings goals with progress              |
| Create Goal            | `create_goal`          | Create a new savings goal                        |
| Add Funds              | `add_funds/{goalId}`   | Add funds to an existing goal                    |
| Debt Management        | `debt`                 | List of debts (lent/borrowed)                    |
| Add Transaction        | `add_transaction`      | Manual transaction entry                         |
| Scan Receipt           | `scan_receipt`         | Camera-based receipt photo capture               |
| Confirm Receipt        | `confirm_receipt`      | Review and confirm AI-extracted receipt data     |
| Voice Recording        | `voice_recording`      | Voice input for transaction entry                |
| Profile                | `profile`              | User profile and logout                          |
| Bank Notifications     | `bank_notifications`   | Review transactions detected from finance-app notifications |

## API Integration

Debug builds default to `http://10.0.2.2:8080/` for the Android emulator. Override that value with the `WISEKOIN_DEBUG_API_BASE_URL` environment variable or Gradle property when using a physical device or another development backend.

Release builds require `WISEKOIN_API_BASE_URL` to be an HTTPS URL ending in `/`. Set it as an environment variable locally and as the `WISEKOIN_API_BASE_URL` repository secret for the release workflow. Release builds fail fast when it is absent or invalid.

Store-distributable builds are signed by Gradle only when all four external signing values are present. The release workflow requires them, materializes the keystore in the runner's temporary directory, builds with R8 and resource shrinking, verifies both signatures, and uploads only the verified artifacts. Keystores and passwords must never be committed.

To ship a version, publish a GitHub Release with a `v`-prefixed tag (for example `gh release create v1.0.0 --generate-notes`). The `Build Android release` workflow runs on the `release: published` event and attaches `WiseKoin-<tag>.apk`, `WiseKoin-<tag>.aab`, and `SHA256SUMS.txt` to that release. Running the workflow manually builds artifacts only, unless you give it a `release_tag`.

```bash
# PowerShell example
$env:WISEKOIN_API_BASE_URL = "https://api.example.com/"
$env:WISEKOIN_RELEASE_STORE_FILE = "C:\secure\wisekoin-release.jks"
$env:WISEKOIN_RELEASE_STORE_PASSWORD = "..."
$env:WISEKOIN_RELEASE_KEY_ALIAS = "wisekoin"
$env:WISEKOIN_RELEASE_KEY_PASSWORD = "..."
./gradlew assembleRelease bundleRelease
```

Omit all four `WISEKOIN_RELEASE_*` values to produce an unsigned local R8 build for verification. Supplying only some signing values fails fast.

## Sentry monitoring

The Android client reports to the separate `wisekoin-android` Sentry project. The SDK
is disabled when `SENTRY_DSN` is unset. Debug builds sample all traces for local
verification; release builds use a 10% trace sample rate and require `SENTRY_DSN`.

Automatic collection of user identity and IP enrichment, cookies, request and response
headers, HTTP bodies, query parameters, GraphQL data, file paths, additional dynamic
device context, and Logcat breadcrumbs is disabled because WiseKoin handles financial
data. Screenshots, view hierarchy attachments, profiling, logs, and session replay are
not enabled.

Distributed tracing headers are restricted to the configured WiseKoin API base URL, so
they are not attached to unrelated third-party requests.

Release builds upload their R8 mapping and Kotlin source context only when
`SENTRY_AUTH_TOKEN` is available. Configure these GitHub Actions repository secrets:

```text
SENTRY_DSN=<wisekoin-android project DSN>
SENTRY_AUTH_TOKEN=<Sentry org/project release upload token>
```

The authentication token is build-time only and must never be embedded in the APK or
committed. Local debug verification can set `SENTRY_DSN` as an environment variable or
Gradle property.

### API Services

- `AuthApiService` — login, register, refresh, logout
- `UserApiService` — get/update profile
- `WalletApiService` — list/create wallets
- `CategoryApiService` — CRUD categories
- `TransactionApiService` — CRUD transactions, monthly stats
- `DebtApiService` — CRUD debts, repayments
- `GoalApiService` — CRUD goals, fund goals
- `ReceiptApiService` — upload receipt image for AI extraction
- `RetrofitClient` — authenticated client with automatic single-retry token refresh

### Bank-notification tracking

Bank-notification tracking is opt-in and requires Android notification-listener access. The pilot uses explicit, versioned parsers for VCB Digibank, MB Bank, Techcombank Mobile, and MoMo rather than fuzzy app-name matching. WiseKoin extracts a transaction candidate locally and immediately discards the original notification text. Only the amount, currency, direction, allowlisted source, parser version, timestamp, hashed source reference, and backend suggestion ID enter an Android Keystore-encrypted, account-scoped review queue.

Candidates synchronize as pending backend suggestions but are never created as transactions automatically. The user must confirm an owned wallet and category before the existing authenticated transaction API is called with a stable idempotency key. Pending candidates expire after 14 days, the queue is capped at 100 items, duplicate notifications are ignored, and switching accounts or logging out clears and disables the queue. The encrypted queue is excluded from Android backup and device transfer.

When notification permission is granted, a privacy-redacted local alert deep-links to the matching review dialog. Parser outcome counters are synchronized without notification content so the pilot can measure coverage, parse failures, duplicates, confirmations, and false-positive rejections.

### Money and time contract

- API and UI-domain monetary values remain `BigDecimal`. Display and input use the device locale, ISO 4217 fraction digits (capped at the backend-supported four places), and `HALF_EVEN` rounding. VND therefore has zero fraction digits; currencies such as USD retain two.
- `transactionDate` is an ISO-8601 user-local wall time without an offset, matching the current backend DTO. Android uses the device system zone for fallback timestamps and sends that IANA zone separately with receipt/voice extraction. Neither side should reinterpret this field as UTC.

## Build and Run

```bash
# Build debug APK
./gradlew assembleDebug

# Install on connected device/emulator
adb install app/build/outputs/apk/debug/app-debug.apk
```

Or open in Android Studio and click **Run**.

## Screenshots

<!-- Add screenshots here when available -->

## Testing

```bash
# Unit tests
./gradlew test

# Instrumented tests (requires connected device/emulator)
./gradlew connectedDebugAndroidTest
```

## License

WiseKoin is released under the [MIT License](LICENSE). Copyright (c) 2026 WiseKoin.

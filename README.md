<div align="center">

<img src="desktop/src/main/composeResources/drawable/app_icon.png" width="108" alt="Inventor Tech Cloud Drive logo">

# Inventor Tech Cloud Drive

**Private, zero-server cloud storage built on your own Telegram account — for Windows, Linux, macOS, and Android.**

Owned and maintained by **Inventor Tech**.

[![Version](https://img.shields.io/badge/version-1.8.1-3E63DD?style=for-the-badge)](https://github.com/jakir-hossen-4928/inventor-tech-cloud-storage)
[![Android](https://img.shields.io/badge/Android-8.0%2B-12A150?style=for-the-badge&logo=android&logoColor=white)](#requirements)
[![Windows](https://img.shields.io/badge/Windows-10%2B-0078D4?style=for-the-badge&logo=data:image/svg%2Bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0id2hpdGUiPjxwYXRoIGQ9Ik0wIDMuNDQ5IDkuNzUgMi4xdjkuNDUxSDB6bTEwLjk0OS0xLjUwMUwyNCAwdjExLjRIMTAuOTQ5ek0wIDEyLjZoOS43NXY5LjQ1MUwwIDIwLjY5OXptMTAuOTQ5IDBIMjRWMjRsLTEzLjA1MS0xLjgwMXoiLz48L3N2Zz4%3D)](#requirements)
[![Linux](https://img.shields.io/badge/Linux-x86__64-FCC624?style=for-the-badge&logo=linux&logoColor=black)](#requirements)
[![macOS](https://img.shields.io/badge/macOS-Apple%20Silicon-17171A?style=for-the-badge&logo=apple&logoColor=white)](#requirements)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Compose%20Multiplatform-Material%203-3E63DD?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
[![License](https://img.shields.io/badge/License-Apache%202.0%20%7C%20MIT-0F7F57?style=for-the-badge)](NOTICE)

<br>

[Overview](#overview) · [Screenshots](#screenshots) · [Features](#features) · [Quick Start](#quick-start) · [Packaging](#packaging) · [Architecture](#architecture) · [Security](#security-model) · [Testing](#testing) · [License](#license)

</div>

---

## Overview

**Inventor Tech Cloud Drive** turns a private Telegram channel on your own account into a fast, organized, cross-platform cloud drive.

- **No third-party backend:** Files go straight between your device and Telegram via TDLib.
- **No account lock-in:** Bring your own Telegram API credentials (`api_id` and `api_hash`).
- **Offline-ready index:** A local Room database keeps browsing, search, and folder navigation instant.
- **One codebase, four platforms:** Built with Kotlin Multiplatform and Compose Multiplatform for Windows, Linux, macOS, and Android.

<p align="right"><sub>Additional translations: <a href="docs/README.id.md">Bahasa Indonesia</a> · <a href="docs/README.de.md">Deutsch</a> · <a href="docs/README.es.md">Español</a> · <a href="docs/README.fr.md">Français</a> · <a href="docs/README.it.md">Italiano</a> · <a href="docs/README.pt-BR.md">Português (BR)</a> · <a href="docs/README.ru.md">Русский</a> · <a href="docs/README.ar.md">العربية</a> · <a href="docs/README.hi.md">हिन्दी</a> · <a href="docs/README.ja.md">日本語</a> · <a href="docs/README.zh-CN.md">简体中文</a> · <a href="docs/README.ko.md">한국어</a></sub></p>

---

## Screenshots

### Desktop Dashboard

| Light Theme | Dark Theme |
| :---: | :---: |
| <img src=".github/screenshots/desktop-light.png" alt="Inventor Tech Cloud Drive desktop dashboard in light mode" width="100%"> | <img src=".github/screenshots/desktop-dark.png" alt="Inventor Tech Cloud Drive desktop dashboard in dark mode" width="100%"> |

### Mobile Experience

<div align="center">
  <img src=".github/screenshots/1.png" width="23%" alt="Home screen">
  <img src=".github/screenshots/2.png" width="23%" alt="Files browser">
  <img src=".github/screenshots/3.png" width="23%" alt="Gallery view">
  <img src=".github/screenshots/4.png" width="23%" alt="Settings screen">
</div>

---

## Features

| Capability | Description |
| --- | --- |
| **Desktop Dashboard** | Calm light/dark workspace with collapsible sidebar, unified KPI strip, attention chips, quick-access folders, recent files, segmented storage breakdown, and transfer activity. |
| **Automatic Backup** | Back up selected folders on a schedule with exclusion patterns, versioning options, and Wi-Fi / charging rules on Android. |
| **No File Size Limit** | Large files are automatically split across multiple Telegram messages and transparently reassembled on download. |
| **Reliable Transfer Queue** | Parallel uploads and downloads with pause, resume, priority scheduling for user downloads, retry handling, and reboot recovery. |
| **End-to-End Encryption** | Optional per-drive AES-256-GCM encryption for file bodies, names, captions, and folder trees using a passphrase-backed recovery key. |
| **Streaming & Previews** | Stream audio and video directly from Telegram with seeking (including encrypted media), plus inline previews for images, text, ZIP archives, and PDFs (Android). |
| **Multiple Drives** | Maintain separate private channels for personal, team, or department workspaces under one Telegram account. |
| **Full File Manager** | Nested folders, favorites, search, hidden/archived collections, trash, bulk actions, and share-sheet imports. |
| **Device Security** | Biometric app lock, screenshot blocking (Android), platform-wrapped credential storage (Android Keystore, Windows DPAPI, or local file key). |

---

## Requirements

- **Platforms:** Windows 10/11 (64-bit), Linux `x86_64`, macOS (Apple Silicon), or Android 8.0+ (API 26+)
- **Telegram account:** Active account with permission to create private channels
- **Telegram API credentials:** Free `api_id` and `api_hash` from [my.telegram.org](https://my.telegram.org) under **API development tools**

> Credentials are entered at runtime, stored encrypted on device, never logged, and only sent to Telegram.

---

## Quick Start

### 1. Clone the repository

```bash
git clone https://github.com/jakir-hossen-4928/inventor-tech-cloud-storage.git
cd inventor-tech-cloud-storage
```

### 2. Run from source

```bash
# Desktop (Windows, Linux, macOS)
./gradlew :desktop:run

# Android
./gradlew :android:installDebug
```

On Windows PowerShell, use `.\gradlew.bat` instead of `./gradlew`.

### 3. First-time setup inside the app

1. Enter your Telegram `api_id` and `api_hash`.
2. Sign in using your phone number + code or **QR code**.
3. Create or select a private drive channel.
4. Optionally enable **Encrypt uploads** and save your recovery passphrase.

> **Prebuilt TDLib included:** Android uses [`tdlibx/td`](https://github.com/tdlibx/td) and desktop uses [`tdlight-java`](https://github.com/tdlight-team/tdlight-java). No manual C++ toolchain setup is required.

---

## Packaging

Desktop installers require a full JDK 21 containing `jpackage`. Pass `-PdesktopJavaHome=/path/to/jdk-21` or set `desktopJavaHome` in `~/.gradle/gradle.properties`.

```powershell
# Windows (PowerShell)
$jdk = 'C:\Program Files\Eclipse Adoptium\jdk-21'
.\gradlew.bat :desktop:createDistributable :desktop:packageMsi "-PdesktopJavaHome=$jdk" --max-workers=1
```

```bash
# Other desktop targets
./gradlew :desktop:packageExe           # Windows .exe installer
./gradlew :desktop:packageDebUser       # Linux .deb with system dependencies
./gradlew :desktop:packageRpmUser       # Linux .rpm with system dependencies
./gradlew :desktop:packageAppImage      # Linux AppImage (bundles libVLC)
./gradlew :desktop:packageDmg           # macOS .dmg (Apple Silicon)
./gradlew :desktop:createDistributable  # Portable app folder
```

See [docs/INVENTOR-TECH-WINDOWS.md](docs/INVENTOR-TECH-WINDOWS.md) for Windows-specific installation, build, and troubleshooting notes.

---

## Architecture

Clean Architecture + MVVM across four Gradle modules with strict dependency boundaries (`presentation → domain ← data`, with `core` shared by both sides):

```text
inventor-tech-cloud-storage/
├── shared/          # KMP core: storage engine, AES-GCM crypto, sync, transfer queue
│   ├── commonMain/      # Domain models, repositories, Room DAOs, use cases
│   ├── jvmCommonMain/   # Shared JVM transfer drainer, crypto, update client
│   ├── androidMain/     # Android MIME, logging, delete consent, APK helpers
│   └── desktopMain/     # tdlight client and desktop platform implementations
├── ui/              # KMP UI: Compose Multiplatform screens, theme, resources
│   ├── commonMain/      # Localized Compose strings & branding assets
│   ├── jvmCommonMain/   # Dashboard, sidebar, command bar, files, settings, theme
│   ├── androidMain/     # Android scrollbars, glass effects, insets, dynamic color
│   └── desktopMain/     # Desktop scrollbars, drag-and-drop, window helpers
├── android/         # Android shell: Keystore, MediaStore, WorkManager, Media3 player
├── desktop/         # Desktop shell: tray, DPAPI/file ciphers, libVLC, jpackage
└── docs/            # Windows guide, verification notes, and translated READMEs
```

**Core Stack:** Kotlin 2.4 · Coroutines · Compose Multiplatform · Material 3 · Koin · Room KMP · DataStore · WorkManager · Paging 3 · Media3 · Coil · TDLib / tdlight

---

## Security Model

| Layer | Protection |
| --- | --- |
| **On device** | TDLib database, Telegram API credentials, and proxy credentials are encrypted using platform-wrapped keys (Android Keystore, Windows DPAPI, or local file key on Linux/macOS). Thumbnails are AES-GCM encrypted by default. |
| **In Telegram** | With **Encrypt uploads** enabled, Telegram only stores ciphertext bytes, random filenames, encrypted captions, and an encrypted folder tree. |
| **Key custody** | Content keys are randomly generated per drive and wrapped by the device master key. They never leave the device unwrapped. |
| **Recovery** | Content keys can be backed up to your private channel sealed with your passphrase (`PBKDF2`, 600,000 iterations). |

> **Important:** The recovery passphrase cannot be reset. Keep it somewhere safe and avoid writing it directly in your hint.

---

## Good to Know

- **Forwarded files:** Forward documents directly into your private drive channel in Telegram and refresh the app to index them without re-uploading. (Compressed media messages are skipped; send as *File/Document*.)
- **Renaming:** Because Telegram does not rename sent documents in place, renames update the caption manifest used during index rebuilds.
- **Resuming transfers:** Downloads always resume. Single-message uploads restart if paused, while split uploads resume from the last completed part.
- **Existing profile compatibility:** The desktop app preserves the existing local data directory (`%APPDATA%\TeleDrive`, `~/.local/share/TeleDrive`, `~/Library/Application Support/TeleDrive`) so existing sessions and indexed databases continue working seamlessly.

---

## Testing

```bash
# Shared logic, crypto, sync, transfer queue & desktop UI tests
./gradlew :shared:desktopTest :ui:desktopTest

# Desktop DI graph and platform seams
./gradlew :desktop:test

# Android unit tests & compilation
./gradlew :android:compileDebugKotlin
./gradlew testDebugUnitTest
```

To export desktop dashboard QA screenshots during `:ui:desktopTest`, set `INVENTOR_TECH_QA_SCREENSHOTS` to an output folder before running the test task.

---

## Contributing

Contributions are welcome! Please keep the module dependency rules intact, follow the surrounding Kotlin/Compose style, and include unit tests for changes in `shared/` or desktop UI flows in `ui/`.

---

## License

This repository uses **dual/layered open-source licensing** to respect both upstream obligations and Inventor Tech's original contributions:

- **Apache License 2.0** — [`LICENSE`](LICENSE): Applies to the base codebase, upstream components (`Copyright 2026 Mahmudul Hasan Khan`), and modifications integrated into Apache-2.0 files (`Modifications Copyright 2026 Inventor Tech (Jakir Hossen)`).
- **MIT License** — [`LICENSE-MIT`](LICENSE-MIT): Applies to original contributions, the desktop dashboard redesign, branding assets, and documentation authored by **Inventor Tech (Jakir Hossen)** where separable from Apache-2.0-licensed files.
- **Third-Party Notices** — [`NOTICE`](NOTICE): Full attribution summary including `TDLib` (BSL-1.0), `tdlibx/td` (Apache-2.0), and `tdlight-java` (Apache-2.0).

---

<div align="center">
  <sub>© 2026 <strong>Inventor Tech</strong> · Independent software, not affiliated with or endorsed by Telegram.</sub>
</div>

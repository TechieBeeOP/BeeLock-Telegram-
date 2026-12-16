# BeeLock — Personal Encrypted Vault, File Manager & Telegram Cloud

BeeLock is an open-source-style Android 15–17 file manager, encrypted Private Vault, and personal Telegram Cloud workspace built with Kotlin, Jetpack Compose, and Material 3 accented by controlled Liquid Glass surfaces. It combines full device storage management, on-device AES-256-GCM vault encryption with BiometricPrompt protection, and a TDLib-ready personal Telegram Cloud architecture (`api_id` / `api_hash`) with zero third-party backend servers.

## User Review & Critical Decisions

> [!IMPORTANT]
> The following architectural and design decisions were confirmed during clarification and establish the foundation for implementation:

- **Confirmed Decision 1 — Full Internal Storage + Media Access**: BeeLock will request All Files Access (`MANAGE_EXTERNAL_STORAGE`) for direct browsing of `/storage/emulated/0` folders (`DCIM`, `Download`, `Documents`, etc.) alongside MediaStore indexing for Photos, Videos, and Audio, while providing a smooth Storage Access Framework (SAF) / MediaStore fallback before permission is granted.
- **Confirmed Decision 2 — TDLib-Ready Cloud Adapter & Local Cloud Store**: BeeLock will ship a clean `TelegramCloudRepository` interface, a hardware-Keystore-protected personal credentials manager (`api_id`, `api_hash`, phone, session status), and a `TdLibClientAdapter` boundary ready for native TDLib `.aar` wiring, backed immediately by a persistent Room + app-sandbox cloud store so folders, uploads, sync, stars, recent items, and download cache are fully functional out of the box.
- **Confirmed Decision 3 — BeeLock Brand Artwork Across Launcher & UI**: The attached BeeLock bee-and-shield artwork will be packaged as the adaptive launcher icon (`mipmap-anydpi-v26` + density-specific round/square PNGs) and integrated into in-app brand headers, the Cloud identity card, Private Vault header, and About BeeLock screen.

---

## 1. Overview & Core Concept

- **What It Does**: BeeLock unifies three workflows in one fast, tactile workspace:
  1. **Device File Management & Cleanup**: Browse internal storage folders, filter media by category (Images, Videos, Audio, People/Faces metadata, Starred), run live search, analyze storage usage, deduplicate identical files by SHA-256 hash, clean large files (>50 MB), manage a 30-day Recycle Bin, and compress selections into real `.zip` archives in Downloads.
  2. **Personal Telegram Cloud Workspace**: Manage cloud folders and uploaded files, star important assets, inspect recent uploads, trigger folder sync, configure personal `api_id`/`api_hash` credentials, and monitor local download cache—all designed for direct personal Telegram MTProto/TDLib ownership.
  3. **End-to-End Encrypted Private Vault & App Lock**: Lock the app or individual vaulted files behind `BiometricPrompt` + a salted PIN hash, encrypting vaulted file bytes on disk with Android Keystore AES-256-GCM, complete with a printable recovery key and configurable auto-lock timeout.
- **Target Audience / Persona**: Privacy-conscious Android power users who want complete control over their device storage, encrypted local files, and personal Telegram cloud storage without relying on third-party servers or subscriptions.
- **Key Value**: Every toggle, filter, folder action, vault lock, archive tool, and appearance theme works end-to-end on real Android APIs with zero dead-end UI affordances.

---

## 2. User Experience & Visual Design

### Key User Flows

1. **Launch & Security Gate**:
   - If **App Lock** is enabled in Settings, BeeLock presents a sleek frosted lock overlay featuring the BeeLock emblem, biometric trigger (`BiometricPrompt`), and PIN fallback before revealing user files.
   - Predictive back gestures (`enableOnBackInvokedCallback="true"`) and edge-to-edge `WindowInsets` keep status bars, camera cutouts, and gesture pills unobstructed across Android 15–17.
2. **Home Dashboard (`Home`)**:
   - **Header**: Time-aware greeting ("Good afternoon"), user badge ("TechieBee" or configured Telegram handle), BeeLock emblem + circular avatar badge, and a clickable rounded search pill ("Search files, photos, people") navigating directly to `Search`.
   - **Hero Cloud Card**: Full-width vibrant primary-colored card showing live cloud file/folder counts (e.g., `"2164 files in 1 folder · tap for overview"` or live Room cloud count) with three working pill/tonal actions: **Upload** (launches system document/media picker respecting Wi-Fi-only rule), **Folder** (creates a cloud folder), and **Sync** (runs sync pass with animated progress & status).
   - **Folders Row**: Horizontal/grid cards for cloud folders (e.g., `Facebook`, `Muse`) showing file counts plus a dashed/tonal **`+ New folder`** card.
   - **Private Vault Card**: Distinct security card (`"End-to-end encrypted · PIN protected"`) that prompts for PIN or Biometrics and opens the decrypted Vault file manager.
   - **Library Card List**: Interactive rows for **Photos & videos** (*On this phone*), **Music** (*Songs, albums, playlists*), **People** (*Grouped by face*), and **Starred** (*Cloud and device*)—each opening a filtered browser with working star toggles.
   - **On This Device & Phone Storage**: Quick-filter chips with live MediaStore counts (Images, Videos, Audio) and a **Phone storage** progress card computed from real `StatFs` disk stats (used GB, total GB, percentage bar).
   - **Recent in Cloud**: Timestamped list of recent cloud files with type badges, tap-to-inspect/download-to-cache, and star toggles.
3. **Cloud Workspace (`Cloud`)**:
   - Top action bar: Search, Images filter, Audio filter, Sort order toggle (Name / Date / Size), Grid/List view toggle, and More (`...`) menu (including **Telegram API Credentials** setup sheet).
   - Status header showing active connection state (Local Cloud Ready / Telegram Credentials Configured) and profile label.
   - Dual primary buttons (**Upload**, **+ New folder**), **Folders** section (tap to drill into folder contents with back navigation), and **Files** grid/list with crisp file-type badges (`<>`, `PDF`, font/doc, archive, APK), formatted sizes, and interactive Star (`☆`/`★`) toggles.
4. **Internal Storage Browser (`Files`)**:
   - Header with Search, Sort, Grid/List toggle, and Storage permission banner if `MANAGE_EXTERNAL_STORAGE` is not yet granted.
   - Browses real `/storage/emulated/0` directories (with breadcrumb/back stack, `+ New folder`, hidden dot-file filtering driven by Settings, extension visibility driven by Settings, and three-dot `⋮` menu for **Rename**, **Properties**, **Star/Pin**, **Share Link**, **Move to Vault**, **Compress**, and **Delete / Recycle Bin**).
5. **Search (`Search`)**:
   - Back arrow, auto-focused rounded search field (`"Search files and folders"`), and category filter chips (**All**, **Images**, **Videos**, **Audio**, **Docs**) performing live queries across indexed device files and cloud items.
6. **Tools (`Tools`)**:
   - Prominent theme-colored **Storage analyzer** card with circular progress ring, used/total GB, percentage, and arrow to a full category breakdown screen (Images, Videos, Audio, Documents, APKs/Archives, Cache).
   - **Clean up** group: **Large files** (>50 MB sorted largest-first with multi-select delete/trash), **Duplicates** (grouped by file size + SHA-256 content hash for safe extra-copy cleanup), and **Recycle bin** (30-day soft-deleted files with **Restore** and **Delete Forever**).
   - **Files** group: **Downloads** shortcut, **Hidden files** filtered browser, and **Compress** multi-file picker creating real `.zip` archives inside `Download/`.
7. **Settings (`Settings`)**:
   - Expandable **"Your Telegram account, your responsibility"** 4-point self-custody guide.
   - **BeeLock Pro** showcase card with working **"Restore purchases"** status feedback (keeping all core features unlocked in this open-source build).
   - **Appearance**: Live **Theme mode** (Light / Dark / System), **5 Color Palettes**, and **Surface style** (*Material 3 + Liquid Glass* vs *Clean Material 3*).
   - **File management**: Working DataStore-persisted switches for **Show hidden files**, **Show file extensions**, **Use recycle bin**, and **Confirm before deleting**.
   - **Security**: **App lock** toggle (enforces BiometricPrompt/PIN on app resume), **Private Vault** security manager (set/change PIN, generate/view 24-word/hex recovery key, auto-lock timeout selector).
   - **Sharing**, **Transfers** (*Upload on Wi-Fi only*), **Folder sync** (*Assign a folder to sync* + auto-sync interval/status), **Storage** (*Clear download cache* with live MB counter), and **Advanced** (*Rebuild file index*, *Privacy policy*, *Contact support*, *About BeeLock* with Version 1.0.0 and Telegram API setup).

### Visual Identity & Theme

- **Aesthetic Direction**: Warm, crisp utility—combining Material Design 3 spatial clarity (generous `16.dp`–`20.dp` card radii, `8.dp` spacing grid, high-contrast typography) with **controlled Liquid Glass** accents (floating translucent bottom navigation pill, subtle frosted glass overlays on hero cards and modal sheets with `0.85f`–`0.92f` surface alpha, soft `1.dp` luminous glass borders, and Android 12+ `RenderEffect` blur on supported surfaces when Liquid Glass mode is active—automatically falling back to crisp high-contrast M3 surfaces when toggled to *Clean Material 3*).
- **5 Selectable Color Palettes** (Light & Dark schemes for each):
  1. **Orange & White [Default]**: Primary `#FF6B00`, Secondary `#F97316`, Tertiary `#1E293B`, Light Background `#FFFBF7`, Surface `#FFFFFF`, Container `#FFF1E6`.
  2. **Slate Blue & Crisp White**: Primary `#2563EB`, Secondary `#3B82F6`, Tertiary `#0F172A`, Light Background `#F8FAFC`, Surface `#FFFFFF`, Container `#EFF6FF`.
  3. **Emerald & Graphite**: Primary `#059669`, Secondary `#10B981`, Tertiary `#1F2937`, Light Background `#F6FBF9`, Surface `#FFFFFF`, Container `#ECFDF5`.
  4. **Royal Indigo & Snow**: Primary `#4F46E5`, Secondary `#6366F1`, Tertiary `#1E1B4B`, Light Background `#F9FAFF`, Surface `#FFFFFF`, Container `#EEF2FF`.
  5. **Amber Copper & Warm Ivory**: Primary `#D97706`, Secondary `#B45309`, Tertiary `#292524`, Light Background `#FFFDF7`, Surface `#FFFFFF`, Container `#FEF3C7`.
- **Typography & Hierarchy**: Bundled local Google Fonts via `font-util`—**Plus Jakarta Sans** for crisp geometric headings and hero numerals, paired with **Inter** for dense file lists/settings and **JetBrains Mono** for file sizes, hashes, recovery keys, and API credentials.
- **Navigation Shell**: Floating pill-style Bottom Navigation Bar (`Home`, `Files`, `Cloud`, `Search`, `Tools`) respecting `WindowInsets.navigationBars`, with an animated active pill highlight and compact `48.dp+` touch targets. Adaptive layout switches cleanly to a `NavigationRail` and constrained `widthIn(max = 840.dp)` content panes on Medium/Expanded screens.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1 — Android Keystore AES-256-GCM vs. External Crypto Dependencies**:
  - *Chosen Approach*: Use native `android.security.keystore.KeyGenParameterSpec` + `javax.crypto.Cipher` (`AES/GCM/NoPadding`) to protect both the Private Vault files (stored as `.beelock` blobs in `filesDir/vault`) and personal Telegram credentials (`api_id`, `api_hash`, session token).
  - *Why*: Eliminates deprecated `androidx.security:security-crypto` alpha dependencies, guarantees hardware-backed key storage on Android 15–17, and keeps APK size lean.
  - *Alternatives Considered*: Third-party SQLCipher or deprecated `EncryptedSharedPreferences`. Passed over to minimize dependency footprint and ensure long-term Android 15–17 compatibility.
- **Decision 2 — Room + DataStore + Real Filesystem Hybrid Persistence**:
  - *Chosen Approach*: Persist user settings (theme, palette, liquid glass toggle, file visibility, Wi-Fi-only transfer, auto-lock, PIN hash, sync folder) in Jetpack **DataStore Preferences**, while storing structured metadata (Cloud folders/files mirror, starred items, Recycle Bin entries, Private Vault index, Share links, indexed search cache) in **Room**, synchronized against real device files (`java.io.File` + `MediaStore` + `StatFs` + `ZipOutputStream`).
  - *Why*: Provides instant reactive UI updates via `Flow`/`StateFlow`, real disk mutations (create folder, rename, delete/restore, zip compression, cache clearing), and offline-first reliability with zero backend server dependency.
- **Decision 3 — TDLib-Ready Repository Boundary (`TelegramCloudRepository`)**:
  - *Chosen Approach*: Define an explicit `TelegramCloudRepository` interface and `TdLibClientAdapter` with real credential validation, phone/OTP/2FA session state machine, and MTProto config persistence, backed by the local Cloud Vault mirror until a native TDLib `.aar` is linked.
  - *Why*: Delivers 100% interactive Cloud workflows today without bundling 60+ MB of native C++ `.so` binaries or hardcoding any API credentials.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### Architecture & Component Diagram

```text
┌─────────────────────────────────────────────────────────────────────────┐
│                      Jetpack Compose UI Layer (M3)                      │
│  ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐ ┌────────────┐  │
│  │  Home  │ │ Files  │ │ Cloud  │ │ Search │ │ Tools  │ │  Settings  │  │
│  └───┬────┘ └───┬────┘ └───┬────┘ └───┬────┘ └───┬────┘ └─────┬──────┘  │
│      └──────────┴──────────┴──────────┴──────────┴────────────┘         │
│         │  Sub-Screens: Vault, Storage Breakdown, Library,              │
│         │  Large Files, Duplicates, Recycle Bin, Telegram Auth          │
│         ▼                                                               │
│  ┌───────────────────────────────────────────────────────────────────┐  │
│  │        Shared AppViewModel & Feature ViewModels (StateFlow)       │  │
│  └──────┬─────────────────────┬───────────────────────┬──────────────┘  │
└─────────┼─────────────────────┼───────────────────────┼─────────────────┘
          │                     │                       │
          ▼                     ▼                       ▼
┌───────────────────┐ ┌───────────────────┐ ┌─────────────────────────────┐
│  Settings & Theme │ │  Device Storage & │ │   Security & Cloud Layer    │
│  DataStore Repo   │ │  Tools Managers   │ │                             │
│                   │ │                   │ │ ┌─────────────────────────┐ │
│ • Theme Mode      │ │ • FileBrowserMgr  │ │ │ KeystoreCryptoManager   │ │
│ • 5 Color Themes  │ │ • MediaStoreScan  │ │ │ (AES-256-GCM + PIN/Bio) │ │
│ • Liquid Glass    │ │ • StatFsAnalyzer  │ │ └───────────┬─────────────┘ │
│ • File Toggles    │ │ • DuplicateFinder │ │ ┌───────────▼─────────────┐ │
│ • Wi-Fi / Sync    │ │ • ZipArchiver     │ │ │ TelegramCloudRepository │ │
└───────────────────┘ │ • RecycleBinMgr   │ │ │ + TdLibClientAdapter    │ │
                      └─────────┬─────────┘ │ │ + CredentialsManager    │ │
                                │           │ └───────────┬─────────────┘ │
                                ▼           └─────────────┼───────────────┘
                      ┌───────────────────────────────────▼───────────────┐
                      │         Room Database (BeeLockDatabase)           │
                      │  CloudFolders • CloudFiles • Starred • VaultItems │
                      │  RecycleBinEntries • ShareLinks • SyncConfigs     │
                      └───────────────────────────────────────────────────┘
```

### Data Model & State

- **Preferences State (`UserPreferences`)**: `themeMode` (`SYSTEM`, `LIGHT`, `DARK`), `colorPalette` (`ORANGE_WHITE`, `SLATE_BLUE`, `EMERALD_GRAPHITE`, `ROYAL_INDIGO`, `AMBER_COPPER`), `useLiquidGlass`, `showHiddenFiles`, `showFileExtensions`, `useRecycleBin`, `confirmBeforeDeleting`, `appLockEnabled`, `vaultPinHash`, `vaultAutoLockSeconds`, `vaultRecoveryKey`, `uploadWifiOnly`, `syncFolderUriOrPath`, `lastSyncTimestamp`.
- **Cloud Entities (Room)**:
  - `CloudFolderEntity`: `id`, `name`, `parentId`, `createdAt`, `colorTag`, `telegramChatId`.
  - `CloudFileEntity`: `id`, `folderId`, `name`, `mimeType`, `category` (`IMAGE`, `VIDEO`, `AUDIO`, `DOCUMENT`, `ARCHIVE`, `APK`, `CODE`), `sizeBytes`, `localCachePath`, `telegramFileId`, `isStarred`, `createdAt`, `updatedAt`.
- **Security, Trash & Sharing Entities (Room)**:
  - `VaultEntryEntity`: `id`, `originalName`, `mimeType`, `sizeBytes`, `encryptedBlobPath`, `ivBase64`, `addedAt`.
  - `RecycleBinEntity`: `id`, `originalPath`, `trashPath`, `name`, `isDirectory`, `sizeBytes`, `deletedAt`, `expiresAt`.
  - `ShareLinkEntity`: `id`, `fileName`, `filePath`, `shareUrl`, `downloadCount`, `isActive`, `createdAt`.
  - `StarredDeviceFileEntity`: `path`, `name`, `sizeBytes`, `mimeType`, `starredAt`.

### Interactive Component & State Mapping

- **Bottom Navigation & Predictive Back**: Navigation Compose 2.8.9 `NavHost` manages top-level tabs (`Home`, `Files`, `Cloud`, `Search`, `Tools`) and secondary destinations (`Settings`, `Vault`, `LibraryFilter`, `StorageAnalyzer`, `LargeFiles`, `Duplicates`, `RecycleBin`, `TelegramCredentials`, `Downloads`, `HiddenFiles`), preserving state per tab and supporting system predictive back animations.
- **File Operations & Settings Reactivity**: `SettingsRepository` exposes a reactive `Flow<UserPreferences>` consumed by all ViewModels. Toggling *Show hidden files*, *Show file extensions*, *Use recycle bin*, or *Confirm before deleting* immediately updates file lists and delete pipelines across `Files`, `Cloud`, `Search`, and `Tools`.
- **Biometric & Vault Lifecycle**: `MainActivity` extends `FragmentActivity` to host `BiometricPrompt` with `BIOMETRIC_STRONG or DEVICE_CREDENTIAL` fallback alongside an in-app numeric PIN keypad. Vault auto-lock tracks background timestamps and locks after the configured timeout.
- **Upload & Cache Pipeline**: Picking a file via Android Photo Picker / Document Picker checks `ConnectivityManager` if *Upload on Wi-Fi only* is active, copies/indexes the file into the Cloud store (or queues if offline/cellular), updates `Recent in cloud`, and tracks cached downloads in `cacheDir/beelock_cloud_cache` so *Clear download cache* reflects and reclaims real disk bytes.

# PocketGuard Technical Specification & Verification Record

## Overview
**PocketGuard** is a modern, privacy-focused Android budget management application built with Kotlin, Jetpack Compose, and Room DB. The application applies the 50/30/20 budget allocation rule (Needs, Wants, Savings) with full custom ratio control, multi-wallet bank account management, and a Nothing OS & Apple SF Pro inspired design system.

---

## Architecture & Tech Stack
- **Language**: Kotlin 2.0.20
- **UI Framework**: Jetpack Compose (Material 3)
- **Database**: Room Database 2.6.1 (`AppDatabase`, `TransactionDao`, `AccountDao`)
- **Architecture Pattern**: MVVM with Kotlin StateFlow & Coroutines
- **Launcher & Splash**: `androidx.core:core-splashscreen` API + Compose animated splash sequence
- **Build System**: Gradle 8.7 & Android Gradle Plugin 8.5.2

---

## App Opening / Splash Animation Specification
1. **Background**: Pure Pitch Black (`#000000`).
2. **Icon**: Centered PocketGuard Wallet Icon (`@mipmap/ic_launcher`) with 20% curved rounded corners.
3. **Transition**:
   - Icon scale: `0.8f` to `1.0f` over 400ms (`FastOutSlowInEasing`).
   - Icon opacity: `0f` to `1f` over 350ms.
   - Title reveal: `POCKETGUARD` in bold uppercase typography over 350ms.
   - Tagline reveal: `"Every rupee has a purpose."` in muted silver typography (`#8E8E93`).
4. **Total Duration**: ~1.5 seconds.
5. **Navigation**: Smooth transition to `OnboardingScreen` for first-time launch, or directly to `PocketGuardApp` dashboard.

---

## Feature Overview & Specifications

### 1. Customizable Budget Ratio Rule
- Dynamic budget allocation based on customizable percentages (Default: 50% Needs, 30% Wants, 20% Savings).
- Custom ratios (e.g. 60/20/20, 70/20/10) configurable via `SettingsScreen`.
- Real-time proportional color ratio preview bar and preset chips.
- Persisted in `SharedPreferences`.

### 2. Multi-Wallet / Bank Account Management
- Support for multiple bank accounts (e.g. Main Bank, HDFC, SBI, Cash Wallet).
- Center translucent popup dialog (`WalletDialog.kt`) to switch active wallets or add new bank accounts.
- Filter transactions and bucket summary per selected wallet or across all wallets.

### 3. Nothing OS & Apple SF Pro Design System
- Pitch-black background (`#000000`), dark bento cards (`#121214`), 1.5dp borders (`#28282C`), and Nothing Red accent status dots (`#FF2A2A`).
- Segmented 20-block progress indicators (`NDotProgressBar.kt`).
- Clean, high-legibility Apple SF Pro style typography (`FontFamily.SansSerif`).

---

## Build & Testing Verification Results

- **Gradle Build Task**: `.\gradlew assembleDebug` — **SUCCESSFUL**
- **Unit Test Task**: `.\gradlew test` — **100% PASSING** (6/6 tests executed and verified)
- **Check Task**: `.\gradlew check` — **SUCCESSFUL**
- **Device Target**: Samsung Galaxy SM-M156B (Android 14)
- **App Icon Verification**: 20% border curve mask applied across all densities (`mipmap-mdpi` to `mipmap-xxxhdpi`).
- **Splash Animation Verification**: Played smoothly on launch without duplicate screens or white flashes.

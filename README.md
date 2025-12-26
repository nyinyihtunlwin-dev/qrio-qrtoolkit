# Qrio — QR Scan & Create (Minimal • Clean • Fast)

A premium-feeling **QR Toolkit** built with **Jetpack Compose**:  
✅ Scan QR codes (CameraX + ML Kit)  
✅ Create QR codes (ZXing)  
✅ Save history locally (Room)  
✅ Favorites + filters + swipe to delete  
✅ Mono + mint design system (**near-black + mint accent**) with “glass” cards

---

## ✨ Features

### 🔎 Scan
- Real-time scanning with **CameraX** + **ML Kit Barcode Scanning**
- Clean viewfinder overlay
- Result actions:
    - **Copy**
    - **Share**
    - **Open link** (auto-detect URL)
    - **Favorite**
- Auto-saves scanned results into History (deduped)

### 🧩 Create
- Generate QR from **text / URL**
- Instant preview
- Share:
    - **Share QR Image**
    - **Share Text**
- Auto-saves generated results into History (deduped)

### 🗂️ History
- Local offline history (Room)
- Filters:
    - All / Scanned / Generated / ★ Favorites
- **Swipe to delete**
- Tap item → opens a bottom sheet with actions (Copy/Share/Open/Favorite)

---

## 🎨 Design (Qrio Style)
**Mono + Mint** palette:
- Background: `#0B0F14`
- Surface: `#121824`
- Card: `#161F2E`
- Text: `#EAF0FF`
- Muted: `#A9B4CC`
- Accent (Mint): `#6AE4C7`

UI principles:
- Minimal typography
- Accent used only for primary actions
- “Glass” cards (semi-transparent surfaces + subtle border)

---

## 🧱 Tech Stack
- **Kotlin**
- **Jetpack Compose (Material 3)**
- **Navigation Compose**
- **Room** (local storage)
- **CameraX** (camera pipeline)
- **ML Kit Barcode Scanning** (QR recognition)
- **ZXing** (QR generation)
- **Accompanist Permissions** (runtime permission UX)

---

## 🚀 Getting Started

### Prerequisites
- Android Studio (Giraffe+ recommended)
- Android SDK installed
- A device/emulator with camera (device recommended for scanning)

### Run
1. Clone / open project
2. Sync Gradle
3. Run ▶️

---

## 🔐 Permissions
- `CAMERA` — used only for scanning QR codes.

> Qrio can run fully offline (scan + create + history) and does not require login.

---

## 🗃️ Project Structure

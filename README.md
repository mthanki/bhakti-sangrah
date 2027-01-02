# Bhakti Sangrah

**100% offline Android reader** for Hindu devotional & classical texts — **zero internet permission, zero storage permission, zero ads, zero trackers.**

[![Download Latest APK](https://img.shields.io/badge/Download-Latest%20APK-E8A44C?style=for-the-badge&logo=android&logoColor=white)](https://github.com/mthanki/bhakti-sangrah/releases/latest)

## How to Install on Android (Easy, No Play Store Needed)
1. **Tap the button above** (or open [**Releases**](https://github.com/mthanki/bhakti-sangrah/releases/latest)) and tap **`BhaktiSangrah-latest.apk`** to download it.
2. Open the downloaded file from your **Notifications** or **Downloads** folder.
3. If Android asks *"Allow installing unknown apps?"*, tap **Settings → Allow from this source**, go back, and tap **Install**. Done!

> **Note:** Android shows a standard warning for apps installed outside the Play Store — that's completely normal. Bhakti Sangrah asks for **zero** internet, network, or storage permissions.
>
> **Want automatic updates?** Install [Obtainium](https://github.com/ImranR98/Obtainium) and add `https://github.com/mthanki/bhakti-sangrah`.

## Features
- **Completely offline:** Every text, dictionary entry, and vector illustration ships inside the APK (0 network or storage permissions).
- **Hanuman Chalisa & Bajrang Baan** in continuous traditional printed-page Devanagari with stanza dividers and offline TTS read-along.
- **Puranas (4-language literal translations — Sanskrit, Hindi, Gujarati, English):** Vishnu Purana, Garuda Purana, Agni Purana, Bhagavata Purana, Matsya Purana, Kurma Purana — **6 / 13 complete (58,071 shlokas)** *(more in progress — AI-assisted translations are clearly labeled "Machine translation (AI)")*.
- **Tap any shloka** for an offline Monier-Williams (1899) Sanskrit dictionary popup.
- **UI language toggle (`EN` / `हिं`)**, bookmarks & reading progress (except Hanuman Chalisa & Bajrang Baan), and pure vector artwork (0 raster images).
- **Offline Android TTS** starting from the visible shloka/paragraph.

## Local Build
Requires JDK 17, Android SDK (API 35), and Gradle 8.11.1:
```powershell
gradle --no-daemon assembleRelease
```
Every push to `main` automatically builds and updates [**Releases → latest**](https://github.com/mthanki/bhakti-sangrah/releases/latest) via GitHub Actions.

## License
- **Application code:** [MIT License](LICENSE)
- **Bundled GRETIL Sanskrit texts:** CC BY-NC-SA 4.0 (non-commercial, with attribution). See [LICENSE](LICENSE).

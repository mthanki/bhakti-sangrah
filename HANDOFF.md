# Bhakti Sangrah (`भक्ति संग्रह`) — Project Handoff Guide

Use this file to resume cleanly in a fresh conversation without relying on chat history.

## Core Rules & Constraints
- **100% offline native Android APK** (`com.bhaktisangrah.app`): Kotlin + Jetpack Compose + Material 3. **ZERO** `INTERNET`, network, or storage permissions (only AndroidX `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`).
- **NO AI-generated images**: Multi-tone handcrafted Android Vector Drawables (`res/drawable/ic_silhouette_*.xml`) rendered via `Image(...)` (never flat-tinted `Icon(...)`).
- **Continuous printed-page text** (no individual boxed cards around verses/dohas/chaupais).
- **Centered `Dialog` popup (NOT a `ModalBottomSheet`)** when tapping any shloka (Gita, Mahabharata, or Puranas) for word-by-word lookup.
- **UI language toggle (`EN` / `हिं`) in TopAppBar is UI chrome ONLY** — **Hanuman Chalisa** and **Bajrang Baan** prayer texts must **ALWAYS** remain in Hindi Devanagari.
- **Copyright integrity**: Never scrape/bundle copyrighted translations (Bibek Debroy, Gita Press Hindi/Gujarati, AITM / Motilal Banarsidass, BBT/Prabhupada). Only use verified public-domain / open-licensed sources with attribution.
- **Machine-translation disclosure & style:** AI-generated inline Purana translations (`hi`/`en`/`gu`) must remain clearly labeled **"Machine translation (AI)"** / **"मशीन अनुवाद (AI)"**. **User preference: strictly literal** — do NOT expand Sanskrit terms using later-chapter glosses (e.g., keep `भूतानि` as `भूतों` / `elements` / `ભૂતો`, not `पञ्चमहाभूतों`).
- **No Gemma models** in `scripts/translate_vishnu_gemini.mjs`.
- **API key privacy:** Stored locally in gitignored `.env.local` (`GEMINI_API_KEY=...`). Never read, print, commit, or echo it.

## Toolchain & Device
- `JAVA_HOME`: `C:\Users\Mehul\AppData\Local\Programs\MicrosoftJDK\jdk-17`
- `ANDROID_HOME`: `C:\Users\Mehul\AppData\Local\Android\Sdk` (`compileSdk = 35`, `minSdk = 24`, `targetSdk = 35`)
- Gradle (no `gradlew` in repo): `C:\Users\Mehul\.gradle\wrapper\dists\gradle-8.11.1-all\2qik7nd48slq1ooc2496ixf4i\gradle-8.11.1\bin\gradle.bat --no-daemon assembleRelease`
- Connected phone: **Realme RMX5261** (`720x1570`) over Wi-Fi ADB. mDNS serial contains a space: `adb-3L366H00KP900000-q2JV4D (2)._adb-tls-connect._tcp`. Always start server, poll up to 10s for `q2JV4D.*\tdevice\b`, and parse serial via `($line.Line -split "\`t")[0].Trim()`.
- PowerShell 5.1 shell: no `&&`/`||` chaining (use `;` + check `$LASTEXITCODE`). Write complex JS/regex logic in `.mjs` files instead of double-quoted `node -e`.

## Current Release: `v2.6.0` (`versionCode = 32`)
APK: `c:\dev\ALL\BhaktiSangrah-v2.6.0.apk`
Private GitHub repo: `https://github.com/mthanki/bhakti-sangrah` (`main`, `.env.local` and `*.apk` gitignored).

### Bookmarks, Saved Shlokas Shelf & Auto-Saved Reading Progress
- `BookmarkStore.kt` + `BookmarksSheet.kt` (`SharedPreferences` JSON via `kotlinx.serialization`, 100% offline, zero permissions).
- Tracks **auto-saved reading progress (`lastRead`)** + **saved individual shlokas (`bookmarks`, up to 500)** incl. `verseNumber`, Sanskrit snippet, active `translationSnippet`/`translationLang`, and timestamp across **Bhagavad Gita**, **Mahabharata (BORI SA & KMG EN)**, and **all 13 Mahapuranas** — **intentionally excluded from Hanuman Chalisa & Bajrang Baan** (`ReaderScreen.kt` untouched).
- `BookmarksSheet` now has **Saved (`N`)** & **Progress (`N`)** tabs with source filter chips (`All`/`Puranas`/`Mahabharata`/`Gita`), relative timestamps, 1-tap jump straight to chapter & verse, and 1-tap unsave.
- **Per-Purana Continue & Saved Shelf**: `SanskritPuranaBooksScreen` and `SanskritPuranaChaptersScreen` display a crisp **`Continue · 1.4.31`** card (`compactRefOnly`), an inline `PuranaSavedShelfCard` (up to 3 saved shlokas + `View all`), `Last` / saved-count highlights on matching parts/chapters, and subtle tinted highlights + bookmark badges on saved verses inside readers.
- **Honest Purana Hub Completion Badges (`v2.6.0`)**: `PuranaHubEntry.isFourLangComplete` (`hasFourLang` catalog flag + verified 6 complete IDs) drives calm `4-LANG • 100%` badges & subtle borders for complete Puranas; untranslated Puranas use calm neutral borders + `SA`. Full-width wrapped titles/descriptions (`maxLines = 2`) eliminate `360dp` truncation.
- **Removed legacy English prose tabs (`v2.6.0`):** All UI tabs, badges, routes, and attributions for Wilson/Dutt/Pargiter (`PD EN`) were removed from the app UI; Puranas display original GRETIL Sanskrit + verified 4-language AI translations clearly labeled `"Machine translation (AI)"`.
- Entry points: Ribbon icon in `HomeScreen`, `GitaChaptersScreen`, `MbhParvasScreen`, `PuranaHubScreen`, Purana part/chapter screens, every reader TopAppBar, and inside `ShlokaDetailDialog` (saved-state highlight circle); `ContinueReadingCard` banners on Gita/MBH/Purana screens; compact `"Last: ..."` progress label on started Purana cards.

### Voice Read-Aloud / Dictation (100% Offline Android `TextToSpeech`)
- Uses `<queries>` for `android.intent.action.TTS_SERVICE` — **still zero permissions**.
- `TtsManager.kt` + `TtsComponents.kt` (`TtsMiniPlayerBar` + `TtsSettingsSheet`): wired into all 6 readers (`ReaderScreen`, `GitaChapterReaderScreen`, `MbhReaderScreen`, `MbhEnReaderScreen`, `SanskritPuranaReaderScreen`, `PuranaReaderScreen`) with auto-scroll & subtle highlight.
- Language checkboxes (`Sanskrit`, `Hindi`, `English`, `Gujarati`) + quick presets (`All`, `English Only`, `Sanskrit Only`, `SA + HI`), gender preference (`Any`/`Female`/`Male`), offline-only toggle, per-language installed voice pickers (with `hi-IN` fallback for Sanskrit when no `sa-IN` voice is installed), rate (`0.6x–1.6x`) & pitch (`0.7x–1.3x`) sliders, sample preview button, and shortcut to phone TTS settings.
- **RMX5261 specs verified:** MediaTek MT6835, Android 16, `3,620 MB` usable RAM (~70 MB idle free + 4 GB swap), `14 GB` storage free, `com.google.android.tts` default engine.

### Completed Machine-Translated Puranas (6 / 13 — 1,436 ch · 58,071 shlokas in 4 languages)
- `scripts/translate_purana_gemini.mjs --puranas=<id>` (Gemma excluded, `maxChunk: 50`, balanced chapter splits, `5,800` SA-char cap, `maxOutputTokens: 32768`, `180 s` timeout, inline Latin-in-Indic guard, `autoFixGujarati` exact Devanagari→Gujarati Unicode block mapper incl. vocalic `0x0960..0x0963`, pure-mantra `hi` copy bypass).
  - **Vishnu Purana (`b01..b06.json`):** **126/126 ch · 6,379/6,379 shlokas (100.0%)** — audited `0` empty / `0` script or Latin leaks / `15` `श्रि` colophons stripped.
  - **Garuda Purana (`b01..b03.json`):** **317/317 ch · 11,978/11,978 shlokas (100.0%)** — audited `0` empty / `0` script or Latin leaks.
  - **Agni Purana (`b01..b02.json`):** **387/387 ch · 11,246/11,246 shlokas (100.0%)** — audited `0` empty / `0` script or Latin leaks.
  - **Bhagavata Purana (`b01..b12.json`):** **335/335 ch · 14,093/14,093 shlokas (100.0%)** — audited spotless (`0` empty / `0` script or Latin leaks / `0` colophons).
  - **Matsya Purana (`b01.json`):** **176/176 ch · 8,551/8,551 shlokas (100.0%)** — audited spotless (`0` empty / `0` script or Latin leaks / `0` colophons).
  - **Kurma Purana (`b01..b02.json`):** **95/95 ch · 5,824/5,824 shlokas (100.0%)** — audited spotless (`0` empty / `0` script or Latin leaks / `0` colophons).
- Remaining 7 Mahapuranas (Sanskrit + Roman ready for translation): `vamana` (4,517), `markandeya` (4,530), `shiva` (5,665), `linga` (6,831), `brahmanda` (13,748), `brahma` (13,802), `narada` (15,610).

### Bundled Offline Texts (`app/src/main/assets/texts/`)
1. **Hanuman Chalisa** (`hanuman_chalisa.json`): Gita Press Avadhi-Hindi (2+40+1).
2. **Bajrang Baan** (`bajrang_baan.json`): Standard Hindi (1+32+1).
3. **Bhagavad Gita** (`gita/`): 18 ch, **701 verses** — `sa` (701), `hi` Swami Tejomayananda (701), `en` Swami Sivananda PD (701), `gu` Kishorlal Mashruwala *Gitadhvani* PD (700/701, `13.35` traditionally omitted).
4. **Mahabharata** (`mahabharata/` + `mbh_en/`): Dual tabs — **BORI Critical Edition** Sanskrit+Roman (18 Parvas, 1,995 ch, 73,816 shlokas, DharmicData ODbL) + **K. M. Ganguli (1883–1896 PD)** English prose (18 Parvas, 2,107 sections).
5. **Puranas Hub** (`puranas/`):
   - **13 Mahapuranas · 122,774 Sanskrit shlokas** from **GRETIL** (CC BY-NC-SA 4.0), converted from IAST → Devanagari + toggleable Roman (IAST).
   - **Vishnu Purana** (`texts/puranas/vishnu/b01..b06.json`, Venkatesvara Press 1910): **6 Books · 126 ch · 6,379/6,379 shlokas (100.0%)** — inline **HI/EN/GU Machine Translations (AI)** (`0` empty, `0` leaks).
   - **Garuda Purana** (`texts/puranas/garuda/b01..b03.json`): **3 Kandas · 317 ch · 11,978/11,978 shlokas (100.0%)** — inline **HI/EN/GU Machine Translations (AI)** (`0` empty, `0` leaks).
   - **Agni Purana** (`texts/puranas/agni/b01..b02.json`, BI ed.): **2 Books · 387 ch · 11,246/11,246 shlokas (100.0%)** — inline **HI/EN/GU Machine Translations (AI)** (`0` empty, `0` leaks).
   - **Bhagavata Purana** (`texts/puranas/bhagavata/b01..b12.json`): **12 Skandhas · 335 ch · 14,093/14,093 shlokas (100.0%)** — inline **HI/EN/GU Machine Translations (AI)** (`0` empty, `0` leaks).
   - **Matsya Purana** (`texts/puranas/matsya/b01.json`): **176 ch · 8,551/8,551 shlokas (100.0%)** — inline **HI/EN/GU Machine Translations (AI)** (`0` empty, `0` leaks).
   - **Kurma Purana** (`texts/puranas/kurma/b01..b02.json`): **2 Parts · 95 ch · 5,824/5,824 shlokas (100.0%)** — inline **HI/EN/GU Machine Translations (AI)** (`0` empty, `0` leaks).
   - Remaining 7 Mahapuranas (Sanskrit + Roman): Markandeya, Linga Pt I, Brahma, Brahmanda, Narada, Vamana, Shiva (Books 1 & 7).
   - All GRETIL shifted `इति श्री/श्रि...` chapter-end colophons stripped across all 13 Puranas.
   - *(Legacy prose English tabs removed from app UI in `v2.6.0`.)*

### Full Offline Sanskrit→English Dictionary (`app/src/main/assets/dict/`)
- Source: **Monier-Williams (1899, Public Domain)** via Cologne Digital Sanskrit Lexicon (`sanskrit-lexicon/csl-orig/v02/mw/mw.txt`).
- **21 lazy-loaded TSV buckets (`a.tsv..y.tsv`), `189,988` unique Sanskrit headwords, `11.83 MB` raw TSV** (`0` `||` edit-log leaks, `0` `;;`, `0` `{{`/`}}` braces, `0` `|` pipes).
- `SanskritDictionary.kt`: lazy bucket caching, `ṃ`/nasal + final-sandhi normalization, `ṃ→m` suffix stripping (`-ānāṃ`, `-āṇām`, `-īnāṃ`, `-ūnāṃ`, `-eṣāṃ`), common pronoun/honorific map (`śrī`, `sarveṣām`, `teṣām`, `tathaiva`, etc.), greedy recursive `samāsa` + visarga sandhi splitter (`ḥ+t→st`, `ḥ+c→śc`), Devanagari→IAST fallback for Gita, and exact `(startIdx, endIdx)` token span tracking (`tokenizeSaWithSpans`).
- `ShlokaDetailDialog.kt`: centered Material 3 `Dialog` popup showing Sanskrit, IAST, any bundled `hi`/`en`/`gu` translations, **word-by-word entries ordered as highlighted full Sanskrit shloka → dictionary term → meanings**, **right-side floating scroll position indicator thumb only (no track/bar background)** with subtle top/bottom fade edges, and a **bounded temple-gold circular ripple on the close button** (`130 ms` dismiss delay).

## Key Scripts
- `scripts/translate_vishnu_gemini.mjs` — Gemini API batch translator (single key from `.env.local`, `90 s` timeout, `responseSchema`, script-purity + Sanskrit-copy guard, literal Rule 6, Gemma excluded).
- `scripts/fix_shifted_colophons.mjs` — Idempotent shifted `इति ...` colophon stripper across all 13 Puranas.
- `scripts/clean_vishnu_v0_prefixes.mjs` — Cleans translated previous-chapter colophon sentences left on `v[0]` after Sanskrit colophon stripping.
- `scripts/build_mw_dict.mjs` — Builds clean bucketed Monier-Williams 1899 TSVs from `mw.txt`.

## Note on Future Puranas / Licensing
- If adding more machine-translated Puranas later, reuse `scripts/translate_vishnu_gemini.mjs` pattern (one key, strictly within free-tier RPM/RPD limits, literal prompt, script-purity audit, `"Machine translation (AI)"` disclosure).
- **GRETIL** Sanskrit files are `CC BY-NC-SA 4.0` (personal/non-commercial use with attribution only; not for commercial sale without permission).
- **WisdomLib** other Purana English editions (Agni, Shiva, Linga, Brahmanda, Bhagavata, Brahma, Narada, Padma) are copyrighted **AITM / Motilal Banarsidass** — do NOT bundle.

## Current Key Source Files
- `app/src/main/assets/texts/catalog.json`
- `app/src/main/assets/texts/puranas/catalog.json`
- `app/src/main/java/com/bhaktisangrah/app/data/TextModels.kt`
- `app/src/main/java/com/bhaktisangrah/app/data/TextRepository.kt`
- `app/src/main/java/com/bhaktisangrah/app/data/SanskritDictionary.kt`
- `app/src/main/java/com/bhaktisangrah/app/ui/components/ShlokaDetailDialog.kt`
- `app/src/main/java/com/bhaktisangrah/app/ui/screens/HomeScreen.kt`
- `app/src/main/java/com/bhaktisangrah/app/ui/screens/PuranaScreens.kt`
- `app/src/main/java/com/bhaktisangrah/app/ui/screens/GitaChapterReaderScreen.kt`
- `app/src/main/java/com/bhaktisangrah/app/ui/screens/MahabharataScreens.kt`
- `app/src/main/java/com/bhaktisangrah/app/MainActivity.kt`
- `app/build.gradle.kts`

# Quran Mushaf

A free Quran app with several riwayat, tafsir, recitation and memorization plans. No ads and no server. Reading works offline. Android first, iPhone later.

> [!NOTE]
> The app is at its beginning: four tabs that are still empty. Screens are added one ticket at a time.

## Build
You need JDK 21 and the Android SDK (platform 37).

```
.\gradlew.bat testAndroidHostTest assembleRelease
```

The app is written to `androidApp/build/outputs/apk/release/`. It is signed with a public test key and is not a published version.

## What is here
| Path | Content |
|---|---|
| `androidApp/` | The Android shell |
| `shared/` | The app itself, in Kotlin with Compose Multiplatform |
| `shared/src/commonMain/composeResources/files/mushaf/hafs.txt` | The Hafs text, by page and line |
| `shared/src/commonMain/composeResources/font/` | Rubik for the interface, Amiri for the details of the mushaf, the surah names, and the light Hafs font (KFGQPC Uthmanic Hafs v3.0), which will not draw the Hafs page |
| `tools/build_mushaf.py` | Builds the mushaf text files from the published dataset |
| `tools/measure.sh` | Measures start time and memory of the app on a connected phone |
| `docs/` | [App map](docs/architecture.md), [decisions](docs/decisions.md), [roadmap](docs/roadmap.md) and [data sources](docs/data-sources.md) |

The rules for working on the project are in [CLAUDE.md](CLAUDE.md).

## The experiment
An early trial of the mushaf page was written before the plan. It is kept, complete, on the [`experiment`](https://github.com/Ahmed-Al-sineiti/quran-mushaf/tree/experiment) branch for reference. New work does not build on it without a review.

## Credits
- Mushaf text and light font: King Fahd Glorious Quran Printing Complex, through [quran-ws/quran-text](https://github.com/quran-ws/quran-text) (CC BY 4.0)
- Interface font: Rubik (SIL OFL)
- Mushaf details font: Amiri 1.002 (SIL OFL)
- Surah names font: [quran-engine](https://github.com/quran-ws/quran-engine) by Quran.ws, `surah-names.woff2` from the data, converted to TTF without changing the drawings (CC BY 4.0)

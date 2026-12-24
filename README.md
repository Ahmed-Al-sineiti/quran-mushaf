# Quran Mushaf

A free Quran app with several riwayat, tafsir, recitation and memorization plans. No ads and no server. Reading works offline. Android first, iPhone later.

> [!IMPORTANT]
> **There is no app to run here yet.** `main` holds the data, the documents and two small tools. The app will be built from this clean start, one ticket at a time.

> [!WARNING]
> **The light font in this repository is not the font of the Hafs page.** `quran_hafs.ttf` (KFGQPC Uthmanic Hafs v3.0) is left from the experiment. The Hafs page will use the Madinah mushaf font, **QCF4**, which arrives in the next ticket.

## What is here
| Path | Content |
|---|---|
| `shared/src/commonMain/composeResources/files/mushaf/hafs.txt` | The Hafs text, by page and line |
| `shared/src/commonMain/composeResources/font/` | Rubik for the interface, and the light Hafs font described above |
| `tools/build_mushaf.py` | Builds the mushaf text files from the published dataset |
| `tools/measure.sh` | Measures start time, memory and dropped frames of an APK. Needs an app to measure |
| `docs/` | [Decisions](docs/decisions.md), [roadmap](docs/roadmap.md) and [data sources](docs/data-sources.md) |

The rules for working on the project are in [CLAUDE.md](CLAUDE.md).

## The experiment
An early trial of the mushaf page was written before the plan. It is kept, complete, on the [`experiment`](https://github.com/Ahmed-Al-sineiti/quran-mushaf/tree/experiment) branch for reference. New work does not build on it without a review.

## Credits
- Mushaf text and light font: King Fahd Glorious Quran Printing Complex, through [quran-ws/quran-text](https://github.com/quran-ws/quran-text) (CC BY 4.0)
- Interface font: Rubik (SIL OFL)

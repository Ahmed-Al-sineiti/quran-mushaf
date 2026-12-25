# Quran Mushaf (quran-mushaf)

A free Quran app: eight riwayat with a full mushaf, tafsir, recitation, comparison of the ten qiraat, hifz plans. Android first, iPhone later. No server, no ads, no cost to run.

Ahmed is the designer and owner. He does not write code. Talk to him in Egyptian Arabic, in plain words, and say what he will see on the phone. App text is simple Modern Standard Arabic. Documents in this repository, every `.md` file and every notice, are in English only.

## State
- Every screen and sheet of the design is built and connected, light and dark. The 604 pages of Hafs and the six tafsirs are real. Other content is not there yet: sound and the downloads of reciters and riwayat only move with time, and the examples are in `data/Samples.kt`. Section 8 of the map lists what is an example and which ticket replaces it.
- `docs/architecture.md` is the map: every screen, how they connect, where the code goes, the heavy points and the open questions. Read it before starting a ticket.
- The trial written before the plan is on the `experiment` branch. Treat it as a reference. Do not copy from it without a review.

## Way of working
- **No code and no repository change before Ahmed approves.** Explain in the chat what will be done, why, and what he will see. Then wait for his yes.
- One ticket open at a time: explanation, approval, work on a branch, checks, a try on his phone, merge by pull request.
- Do not widen the request. If you notice something else, say it and leave it.
- Find out what can be found out. Ask him only for decisions, one question at a time.
- After each ticket, write a few plain lines on what happened, for him and for any later developer.
- No force push and no rewriting of history.

## Rules that must not break
- **The Quran text is never typed, corrected or generated.** It comes only from the source files. Never edit `composeResources/files/mushaf/` by hand; `tools/build_mushaf.py` writes it from the published dataset.
- **The Hafs page is drawn with quran-engine**, which also supplies the 114 surah names. `quran_hafs.ttf` is the light font of the experiment and must not be used to draw the Hafs page.
- **Selection, copying and sharing use the real text**, never the glyph codes of a font.
- **Light on weak phones.** The target is 4 GB of RAM. The budget and the building rules are in `docs/decisions.md`, section Performance. Every ticket records its measurement. A new library needs a written reason.
- **Reading works offline.** Anything that needs the network says so and never blocks reading.
- **Design comes from Figma**: https://www.figma.com/design/izOOoQ6DVwFnlvxFrxVjGS (pages Design System, Light Mode, Dark Mode). Use its component and variable names. Do not invent a colour, size or screen: ask. Icons are Solar.
- **Three fonts, each for one thing**: Rubik for the interface (titles, buttons, explanations). Amiri Regular, never bold, for what the mushaf says of itself (makki or madani, ayah counts, an ayah, a page, a juz, the riwayah line), with the Mushaf styles of Figma. The names font of quran-engine for surah names, only through `SurahName`, which already holds the room under the name.
- **Sources are credited** next to every riwayah, recitation and tafsir in the downloads screen.
- **No secrets.** This repository is public. Never commit a real signing key, password or token.

## Layout
- `androidApp/`: the Android shell: icon, entry point and what only Android has
- `shared/`: the app. In `src/commonMain/kotlin/app/quran/mushaf/`, `design/` holds what comes from Figma and `features/` has one folder per part. The other folders and the rules between them are in section 5 of the map
- `shared/src/commonMain/composeResources/`: the Hafs text, fonts, drawings and interface texts
- `tools/`: `build_mushaf.py` builds the text files (how to run it is at its top) `build_tafsirs.mjs` builds the books of tafsir, and `measure.sh` measures the app on a connected phone
- `docs/`: read `decisions.md` before changing an approach. `roadmap.md` has the tickets, `data-sources.md` the sources

## Commands
- Test and build, on Windows: `.\gradlew.bat testAndroidHostTest assembleRelease`. It needs JDK 21 and the Android SDK
- Measure on a phone or emulator: `bash tools/measure.sh`. It installs the release build, which is the only one to judge speed by

Open questions are listed at the end of `docs/decisions.md`. Do not settle them alone.

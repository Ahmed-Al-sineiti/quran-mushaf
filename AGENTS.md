# المصحف الكريم (quran-mushaf)

A free Quran app: seven riwayat ready as data (Qunbul still to add), tafsir, recitation, comparison of the ten qiraat, hifz plans. Android first, iPhone later. No server, no ads, no cost to run.

Ahmed is the designer and owner. He does not write code. Talk to him in Egyptian Arabic, in plain words, and say what he will see on the phone. App text is simple Modern Standard Arabic.

## Rules that must not break
- **The Quran text is never typed, corrected or generated.** It comes only from the files that `tools/build_mushaf.py` writes from the published dataset. Never edit `composeResources/files/mushaf/` by hand. A riwayah's text is always drawn with its own font.
- **Light on weak phones.** The target is 4 GB of RAM. A new library needs a reason that a few lines of our own cannot meet. Work longer than a frame leaves the main thread.
- **Works offline.** Anything that needs the network says so and never blocks reading.
- **Design comes from Figma**: https://www.figma.com/design/izOOoQ6DVwFnlvxFrxVjGS (pages Design System, Light Mode, Dark Mode). Use its component and variable names. Do not invent a colour, size or screen: ask.
- **Sources are credited** next to every riwayah, recitation and tafsir in the downloads screen.
- The public key in `androidApp/test.keystore` signs test builds only. Never commit a real signing key or any token.

## Layout
- `shared/`: everything the app does and shows (Kotlin, Compose Multiplatform). `text/` reads the mushaf, `ui/` draws it.
- `androidApp/`: the thin Android shell. Android-only services go here.
- `desktopApp/`: the same screens in a window, to check a change in seconds. Not a product.
- `tools/`: data builder and the speed measurement. `docs/`: decisions, data sources, roadmap. Read `docs/decisions.md` before changing an approach.

## Commands
- `./gradlew :desktopApp:run` shows the app on the computer (`gradlew.bat` on Windows, here and below)
- `./gradlew :shared:jvmTest` runs the checks and draws pages to `shared/build/screenshots`
- `./gradlew :androidApp:installRelease` installs on a connected phone
- `bash tools/measure.sh <apk>` measures start, memory and dropped frames
- Rebuild the mushaf files: see the top of `tools/build_mushaf.py`

## Way of working
One small step at a time: a branch, the change, its check, a pull request. Before calling a screen done, run the tests and look at the drawn pages in light and dark beside the Figma screen. Every push to `main` puts a new APK at the `test-build` release.

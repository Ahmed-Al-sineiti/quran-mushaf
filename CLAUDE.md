# Quran Mushaf (quran-mushaf)

A free Quran app: eight riwayat with a full mushaf, tafsir, recitation, comparison of the ten qiraat, hifz plans. Android first, iPhone later. No server, no ads, no cost to run.

Ahmed is the designer and owner. He does not write code. Talk to him in Egyptian Arabic, in plain words, and say what he will see on the phone. App text is simple Modern Standard Arabic. Documents in this repository, every `.md` file and every notice, are in English only.

## State
- `main` is a clean start: data, documents and tools. **There is no app code and no Gradle project yet.** The project structure comes with ticket 201.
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
- **The Hafs page uses QCF4, not the light font.** `quran_hafs.ttf` is the light font of the experiment and must not be used to draw the Hafs page. QCF4 arrives in the next ticket. It is downloaded at build time and never committed.
- **Selection, copying and sharing use the real text**, never the glyph codes of a font.
- **Light on weak phones.** The target is 4 GB of RAM and the app stays under 150 MB. A new library needs a written reason. Work longer than a frame leaves the main thread.
- **Reading works offline.** Anything that needs the network says so and never blocks reading.
- **Design comes from Figma**: https://www.figma.com/design/izOOoQ6DVwFnlvxFrxVjGS (pages Design System, Light Mode, Dark Mode). Use its component and variable names. Do not invent a colour, size or screen: ask. Icons are Solar, the interface font is Rubik.
- **Sources are credited** next to every riwayah, recitation and tafsir in the downloads screen.
- **No secrets.** This repository is public. Never commit a real signing key, password or token.

## Layout
- `shared/src/commonMain/composeResources/`: the Hafs text and the fonts
- `tools/`: `build_mushaf.py` builds the text files (how to run it is at its top) and `measure.sh` measures an APK on a connected phone
- `docs/`: read `decisions.md` before changing an approach. `roadmap.md` has the tickets, `data-sources.md` the sources

Open questions are listed at the end of `docs/decisions.md`. Do not settle them alone.

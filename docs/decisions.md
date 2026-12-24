# Decisions
Last updated: 25 December 2026

## Technology
- **Kotlin with Compose Multiplatform:** lighter on Android than Flutter or React Native, and most of the code can serve the iPhone later. Storage and the split of the code are recorded in ticket 003
- **No server:** all data is files, downloads come from fixed links, and the user's progress stays on the phone
- **Target:** a phone with 4 GB of RAM, Android 7 or later
- **App size:** 150 MB at most
- **Offline:** reading works without a connection

## Hafs page
- Hafs is the main riwayah. It is always inside the app and is shown as already available
- **The look is the Madinah mushaf, 1441 AH edition, with the QCF4 font used in Figma. It is not the light font.** This replaces the experiment's choice of one light font for every riwayah
- QCF4 arrives in the next ticket. Until then the repository holds only the light font, `quran_hafs.ttf`, left from the experiment
- The font files come from the npm package `quran-qcf4`, pinned to version 1.1.0. They are downloaded at build time, checked by hash and never committed. The whole font ships compressed inside the app
- There are 47 files, about 37 MB compressed. Each word is a glyph tied to its surah and ayah
- The mapping was compared with the text of the Complex: 77,220 words match in their base letters. The exceptions:
  - the sajdah sign is a separate glyph in 15 ayat
  - one word in 15:7 is drawn as two glyphs
  - 23:50 and 74:53 differ by one line
- Unpacking time is to be measured on a weak phone. If it is slow, the font decision is reopened
- The font's licence requires its owners' permission to redistribute it. The app is shown to them before publishing
- Selection, copying and sharing use the real text, not the glyphs. Sharing is a picture card or plain text
- The 1405 and 1421 editions wait until after the first version

## Quran text
- It is never typed, corrected or generated. It comes from the source files only
- Every text file gets a hash, and the tests reject a file in which a letter has changed

## Riwayat
- Eight riwayat have a full mushaf. All except Hafs are downloaded when chosen

| Riwayah | How its pages are drawn |
|---|---|
| Hafs | QCF4 |
| Warsh, Qalun, Shubah, al-Duri (Abu Amr) | The original Madinah mushaf pages as vectors, from [quran-ws/quran-svg](https://github.com/quran-ws/quran-svg). Selection is by ayah |
| al-Susi, al-Bazzi, Qunbul | The light font |

- The other twelve appear in the word comparison only, with a written description of the pronunciation

## Audio
- **Online:** direct streaming in high quality, up to 128 kbps, with no download
- **Download:** only for listening offline, in the lowest quality the reciter has. One surah, several, or the whole Quran, with the size shown first
- The interface makes clear that a download is not needed while online

## Design
- Figma is the reference: 64 flows and 119 screens for each of light and dark
- A bookmarked ayah has a golden number and a small bar in the margin
- The surah name sits in the band inside the page where the surah starts, not in the header

## Security and privacy
- No ads and no tracking. The user's data stays on the phone
- Permissions are asked for only when needed: internet, notifications, and the microphone if voice recitation is built
- Every downloaded file is checked by hash before use
- No signing key or password enters the repository

## Publishing
- Free. It starts with a direct link, and the app itself announces a new version. That screen is not designed yet. Google Play comes later
- The owner of every riwayah, recitation and tafsir is named in the downloads screen

## Open questions
Ahmed decides these.
- Where tickets live: GitHub Issues or Jira
- Which security skills to use
- Whether to compare the QCF4 files with [quran-ws/quran-engine](https://github.com/quran-ws/quran-engine) as the way to draw Hafs. It is MIT, about 26 MB, selects by word and letter, covers Hafs only, and is new and untested
- How to save progress to an account without a server

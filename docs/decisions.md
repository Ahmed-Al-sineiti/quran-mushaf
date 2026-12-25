# Decisions
Last updated: 25 December 2026

## Technology
- **Kotlin with Compose Multiplatform:** lighter on Android than Flutter or React Native, and most of the code can serve the iPhone later. Storage and the split of the code are recorded in ticket 003
- **No server:** all data is files, downloads come from fixed links, and the user's progress stays on the phone
- **Target:** a phone with 4 GB of RAM, Android 7 or later
- **App size:** 150 MB at most
- **Offline:** reading works without a connection

## Performance
Weak phones come first: the app must be clearly smooth on 4 GB of RAM, not barely usable. It is also tested on an emulator with 3 GB. An emulator limits the memory but not the processor, so it does not replace a trial on a real weak phone before publishing.

| Measure, for the whole app | Limit |
|---|---|
| Cold start | 1 second |
| Memory while reading (PSS) | 150 MB |
| Late frames when turning pages and scrolling | 5% |
| App size | 150 MB |

- Only release builds are measured
- Reading files and calculating happen off the main thread
- Opening the app loads only what the first screen needs
- Long lists draw only what is visible, with stable keys
- The whole mushaf is never in memory: the current page and its two neighbours only
- No live blur, no stacks of transparent layers, no continuous background motion. A heavy background from Figma becomes one image at a suitable size
- Nothing runs in the background except recitation, downloads and the reminder, and only while needed
- A new library needs a written reason and its effect on the size
- Every ticket records its measurement. If a number gets worse, the reason is written and shown to Ahmed before the merge

| Ticket | Device | App size | Cold start, median of 5 | Memory |
|---|---|---|---|---|
| 201 and the tabs, 25 December 2026 | HONOR NIC-LX2, Android 15, 6 GB | 1.4 MB | 0.47 s | 41 MB |
| The inside of every screen, 25 December 2026 | The same | 2.2 MB | 0.52 s | 47 MB |
| The trial of quran-engine with the updated design and the comparison page, 25 December 2026 | The same | 8.4 MB | 0.57 s | 60 MB |

The size and the memory grew with the drawn Hafs pages of the trial, the Amiri font and the font of the surah names. Late frames on the comparison page, two runs: 0% while scrolling, 2.3% to 4.7% while the card opens and closes. A step to another difference costs one late frame of 25 to 31 ms. The phone has 6 GB, so this does not stand for one of 4 GB.

## Hafs page
- Hafs is the main riwayah. It is always inside the app and is shown as already available
- **The look is the Madinah mushaf, 1441 AH edition, as in Figma. It is not the light font.** This replaces the experiment's choice of one light font for every riwayah
- **It is drawn with [quran-engine](https://github.com/quran-ws/quran-engine)** (Ahmed, 25 December 2026). It is MIT, its data is about 26 MB, it covers Hafs only, and it can colour, hide and select a single word. It is new, so ticket 301 tries it on his phone first and compares its page with Figma. If it is slow or differs, the choice is reopened before anything is built on it
- Colouring and hiding words are built with it, for Hafs first
- It also supplies the names of the 114 surahs, in the calligraphy used in Figma. The names in Figma are examples
- QCF4, the earlier choice, is the fallback: npm package `quran-qcf4` 1.1.0, 47 files, about 37 MB. Its mapping was compared with the text of the Complex and 77,220 words match. Its licence requires its owners' permission to redistribute it
- The rights to the page data of quran-engine are recorded in ticket 111 before publishing
- Selection, copying and sharing use the real text, not the glyphs. Sharing is a picture card or plain text
- The 1405 and 1421 editions wait until after the first version

## Quran text
- It is never typed, corrected or generated. It comes from the source files only
- Every text file gets a hash, and the tests reject a file in which a letter has changed

## Riwayat
- Eight riwayat have a full mushaf. All except Hafs are downloaded when chosen

| Riwayah | How its pages are drawn |
|---|---|
| Hafs | quran-engine |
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
- How to save progress to an account without a server
- The questions in section 7 of the [app map](architecture.md)

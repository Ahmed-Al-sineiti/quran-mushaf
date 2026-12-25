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
| All 604 pages of Hafs (301), 25 December 2026 | The same | 48.2 MB | 0.60 s | 70 MB |
| Tafsirs (105, 106, 401 to 403), 25 December 2026 | The same | 48.9 MB | 0.74 s, middle of 3 | 88 MB with al-Tabari open |
| The new design of the tafsir and of the recited ayah, 25 December 2026 | The same | 48.9 MB | 0.74 s, middle of 3 | 90 MB with al-Tabari open |

The size and the memory grew with the drawn Hafs pages of the trial, the Amiri font and the font of the surah names. Late frames on the comparison page, two runs: 0% while scrolling, 2.3% to 4.7% while the card opens and closes. A step to another difference costs one late frame of 25 to 31 ms. The phone has 6 GB, so this does not stand for one of 4 GB.

Turning the pages of Hafs, two runs in light mode: 3.3% late frames at a reader's pace, 4.2% to 5.7% when flicking as fast as possible. Memory reaches 121 to 150 MB while flicking through 48 pages and falls to 118 MB at rest. A page far away is ready in about 30 ms. Before a page is turned to, its words are made into one picture in graphics memory (`picture` in `mushaf/PageView.kt`). Two simpler ways were measured and left: drawing the shapes while the page moves gives 8.6% late frames when flicking, and ordinary pictures take up to 217 MB.

## Hafs page
- Hafs is the main riwayah. It is always inside the app and is shown as already available
- **The look is the Madinah mushaf, 1441 AH edition, as in Figma. It is not the light font.** This replaces the experiment's choice of one light font for every riwayah
- **It is drawn with [quran-engine](https://github.com/quran-ws/quran-engine)** (Ahmed, 25 December 2026). It is MIT, its data adds 42 MB to the app, it covers Hafs only, and it can colour, hide and select a single word. It is new, so ticket 301 tries it on his phone first and compares its page with Figma. If it is slow or differs, the choice is reopened before anything is built on it
- Colouring and hiding words are built with it, for Hafs first
- It also supplies the names of the 114 surahs, in the calligraphy used in Figma. The names in Figma are examples
- QCF4, the earlier choice, is the fallback: npm package `quran-qcf4` 1.1.0, 47 files, about 37 MB. Its mapping was compared with the text of the Complex and 77,220 words match. Its licence requires its owners' permission to redistribute it
- The rights to the page data of quran-engine are recorded in ticket 111 before publishing
- Selection, copying and sharing use the real text, not the glyphs. Sharing is a picture card or plain text
- The 1405 and 1421 editions wait until after the first version

## Chosen and recited ayah
- An ayah the user chooses has a shape behind it. The ayah being recited has a colour alone, in light and in dark (Ahmed, 25 December 2026). When both are there, each keeps its own
- The colours are `text/reciting` for the ayah and `text/reciting-rest` for the rest of the page
- A touch while a reciter reads moves the recitation to that ayah, as in Figma, so choosing one by hand waits until it stops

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

## Tafsirs
- Six books and no others (Ahmed, 25 December 2026). Al-Muyassar is inside the app, opens first and cannot be deleted. Al-Mukhtasar, al-Saadi, al-Baghawi, Ibn Kathir and al-Tabari are downloaded, 18.7 MB together
- They are spread freely and nobody may profit from them. The app names the author of each. Ahmed closed the question of their rights with this
- The words are never changed. `tools/build_tafsirs.mjs` compares every ayah with the source, and only the display separates and numbers: what al-Muyassar says of a surah is a closed bar before the tafsir of its first ayah, a text shared by several ayat has their numbers over it, and a note opens in a card at the bottom when its number is touched
- Notes are written between `[[` and `]]` in al-Baghawi, Ibn Kathir and al-Tabari. The source has no numbers for them, so they are counted from the start of each passage
- Al-Saadi's file breaks lines in the middle of sentences, as in print. They are joined in the display
- The files are in the release `tafsirs-1` of this repository. The app knows the SHA-256 of each, so they are never replaced or deleted. A new edition is a new release
- A download goes on from where it stopped, and a book counts as being on the phone only after its file is checked. The files are left out of the phone's backup
- Android 7.0 does not know the authority of GitHub's download server, so its root certificate, ISRG Root X1, comes with the app (2 KB). This is not tested on Android 7.0 yet
- Figma draws the title for two ayat, the bar about the surah, the number of a note and its card. The title for three ayat or more is «تفسير الآيات من ٨ إلى ١٠»
- Next and previous pass over all the ayat that share a tafsir. At an end of the surah the button is not shown
- The ayah stays written over its tafsir, unlike Figma, because the sheet can cover it in the mushaf
- Ayat between ﴿ and ﴾ inside a tafsir have their own colour

Late frames while scrolling, one run each: 2.7% in al-Tabari, 3.1% in Ibn Kathir, which has the most notes.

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

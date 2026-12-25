# App map
Last updated: 25 December 2026. Approved by Ahmed (ticket 201).

Taken from the [Figma file](https://www.figma.com/design/izOOoQ6DVwFnlvxFrxVjGS), page Light Mode: 119 frames, 64 flows. Figma has no links between frames, so the flow steps and the target of each button come from the design board. Lines marked **Proposal** are not in the design.

The 119 frames are 21 screens, 23 bottom sheets, one search layer and two views drawn by Android. [figma-frames.txt](figma-frames.txt) lists every frame with its code below, its Figma node id, its flows and its Arabic name.

## 1. Screens
"Frames" is how many Figma frames show the screen. States are not separate screens.

### Full screens
| Code | Screen | Frames | Flows | States |
|---|---|---|---|---|
| A1 | Welcome | 1 | 1, 3, 4 | |
| A2 | First riwayah and language | 2 | 1, 2, 3 | Another riwayah chosen |
| A3 | **Mushaf** (tab) | 17 | 1, 3, 4, 7 to 12, 14 to 16, 19, 24 to 26, 28 to 32, 34, 36 | Reading; surah starting at the top or in the middle; ayah selected, with its actions; ayah lit after a search; ayah or page bookmarked; ayah copied; playing; range repeating |
| A4 | Index | 4 | 7, 8, 26, 27 | Tabs: surahs, juz, bookmarks; no bookmarks yet |
| A5 | Search results | 1 | none | |
| A6 | **Qiraat** (tab) | 1 | 19, 20, 21 | |
| A7 | Page comparison | 3 | 21, 22, 23 | Tabs: different words, different pronunciation, on the page, where a card with the words lies over the page and can be made small |
| A8 | Ayah comparison | 2 | 15, 16, 21 | Difference in pronunciation or in the word |
| A9 | **Hifz** (tab) | 11 | 37, 38, 42 to 44, 46, 50 to 54 | No plan; one, two, three plans; day done; days missed; another week; day expanded |
| A10 | Surah or juz picker | 3 | 37, 38, 40, 42 | For hifz or for revision |
| A11 | Plan form | 6 | 37 to 45, 55 | New, revision, edit; by pages, ayat or quarters |
| A12 | My plans | 1 | 43 | Active, paused and finished plans |
| A13 | Plan details | 1 | 43 | |
| A14 | Session | 5 | 46 to 48, 50, 54, 55 | Hifz or revision; before start, listening, page result |
| A15 | Surah completed | 1 | 55 | |
| A16 | **More** (tab) | 2 | 5, 6, 56, 59 to 63 | Signed out, signed in |
| A17 | Account | 1 | 6 | |
| A18 | Downloads | 3 | 56, 57, 58 | Tabs: reciters, riwayat, tafsirs |
| A19 | Statistics | 2 | 59 | Tabs: reading, hifz |
| A20 | About | 1 | 62 | |
| A21 | Support | 1 | 63 | |

### Bottom sheets
| Code | Sheet | Frames | Flows | Opens over |
|---|---|---|---|---|
| B1 | Sign in or create account | 3 | 3, 4, 5 | A1, A16 |
| B2 | Backup found | 1 | 4 | A1 |
| B3 | All 20 riwayat | 3 | 2, 23 | A2, A6, B5 |
| B4 | Confirm a deletion | 3 | 6, 45, 58 | A17, A11, A18 |
| B5 | **Ayah sheet**: tafsir and qiraat tabs | 5 | 14 to 18, 60 | A3 |
| B6 | Choose a tafsir | 2 | 18 | B5 |
| B7 | Compare with | 2 | 15, 21, 23 | B5, A6 |
| B8 | The two riwayat of a reader | 5 | 19, 20, 64 | A6 |
| B9 | Share an ayah | 1 | 29 | A3 |
| B10 | Where to start listening | 1 | 30, 36 | A3 |
| B11 | Recitation settings | 4 | 30, 31, 33, 34 | A3 while playing |
| B12 | Choose a reciter | 2 | 33, 35 | Replaces B11 |
| B13 | What to download | 1 | 35 | B12, A18 |
| B14 | No connection, saved reciters | 1 | 36 | A3 |
| B15 | Type of plan | 1 | 38, 42 | A9, A12 |
| B16 | Reminder time | 1 | 41 | A11 |
| B17 | Plan options: pause, delete | 1 | 44, 45 | A11, A13 |
| B18 | Calendar | 1 | 52 | A9 |
| B19 | Start from another ayah | 1 | 47 | A14 |
| B20 | Microphone is off | 1 | 49 | A14 |
| B21 | App language | 1 | 61 | A16 |
| B22 | Tafsir font size | 1 | 60 | A16 |
| B23 | Message sent | 1 | 63 | A21 |

### Other
| Code | What | Frames | Flows |
|---|---|---|---|
| O1 | Search layer over the mushaf: recent, number, word, surah name, nothing found | 5 | 10 to 13 |
| P1 | Microphone permission, drawn by Android | 1 | 48, 49 |
| P2 | Reminder notification, drawn by Android | 1 | 54 |

## 2. Navigation
```
First opening:  A1 Welcome > A2 Riwayah and language > A3 Mushaf
                A1 > B1 sign in > B2 backup found > A3

A3 Mushaf   > O1 search > A3 at the ayah
            > A4 index > A3, or A5 results
            > tap an ayah > listen, B5 tafsir or qiraat, bookmark, copy, B9 share
            > tap a coloured word > B5 qiraat of the word > A8
            > headphones > B10 > playing > B11 > B12 > B13
A6 Qiraat   > B8 riwayat of a reader > A3 in the new riwayah
            > B7 compare with > A7 > A8
A9 Hifz     > A14 session > A9, or A15 when the surah ends
            > B15 > A10 > A11 > A9
            > A12 my plans > A13 > A11
            > B18 calendar
A16 More    > A17, A18, A19, A20, A21, B21, B22
P2 reminder > A9
```

**Back, as in the design**
- A sheet or the search layer closes and shows what was under it. B12 returns to B11
- A4 returns to the mushaf. A7 returns to A6. A17 to A21 return to A16
- A10 returns to Hifz. A11 returns to A10 for a new plan
- Closing a session returns to Hifz

**Proposal, where the design is silent**
- Android's back button does what the arrow or the X on the screen does
- A screen with more than one way in returns to where the user came from. This covers A8, A11 and A13
- From another tab, back goes to the mushaf. From the mushaf, back clears a selected ayah, then leaves the app
- Each tab keeps its place when the user changes tab

## 3. Shared components
Names are those of the Figma page Design System, which has 48 component sets. The number is how many of the 119 frames use it.

| Group | Components |
|---|---|
| Everywhere | Icon Button (112), App Header (91), Button (60), Nav Bar (45), Tabs (43) |
| Sheets | Sheet Handle (43), Sheet Header (39) |
| Mushaf | Mushaf Page (41), Surah Band (4), Player (5), Ayah Actions (1) |
| Rows | List Row (13), Download Row (7), Reciter Row (5), Index Row (5), Recitation Row (4), Option Row (3), Compare Row (2) |
| Hifz | Plan Header (9), Today Card (9), Day Chip (9), Day Marker (12), Session Action (7), Timeline Day (4) |
| Fields and messages | Search Field (8), Select Field (8), Toast (4), Progress Ring (3) |

- Mushaf Page serves reading, listening, comparison and the hifz session. It must be able to colour a word, light an ayah, mark an ayah and hide words
- Keyboard and Key are drawings of the phone's own keyboard. They are not built
- Fonts: Rubik for the interface, Amiri for the details of the mushaf and the text of the tafsir, and the names font of quran-engine for surah names

## 4. Data
| Comes with the app | Downloaded when asked | Saved for the user |
|---|---|---|
| Hafs text and page | The other riwayat | Riwayah, last page, theme, language, tafsir font size |
| Index of surahs and juz | Tafsirs other than al-Muyassar | Bookmarks on ayat and pages |
| Search text | Recitations: a surah or the whole mushaf | Hifz plans, the state of each day, reminders |
| Table of differing words, with the pronunciation notes | | Reading and listening totals |
| Al-Muyassar tafsir | | Reciter, speed, tafsir, recent searches |
| List of downloads with their real sizes | | What is on the phone, and unfinished downloads |

- Live from the internet: recitation that is not downloaded, and riwayah samples
- The number of an ayah differs between riwayat (Hafs 10 is Warsh 9), so a saved ayah must record the count it belongs to
- Sizes written in Figma are examples. The app shows the real ones
- Dark is not light with other colours: in dark, cards that lie on the page have no shadow, the ornament has its own tint, and done marks are violet, not gold. Every screen is compared with its frame in both modes

## 5. Code
Two Gradle modules, as planned. A folder appears with its first file.

```
androidApp/        Android shell: icon, entry point, reminder, playback service
shared/
  app/             start of the app, tabs and navigation; the only place that joins features
  design/          Figma's colours, fonts, sizes and shared components
  data/            mushaf files, user data, plans, downloads. Imports no screen
  mushaf/          drawing of the mushaf page, and nothing else
  audio/           playing a recitation or a sample
  features/
    start/         A1, A2, B2
    reading/       A3, A4, B9
    search/        A5, O1
    ayah/          B5, B6
    qiraat/        A6, A7, A8, B7, B8
    listening/     Player, B10 to B14
    hifz/          A9 to A15, B15 to B20
    downloads/     A18
    more/          A16, A17, A19 to A21, B1, B21 to B23
```
B3 and B4 are used by several features, so they live in `design/`.

**Changes to the plan of ticket 201, and why**
- `app/` is new. Features may not call each other, yet the mushaf shows the player, the ayah sheet and the search layer. One place has to join them
- `audio/` is new. Listening, riwayah samples and comparison all play sound
- `tafsir` became `ayah`, because tafsir and qiraat are two tabs of one sheet
- `riwayat` became `qiraat`, the name of its tab
- `bookmarks` is gone. It has no screen of its own: a tab in the index and marks on the page

## 6. Heavy points
There is no blur anywhere in the design. None of these solutions changes how a screen looks.

| Point | Where | Solution |
|---|---|---|
| The mushaf page: about 15 lines, coloured words, marks | A3, A7, A14 | Draw it as one surface, not a component per word. Keep the page and its two neighbours only |
| Star and ornament images, up to 5 MB each in memory when opened at full size | A1, A2, A6, A9, A11, A13, A15, A16 | One image per background, loaded at the size of the phone and released with its screen. Cards share one copy |
| Surah names, very detailed shapes in Figma | A4, A10 and every page header | Do not use the Figma shapes. quran-engine has all 114 names in one font file, in the same calligraphy. It is 348 KB as TTF, which Android 7 needs |
| Sound wave that moves with the recitation | Player, A14 | Move it with the position of the sound, a few times a second, and redraw it alone. Stop it when it is not visible |
| A sheet over a sheet over the mushaf | B6, B7, B13 | The page underneath is not redrawn while a sheet is open |
| Search in 77 thousand words while typing | O1 | Prepared index, off the main thread, loaded on first use |
| Differences between two riwayat | A6, A7 | Computed when the data is built, not on the phone |
| Whole recitation, about 850 MB in the example | A18, B13 | Written straight to storage, can resume, and free space is checked first |
| Listening to the user's recitation | A14 | The heaviest point of all. Ticket 709 tries it on a weak phone before any decision |

## 7. Decisions and questions
**Decided by Ahmed on 25 December 2026**
- Hafs comes first, drawn with [quran-engine](https://github.com/quran-ws/quran-engine). The other riwayat are solved later
- Colouring and hiding single words are built together into the Hafs page, because the engine does both. The session screen that uses hiding (A14) still comes with the hifz tickets
- Surah names come from quran-engine (data v0.8.0), not from Figma, whose 33 names are examples

The questions below are not decided. The ticket is where the answer becomes necessary.

**Conflicts**
1. **Coloured and hidden words outside Hafs (102). Postponed by Ahmed.** The page files chosen for Warsh, Qalun, Shubah and al-Duri know only the ayah, not the word. To be solved after Hafs.
2. **The other twelve riwayat (505).** The design lets the user choose any of the 20 to read with. The decision is that only eight have a mushaf. How do the twelve look in B3 and B8?
3. **Al-Muyassar (105).** The decision is that it comes with the app. In Downloads it has a delete button, and the open tafsir in every example is al-Saadi. Which one opens first?
4. **Downloading several surahs (604).** The decision allows one surah, several, or everything. B13 offers one surah or everything.

**Missing from the design**

5. **App icon (201).** The only one is a small picture in the reminder frame. Is it the final icon?
6. **Other screen sizes (202).** Every frame is 393 x 852. How should a shorter phone, a tablet and a phone on its side look?
7. **First opening with a riwayah other than Hafs (302).** It needs a download, and A2 has no download state. What does the user see, and what if there is no connection?
8. **Microphone in the search fields (306).** It has no flow. Is it voice search, or should it go?
9. **Two ways to search (306).** The mushaf opens the search layer, and the index opens A5, which no flow uses. Are both wanted?
10. **Failed downloads (401).** No connection, or no space on the phone, is not drawn for downloads.
11. **Changing the riwayah (501).** What happens to bookmarks and hifz plans, whose pages and ayah numbers may differ?
12. **Leaving the mushaf while listening (601).** The player covers the tabs. Does the sound go on in other screens, and where is the player then?
13. **A session without the microphone (706).** How does the user move to the next page? And pause leads to the page result in the board: is that intended?
14. **What counts as a page read (801)?** Opened, or stayed on for some time?
15. **French and English (802).** Does the layout turn to left to right?
16. **Support messages (803).** The form sends text, a picture and an email address, and there is no server. Where do they go?
17. **Signing in when a backup already exists (804).** From More, with other data on the phone: which copy wins?

Already known: the screen that announces a new version is not designed, and saving progress to an account without a server is undecided.

## 8. What is an example
Ahmed asked for the inside of every screen first, and the real content last (25 December 2026). Each example sits behind the function or class that the real one will use, so the screens do not change when it is replaced.

| Part | Now | Replaced in |
|---|---|---|
| Mushaf page | Bars in the place of the words, from the real Hafs text, in `mushaf/PageView.kt` | 301 |
| Coloured words, words that only sound different, and their readings | A few words of pages 1 and 3, `data/Samples.kt`. Where the text of the other riwayah would stand, a bar is drawn | 102, 503 |
| Text of another riwayah, and of a tafsir | Grey lines and a sentence that says it comes later | 102, 105 |
| Recitation and samples | Time moves, nothing is heard, `audio/Recitation.kt` | 601 |
| Downloads | A progress that moves by itself. Sizes are examples | 401 |
| Listening to the user in a session | The permission is asked, nothing is recorded, and the words appear by a timer | 709 |
| Statistics | The numbers of the design, and the screen says so | 801 |
| Account | The example account of the design | 804 |
| Support | The form is checked, nothing is sent, and the sheet says so | 803 |
| Picture of a shared ayah, privacy policy, French and English | A short message says it comes later | 301, 903, 802 |
| Reminder of a plan | The time is saved. No notification is sent | 707 |

What is real already: surahs, juzs, the index and the search over the Hafs text, bookmarks, the place in the mushaf, the settings, and the whole calculation of the hifz plans. They are kept on the phone and tested.

A5 is not built, because no flow uses it: the index opens the search layer (question 9).

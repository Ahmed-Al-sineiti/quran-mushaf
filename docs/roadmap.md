# Roadmap
Last updated: 25 December 2026. This is a draft that Ahmed reviews. Where it differs from [decisions.md](decisions.md), the decisions win.

One ticket is open at a time. The first digit of a ticket is its phase. Flow numbers are those of the design board.

**A ticket is done when** the screen matches Figma or the difference is accepted, the tests pass, it works offline or says that it needs a connection, size and speed did not get worse without a written reason, and Ahmed has tried it on his phone.

**Order of work (Ahmed, 25 December 2026):** phase 2, then the Hafs page (301), then the rest of phase 3. A data ticket of phase 1 comes just before the first ticket that needs it. The other riwayat are solved after Hafs. **The performance budget** is in [decisions.md](decisions.md#performance).

## Phases
| Phase | Name | Ends when |
|---|---|---|
| 0 | Foundation | The plan is approved and the tools work on Ahmed's computer |
| 1 | Data | Every file is ready, checked and has a recorded source |
| 2 | App base | Figma's colours, fonts and components exist in code |
| 3 | Reading | Index, search, bookmarks and sharing work in Hafs |
| 4 | Downloads and tafsir | A tafsir can be downloaded and read offline |
| 5 | Riwayat and comparison | The riwayah can be changed and two can be compared |
| 6 | Listening | Listening and repeating work, also with the screen off |
| 7 | Hifz | A full plan with its days and reminders |
| 8 | More and account | Statistics, settings and saved progress |
| 9 | Publishing | A signed version, reviewed by a specialist and tried by 3 to 5 people |

After the Android release: the iPhone version, then the 1405 and 1421 editions of the Hafs mushaf.

**Screens first (Ahmed, 25 December 2026).** The inside of every screen is built before its content, on the branch `203-flows`. It covers 202 to 205 and the look of phases 3 to 8. Those tickets stay open for what is real in them: the list is in section 8 of the [app map](architecture.md#8-what-is-an-example).

## Tickets
### 0. Foundation
| Ticket | Work | State |
|---|---|---|
| 001 | Review the plan and answer the open decisions | Open |
| 002 | Move the experiment to its own branch and clean `main` | Done with the merge of this change |
| 003 | Record the technical decisions: language, storage, split of the code | Split done in 201, storage in 205 |
| 004 | Security document and choice of skills | |
| 005 | Set up Ahmed's computer and connect his phone | Done, 25 December 2026 |

### 1. Data
| Ticket | Work |
|---|---|
| 101 | Hafs: review the final file and add a hash that reveals any change |
| 102 | Warsh, Qalun, Shubah, al-Duri, al-Susi and al-Bazzi |
| 103 | Qunbul: find or compute its line numbers |
| 104 | Index of surahs and juz, and the search text |
| 105 | Al-Muyassar tafsir, inside the app |
| 106 | Seven tafsirs to download, and a rights review of the modern ones |
| 107 | Reciters: audio links and ayah timings for each riwayah |
| 108 | Table of differing words, with 23 to review by hand, and its owner's permission |
| 109 | Written descriptions of pronunciation |
| 110 | Format of the download files and free hosting |
| 111 | Register of sources: owner, licence, permission |

### 2. App base
| Ticket | Work |
|---|---|
| 201 | Project structure, and the [app map](architecture.md) |
| 202 | Figma's colours, fonts and sizes, by name. Amiri comes with the tafsir (402) |
| 203 | Small components: buttons, fields, rows |
| 204 | Blocks: header, navigation bar, bottom sheet. The bar and the plain title are built with 202 |
| 205 | Storage on the phone and navigation between screens. Moving between the tabs is built with 202 |
| 206 | Automatic checks on every change |

### 3. Reading
| Ticket | Work | Flows |
|---|---|---|
| 301 | The Hafs page with quran-engine: a measured trial first, then coloured, hidden and selected words | Base of all flows |
| 302 | Welcome screen and first opening | 1 |
| 303 | Index: surahs, juz, short surahs | 7, 8, 9 |
| 304 | Ayah tools: copy and share | 28, 29 |
| 305 | Bookmarks on ayat and pages | 24, 25, 26, 27 |
| 306 | Search by word, number or surah name | 10, 11, 12, 13 |

### 4. Downloads and tafsir
| Ticket | Work | Flows |
|---|---|---|
| 401 | Download engine: pause, resume, file check | Base of 402 to 404 |
| 402 | Reading tafsir and moving between ayat | 14 (tafsir), 17 |
| 403 | Changing the tafsir and downloading another | 18 |
| 404 | Downloads screen and deleting, with the names of the owners | 56, 57, 58 |

### 5. Riwayat and comparison
| Ticket | Work | Flows |
|---|---|---|
| 501 | Choosing, changing and downloading a riwayah | 2, 19, 20 |
| 502 | Hearing a sample before the download | 64 |
| 503 | Coloured words and the readings of an ayah | 14 (qiraat), 15, 16 |
| 504 | Comparing a page between two riwayat | 21, 22 |
| 505 | Designing, then building, the case of the other twelve | 23 |

### 6. Listening
| Ticket | Work | Flows |
|---|---|---|
| 601 | Player and highlighted ayah, also with the screen off | 30, 31, 32 |
| 602 | Changing the reciter and hearing a sample | 33 |
| 603 | Speed, and repeating from one ayah to another | 34 |
| 604 | Downloading a reciter for offline listening | 35, 36 |

### 7. Hifz
| Ticket | Work | Flows |
|---|---|---|
| 701 | Calculating portions and days, without screens | Base of the phase |
| 702 | Adding a hifz plan | 37, 38, 39, 40 |
| 703 | Revision plan and all plans | 42, 43 |
| 704 | Editing and deleting a plan | 44, 45 |
| 705 | Path of days and calendar | 51, 52 |
| 706 | The session and its finish button | 46, 47, 50 |
| 707 | Reminder and its time | 41, 54 |
| 708 | Missed days and finishing a surah | 53, 55 |
| 709 | Trial of voice recitation on a weak phone, then a decision to build or postpone it | 48, 49 |

### 8. More and account
| Ticket | Work | Flows |
|---|---|---|
| 801 | Overall statistics | 59 |
| 802 | Tafsir font size and app language | 60, 61 |
| 803 | About and support | 62, 63 |
| 804 | Sign-in and saved progress | 3, 4, 5, 6 |

### 9. Publishing
| Ticket | Work |
|---|---|
| 901 | Review of texts, differences and descriptions by a qiraat specialist |
| 902 | Full security review |
| 903 | Privacy policy |
| 904 | Trial with 3 to 5 people on different phones |
| 905 | Private signing key with a backup, and registration with Google |
| 906 | Release 1.0 |

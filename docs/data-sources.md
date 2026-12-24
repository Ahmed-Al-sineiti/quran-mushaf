# Data sources: what was found and what is missing
Researched 24 December 2026. Numbers come from the sources themselves. What was not confirmed says so.

How each riwayah is drawn is settled in [decisions.md](decisions.md). This file lists the sources.

## 1. Qiraat and riwayat (10 qiraat, 2 riwayat each)
"Text" means a full digital text with its font from the King Fahd Complex. "Reciters" is the count on assabile, where not every reciter has completed the Quran.

| Qiraah | Riwayah | Text | Reciters |
|---|---|---|---|
| Nafi | Warsh | Available | 59 |
| Nafi | Qalun | Available | 34 |
| Ibn Kathir | al-Bazzi | Available | 5 |
| Ibn Kathir | Qunbul | Available | 4 |
| Abu Amr | al-Duri | Available | 10 |
| Abu Amr | al-Susi | Available | 10 |
| Asim | Hafs | Available | 517 |
| Asim | Shubah | Available | 15 |
| Ibn Amir | Hisham | Page images only | 3 |
| Ibn Amir | Ibn Dhakwan | Page images only | 6 |
| Hamzah | Khalaf | Page images only | 7 |
| Hamzah | Khallad | Page images only | 4 |
| al-Kisai | Abu al-Harith | Page images only | 5 |
| al-Kisai | al-Duri | Page images only | 11 |
| Abu Jafar | Ibn Wardan | Page images only | 3 |
| Abu Jafar | Ibn Jammaz | Page images only | 3 |
| Yaqub | Ruways | Page images only | 3 |
| Yaqub | Rawh | Page images only | 2 |
| Khalaf al-Ashir | Ishaq | Page images only | 3 |
| Khalaf al-Ashir | Idris | Page images only | 2 |

- Hafs page font: npm package `quran-qcf4`, version 1.1.0. Not in the repository yet
- Vector pages for Warsh, Qalun, Shubah and al-Duri: github.com/quran-ws/quran-svg
- Text and light fonts: github.com/thetruetruth/quran-data-kfgqpc (8 riwayat, 604 pages each). A riwayah's text is about 1.4 MB, or 0.3 compressed, and its font about 0.1
- github.com/quran-ws/quran-text: 7 riwayat (without Qunbul), with one shared number for each word across riwayat, and a Kotlin library. It gives the page and line of each word, and `tools/build_mushaf.py` builds the mushaf files from it. Also useful for comparison
- Page images of the 20 riwayat: github.com/multiqiraat/mushaf-qiraats. No licence or source is given, so it is not relied on
- The Complex's terms, as quoted in the quran-text licence: free to use in software and digital publishing. The official page was not opened to confirm this

## 2. Words that differ between readers
- quranpedia.net/dumps (the qiraat file, about 1 MB, all 20 riwayat): content not checked yet
- github.com/santrirevo-droid/qiraat-table: 2,270 places for the 20 riwayat, taken from al-Nashr, with page numbers. No human has reviewed it and it has no licence, so its owner is to be asked
  - Test of 24 December 2026: compared with the Complex's text of the eight riwayat in about 1,180 differing words. 99.5% match, and the other 23 words are to be reviewed by hand. The other twelve riwayat were not tested, as they have no text
  - It covers differences in particular words only, not the general rules (imalah, hamz, madd)
- The qiraat section of the Quranic Encyclopedia (in tafsir_api): written explanations of 2,343 ayat
- All of it needs a specialist's review before publishing

## 3. Reciters
The names, with the state of their timings and their links, are in [reciters.txt](reciters.txt). They stay in Arabic there because the app shows them in Arabic. Some were written in Arabic from English pages, so they need a check before use.

- **Open index with word timings:** github.com/QUD-Technologies/quranic-universal-audio, release v5.2.0, 317 recitations. It is free on condition that the app, and everything built on the data, is free. The audio itself belongs to its owners

| Riwayah | Reciters in the open index |
|---|---|
| Hafs | 261, of which about 130 are complete with reviewed timings |
| Warsh | 12, all complete. 7 have reviewed timings |
| Qalun | 7. 3 have reviewed timings, and one has 113 surahs |
| Shubah | 2. 1 has reviewed timings |

- **Complete recitations on midad.com, without ayah timings:** 3 for al-Duri (Abu Amr), 1 for al-Susi, 1 for al-Bazzi, 2 for Qunbul
- **assabile lists for the other riwayat:** completeness not confirmed
- **Two projects cover the qiraat in one voice:** tahbeer.net shows the eight riwayat that have a text, and the rest are marked as coming soon. quranqiraat.com says that it has all ten qiraat, which is not confirmed. Both reserve all rights, so permission is needed
- **Not counted yet:** the full mp3quran list. Its interface is free without a key (600 requests a minute)

## 4. Tafsirs
github.com/spa5k/tafsir_api: more than 50 Arabic books, ayah by ayah. The original source is qul.tarteel.ai. Compressed size in MB:

| Book | Size | Note |
|---|---|---|
| al-Mukhtasar | 0.5 | Easy, modern |
| al-Muyassar | 0.6 | Easy, modern |
| al-Jalalayn | 0.7 | Short |
| al-Saadi | 1.6 | Easy. The correct copy is `ar-tafseer-al-saddi` |
| Aysar al-Tafasir, al-Jazairi | 2.2 | Easy, modern |
| al-Baghawi | 4.0 | |
| al-Wasit, Tantawi | 4.6 | Modern |
| al-Tabari | 9.1 | Detailed |
| Ibn Kathir | 9.6 | Detailed |
| al-Qurtubi | 11.5 | Detailed |

- An error in the source: the book named al-Siraj fi Gharib al-Quran holds a letter-for-letter copy of al-Saadi, so it is not used
- The repository has no general licence. The rights of the modern books (al-Muyassar, al-Mukhtasar, al-Saadi, al-Jazairi, al-Wasit) are to be checked with their publishers

## 5. Voice recitation
| Project | Size | Licence | Notes |
|---|---|---|---|
| Tilawa (github.com/yazinsai/tilawa) | Models 41.7 MB, engine about 14 MB to download | MIT | Ready Android library, offline, Hafs only, experimental |
| quran-android (github.com/mrafik92/quran-android) | Model 82 MB | GPL-3.0 | Full Kotlin app that reveals the words during recitation |
| TalqinApp zipformer-warsh | 26 MB | AGPL-3.0 | Warsh only |
| Tarteel's old model, whisper-base-ar-quran | 82 MB | Apache-2.0 | Base of many projects |

- Tilawa's published figures, on phone audio: it caught 444 of 532 planted mistakes, with 7 false alarms in 427 minutes. With real learners: 42 of 70
- It was not measured on a weak phone, and the project itself says that its speed on phones is not known yet
- It sends usage statistics by default. A setting turns this off
- Tarteel published its old model, data and recitations. No public interface to its current model was found

## 6. Suggested first package
- **Inside the app:** Hafs and al-Muyassar
- **Downloaded on request:** 7 riwayat, and 7 tafsirs (al-Mukhtasar, al-Saadi, al-Jalalayn, al-Baghawi, Ibn Kathir, al-Tabari, al-Qurtubi)
- **Reciters:** 14 for Hafs, 7 for Warsh, 3 for Qalun, 2 for Shubah, and one or more for each of al-Duri, al-Susi, al-Bazzi and Qunbul once completeness and permission are confirmed
- **Voice recitation:** a separate trial on a weak phone, Hafs only, as an optional download
- **Postponed:** a full mushaf for the other twelve riwayat

## Credit
The app is free, and the owner of each riwayah, recitation and tafsir is named in the downloads screen.

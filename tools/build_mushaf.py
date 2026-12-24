#!/usr/bin/env python3
"""Build the app's mushaf files from the quran-ws/quran-text dataset.

    git clone --depth 1 https://github.com/quran-ws/quran-text ../quran-text
    python3 tools/build_mushaf.py ../quran-text --riwayat hafs

The Quran text is copied exactly as published. This script only groups the words
by page and line; it never edits a word. Any check that fails stops the build.

Output, shared/src/commonMain/composeResources/files/mushaf/<riwayah>.txt, one record per line:
    P <page> <juz>
    S <surah>                 the band with the name of the surah
    B                         basmala
    T <surah> <ayah> <words>  a line of the mushaf; surah and ayah are those of its first word.
                              An ayah ends with ۝ and its number, which the font draws as one ornament.
"""
import argparse, collections, csv, gzip, io, pathlib, shutil, sys

DIGITS = str.maketrans("0123456789", "٠١٢٣٤٥٦٧٨٩")
FONTS = {"hafs": "UthmanicHafs-v-3.0.ttf", "shubah": "UthmanicShubah-v-3.0.ttf", "warsh": "UthmanicWarsh-v-3.0.ttf",
         "qalun": "UthmanicQaloun-v-3.0.ttf", "duri": "UthmanicDouri-V20.ttf", "susi": "UthmanicSousi-v-3.0.ttf", "bazzi": "UthmanicBazzi-v-3.0.ttf"}
END = "\u06dd"
LINES, PAGES, SURAHS = 15, 604, 114
OUT = pathlib.Path(__file__).resolve().parent.parent / "shared/src/commonMain/composeResources"


def printed(row):
    """The word with its waqf and sajdah signs, in the order the dataset lists them."""
    word = row["text"]
    for mark in filter(None, row["marks"].split("|")):
        _, side, sign = mark.split(":")
        word = f"{sign} {word}" if side == "before" else word + sign
    return word


def build(source, riwayah):
    path = source / f"data/mushaf/{riwayah}.csv.gz"
    rows = list(csv.DictReader(io.TextIOWrapper(gzip.open(path), encoding="utf8")))
    last = {(r["surah"], r["ayah"]): i for i, r in enumerate(rows)}
    pages = collections.OrderedDict()
    for i, r in enumerate(rows):
        pages.setdefault(int(r["page"]), []).append((i, r))
    if list(pages) != list(range(1, PAGES + 1)):
        sys.exit(f"{riwayah}: expected pages 1 to {PAGES}")

    out, uneven, seen = [], [], []
    for page, words in pages.items():
        out.append(f"P {page} {words[0][1]['juz']}")
        lines = collections.OrderedDict()
        for i, r in words:
            lines.setdefault(int(r["line"]), []).append((i, r))
        count = 0
        for group in lines.values():
            first = group[0][1]
            opens = first["position_in_ayah"] == "1" and first["surah"] not in seen and first["ayah"] in ("0", "1")
            if opens:
                seen.append(first["surah"])
                out.append(f"S {first['surah']}")
                count += 1
                # al-Fatihah carries the basmala in its own text and at-Tawbah has none
                if first["surah"] not in ("1", "9"):
                    out.append("B")
                    count += 1
            tokens = []
            for i, r in group:
                tokens.append(printed(r))
                if i == last[r["surah"], r["ayah"]] and r["ayah"] != "0":
                    tokens.append(END + r["ayah"].translate(DIGITS))
            out.append(f"T {first['surah']} {first['ayah']} {' '.join(tokens)}")
            count += 1
        if page > 2 and count != LINES:
            uneven.append((page, count))
    if [int(s) for s in seen] != list(range(1, SURAHS + 1)):
        sys.exit(f"{riwayah}: a surah does not open on a line of its own: {sorted(set(range(1, 115)) - set(map(int, seen)))}")
    return "\n".join(out) + "\n", uneven, rows


def words_of(text):
    """The words back from the built file, to compare them with the source."""
    for line in text.splitlines():
        if line.startswith("T "):
            for token in line.split(" ")[3:]:
                if not token.startswith(END):
                    yield token


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("source", type=pathlib.Path)
    parser.add_argument("--riwayat", nargs="+", default=["hafs"], choices=FONTS)
    args = parser.parse_args()
    (OUT / "files/mushaf").mkdir(parents=True, exist_ok=True)
    (OUT / "font").mkdir(parents=True, exist_ok=True)
    for riwayah in args.riwayat:
        text, uneven, rows = build(args.source, riwayah)
        want = [t for r in rows for t in printed(r).split(" ")]
        if list(words_of(text)) != want:
            sys.exit(f"{riwayah}: the built words differ from the source")
        (OUT / f"files/mushaf/{riwayah}.txt").write_text(text, encoding="utf8")
        shutil.copyfile(args.source / "data/fonts" / FONTS[riwayah], OUT / f"font/quran_{riwayah}.ttf")
        print(f"{riwayah}: {len(rows)} words, {len(text.encode()) / 1e6:.2f} MB, pages without {LINES} lines: {uneven[:12]} ({len(uneven)})")


if __name__ == "__main__":
    main()

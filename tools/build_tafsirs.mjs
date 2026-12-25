#!/usr/bin/env node
/*
Build the tafsir files of the app from github.com/spa5k/tafsir_api.

    git clone https://github.com/spa5k/tafsir_api ../tafsir_api
    node tools/build_tafsirs.mjs ../tafsir_api/tafsir <folder for the zip files>

It was last run on commit 311a038bf532fa84566ca1bb2cdbeb210da3d5ed. It needs Node 22 or later and no package.
The words are copied exactly as published. A text that the source repeats for every ayah it explains is kept once.
At the end every file is read back and compared with the source, and any difference stops the build.

Output:
    al-Muyassar   shared/src/commonMain/composeResources/files/tafsir/muyassar/<surah>.txt, inside the app
    the others    <book>.zip, for the release that the app downloads from. In it <surah>/<first ayah>.txt,
                  in parts, so that opening one ayah does not read a whole long surah
Each text is a list of passages, with U+001E between them: a line "<first ayah> <last ayah>", then the words.
The size and SHA-256 that are printed go in data/Tafsirs.kt.
*/
import { createHash } from 'node:crypto'
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs'
import { crc32, deflateRawSync, inflateRawSync } from 'node:zlib'

const [source, out] = process.argv.slice(2)
const INSIDE = 'shared/src/commonMain/composeResources/files/tafsir/muyassar'
const BOOKS = {
  muyassar: 'ar-tafsir-muyassar',
  mukhtasar: 'ar-tafsir-al-mukhtasar',
  saadi: 'ar-tafsir-as-saadi', // not ar-tafseer-al-saddi, where 59 ayat are empty
  baghawi: 'ar-tafsir-al-baghawi',
  'ibn-kathir': 'ar-tafsir-ibn-kathir',
  tabari: 'ar-tafsir-al-tabari',
}
const PART = 200_000
const BETWEEN = '\u001e'

function check(ok, message) { if (!ok) throw new Error(message) }

function read(folder, surah) {
  return JSON.parse(readFileSync(`${source}/${folder}/${surah}.json`, 'utf8')).map((it, i) => {
    check(it.surah === surah && it.ayah === i + 1, `${folder} ${surah}: ayah ${i + 1} is out of place`)
    check(it.text.trim() !== '' && !it.text.includes(BETWEEN), `${folder} ${surah}:${i + 1} cannot be used`)
    return it.text
  })
}

function passages(texts) {
  const list = []
  texts.forEach((text, i) => {
    const last = list.at(-1)
    if (last?.text === text) last.last = i + 1
    else list.push({ first: i + 1, last: i + 1, text })
  })
  return list
}

const write = list => list.map(it => `${it.first} ${it.last}\n${it.text}`).join(BETWEEN)

/** The text of each ayah again, from what was written. */
function readBack(text) {
  return text.split(BETWEEN).flatMap(passage => {
    const end = passage.indexOf('\n')
    const [first, last] = passage.slice(0, end).split(' ').map(Number)
    return Array(last - first + 1).fill(passage.slice(end + 1))
  })
}

function parts(list) {
  const found = [[]]
  let size = 0
  for (const passage of list) {
    if (size > PART) { found.push([]); size = 0 }
    found.at(-1).push(passage)
    size += Buffer.byteLength(passage.text)
  }
  return found
}

/** A plain zip without dates, so that the same words always give the same file. */
function zip(entries) {
  const body = [], index = []
  let at = 0
  for (const [name, text] of entries) {
    const data = Buffer.from(text), packed = deflateRawSync(data, { level: 9 }), title = Buffer.from(name)
    const facts = Buffer.alloc(26)
    facts.writeUInt16LE(20, 0)
    facts.writeUInt16LE(8, 4)
    facts.writeUInt16LE(0x21, 8) // 1 January 1980
    facts.writeUInt32LE(crc32(data), 10)
    facts.writeUInt32LE(packed.length, 14)
    facts.writeUInt32LE(data.length, 18)
    facts.writeUInt16LE(title.length, 22)
    const place = Buffer.alloc(14)
    place.writeUInt32LE(at, 10)
    body.push(Buffer.from('PK\x03\x04', 'latin1'), facts, title, packed)
    index.push(Buffer.from('PK\x01\x02\x14\x00', 'latin1'), facts, place, title)
    at += 30 + title.length + packed.length
  }
  const list = Buffer.concat(index), end = Buffer.alloc(22)
  end.write('PK\x05\x06', 'latin1')
  end.writeUInt16LE(entries.length, 8)
  end.writeUInt16LE(entries.length, 10)
  end.writeUInt32LE(list.length, 12)
  end.writeUInt32LE(at, 16)
  return Buffer.concat([...body, list, end])
}

function unzip(file) {
  const found = new Map()
  for (let at = 0; file.readUInt32LE(at) === 0x04034b50;) {
    const packed = file.readUInt32LE(at + 18), title = file.readUInt16LE(at + 26), data = at + 30 + title
    found.set(file.toString('utf8', at + 30, data), inflateRawSync(file.subarray(data, data + packed)).toString('utf8'))
    at = data + packed
  }
  return found
}

mkdirSync(out, { recursive: true })
mkdirSync(INSIDE, { recursive: true })
for (const [id, folder] of Object.entries(BOOKS)) {
  const surahs = Array.from({ length: 114 }, (_, i) => read(folder, i + 1))
  check(surahs.flat().length === 6236, `${id}: ${surahs.flat().length} ayat`)
  let file
  let again
  if (id === 'muyassar') {
    surahs.forEach((texts, i) => writeFileSync(`${INSIDE}/${i + 1}.txt`, write(passages(texts))))
    again = surahs.map((_, i) => readBack(readFileSync(`${INSIDE}/${i + 1}.txt`, 'utf8')))
    file = zip(surahs.map((texts, i) => [`${i + 1}.txt`, write(passages(texts))])) // for the size only
  } else {
    file = zip(surahs.flatMap((texts, i) => parts(passages(texts)).map(part => [`${i + 1}/${part[0].first}.txt`, write(part)])))
    writeFileSync(`${out}/${id}.zip`, file)
    again = surahs.map(() => [])
    for (const [name, text] of unzip(readFileSync(`${out}/${id}.zip`))) again[parseInt(name) - 1].push(...readBack(text))
  }
  surahs.forEach((texts, i) => {
    check(again[i].length === texts.length, `${id} ${i + 1}: ${again[i].length} ayat came back`)
    texts.forEach((text, k) => check(again[i][k] === text, `${id} ${i + 1}:${k + 1} is not the same as the source`))
  })
  console.log(id, file.length, createHash('sha256').update(file).digest('hex'))
}

import fs from 'node:fs';
import path from 'node:path';

const MW_RAW = 'C:/Users/Mehul/.gemini/antigravity/brain/3e6d600d-0afd-4cbf-a819-4cf928841f3e/scratch/mw.txt';
const OUT_DIR = 'c:/dev/ALL/app/src/main/assets/dict';

if (fs.existsSync(OUT_DIR)) fs.rmSync(OUT_DIR, { recursive: true, force: true });
fs.mkdirSync(OUT_DIR, { recursive: true });

// Exact SLP1 -> IAST converter (Cologne Sanskrit Lexicon encoding)
const SLP_MAP = {
  a: 'a', A: 'ā', i: 'i', I: 'ī', u: 'u', U: 'ū',
  f: 'ṛ', F: 'ṝ', x: 'ḷ', X: 'ḹ',
  e: 'e', E: 'ai', o: 'o', O: 'au',
  M: 'ṃ', H: 'ḥ', '~': 'ṃ',
  k: 'k', K: 'kh', g: 'g', G: 'gh', N: 'ṅ',
  c: 'c', C: 'ch', j: 'j', J: 'jh', Y: 'ñ',
  w: 'ṭ', W: 'ṭh', q: 'ḍ', Q: 'ḍh', R: 'ṇ',
  t: 't', T: 'th', d: 'd', D: 'dh', n: 'n',
  p: 'p', P: 'ph', b: 'b', B: 'bh', m: 'm',
  y: 'y', r: 'r', l: 'l', v: 'v', L: 'ḷ',
  S: 'ś', z: 'ṣ', s: 's', h: 'h',
  '\'': "'", '-': '-', ' ': ' '
};

function slp1ToIast(s) {
  let out = '';
  for (let i = 0; i < s.length; i++) {
    const ch = s[i];
    if (ch === '/' || ch === '\\' || ch === '^') continue; // Vedic accents
    out += SLP_MAP[ch] ?? ch.toLowerCase();
  }
  return out;
}

function baseBucket(iast) {
  const ch = iast[0] || '';
  if (ch === 'ā') return 'a';
  if (ch === 'ī') return 'i';
  if (ch === 'ū') return 'u';
  if (ch === 'ṛ' || ch === 'ṝ') return 'r';
  if (ch === 'ḷ' || ch === 'ḹ') return 'l';
  if (ch === 'ṅ' || ch === 'ñ' || ch === 'ṇ') return 'n';
  if (ch === 'ṭ') return 't';
  if (ch === 'ḍ') return 'd';
  if (ch === 'ś' || ch === 'ṣ') return 's';
  if (ch >= 'a' && ch <= 'z') return ch;
  return 'x';
}

function cleanGloss(rawBody) {
  // Drop <info .../>, <ls>...</ls>, <bot> refs stay text, <lang>/<gk>/<etym> stripped to keep concise English
  let g = rawBody
    .replace(/\|\|[\s\S]*$/g, '')
    .replace(/<info[^>]*\/?>/gi, '')
    .replace(/<hom>[^<]*<\/hom>/gi, '')
    .replace(/<ls[^>]*>[\s\S]*?<\/ls>/gi, '')
    .replace(/<gk>[\s\S]*?<\/gk>/gi, '')
    .replace(/\{\{[^}]*->([^};]*)\}\}/g, '$1')
    .replace(/\{\{[^}]*->([^};]*)/g, '$1')
    .replace(/\{\{([^}]*)\}\}/g, '$1')
    .replace(/\{\{|\}\}/g, '')
    .replace(/<lang>[^<]*<\/lang>\s*<etym>[^<]*<\/etym>/gi, '')
    .replace(/<lang>[^<]*<\/lang>/gi, '')
    .replace(/<etym>([^<]*)<\/etym>/gi, '$1')
    .replace(/<lex>([^<]*)<\/lex>/gi, '($1)')
    .replace(/<ab>([^<]*)<\/ab>/gi, '$1')
    .replace(/<s1>([^<]*)<\/s1>/gi, '$1')
    .replace(/<s>([^<]*)<\/s>/gi, (_, slp) => slp1ToIast(slp.replace(/[—-]/g, '')))
    .replace(/<[^>]+>/g, '')
    .replace(/&c\.\s*See\s+p\.\s*[\d,\s]+col\.\s*\d+\.?/gi, '')
    .replace(/See\s+pp?\.\s*[\d,\s]+(?:col\.\s*\d+)?\.?;?/gi, '')
    .replace(/\(for [^)]*See [^)]*\)/gi, '')
    .replace(/&c\.\s*(?:&c\.)?/g, '')
    .replace(/\(\s*[,;:.\s]*\)/g, '')
    .replace(/\[\s*[,;:.\s]*\]/g, '')
    .replace(/&amp;/g, '&').replace(/&lt;/g, '<').replace(/&gt;/g, '>')
    .replace(/\|/g, '')
    .replace(/\t+/g, ' ')
    .replace(/\r?\n+/g, ' ')
    .replace(/\s+/g, ' ')
    .replace(/([,;:])\s*(?:[,;:]\s*)+/g, '$1 ')
    .replace(/\.\s*[,;:]+/g, '.')
    .replace(/\(\s*[,;:\s]+/g, '(')
    .replace(/[,;:\s]+\)/g, ')')
    .replace(/\[\s*[,;:\s]+/g, '[')
    .replace(/[,;:\s]+\]/g, ']')
    .replace(/\s+([,.;:])/g, '$1')
    .replace(/;+/g, ';')
    .replace(/\s+/g, ' ')
    .replace(/^[,;:\s—.-]+/, '')
    .replace(/[;,\s|]+$/, '')
    .trim();

  // Keep concise high-signal meaning (preserve up to 240 chars ending at word/clause boundary)
  if (g.length > 240) {
    const cut = g.lastIndexOf(';', 240);
    if (cut > 80) g = g.slice(0, cut);
    else {
      const sp = g.lastIndexOf(' ', 235);
      g = (sp > 60 ? g.slice(0, sp) : g.slice(0, 235)) + '…';
    }
  }
  return g;
}

// Self-tests
if (slp1ToIast('Darma') !== 'dharma') throw new Error('SLP1 fail Darma');
if (slp1ToIast('vizRu') !== 'viṣṇu') throw new Error('SLP1 fail vizRu');
if (slp1ToIast('samudra') !== 'samudra') throw new Error('SLP1 fail samudra');
if (slp1ToIast('saMBava') !== 'saṃbhava' && slp1ToIast('saMBava') !== 'sambhava') throw new Error('SLP1 fail saMBava');
if (slp1ToIast('pramARa') !== 'pramāṇa') throw new Error('SLP1 fail pramARa');
console.log('SLP1 -> IAST self-tests PASSED!');

console.log('Parsing full Monier-Williams 1899 (mw.txt)...');
const raw = fs.readFileSync(MW_RAW, 'utf8');
const dict = new Map(); // iastKey -> merged concise gloss
let entriesRead = 0;

// Split by <LEND> for low memory overhead
const blocks = raw.split('<LEND>');
for (const block of blocks) {
  const kMatch = block.match(/<k1>([^\s<]+)/);
  if (!kMatch) continue;
  const barIdx = block.indexOf('¦');
  if (barIdx < 0) continue;

  const slpKey = kMatch[1].replace(/[—\-/\\^]/g, '').trim();
  if (!slpKey) continue;
  const iastKey = slp1ToIast(slpKey).replace(/[^a-zāīūṛṝḷḹṃḥṅñṭḍṇśṣ]/g, '');
  if (!iastKey) continue;

  const gloss = cleanGloss(block.slice(barIdx + 1));
  if (!gloss || gloss.length < 2) continue;
  entriesRead++;

  const existing = dict.get(iastKey);
  if (!existing) {
    dict.set(iastKey, gloss);
  } else if (existing.length < 200 && !existing.includes(gloss.slice(0, 24))) {
    // Append distinct additional sense (homonyms / secondary meanings)
    const combined = `${existing}; ${gloss}`.replace(/([,;:])\s*(?:[,;:]\s*)+/g, '$1 ').replace(/\.\s*;/g, ';').replace(/;+/g, ';');
    dict.set(iastKey, combined.length <= 280 ? combined : existing);
  }
}

console.log(`Parsed ${entriesRead} MW entries -> ${dict.size} unique Sanskrit headwords!`);

// Bucket into TSV files by first base letter
const buckets = new Map();
for (const [k, v] of dict.entries()) {
  const b = baseBucket(k);
  if (!buckets.has(b)) buckets.set(b, []);
  buckets.get(b).push(`${k}\t${v}`);
}

let totalBytes = 0;
for (const [b, lines] of [...buckets.entries()].sort()) {
  lines.sort();
  const content = lines.join('\n') + '\n';
  fs.writeFileSync(path.join(OUT_DIR, `${b}.tsv`), content, 'utf8');
  totalBytes += Buffer.byteLength(content, 'utf8');
  console.log(`  dict/${b}.tsv: ${String(lines.length).padStart(6)} words (${(Buffer.byteLength(content)/1024).toFixed(0)} KB)`);
}
console.log(`\nFULL MW DICTIONARY READY! ${buckets.size} buckets, ${dict.size} unique words, ${(totalBytes/1024/1024).toFixed(2)} MB raw TSV`);

// Quick lookup verification on Vishnu Purana 1.1.6 stems
for (const w of ['yat', 'pramāṇa', 'bhūta', 'deva', 'ādi', 'saṃbhava', 'sambhava', 'samudra', 'parvata', 'saṃsthāna', 'yathā', 'bhū', 'dharma', 'yoga', 'viṣṇu', 'kṛṣṇa', 'śrī']) {
  console.log(`  [${w}] -> ${(dict.get(w) || 'NOT FOUND').slice(0, 100)}`);
}

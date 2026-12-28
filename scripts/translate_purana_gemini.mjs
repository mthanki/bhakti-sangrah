import fs from 'node:fs';
import path from 'node:path';

const ROOT = 'c:/dev/ALL';
const ENV_PATH = path.join(ROOT, '.env.local');
const PURANAS_DIR = path.join(ROOT, 'app/src/main/assets/texts/puranas');
const PURANA_CATALOG = path.join(PURANAS_DIR, 'catalog.json');

const PURANA_CONFIG = {
  vishnu: {
    nameEn: 'Vishnu Purana',
    refEnPath: path.join(ROOT, 'app/src/main/assets/texts/vishnu_purana'),
    refCredit: 'H. H. Wilson (1840, Public Domain)',
    refPerBook: true,
    defaultDescHi: '६ अंश • संस्कृत + Wilson EN',
    defaultDescEn: '6 Books • SA + Wilson EN'
  },
  garuda: {
    nameEn: 'Garuda Purana',
    refEnPath: path.join(ROOT, 'app/src/main/assets/texts/puranas_en/garuda/b01.json'),
    refCredit: 'Manmatha Nath Dutt (1908, Public Domain)',
    refPerBook: false, // Book 1 only (ch 1–248)
    defaultDescHi: '३ काण्ड • संस्कृत + Dutt 1908 EN',
    defaultDescEn: '3 Kandas • SA + Dutt 1908 EN'
  },
  agni: {
    nameEn: 'Agni Purana',
    refEnPath: null,
    refCredit: null,
    refPerBook: false,
    defaultDescHi: 'मूल संस्कृत (BI संस्करण)',
    defaultDescEn: 'BI ed.'
  },
  bhagavata: {
    nameEn: 'Bhagavata Purana',
    refEnPath: null,
    refCredit: null,
    refPerBook: false,
    defaultDescHi: '१२ स्कन्ध • मूल संस्कृत',
    defaultDescEn: '12 Skandhas'
  },
  matsya: {
    nameEn: 'Matsya Purana',
    refEnPath: null,
    refCredit: null,
    refPerBook: false,
    defaultDescHi: 'मूल संस्कृत (अध्याय १–१७६)',
    defaultDescEn: 'Ch. 1–176'
  }
};

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

// Read GEMINI_API_KEY from env or .env.local without ever logging it
function loadApiKey() {
  if (process.env.GEMINI_API_KEY?.trim()) return process.env.GEMINI_API_KEY.trim();
  if (fs.existsSync(ENV_PATH)) {
    for (const line of fs.readFileSync(ENV_PATH, 'utf8').split(/\r?\n/)) {
      const m = line.match(/^\s*GEMINI_API_KEY\s*=\s*(.+?)\s*$/);
      if (m && m[1]) return m[1].replace(/^["']|["']$/g, '').trim();
    }
  }
  return '';
}

const API_KEY = loadApiKey();
if (!API_KEY) {
  console.error('ERROR: GEMINI_API_KEY is empty. Paste your key into c:\\dev\\ALL\\.env.local and re-run.');
  process.exit(1);
}

// Script purity validators
const DEVA_RE = /[\u0900-\u097F]/;
const GUJ_RE = /[\u0A80-\u0AFF]/;
const INDIC_RE = /[\u0900-\u097F\u0A80-\u0AFF]/;

function autoFixGujarati(s) {
  // Convert exact 1-to-1 Devanagari glyphs (vowels/consonants/matras/virama/anusvara) leaked in Tantric mantras -> Gujarati (+0x0180)
  const mapped = String(s || '').replace(/[\u0901-\u0963]/g, (ch) => {
    const code = ch.charCodeAt(0);
    if (code === 0x0950) return '\u0AD0'; // ॐ -> ૐ
    if (code === 0x093D) return '\u0ABD'; // ऽ -> ઽ
    // Standard 1-to-1 offset block (excluding Devanagari-only glyphs) + vocalic R/L vowels (0x0960-0x0963) + digits (0x0966-0x096F)
    const skip = new Set([0x0904, 0x090D, 0x090E, 0x0911, 0x0912, 0x0929, 0x0931, 0x0934, 0x093A, 0x093B, 0x0945, 0x0946, 0x0949, 0x094A, 0x094E, 0x094F]);
    if (code <= 0x094D && !skip.has(code)) return String.fromCharCode(code + 0x0180);
    if (code >= 0x0960 && code <= 0x0963) return String.fromCharCode(code + 0x0180); // ॠॡॢॣ -> ૠૡૢૣ
    if (code >= 0x0966 && code <= 0x096F) return String.fromCharCode(code + 0x0180); // digits
    return ch;
  });
  return mapped
    .replace(/\u0950/g, '\u0AD0')
    .replace(/\u093D/g, '\u0ABD')
    .replace(/।/g, '.')
    .replace(/॥/g, '.')
    .trim();
}

function checkPurity(item, saText = '') {
  const hi = String(item.hi || '').trim();
  const en = String(item.en || '').trim();
  const gu = autoFixGujarati(item.gu);
  if (!hi || !en || !gu) return { ok: false, reason: 'empty field' };
  if (DEVA_RE.test(gu)) return { ok: false, reason: `Devanagari leaked in gu: ${gu.slice(0, 45)}` };
  if (GUJ_RE.test(hi)) return { ok: false, reason: `Gujarati leaked in hi: ${hi.slice(0, 45)}` };
  if (INDIC_RE.test(en)) return { ok: false, reason: `Indic char leaked in en: ${en.slice(0, 45)}` };
  if (/[A-Za-z]{4,}/.test(hi)) return { ok: false, reason: `Latin word leaked in hi: ${hi.match(/[A-Za-z]{4,}/)[0]}` };
  if (/[A-Za-z]{4,}/.test(gu)) return { ok: false, reason: `Latin word leaked in gu: ${gu.match(/[A-Za-z]{4,}/)[0]}` };
  const isMantra = /(?:स्वाहा|ह्रीं|क्लीं|ऐं|हूं|फट्|ॐ|नमो भगवते|नमः\s*।)/.test(saText);
  const norm = (s) => s.replace(/[\s।॥०-९,.:;!?'"()\[\]-]+/g, '');
  if (!isMantra && saText && norm(hi) === norm(saText)) return { ok: false, reason: 'hi copied sa verbatim' };
  if (!isMantra && /॥[०-९]+॥/.test(hi) && !/\b(हैं|है|था|थे|थी|हुआ|हुई|हुए|बोले|कहा|ने|को|से|का|की|के|में|पर)\b/.test(hi)) {
    return { ok: false, reason: `hi looks like untranslated Sanskrit: ${hi.slice(0, 40)}` };
  }
  if (!isMantra && saText) {
    const saWords = new Set(saText.split(/\s+/).filter((w) => w.length > 2));
    const hiWords = hi.split(/\s+/).filter((w) => w.length > 2);
    if (hiWords.length >= 4) {
      const same = hiWords.filter((w) => saWords.has(w)).length;
      if (same / hiWords.length > 0.65) {
        return { ok: false, reason: `hi too close to Sanskrit (${same}/${hiWords.length} same words)` };
      }
    }
  }
  return { ok: true, hi, en, gu };
}

// Auto-discover Gemini Flash Lite / Flash models (Gemma excluded; deprecated 2.5-flash-lite excluded)
async function listCandidateModels() {
  const res = await fetch(
    `https://generativelanguage.googleapis.com/v1beta/models?pageSize=200&key=${encodeURIComponent(API_KEY)}`,
    { signal: AbortSignal.timeout(30000) }
  );
  if (!res.ok) {
    throw new Error(`Model list failed HTTP ${res.status}: ${(await res.text()).slice(0, 300)}`);
  }
  const json = await res.json();
  const names = (json.models || [])
    .filter((m) => (m.supportedGenerationMethods || []).includes('generateContent'))
    .map((m) => m.name.replace(/^models\//, ''));

  const pick = (patterns) => names.find((n) => patterns.every((p) => p.test(n)));
  const candidates = [];
  // Priority 1: Gemini 3.1 Flash Lite (15 RPM, 500 RPD - cleanest HI/EN/GU output)
  const m31fl = pick([/gemini/i, /3\.1/i, /flash/i, /lite/i]);
  if (m31fl) candidates.push({ id: m31fl, rpmDelayMs: 4600, maxChunk: 50 });
  // Priority 2: Gemini 3.5 Flash Lite (15 RPM, 500 RPD)
  const m35fl = pick([/gemini/i, /3\.5/i, /flash/i, /lite/i]);
  if (m35fl && !candidates.some((c) => c.id === m35fl)) {
    candidates.push({ id: m35fl, rpmDelayMs: 4600, maxChunk: 50 });
  }
  // Priority 3: Gemini 3.8 / 3.6 / 3 Flash (5 RPM, 20 RPD each)
  for (const ver of [/3\.8/, /3\.6/, /gemini-3-flash/]) {
    const mf = names.find((n) => ver.test(n) && /flash/i.test(n) && !/lite|tts|live|image|audio/i.test(n));
    if (mf && !candidates.some((c) => c.id === mf)) {
      candidates.push({ id: mf, rpmDelayMs: 13000, maxChunk: 50 });
    }
  }
  if (candidates.length === 0) {
    throw new Error('No matching Gemini Flash Lite / Flash models found.');
  }
  return { candidates, allCount: names.length };
}

function buildPrompt(puranaName, bookNum, chNum, verses, refText, refCredit) {
  const verseBlock = verses
    .map((v, i) => `IDX=${i} | N=${v.n}\nSA: ${v.s.replace(/\n/g, ' / ')}\nIAST: ${(v.r || '').replace(/\n/g, ' / ')}`)
    .join('\n\n');
  const refSection = refText && refCredit
    ? `You may use the public-domain ${refCredit} chapter prose below ONLY to cross-check proper names and continuity; write your OWN fresh, faithful, literal verse-by-verse translation directly from each Sanskrit verse.\n\nReference context (${refCredit}):\n${refText.slice(0, 3200)}\n\n`
    : 'Translate directly from each Sanskrit verse below.\n\n';

  return `You are a careful Sanskrit scholar translating the ${puranaName} (Book ${bookNum}, Chapter ${chNum}) directly from the original Sanskrit text into Hindi (hi), English (en), and Gujarati (gu).

${refSection}CRITICAL RULES:
1. Return a pure JSON array with EXACTLY ${verses.length} objects in the exact same order: [{"idx":0,"n":<N>,"hi":"...","en":"...","gu":"..."}, ...]
2. In "hi": TRANSLATE into natural, fluent MODERN HINDI (खड़ी बोली हिन्दी) — DO NOT copy or echo the Sanskrit shloka verbatim! Example: "श्रीपराशर उवाच" -> "श्री पराशर जी बोले:". Never include verse numbers like ॥१॥ in "hi". Use Devanagari script only (NO Gujarati letters).
3. In "gu": TRANSLATE into natural, fluent modern Gujarati (using Gujarati ૐ, NOT Devanagari ॐ; standard period/comma). NEVER leak any Devanagari letter (like श र व ण म स द ऽ) into Gujarati words (check words like પરાશર, સર્ગ, પરિમાણ, દૈત્ય, વિષ્ણુ, શ્રાવણ, મૈત્રેય).
4. In "en": TRANSLATE into clear, faithful, natural English using plain ASCII names (Brahmana, Garuda, Agni, Vishnu, Shiva, Kashyapa — NO diacritics like ā ī ū ṛ ṇ ṣ ś). NO Devanagari or Gujarati script.
5. Preserve any minor speaker intro ("गरुड जी बोले:" / "Garuda said:" / "ગરુડજી બોલ્યા:") cleanly. Do NOT invent extra chapter-end/chapter-start headers that are not present in the Sanskrit verse itself.
6. Translate every single verse LITERALLY and completely — never merge, skip, summarize, invent text, or expand words with unstated doctrinal glosses (e.g., translate "भूतानि" literally as "भूतों"/"elements"/"ભૂતો", not "five great elements").

Sanskrit verses to translate:
${verseBlock}`;
}

async function callModel(modelId, prompt) {
  const responseSchema = {
    type: 'ARRAY',
    items: {
      type: 'OBJECT',
      properties: {
        idx: { type: 'INTEGER' },
        n: { type: 'INTEGER' },
        hi: { type: 'STRING' },
        en: { type: 'STRING' },
        gu: { type: 'STRING' }
      },
      required: ['idx', 'n', 'hi', 'en', 'gu']
    }
  };
  const body = {
    contents: [{ role: 'user', parts: [{ text: prompt }] }],
    generationConfig: {
      temperature: 0.2,
      maxOutputTokens: 32768,
      responseMimeType: 'application/json',
      responseSchema
    }
  };
  const url = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(modelId)}:generateContent?key=${encodeURIComponent(API_KEY)}`;
  const res = await fetch(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
    signal: AbortSignal.timeout(180000)
  });
  const text = await res.text();
  if (!res.ok) {
    const err = new Error(`HTTP ${res.status}: ${text.slice(0, 260)}`);
    err.status = res.status;
    err.isDailyQuota = /per_day|PerDay|RPD|daily/i.test(text);
    throw err;
  }
  const data = JSON.parse(text);
  const cand = data?.candidates?.[0];
  const finishReason = cand?.finishReason || '';
  if (finishReason === 'MAX_TOKENS') {
    throw new Error('Response truncated at MAX_TOKENS');
  }
  const usage = data?.usageMetadata || {};
  const raw = cand?.content?.parts?.map((p) => p.text || '').join('') || '';
  const cleaned = raw.trim().replace(/^```(?:json)?\s*/i, '').replace(/\s*```$/i, '').trim();
  const start = cleaned.indexOf('[');
  const end = cleaned.lastIndexOf(']');
  if (start < 0 || end <= start) throw new Error(`Model did not return JSON array: ${cleaned.slice(0, 160)}`);
  return { arr: JSON.parse(cleaned.slice(start, end + 1)), usage };
}

// Balanced chapter chunking: eliminates tiny 1–5 verse tails AND caps total Sanskrit chars per request
function pickBatchIndices(todoIndices, pos, versesArr, maxChunk, maxSaChars = 5800) {
  const remaining = todoIndices.length - pos;
  const numBatches = Math.ceil(remaining / maxChunk);
  const targetCount = Math.ceil(remaining / numBatches);
  let end = pos;
  let chars = 0;
  while (end < todoIndices.length && (end - pos) < targetCount) {
    const vLen = (versesArr[todoIndices[end]].s || '').length;
    if ((end - pos) >= 10 && chars + vLen > maxSaChars) break;
    chars += vLen;
    end++;
  }
  return todoIndices.slice(pos, end);
}

function getProgress(puranaId) {
  const idx = JSON.parse(fs.readFileSync(path.join(PURANAS_DIR, puranaId, 'index.json'), 'utf8'));
  let doneCh = 0, totalCh = 0, doneV = 0, totalV = 0;
  for (const b of idx.books) {
    const d = JSON.parse(fs.readFileSync(path.join(ROOT, 'app/src/main/assets', b.assetFile), 'utf8'));
    for (const c of d.ch) {
      totalCh++;
      totalV += c.v.length;
      const dv = c.v.filter((v) => v.hi && v.en && v.gu).length;
      doneV += dv;
      if (dv === c.v.length) doneCh++;
    }
  }
  return { doneCh, totalCh, doneV, totalV };
}

function updateCatalog(puranaId) {
  const cfg = PURANA_CONFIG[puranaId];
  const { doneCh, totalCh, doneV, totalV } = getProgress(puranaId);
  if (doneV === 0) return { doneCh, totalCh, doneV, totalV };
  const cat = JSON.parse(fs.readFileSync(PURANA_CATALOG, 'utf8'));
  const entry = cat.puranas.find((p) => p.id === puranaId);
  if (entry) {
    entry.descHi = doneCh >= totalCh
      ? `${cfg.defaultDescHi} (संपूर्ण: मशीन अनुवाद)`
      : `${cfg.defaultDescHi} (${doneCh}/${totalCh} अ.: मशीन अनुवाद)`;
    entry.descEn = doneCh >= totalCh
      ? `${cfg.defaultDescEn} (All ${totalCh} ch: Machine HI/EN/GU)`
      : `${cfg.defaultDescEn} (${doneCh}/${totalCh} ch: Machine HI/EN/GU)`;
    fs.writeFileSync(PURANA_CATALOG, JSON.stringify(cat, null, 2), 'utf8');
  }
  console.log(`  [CATALOG] ${puranaId}: ${doneCh}/${totalCh} ch, ${doneV}/${totalV} shlokas (${(doneV * 100 / totalV).toFixed(1)}%)`);
  return { doneCh, totalCh, doneV, totalV };
}

function loadRefBook(cfg, bookNum) {
  if (!cfg.refEnPath) return null;
  if (cfg.refPerBook) {
    const p = path.join(cfg.refEnPath, `b0${bookNum}.json`);
    return fs.existsSync(p) ? JSON.parse(fs.readFileSync(p, 'utf8')) : null;
  }
  if (bookNum === 1 && fs.existsSync(cfg.refEnPath)) {
    return JSON.parse(fs.readFileSync(cfg.refEnPath, 'utf8'));
  }
  return null;
}

async function translatePurana(puranaId, activeModels, exhausted, maxChunksTotal, state) {
  const cfg = PURANA_CONFIG[puranaId];
  if (!cfg) throw new Error(`Unknown purana id: ${puranaId}`);
  const idx = JSON.parse(fs.readFileSync(path.join(PURANAS_DIR, puranaId, 'index.json'), 'utf8'));
  const startProg = getProgress(puranaId);
  console.log(`\n========== ${cfg.nameEn.toUpperCase()} (${startProg.doneCh}/${startProg.totalCh} ch, ${startProg.doneV}/${startProg.totalV} shlokas) ==========`);
  if (startProg.doneV >= startProg.totalV) {
    console.log(`${cfg.nameEn} is already 100% translated!`);
    return 'DONE';
  }

  for (const bMeta of idx.books) {
    const saPath = path.join(ROOT, 'app/src/main/assets', bMeta.assetFile);
    const saData = JSON.parse(fs.readFileSync(saPath, 'utf8'));
    const refData = loadRefBook(cfg, bMeta.book);

    for (const ch of saData.ch) {
      const todoIndices = ch.v
        .map((v, i) => (!v.hi || !v.en || !v.gu ? i : -1))
        .filter((i) => i >= 0);
      if (todoIndices.length === 0) continue;

      const refCh = refData ? (refData.ch.find((c) => c.c === ch.c) || refData.ch[ch.c - 1]) : null;
      const refText = refCh?.p?.join('\n\n') || '';
      console.log(`\n[${puranaId} B${bMeta.book} C${ch.c}] ${todoIndices.length}/${ch.v.length} remaining`);

      let pos = 0;
      let shrinkSize = 0;
      let failRounds = 0;
      while (pos < todoIndices.length) {
        if (maxChunksTotal > 0 && state.chunksDone >= maxChunksTotal) {
          updateCatalog(puranaId);
          return 'MAX_CHUNKS';
        }
        const avail = activeModels.filter((m) => !exhausted.has(m.id));
        if (avail.length === 0) {
          updateCatalog(puranaId);
          return 'QUOTA_EXHAUSTED';
        }

        let success = false;
        for (const model of avail) {
          const chunkSize = shrinkSize > 0 ? shrinkSize : model.maxChunk;
          const sliceIdx = pickBatchIndices(todoIndices, pos, ch.v, chunkSize, 5800);
          const sliceVerses = sliceIdx.map((i) => ch.v[i]);
          const prompt = buildPrompt(cfg.nameEn, bMeta.book, ch.c, sliceVerses, refText, cfg.refCredit);

          for (let attempt = 1; attempt <= 2; attempt++) {
            try {
              const { arr, usage } = await callModel(model.id, prompt);
              if (!Array.isArray(arr) || arr.length !== sliceVerses.length) {
                throw new Error(`Expected ${sliceVerses.length} items, got ${Array.isArray(arr) ? arr.length : typeof arr}`);
              }
              const verified = [];
              for (let k = 0; k < sliceVerses.length; k++) {
                const check = checkPurity(arr[k], sliceVerses[k].s);
                if (!check.ok) throw new Error(`Purity fail idx=${k} n=${sliceVerses[k].n}: ${check.reason}`);
                verified.push(check);
              }
              for (let k = 0; k < sliceIdx.length; k++) {
                const vi = sliceIdx[k];
                ch.v[vi].hi = verified[k].hi;
                ch.v[vi].en = verified[k].en;
                ch.v[vi].gu = verified[k].gu;
              }
              fs.writeFileSync(saPath, JSON.stringify(saData), 'utf8');
              state.chunksDone++;
              state.versesDone += sliceIdx.length;
              pos += sliceIdx.length;
              shrinkSize = 0;
              failRounds = 0;
              const tokInfo = usage.promptTokenCount ? ` [in=${usage.promptTokenCount} out=${usage.candidatesTokenCount || 0}]` : '';
              console.log(`  OK [${model.id}] ${puranaId} B${bMeta.book}.C${ch.c}: +${sliceIdx.length}${tokInfo} (chunk #${state.chunksDone}, +${state.versesDone} v this run)`);
              success = true;
              await sleep(model.rpmDelayMs);
              break;
            } catch (e) {
              console.warn(`  WARN [${model.id}] a${attempt}/2 (sz=${sliceIdx.length}): ${e.message.slice(0, 170)}`);
              if (e.status === 429 && e.isDailyQuota) {
                console.warn(`  -> Daily quota exhausted on ${model.id}.`);
                exhausted.add(model.id);
                break;
              }
              if (e.status === 503) {
                await sleep(2500);
                break;
              }
              await sleep(e.status === 429 ? 15000 : 2500);
            }
          }
          if (success) break;
        }

        if (!success) {
          // If all models still have quota but choked transiently (or chunk too dense), shrink once & cool down
          const stillAvail = activeModels.filter((m) => !exhausted.has(m.id));
          if (stillAvail.length === 0) {
            updateCatalog(puranaId);
            return 'QUOTA_EXHAUSTED';
          }
          failRounds++;
          if (failRounds === 1) {
            shrinkSize = 25;
            console.warn(`  -> All models failed once; shrinking chunk to 25 and cooling down 15s...`);
            await sleep(15000);
          } else if (failRounds === 2) {
            shrinkSize = 12;
            console.warn(`  -> Retrying with chunk=12 after 25s cooldown...`);
            await sleep(25000);
          } else if (failRounds === 3) {
            shrinkSize = 5;
            console.warn(`  -> Retrying with chunk=5 after 45s cooldown...`);
            await sleep(45000);
          } else if (failRounds <= 6) {
            console.warn(`  -> Transient outage round ${failRounds}/6; waiting 90s...`);
            await sleep(90000);
          } else {
            updateCatalog(puranaId);
            console.error(`STOPPING cleanly after 6 failed rounds at ${puranaId} B${bMeta.book}.C${ch.c} pos=${pos}. Re-run to resume.`);
            return 'FAILED';
          }
        }
      }
      // Update catalog every 5 chapters to keep I/O light
      if (ch.c % 5 === 0) updateCatalog(puranaId);
    }
    updateCatalog(puranaId);
  }
  updateCatalog(puranaId);
  return 'DONE';
}

async function main() {
  const args = process.argv.slice(2);
  const dryRun = args.includes('--dry-run');
  const puranaArg = args.find((a) => a.startsWith('--puranas='))?.split('=')[1] || 'garuda,agni';
  const maxChunks = Number(args.find((a) => a.startsWith('--max-chunks='))?.split('=')[1] || 0);
  const puranas = puranaArg.split(',').map((s) => s.trim()).filter(Boolean);

  const { candidates, allCount } = await listCandidateModels();
  console.log(`Discovered ${allCount} generateContent models. Active priority queue (Gemma excluded):`);
  candidates.forEach((m, i) => console.log(`  ${i + 1}. ${m.id} (delay=${m.rpmDelayMs}ms, chunk=${m.maxChunk})`));
  console.log(`Queue: ${puranas.join(' -> ')}`);

  if (dryRun) {
    for (const p of puranas) {
      const pr = getProgress(p);
      console.log(`  ${p}: ${pr.doneCh}/${pr.totalCh} ch, ${pr.doneV}/${pr.totalV} shlokas`);
    }
    return;
  }

  const exhausted = new Set();
  const state = { chunksDone: 0, versesDone: 0, startedAt: Date.now() };

  for (const p of puranas) {
    const status = await translatePurana(p, candidates, exhausted, maxChunks, state);
    if (status !== 'DONE') {
      const mins = ((Date.now() - state.startedAt) / 60000).toFixed(1);
      console.log(`\nRun paused with status=${status} after ${mins} min (${state.chunksDone} chunks, +${state.versesDone} shlokas).`);
      if (status === 'QUOTA_EXHAUSTED') {
        console.log('Daily free-tier quotas reset at midnight PT (~13:30 IST). Re-run this script anytime to resume from the exact next verse.');
      }
      return;
    }
  }

  const mins = ((Date.now() - state.startedAt) / 60000).toFixed(1);
  console.log(`\nALL REQUESTED PURANAS COMPLETE in ${mins} min! (${state.chunksDone} chunks, +${state.versesDone} shlokas)`);
}

main().catch((e) => {
  console.error('FATAL:', e.message);
  process.exit(1);
});

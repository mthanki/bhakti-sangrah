import fs from 'node:fs';
import path from 'node:path';

const ROOT = 'c:/dev/ALL';
const ENV_PATH = path.join(ROOT, '.env.local');
const SA_DIR = path.join(ROOT, 'app/src/main/assets/texts/puranas/vishnu');
const EN_DIR = path.join(ROOT, 'app/src/main/assets/texts/vishnu_purana');
const PURANA_CATALOG = path.join(ROOT, 'app/src/main/assets/texts/puranas/catalog.json');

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
  return String(s || '')
    .replace(/\u0950/g, '\u0AD0') // ॐ -> ૐ
    .replace(/\u093D/g, '\u0ABD') // Devanagari ऽ -> Gujarati ઽ
    .replace(/।/g, '.')
    .replace(/॥/g, '.')
    .trim();
}

function checkPurity(item, saText = '') {
  const hi = String(item.hi || '').trim();
  const en = String(item.en || '').trim();
  const gu = autoFixGujarati(item.gu);
  if (!hi || !en || !gu) return { ok: false, reason: 'empty field' };
  if (DEVA_RE.test(gu)) return { ok: false, reason: `Devanagari leaked in gu: ${gu.slice(0, 40)}` };
  if (GUJ_RE.test(hi)) return { ok: false, reason: `Gujarati leaked in hi: ${hi.slice(0, 40)}` };
  if (INDIC_RE.test(en)) return { ok: false, reason: `Indic char leaked in en: ${en.slice(0, 40)}` };
  // Guard against copying Sanskrit verbatim into Hindi!
  const norm = (s) => s.replace(/[\s।॥०-९,.:;!?'"()\[\]-]+/g, '');
  if (saText && norm(hi) === norm(saText)) return { ok: false, reason: `hi copied sa verbatim` };
  if (/॥[०-९]+॥/.test(hi) && !/\b(हैं|है|था|थे|थी|हुआ|हुई|हुए|बोले|कहा|ने|को|से|का|की|के|में|पर)\b/.test(hi)) {
    return { ok: false, reason: `hi looks like untranslated Sanskrit: ${hi.slice(0, 40)}` };
  }
  // Check token overlap with Sanskrit (if >70% identical words -> untranslated!)
  if (saText) {
    const saWords = new Set(saText.split(/\s+/).filter((w) => w.length > 2));
    const hiWords = hi.split(/\s+/).filter((w) => w.length > 2);
    if (hiWords.length >= 4) {
      const same = hiWords.filter((w) => saWords.has(w)).length;
      if (same / hiWords.length > 0.65) return { ok: false, reason: `hi too close to Sanskrit (${same}/${hiWords.length} same words)` };
    }
  }
  return { ok: true, hi, en, gu };
}

// Auto-discover available model IDs matching your free-tier high-RPD models
async function listCandidateModels() {
  const res = await fetch(`https://generativelanguage.googleapis.com/v1beta/models?pageSize=200&key=${encodeURIComponent(API_KEY)}`);
  if (!res.ok) {
    throw new Error(`Model list failed HTTP ${res.status}: ${(await res.text()).slice(0, 300)}`);
  }
  const json = await res.json();
  const names = (json.models || [])
    .filter((m) => (m.supportedGenerationMethods || []).includes('generateContent'))
    .map((m) => m.name.replace(/^models\//, ''));

  const pick = (patterns) => names.find((n) => patterns.every((p) => p.test(n)));
  const candidates = [];
  // Priority 1: Gemini 3.1 Flash Lite (15 RPM, 500 RPD - cleanest HI/EN/GU output!)
  const m31fl = pick([/gemini/i, /3\.1/i, /flash/i, /lite/i]);
  if (m31fl) candidates.push({ id: m31fl, rpmDelayMs: 4600, maxChunk: 20 });
  // Priority 2: Gemini 3.5 Flash Lite (15 RPM, 500 RPD)
  const m35fl = pick([/gemini/i, /3\.5/i, /flash/i, /lite/i]);
  if (m35fl && !candidates.some((c) => c.id === m35fl)) candidates.push({ id: m35fl, rpmDelayMs: 4600, maxChunk: 20 });
  // Priority 3: Gemini 3.8 / 3.6 / 3 Flash (5 RPM, 20 RPD each)
  for (const ver of [/3\.8/, /3\.6/, /gemini-3-flash/]) {
    const mf = names.find((n) => ver.test(n) && /flash/i.test(n) && !/lite|tts|live|image|audio/i.test(n));
    if (mf && !candidates.some((c) => c.id === mf)) candidates.push({ id: mf, rpmDelayMs: 13000, maxChunk: 20 });
  }
  if (candidates.length === 0) {
    console.log('Available generateContent models:', names.slice(0, 40));
    throw new Error('No matching Gemini Flash Lite / Flash models found.');
  }
  return { candidates, allCount: names.length };
}

function buildPrompt(bookNum, chNum, verses, wilsonRef) {
  const verseBlock = verses.map((v, i) => `IDX=${i} | N=${v.n}\nSA: ${v.s.replace(/\n/g, ' / ')}\nIAST: ${v.r.replace(/\n/g, ' / ')}`).join('\n\n');
  const refBlock = wilsonRef ? wilsonRef.slice(0, 3500) : '(no English chapter summary available)';
  return `You are a careful Sanskrit scholar translating the Vishnu Purana (Book ${bookNum}, Chapter ${chNum}) directly from the original public-domain Sanskrit text into Hindi (hi), English (en), and Gujarati (gu).

You may use the public-domain H. H. Wilson (1840) chapter prose below ONLY to cross-check proper names and continuity; write your OWN fresh, faithful, readable verse-by-verse translation directly from each Sanskrit verse.

CRITICAL RULES:
1. Return a pure JSON array with EXACTLY ${verses.length} objects in the exact same order: [{"idx":0,"n":<N>,"hi":"...","en":"...","gu":"..."}, ...]
2. In "hi": TRANSLATE into natural, fluent MODERN HINDI (खड़ी बोली हिन्दी) — DO NOT copy or echo the Sanskrit shloka verbatim! Example: "श्रीपराशर उवाच" -> "श्री पराशर जी बोले:", "स राजा बभूव" -> "वे राजा हुए।" Never include verse numbers like ॥१॥ in "hi". Use Devanagari script only (NO Gujarati letters).
3. In "gu": TRANSLATE into natural, fluent modern Gujarati (using Gujarati ૐ, NOT Devanagari ॐ; standard period/comma). NEVER leak any Devanagari letter like श र व ण म ऽ into Gujarati words (always check words like પરાશર, સર્ગ, પરિમાણ, દૈત્ય, વિષ્ણુ, શ્રાવણ).
4. In "en": TRANSLATE into clear, faithful, natural English using plain ASCII names (Brahmana, Parashara, Svayambhuva, Vishnu — NO diacritics like ā ī ū ṛ ṇ ṣ ś). NO Devanagari or Gujarati script.
5. Preserve any minor speaker intro ("श्री पराशर जी बोले:" / "Shri Parashara said:" / "શ્રી પરાશરજી બોલ્યા:") and chapter-end colophon ("[इति श्रीविष्णुपुराण ... समाप्त।]") clearly translated inside that verse.
6. Translate every single verse LITERALLY and completely — never merge, skip, summarize, invent text, or expand words with unstated doctrinal glosses (e.g., translate "भूतानि" literally as "भूतों"/"elements"/"ભૂતો", not "five great elements").

Reference context (H. H. Wilson 1840, Public Domain):
${refBlock}

Sanskrit verses to translate:
${verseBlock}`;
}

async function callModel(modelId, prompt) {
  const isGemma = /gemma/i.test(modelId);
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
      maxOutputTokens: 16384,
      ...(isGemma ? {} : { responseMimeType: 'application/json', responseSchema })
    }
  };
  const url = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(modelId)}:generateContent?key=${encodeURIComponent(API_KEY)}`;
  const res = await fetch(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
    signal: AbortSignal.timeout(90000)
  });
  const text = await res.text();
  if (!res.ok) {
    const err = new Error(`HTTP ${res.status}: ${text.slice(0, 260)}`);
    err.status = res.status;
    err.isDailyQuota = /per_day|PerDay|RPD|daily/i.test(text);
    throw err;
  }
  const data = JSON.parse(text);
  const raw = data?.candidates?.[0]?.content?.parts?.map((p) => p.text || '').join('') || '';
  const cleaned = raw.trim().replace(/^```(?:json)?\s*/i, '').replace(/\s*```$/i, '').trim();
  const start = cleaned.indexOf('[');
  const end = cleaned.lastIndexOf(']');
  if (start < 0 || end <= start) throw new Error(`Model did not return JSON array: ${cleaned.slice(0, 160)}`);
  return JSON.parse(cleaned.slice(start, end + 1));
}

function updateCatalogSummary(doneCh, totalCh, doneV, totalV) {
  const cat = JSON.parse(fs.readFileSync(PURANA_CATALOG, 'utf8'));
  const vp = cat.puranas.find((p) => p.id === 'vishnu');
  if (vp) {
    vp.descHi = doneCh >= totalCh
      ? `६ अंश • संस्कृत + Wilson EN (संपूर्ण: मशीन अनुवाद)`
      : `६ अंश • संस्कृत + Wilson EN (${doneCh}/${totalCh} अ.: मशीन अनुवाद)`;
    vp.descEn = doneCh >= totalCh
      ? `6 Books • SA + Wilson EN (All ${totalCh} ch: Machine HI/EN/GU)`
      : `6 Books • SA + Wilson EN (${doneCh}/${totalCh} ch: Machine HI/EN/GU)`;
    fs.writeFileSync(PURANA_CATALOG, JSON.stringify(cat, null, 2), 'utf8');
  }
  console.log(`Catalog updated -> ${doneCh}/${totalCh} ch, ${doneV}/${totalV} shlokas translated.`);
}

async function main() {
  const args = process.argv.slice(2);
  const dryRun = args.includes('--dry-run');
  const bookArg = args.find((a) => a.startsWith('--book='))?.split('=')[1];
  const maxChArg = Number(args.find((a) => a.startsWith('--max-chunks='))?.split('=')[1] || 0);
  const onlyModel = args.find((a) => a.startsWith('--model='))?.split('=')[1];

  const { candidates, allCount } = await listCandidateModels();
  const activeModels = onlyModel
    ? [{ id: onlyModel, rpmDelayMs: 4600, maxChunk: 25 }]
    : candidates;
  console.log(`Discovered ${allCount} generateContent models. Active priority queue:`);
  activeModels.forEach((m, i) => console.log(`  ${i + 1}. ${m.id} (delay=${m.rpmDelayMs}ms, chunk=${m.maxChunk})`));

  if (dryRun) {
    console.log('Dry run complete! Key is valid and models are ready.');
    return;
  }

  let modelIdx = 0;
  let chunksDone = 0;
  const exhausted = new Set();
  const bookNums = bookArg ? [Number(bookArg)] : [1, 2, 3, 4, 5, 6];

  outer:
  for (const bNum of bookNums) {
    const saPath = path.join(SA_DIR, `b0${bNum}.json`);
    const enPath = path.join(EN_DIR, `b0${bNum}.json`);
    const saData = JSON.parse(fs.readFileSync(saPath, 'utf8'));
    const enData = fs.existsSync(enPath) ? JSON.parse(fs.readFileSync(enPath, 'utf8')) : { ch: [] };

    for (const ch of saData.ch) {
      // Find untranslated indices in this chapter
      const todoIndices = ch.v
        .map((v, i) => (!v.hi || !v.en || !v.gu ? i : -1))
        .filter((i) => i >= 0);
      if (todoIndices.length === 0) continue;

      const enCh = enData.ch[ch.c - 1] || enData.ch.find((c) => c.c === ch.c);
      const wilsonRef = enCh?.p?.join('\n\n') || '';
      console.log(`\n[Book ${bNum} Ch ${ch.c}] ${todoIndices.length}/${ch.v.length} verses remaining`);

      let pos = 0;
      while (pos < todoIndices.length) {
        if (maxChArg > 0 && chunksDone >= maxChArg) {
          console.log(`Reached --max-chunks=${maxChArg}; stopping cleanly.`);
          break outer;
        }
        const avail = activeModels.filter((m) => !exhausted.has(m.id));
        if (avail.length === 0) {
          console.log('All model daily quotas exhausted for today! Progress saved — re-run tomorrow to resume.');
          break outer;
        }

        let success = false;
        for (const model of avail) {
          const sliceIdx = todoIndices.slice(pos, pos + model.maxChunk);
          const sliceVerses = sliceIdx.map((i) => ch.v[i]);
          const prompt = buildPrompt(bNum, ch.c, sliceVerses, wilsonRef);

          for (let attempt = 1; attempt <= 2; attempt++) {
            try {
              const arr = await callModel(model.id, prompt);
              if (!Array.isArray(arr) || arr.length !== sliceVerses.length) {
                throw new Error(`Expected ${sliceVerses.length} items, got ${Array.isArray(arr) ? arr.length : typeof arr}`);
              }
              const verified = [];
              for (let k = 0; k < sliceVerses.length; k++) {
                const check = checkPurity(arr[k], sliceVerses[k].s);
                if (!check.ok) throw new Error(`Purity fail at idx=${k} n=${sliceVerses[k].n}: ${check.reason}`);
                verified.push(check);
              }
              for (let k = 0; k < sliceIdx.length; k++) {
                const vi = sliceIdx[k];
                ch.v[vi].hi = verified[k].hi;
                ch.v[vi].en = verified[k].en;
                ch.v[vi].gu = verified[k].gu;
              }
              fs.writeFileSync(saPath, JSON.stringify(saData), 'utf8');
              chunksDone++;
              pos += sliceIdx.length;
              console.log(`  OK [${model.id}] B${bNum}.C${ch.c}: +${sliceIdx.length} (chunk #${chunksDone})`);
              success = true;
              await sleep(model.rpmDelayMs);
              break;
            } catch (e) {
              console.warn(`  WARN [${model.id}] attempt ${attempt}/2: ${e.message.slice(0, 180)}`);
              if (e.status === 429 && e.isDailyQuota) {
                console.warn(`  -> Daily quota hit on ${model.id}; marking exhausted for this run.`);
                exhausted.add(model.id);
                break;
              }
              if (e.status === 503) {
                // High demand spike - try next model immediately instead of wasting retries
                await sleep(2500);
                break;
              }
              await sleep(e.status === 429 ? 15000 : 2500);
            }
          }
          if (success) break;
        }
        if (!success) {
          console.error(`FATAL: Every available model failed on Book ${bNum} Ch ${ch.c} pos=${pos}. Re-run later to resume.`);
          break outer;
        }
      }
    }
  }

  // Recompute exact progress and update catalog.json
  let doneCh = 0, totalCh = 0, doneV = 0, totalV = 0;
  for (let b = 1; b <= 6; b++) {
    const d = JSON.parse(fs.readFileSync(path.join(SA_DIR, `b0${b}.json`), 'utf8'));
    for (const c of d.ch) {
      totalCh++;
      totalV += c.v.length;
      const dv = c.v.filter((v) => v.hi && v.en && v.gu).length;
      doneV += dv;
      if (dv === c.v.length) doneCh++;
    }
  }
  updateCatalogSummary(doneCh, totalCh, doneV, totalV);
}

main().catch((e) => {
  console.error('FATAL:', e.message);
  process.exit(1);
});

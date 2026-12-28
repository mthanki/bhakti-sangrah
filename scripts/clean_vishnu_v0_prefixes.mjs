import fs from 'node:fs';
import path from 'node:path';

const SA_DIR = 'c:/dev/ALL/app/src/main/assets/texts/puranas/vishnu';
const apply = process.argv.includes('--apply');

const HI_LEAD_RE = /^(?:\[[^\]]*(?:अध्याय|सर्ग|समाप्त|पूर्ण)[^\]]*\]\s*|(?:यहाँ|यह|इस प्रकार|इति)?\s*(?:श्री\s*)?विष्णु\s*(?:महा)?\s*पुराण[^।\n]{0,160}?(?:अध्याय|अंश)[^।\n]{0,60}?[।.]\s*)/i;
const EN_LEAD_RE = /^(?:\[[^\]]*(?:chapter|book|ends|concludes)[^\]]*\]\s*|(?:(?:This is|Here ends|Thus ends|Thus concludes|End of|The|Chapter)\s+[^.\n]{0,150}?(?:Vishnu\s*(?:Maha)?\s*Purana|chapter|book|amsa)[^.\n]{0,90}?\.\s*))/i;
const GU_LEAD_RE = /^(?:\[[^\]]*(?:અધ્યાય|પૂર્ણ|સમાપ્ત)[^\]]*\]\s*|(?:અહીં|આ|આ પ્રકારે|આમ|ઇતિ)?\s*(?:શ્રી\s*)?વિષ્ણુ\s*(?:મહા)?\s*પુરાણ[^.\n।]{0,160}?(?:અધ્યાય|અંશ)[^.\n।]{0,60}?[।.]\s*)/i;

// Safer English check: only strip if the sentence clearly refers to a chapter/book ending or header (not verse dialogue!)
function stripEn(s) {
  let out = s.trim();
  for (let i = 0; i < 3; i++) {
    const m = out.match(EN_LEAD_RE);
    if (!m) break;
    const hit = m[0];
    if (!/(?:Vishnu\s*(?:Maha)?\s*Purana|chapter\s+(?:\d+|one|two|three|four|five|six|seven|eight|nine|ten|\w+th|\w+st|\w+nd|\w+rd)|(?:first|second|third|fourth|fifth|sixth|seventh|eighth|ninth|tenth|eleventh|twelfth|thirteenth|fourteenth|fifteenth|sixteenth|seventeenth|eighteenth|nineteenth|twentieth|thirtieth|fortieth|\w+th)\s+chapter)/i.test(hit)) break;
    if (/(?:said:|asked:|replied:|spoke:|O\s+[A-Z]|Listen|Hear)/i.test(hit)) break;
    const rest = out.slice(hit.length).trim();
    if (rest.length < 15) break;
    out = rest;
  }
  return out;
}

function stripHi(s) {
  let out = s.trim();
  for (let i = 0; i < 3; i++) {
    const m = out.match(HI_LEAD_RE);
    if (!m) break;
    const hit = m[0];
    if (!/(?:अध्याय|समाप्त|पूर्ण)/.test(hit)) break;
    if (/(?:बोले:|पूछा:|कहा:|हे\s+)/.test(hit)) break;
    const rest = out.slice(hit.length).trim();
    if (rest.length < 15) break;
    out = rest;
  }
  return out;
}

function stripGu(s) {
  let out = s.trim();
  for (let i = 0; i < 3; i++) {
    const m = out.match(GU_LEAD_RE);
    if (!m) break;
    const hit = m[0];
    if (!/(?:અધ્યાય|પૂર્ણ|સમાપ્ત)/.test(hit)) break;
    if (/(?:બોલ્યા:|પૂછ્યું:|કહ્યું:|હે\s+)/.test(hit)) break;
    const rest = out.slice(hit.length).trim();
    if (rest.length < 15) break;
    out = rest;
  }
  return out;
}

let strippedHi = 0, strippedEn = 0, strippedGu = 0, remaining = [];

for (let b = 1; b <= 6; b++) {
  const file = path.join(SA_DIR, `b0${b}.json`);
  const d = JSON.parse(fs.readFileSync(file, 'utf8'));
  let changed = false;

  for (const c of d.ch) {
    const v = c.v[0];
    if (!v) continue;
    const saHead = v.s.slice(0, 60);
    if (/(?:इति\s+श्री|समाप्त|प्रारभ्यते)/.test(saHead)) continue;

    if (v.hi) {
      const nh = stripHi(v.hi);
      if (nh !== v.hi) {
        if (!apply && strippedHi < 8) console.log(`HI ${b}.${c.c}.${v.n}\n  - ${v.hi.slice(0, v.hi.length - nh.length).trim()}\n  + ${nh.slice(0, 70)}`);
        v.hi = nh; strippedHi++; changed = true;
      }
    }
    if (v.en) {
      const ne = stripEn(v.en);
      if (ne !== v.en) {
        if (!apply && strippedEn < 8) console.log(`EN ${b}.${c.c}.${v.n}\n  - ${v.en.slice(0, v.en.length - ne.length).trim()}\n  + ${ne.slice(0, 70)}`);
        v.en = ne; strippedEn++; changed = true;
      }
    }
    if (v.gu) {
      const ng = stripGu(v.gu);
      if (ng !== v.gu) {
        if (!apply && strippedGu < 8) console.log(`GU ${b}.${c.c}.${v.n}\n  - ${v.gu.slice(0, v.gu.length - ng.length).trim()}\n  + ${ng.slice(0, 70)}`);
        v.gu = ng; strippedGu++; changed = true;
      }
    }

    // Check if anything suspicious remains at start of HI/EN/GU
    const testStr = `${(v.hi || '').slice(0, 90)} | ${(v.en || '').slice(0, 90)} | ${(v.gu || '').slice(0, 90)}`;
    if (/(?:अध्याय|chapter|અધ્યાય|concluded|समाप्त|પૂર્ણ)/i.test(testStr)) {
      remaining.push(`${b}.${c.c}.${v.n}: ${testStr.slice(0, 160)}`);
    }
  }

  if (apply && changed) fs.writeFileSync(file, JSON.stringify(d), 'utf8');
}

console.log(`\n${apply ? 'APPLIED' : 'DRY RUN'}: stripped HI=${strippedHi}, EN=${strippedEn}, GU=${strippedGu}`);
console.log(`Remaining suspicious v[0] intros: ${remaining.length}`);
remaining.slice(0, 20).forEach((r) => console.log('  ?', r));

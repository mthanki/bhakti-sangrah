import fs from 'node:fs';
import path from 'node:path';

// Strips GRETIL shifted chapter-end colophon lines ("इति श्री...अध्यायः ।")
// that had no verse number tag and landed at the start of Verse 1 of the NEXT chapter.
// Safe to re-run (idempotent). Also cleans matching translated colophon prefixes in hi/en/gu.
const BASE = 'c:/dev/ALL/app/src/main/assets/texts/puranas';
const CAT = JSON.parse(fs.readFileSync(path.join(BASE, 'catalog.json'), 'utf8'));

function stripLeadingColophonSa(s) {
  const lines = s.split('\n');
  if (lines.length < 2) return s;
  if (/^इति\s+.*(अध्याय|सर्ग|परिच्छेद|स्कन्ध|काण्ड|अंश|ोंश)/.test(lines[0].trim()) || /^इति\s+श्र[ीि]/.test(lines[0].trim()) || /^श्रीविष्णुमहापुराणे\s+.*समाप्त/.test(lines[0].trim())) {
    lines.shift();
    return lines.join('\n').trim();
  }
  return s;
}

function stripLeadingColophonRo(r) {
  if (!r) return r;
  const lines = r.split('\n');
  if (lines.length < 2) return r;
  if (/^(?:iti\s+(?:śr[īi]|[\wāīūṛṃḥśṣṭḍṇ]+purāṇ)|śrīviṣṇumahāpurāṇe\s+.*samāpt)/i.test(lines[0].trim())) {
    lines.shift();
    return lines.join('\n').trim();
  }
  return r;
}

function stripTranslatedPrefix(text, lang) {
  if (!text) return text;
  let t = text.trim();
  // Remove bracketed colophons at start: [इति ... समाप्त।] / [End of ...] / [શ્રી...]
  t = t.replace(/^\[[^\]]*(?:अध्याय|समाप्त|End of|Chapter|અધ્યાય|સમાપ્ત|પૂર્ણ)[^\]]*\]\s*/i, '');
  if (lang === 'hi') {
    t = t.replace(/^(?:यहाँ|इस प्रकार|इति)\s+[^।\n]*(?:अध्याय|सर्ग|अंश)[^।\n]*(?:समाप्त|पूर्ण)[^।\n]*[।.]\s*/i, '');
    t = t.replace(/^श्रीविष्णुपुराण[^।\n]*अध्याय\s*समाप्त[।.]\s*/i, '');
  } else if (lang === 'en') {
    t = t.replace(/^(?:Here ends|Thus ends|Thus concludes|End of)\s+[^.\n]*(?:chapter|canto|section|book|amsa)[^.\n]*\.\s*/i, '');
  } else if (lang === 'gu') {
    t = t.replace(/^(?:અહીં|આ પ્રકારે|આમ|ઇતિ)\s+[^.\n]*(?:અધ્યાય|સર્ગ|અંશ)[^.\n]*(?:પૂર્ણ|સમાપ્ત)[^.\n]*\.\s*/i, '');
    t = t.replace(/^શ્રીવિષ્ણુપુરાણ[^.\n]*અધ્યાય\s*(?:પૂર્ણ|સમાપ્ત)[^.\n]*\.\s*/i, '');
  }
  return t.trim();
}

let totalFixed = 0;
let totalTrFixed = 0;
for (const p of CAT.puranas) {
  const idx = JSON.parse(fs.readFileSync(path.join(BASE, p.id, 'index.json'), 'utf8'));
  let pFixed = 0;
  for (const b of idx.books) {
    const file = path.join('c:/dev/ALL/app/src/main/assets', b.assetFile);
    const data = JSON.parse(fs.readFileSync(file, 'utf8'));
    let changed = false;
    for (const c of data.ch) {
      if (!c.v || c.v.length === 0) continue;
      const v0 = c.v[0];
      const newS = stripLeadingColophonSa(v0.s);
      if (newS !== v0.s) {
        v0.s = newS;
        v0.r = stripLeadingColophonRo(v0.r);
        if (v0.hi) { const nh = stripTranslatedPrefix(v0.hi, 'hi'); if (nh !== v0.hi && nh.length > 5) { v0.hi = nh; totalTrFixed++; } }
        if (v0.en) { const ne = stripTranslatedPrefix(v0.en, 'en'); if (ne !== v0.en && ne.length > 5) { v0.en = ne; totalTrFixed++; } }
        if (v0.gu) { const ng = stripTranslatedPrefix(v0.gu, 'gu'); if (ng !== v0.gu && ng.length > 5) { v0.gu = ng; totalTrFixed++; } }
        pFixed++;
        changed = true;
      }
    }
    if (changed) fs.writeFileSync(file, JSON.stringify(data), 'utf8');
  }
  if (pFixed > 0) console.log(`${p.id}: stripped ${pFixed} shifted colophons`);
  totalFixed += pFixed;
}
console.log(`\nDONE! Stripped ${totalFixed} shifted chapter-end colophons (${totalTrFixed} translated prefixes cleaned).`);

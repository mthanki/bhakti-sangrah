package com.bhaktisangrah.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

data class DictMatch(
    val stem: String,
    val meaning: String
)

data class WordBreakdown(
    val surfaceSa: String,
    val surfaceIast: String,
    val matches: List<DictMatch>,
    val startIdx: Int = -1,
    val endIdx: Int = -1
)

private data class SaToken(
    val text: String,
    val start: Int,
    val end: Int
)

/**
 * Offline Monier-Williams (1899, Public Domain) Sanskrit->English dictionary
 * with lazy per-letter bucket loading, inflection stripping, anusvara/sandhi
 * normalization, and greedy compound splitting. Zero startup cost.
 */
class SanskritDictionary(private val context: Context) {

    private val bucketCache = ConcurrentHashMap<Char, Map<String, String>>()

    private fun baseBucket(iast: String): Char {
        if (iast.isEmpty()) return 'x'
        return when (val ch = iast[0]) {
            'ā' -> 'a'
            'ī' -> 'i'
            'ū' -> 'u'
            'ṛ', 'ṝ' -> 'r'
            'ḷ', 'ḹ' -> 'l'
            'ṅ', 'ñ', 'ṇ' -> 'n'
            'ṭ' -> 't'
            'ḍ' -> 'd'
            'ś', 'ṣ' -> 's'
            in 'a'..'z' -> ch
            else -> 'x'
        }
    }

    private fun loadBucket(letter: Char): Map<String, String> {
        return bucketCache.getOrPut(letter) {
            try {
                val map = HashMap<String, String>(8192)
                context.assets.open("dict/$letter.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
                    for (line in lines) {
                        val tab = line.indexOf('\t')
                        if (tab > 0) {
                            map[line.substring(0, tab)] = line.substring(tab + 1)
                        }
                    }
                }
                map
            } catch (_: Exception) {
                emptyMap()
            }
        }
    }

    private fun lookupRaw(key: String): String? {
        if (key.isEmpty()) return null
        val bucket = loadBucket(baseBucket(key))
        return bucket[key]
    }

    /** High-frequency pronouns, honorifics, and indeclinables where MW headwords are noisy or inflected. */
    private val commonForms = mapOf(
        "oṃ" to DictMatch("om", "(ind.) the sacred syllable Om (Pranava), symbol of Brahman."),
        "om" to DictMatch("om", "(ind.) the sacred syllable Om (Pranava), symbol of Brahman."),
        "śrī" to DictMatch("śrī", "(honorific / f.) auspicious, sacred, glorious; goddess Lakshmi, radiance, prosperity."),
        "ca" to DictMatch("ca", "(ind.) and, also, moreover."),
        "vā" to DictMatch("vā", "(ind.) or, either."),
        "na" to DictMatch("na", "(ind.) not, no."),
        "hi" to DictMatch("hi", "(ind.) indeed, for, surely."),
        "tu" to DictMatch("tu", "(ind.) but, indeed, however."),
        "eva" to DictMatch("eva", "(ind.) alone, only, indeed, just."),
        "iti" to DictMatch("iti", "(ind.) thus, so (marks end of speech/quote)."),
        "caiva" to DictMatch("ca + eva", "(ind.) and also, and indeed."),
        "naiva" to DictMatch("na + eva", "(ind.) not at all, never."),
        "tathaiva" to DictMatch("tathā + eva", "(ind.) likewise, in the very same way."),
        "yathaiva" to DictMatch("yathā + eva", "(ind.) just as, in the very manner."),
        "atha" to DictMatch("atha", "(ind.) now, then, thereupon."),
        "api" to DictMatch("api", "(ind.) also, even, too."),
        "uvāca" to DictMatch("uvāca", "(v., pf. of √vac) said, spoke."),
        "uvaaca" to DictMatch("uvāca", "(v., pf. of √vac) said, spoke."),
        "ūcuḥ" to DictMatch("ūcuḥ", "(v., pf. pl. of √vac) they said, spoke."),
        "āha" to DictMatch("āha", "(v., pf. of √ah) said, spoke."),
        "prāha" to DictMatch("prāha", "(v.) declared, spoke forth."),
        "sarveṣām" to DictMatch("sarva", "(pron., gen. pl.) of all, of everyone."),
        "sarveṣāṃ" to DictMatch("sarva", "(pron., gen. pl.) of all, of everyone."),
        "teṣām" to DictMatch("tad", "(pron., gen. pl.) of them, their."),
        "teṣāṃ" to DictMatch("tad", "(pron., gen. pl.) of them, their."),
        "yeṣām" to DictMatch("yad", "(pron., gen. pl.) of whom, whose."),
        "yeṣāṃ" to DictMatch("yad", "(pron., gen. pl.) of whom, whose."),
        "eṣām" to DictMatch("idam", "(pron., gen. pl.) of these."),
        "eṣāṃ" to DictMatch("idam", "(pron., gen. pl.) of these."),
        "tasmāt" to DictMatch("tad", "(pron., abl.) therefore, from that."),
        "yasmāt" to DictMatch("yad", "(pron., abl.) because, from which."),
        "tasya" to DictMatch("tad", "(pron., gen.) of him, of that, his, its."),
        "yasya" to DictMatch("yad", "(pron., gen.) of whom, of which, whose."),
        "asya" to DictMatch("idam", "(pron., gen.) of this, his, its."),
        "tatra" to DictMatch("tatra", "(ind.) there, in that place."),
        "yatra" to DictMatch("yatra", "(ind.) where, in which place."),
        "tathā" to DictMatch("tathā", "(ind.) thus, so, likewise."),
        "yathā" to DictMatch("yathā", "(ind.) as, in which manner."),
        "tadā" to DictMatch("tadā", "(ind.) then, at that time."),
        "yadā" to DictMatch("yadā", "(ind.) when, at which time."),
        "sadā" to DictMatch("sadā", "(ind.) always, ever."),
        "saḥ" to DictMatch("tad", "(pron., m. nom. sg.) he, that."),
        "so" to DictMatch("tad", "(pron., m. nom. sg.) he, that."),
        "tat" to DictMatch("tad", "(pron., n.) that, it."),
        "tad" to DictMatch("tad", "(pron., n.) that, it."),
        "yat" to DictMatch("yad", "(pron., n.) which, what, that which."),
        "yad" to DictMatch("yad", "(pron., n.) which, what, that which."),
        "tvaṃ" to DictMatch("tvad", "(pron.) you, thou."),
        "tvam" to DictMatch("tvad", "(pron.) you, thou."),
        "ahaṃ" to DictMatch("asmad", "(pron.) I."),
        "aham" to DictMatch("asmad", "(pron.) I."),
        "mama" to DictMatch("asmad", "(pron., gen.) my, of me."),
        "tava" to DictMatch("tvad", "(pron., gen.) your, of thee."),
        "eṣaḥ" to DictMatch("etad", "(pron., m. nom. sg.) this."),
        "eṣa" to DictMatch("etad", "(pron., m. nom. sg.) this."),
        "idaṃ" to DictMatch("idam", "(pron., n.) this."),
        "idam" to DictMatch("idam", "(pron., n.) this."),
        "ayaṃ" to DictMatch("idam", "(pron., m. nom. sg.) this."),
        "ayam" to DictMatch("idam", "(pron., m. nom. sg.) this."),
        "cit" to DictMatch("cit", "(ind.) indef. particle (with ka/ya: someone, any, ever).")
    )

    /** Exact lookup checking common forms, MW anusvara/nasal & final-sandhi spelling variants. */
    private fun lookupWithVariants(word: String): DictMatch? {
        val clean = word.trim()
        if (clean.isEmpty()) return null

        commonForms[clean]?.let { return it }
        val mNorm = clean.replace('ṃ', 'm')
        commonForms[mNorm]?.let { return it }

        val candidates = LinkedHashSet<String>(10)
        candidates.add(clean)
        // GRETIL uses ṃ where MW often uses m / n / ṅ / ñ / ṇ
        if (clean.contains('ṃ')) {
            candidates.add(mNorm)
            candidates.add(clean.replace('ṃ', 'n'))
            candidates.add(clean.replace("ṃk", "ṅk").replace("ṃg", "ṅg"))
            candidates.add(clean.replace("ṃc", "ñc").replace("ṃj", "ñj"))
            candidates.add(clean.replace("ṃṭ", "ṇṭ").replace("ṃḍ", "ṇḍ").replace("ṃṇ", "ṇṇ"))
            candidates.add(clean.replace("ṃt", "nt").replace("ṃd", "nd").replace("ṃn", "nn"))
            candidates.add(clean.replace("ṃp", "mp").replace("ṃb", "mb").replace("ṃbh", "mbh"))
        }
        // Reverse: m/n/ṅ/ñ/ṇ before consonant -> ṃ
        if (clean.contains('m')) candidates.add(clean.replace("mbh", "ṃbh").replace("mp", "ṃp").replace("mb", "ṃb"))
        // Final sandhi normalization
        if (clean.endsWith('o') && clean.length > 2) candidates.add(clean.dropLast(1) + "a")
        if (clean.endsWith('m') && clean.length > 2) candidates.add(clean.dropLast(1))
        if (clean.endsWith('ṃ') && clean.length > 2) candidates.add(clean.dropLast(1))
        if (clean.endsWith('ḥ') && clean.length > 2) {
            candidates.add(clean.dropLast(1))
            candidates.add(clean.dropLast(1) + "s")
        }
        if (clean.endsWith('r') && clean.length > 2) candidates.add(clean.dropLast(1) + "ḥ")
        if (clean.endsWith('ś') && clean.length > 2) candidates.add(clean.dropLast(1) + "s")
        if (clean.endsWith('ṣ') && clean.length > 2) candidates.add(clean.dropLast(1) + "s")

        for (c in candidates) {
            val hit = lookupRaw(c)
            if (hit != null) return DictMatch(c, hit)
        }
        return null
    }

    /** Strip common Sanskrit nominal/verbal suffixes to reach the dictionary stem. */
    private fun lookupStem(word: String): DictMatch? {
        lookupWithVariants(word)?.let { return it }

        // Normalize anusvara ṃ -> m before matching endings (fixes -ānāṃ, -īnāṃ, -ūnāṃ, -eṣāṃ, -bhyāṃ, etc.)
        val norm = word.replace('ṃ', 'm')
        if (norm != word) commonForms[norm]?.let { return it }

        val endings = listOf(
            "ānām" to listOf("a", "ā", ""),
            "āṇām" to listOf("a", "ā", ""),
            "īnām" to listOf("i", "ī"),
            "īṇām" to listOf("i", "ī"),
            "ūnām" to listOf("u", "ū"),
            "ūṇām" to listOf("u", "ū"),
            "eṣām" to listOf("a"),
            "esām" to listOf("a"),
            "āsām" to listOf("ā", "a"),
            "āyām" to listOf("ā", "a"),
            "āyāḥ" to listOf("ā", "a"),
            "ebhyaḥ" to listOf("a", "i"),
            "ebhyo" to listOf("a", "i"),
            "ābhyaḥ" to listOf("ā", "a"),
            "ābhyām" to listOf("a", "ā"),
            "ibhyām" to listOf("i"),
            "ubhyām" to listOf("u"),
            "asya" to listOf("a"),
            "āni" to listOf("a", "an", ""),
            "āṇi" to listOf("a", "an", ""),
            "īni" to listOf("i", "ī", "in"),
            "ūni" to listOf("u", "ū"),
            "āya" to listOf("a"),
            "ena" to listOf("a"),
            "eṇa" to listOf("a"),
            "eṣu" to listOf("a"),
            "esu" to listOf("a"),
            "āsu" to listOf("ā"),
            "iṣu" to listOf("i"),
            "uṣu" to listOf("u"),
            "ayoḥ" to listOf("a", "i"),
            "ābhiḥ" to listOf("ā", "a"),
            "aiḥ" to listOf("a"),
            "ibhiḥ" to listOf("i"),
            "ubhiḥ" to listOf("u"),
            "āt" to listOf("a", ""),
            "ād" to listOf("a", ""),
            "ān" to listOf("a"),
            "ām" to listOf("ā", "a"),
            "āḥ" to listOf("a", "ā", ""),
            "aḥ" to listOf("a", ""),
            "am" to listOf("a", "ā", ""),
            "im" to listOf("i"),
            "um" to listOf("u"),
            "au" to listOf("a", "i", ""),
            "ā" to listOf("a", "ā"),
            "e" to listOf("a", "ā"),
            "o" to listOf("a", "as", "u"),
            "iḥ" to listOf("i", ""),
            "īḥ" to listOf("ī", "i"),
            "uḥ" to listOf("u", ""),
            "ūḥ" to listOf("ū", "u"),
            "as" to listOf("a"),
            "ar" to listOf("a", "ṛ"),
            "s" to listOf(""),
            "t" to listOf(""),
            "d" to listOf(""),
            "m" to listOf("a", ""),
            "n" to listOf("a", ""),
            "nti" to listOf("a", ""),
            "ti" to listOf("a", ""),
            "te" to listOf("a", ""),
            "nte" to listOf("a", ""),
            "taḥ" to listOf("ta", "a", ""),
            "tāḥ" to listOf("ta", "a", ""),
            "tam" to listOf("ta", "a", ""),
            "tān" to listOf("ta", "a", ""),
            "tvā" to listOf("", "a"),
            "tum" to listOf("", "a"),
            "ya" to listOf("a", "")
        )

        for ((suf, repls) in endings) {
            if (norm.length > suf.length + 1 && norm.endsWith(suf)) {
                val base = norm.dropLast(suf.length)
                for (r in repls) {
                    val cand = base + r
                    if (cand.length >= 2) {
                        lookupWithVariants(cand)?.let { return it }
                    }
                }
            }
        }
        return null
    }

    /** Check if a left substring is a clean exact/inflected stem or common pronoun (for sandhi splitting). */
    private fun matchLeftWord(leftRaw: String): DictMatch? {
        lookupWithVariants(leftRaw)?.let { return it }
        if (leftRaw.endsWith('ā')) lookupWithVariants(leftRaw.dropLast(1) + "a")?.let { return it }
        if (leftRaw.length >= 4 && (
                leftRaw.endsWith("ām") || leftRaw.endsWith("āṃ") ||
                    leftRaw.endsWith("am") || leftRaw.endsWith("aṃ") ||
                    leftRaw.endsWith("eṣām") || leftRaw.endsWith("eṣāṃ")
                )
        ) {
            lookupStem(leftRaw)?.let { return it }
        }
        return null
    }

    /** Greedy recursive compound splitter for samāsa words and common visarga/vowel sandhi. */
    private fun splitCompound(word: String, depth: Int = 0): List<DictMatch> {
        if (word.length < 2 || depth > 4) return emptyList()
        lookupStem(word)?.let { return listOf(it) }
        if (word.length < 5) return emptyList()

        // Try longest plausible left prefix (>= 3 chars)
        val maxLeft = (word.length - 2).coerceAtMost(16)
        for (len in maxLeft downTo 3) {
            val leftRaw = word.substring(0, len)
            val rightRaw = word.substring(len)
            val leftHit = matchLeftWord(leftRaw)
            if (leftHit != null) {
                // 1) Prefer visarga sandhi when right piece is a classic enclitic/pronoun (e.g., ātyantika+s+tu, naimittika+s+teṣām, ya+ś+ca)
                //    so "stu" doesn't falsely match bare verb root √stu ("to praise").
                if (rightRaw.length >= 3) {
                    val r0 = rightRaw[0]
                    val r1 = rightRaw[1]
                    val isVisarga = (r0 == 's' && (r1 == 't' || r1 == 's')) ||
                        (r0 == 'ś' && (r1 == 'c' || r1 == 'ś')) ||
                        (r0 == 'ṣ' && r1 == 'ṣ')
                    if (isVisarga) {
                        val afterS = rightRaw.substring(1)
                        val commonTail = commonForms[afterS] ?: commonForms[afterS.replace('ṃ', 'm')]
                        if (commonTail != null) return listOf(leftHit, commonTail)
                    }
                }

                // 2) Direct split
                val rightHits = splitCompound(rightRaw, depth + 1)
                if (rightHits.isNotEmpty()) return listOf(leftHit) + rightHits

                // 3) General visarga sandhi fallback
                if (rightRaw.length >= 3) {
                    val r0 = rightRaw[0]
                    val r1 = rightRaw[1]
                    val visargaCut = (r0 == 's' && (r1 == 't' || r1 == 's')) ||
                        (r0 == 'ś' && (r1 == 'c' || r1 == 'ś')) ||
                        (r0 == 'ṣ' && r1 == 'ṣ')
                    if (visargaCut) {
                        val rVis = splitCompound(rightRaw.substring(1), depth + 1)
                        if (rVis.isNotEmpty()) return listOf(leftHit) + rVis
                    }
                }

                // 3) Vowel-sandhi recovery on right piece (ā -> a/ā, e -> i/ī, o -> u/ū)
                val last = leftRaw.last()
                if (last == 'ā' || last == 'e' || last == 'o') {
                    val altLeftHit = lookupWithVariants(leftRaw.dropLast(1) + "a")
                    val altInit = when (last) {
                        'ā' -> listOf("a", "ā")
                        'e' -> listOf("i", "ī")
                        else -> listOf("u", "ū")
                    }
                    if (altLeftHit != null) {
                        for (v in altInit) {
                            val rHits = splitCompound(v + rightRaw, depth + 1)
                            if (rHits.isNotEmpty()) return listOf(altLeftHit) + rHits
                        }
                    }
                }

                // 4) Left already vowel-final a/ā coalesced with right ā (e.g., devādīnām -> deva + ādi, tathaivātyantiko -> tathaiva + ātyantika)
                if (last == 'a' || last == 'ā') {
                    val rHits2 = splitCompound("ā" + rightRaw, depth + 1)
                    if (rHits2.isNotEmpty()) return listOf(leftHit) + rHits2
                    if (last == 'a') {
                        val rHits3 = splitCompound("a" + rightRaw, depth + 1)
                        if (rHits3.isNotEmpty()) return listOf(leftHit) + rHits3
                    }
                }
            }
        }
        // Fallback 2-char prefix (like "ca", "na", "sa", "su", "vi", "ni", "pra", "ya", "ka")
        if (word.length >= 5) {
            val left2 = word.substring(0, 2)
            val right2 = word.substring(2)
            val hit2 = lookupWithVariants(left2)
            if (hit2 != null) {
                val rHits = splitCompound(right2, depth + 1)
                if (rHits.isNotEmpty()) return listOf(hit2) + rHits
                if (right2.length >= 3 && ((right2[0] == 's' && right2[1] == 't') || (right2[0] == 'ś' && right2[1] == 'c'))) {
                    val rVis = splitCompound(right2.substring(1), depth + 1)
                    if (rVis.isNotEmpty()) return listOf(hit2) + rVis
                }
            }
        }
        return emptyList()
    }

    suspend fun analyzeVerse(saText: String, iastText: String = ""): List<WordBreakdown> =
        withContext(Dispatchers.IO) {
            val saTokens = tokenizeSaWithSpans(saText)
            val iastTokens = if (iastText.isNotBlank()) tokenizeIast(iastText) else emptyList()

            if (saTokens.isNotEmpty() && saTokens.size == iastTokens.size) {
                val result = ArrayList<WordBreakdown>(saTokens.size)
                for (i in saTokens.indices) {
                    val tok = saTokens[i]
                    val norm = iastTokens[i]
                    if (norm.isEmpty()) continue
                    result.add(WordBreakdown(tok.text, norm, lookupToken(norm), tok.start, tok.end))
                }
                return@withContext result
            }

            if (saTokens.isNotEmpty()) {
                val result = ArrayList<WordBreakdown>(saTokens.size)
                for (tok in saTokens) {
                    val subIasts = tokenizeIast(devanagariToIast(tok.text))
                    if (subIasts.isEmpty()) continue
                    val matches = ArrayList<DictMatch>()
                    for (sub in subIasts) {
                        matches.addAll(lookupToken(sub))
                    }
                    result.add(WordBreakdown(tok.text, subIasts.joinToString(" "), matches, tok.start, tok.end))
                }
                return@withContext result
            }

            val fallbackIast = if (iastText.isNotBlank()) iastTokens else tokenizeIast(devanagariToIast(saText))
            fallbackIast.map { norm -> WordBreakdown(norm, norm, lookupToken(norm)) }
        }

    private fun lookupToken(norm: String): List<DictMatch> =
        commonForms[norm]?.let { listOf(it) } ?: splitCompound(norm)

    private val saTokenRegex = Regex("[^।॥०-९0-9,.;:!?\"'()\\[\\]{}–—\\s]+")

    private fun tokenizeSaWithSpans(text: String): List<SaToken> =
        saTokenRegex.findAll(text)
            .map { SaToken(it.value, it.range.first, it.range.last + 1) }
            .filter { tok -> tok.text.isNotEmpty() && !tok.text.all { ch -> ch == 'ऽ' } }
            .toList()

    private fun tokenizeIast(text: String): List<String> = text
        .lowercase()
        .replace('ṁ', 'ṃ')
        .replace("r̥", "ṛ")
        .replace("l̥", "ḷ")
        .replace(Regex("[|/.,;:!?\"'’()\\[\\]{}0-9–—-]+"), " ")
        .split(Regex("\\s+"))
        .map { it.replace(Regex("[^a-zāīūṛṝḷḹṃḥṅñṭḍṇśṣ]"), "") }
        .filter { it.isNotEmpty() }

    /** Clean Devanagari -> IAST converter (used for Gita verses which store Devanagari only). */
    private fun devanagariToIast(input: String): String {
        val indep = mapOf(
            'अ' to "a", 'आ' to "ā", 'इ' to "i", 'ई' to "ī", 'उ' to "u", 'ऊ' to "ū",
            'ऋ' to "ṛ", 'ॠ' to "ṝ", 'ऌ' to "ḷ", 'ए' to "e", 'ऐ' to "ai", 'ओ' to "o", 'औ' to "au",
            'ॐ' to "oṃ"
        )
        val cons = mapOf(
            'क' to "k", 'ख' to "kh", 'ग' to "g", 'घ' to "gh", 'ङ' to "ṅ",
            'च' to "c", 'छ' to "ch", 'ज' to "j", 'झ' to "jh", 'ञ' to "ñ",
            'ट' to "ṭ", 'ठ' to "ṭh", 'ड' to "ḍ", 'ढ' to "ḍh", 'ण' to "ṇ",
            'त' to "t", 'थ' to "th", 'द' to "d", 'ध' to "dh", 'न' to "n",
            'प' to "p", 'फ' to "ph", 'ब' to "b", 'भ' to "bh", 'म' to "m",
            'य' to "y", 'र' to "r", 'ल' to "l", 'व' to "v", 'ळ' to "ḷ",
            'श' to "ś", 'ष' to "ṣ", 'स' to "s", 'ह' to "h"
        )
        val matras = mapOf(
            'ा' to "ā", 'ि' to "i", 'ी' to "ī", 'ु' to "u", 'ू' to "ū",
            'ृ' to "ṛ", 'ॄ' to "ṝ", 'ॢ' to "ḷ", 'े' to "e", 'ै' to "ai", 'ो' to "o", 'ौ' to "au"
        )
        val sb = StringBuilder(input.length * 2)
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            val c = cons[ch]
            if (c != null) {
                sb.append(c)
                val next = input.getOrNull(i + 1)
                when {
                    next == '्' -> i++
                    next != null && matras.containsKey(next) -> {
                        sb.append(matras[next])
                        i++
                    }
                    else -> sb.append('a')
                }
            } else if (indep.containsKey(ch)) {
                sb.append(indep[ch])
            } else if (ch == 'ं') {
                sb.append('ṃ')
            } else if (ch == 'ः') {
                sb.append('ḥ')
            } else if (ch == 'ऽ') {
                sb.append(' ')
            } else if (ch == '।' || ch == '॥' || ch == '\n') {
                sb.append(' ')
            } else {
                sb.append(ch)
            }
            i++
        }
        return sb.toString()
    }
}

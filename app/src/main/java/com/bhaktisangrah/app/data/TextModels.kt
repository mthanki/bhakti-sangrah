package com.bhaktisangrah.app.data

import kotlinx.serialization.Serializable

enum class AppLanguage(val code: String) {
    HINDI("hi"),
    ENGLISH("en");

    fun toggled(): AppLanguage = if (this == HINDI) ENGLISH else HINDI

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code == ENGLISH.code) ENGLISH else HINDI
    }
}

@Serializable
data class TextCatalog(
    val version: Int = 2,
    val texts: List<CatalogEntry> = emptyList()
)

@Serializable
data class CatalogEntry(
    val id: String,
    val title: String,
    val titleEn: String = "",
    val subtitle: String,
    val subtitleEn: String = "",
    val category: String,
    val categoryEn: String = "",
    val summary: String,
    val summaryEn: String = "",
    val type: String = "paath",
    val silhouette: String = "gada",
    val assetFile: String = "",
    val available: Boolean = false
) {
    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.ENGLISH && titleEn.isNotBlank()) titleEn else title

    fun localizedSubtitle(lang: AppLanguage): String =
        if (lang == AppLanguage.ENGLISH && subtitleEn.isNotBlank()) subtitleEn else subtitle

    fun localizedSummary(lang: AppLanguage): String =
        if (lang == AppLanguage.ENGLISH && summaryEn.isNotBlank()) summaryEn else summary
}

@Serializable
data class SacredText(
    val id: String,
    val invocation: String = "",
    val title: String,
    val subtitle: String,
    val silhouette: String = "gada",
    val sections: List<TextSection> = emptyList()
)

@Serializable
data class TextSection(
    val id: String,
    val heading: String,
    val type: String,
    val showNumbers: Boolean = true,
    val verses: List<Verse> = emptyList()
)

@Serializable
data class Verse(
    val number: Int,
    val numeral: String,
    val lines: List<String>,
    val motif: String? = null
)

@Serializable
data class GitaIndex(
    val titleHi: String,
    val titleEn: String,
    val attributionEn: String = "",
    val attributionHi: String = "",
    val totalVerses: Int = 701,
    val chapters: List<GitaChapterSummary> = emptyList()
)

@Serializable
data class GitaChapterSummary(
    val chapter: Int,
    val numeral: String,
    val versesCount: Int,
    val nameSa: String,
    val nameEn: String,
    val meaningEn: String,
    val meaningHi: String,
    val nameGu: String = "",
    val assetFile: String
)

@Serializable
data class GitaChapter(
    val chapter: Int,
    val nameSa: String,
    val nameEn: String,
    val meaningEn: String,
    val meaningHi: String,
    val nameGu: String = "",
    val verses: List<GitaVerse> = emptyList()
)

@Serializable
data class GitaVerse(
    val v: Int,
    val vn: String,
    val sa: String,
    val hi: String = "",
    val en: String = "",
    val gu: String = ""
)

@Serializable
data class MbhIndex(
    val titleHi: String,
    val titleEn: String,
    val attributionEn: String = "",
    val attributionHi: String = "",
    val totalChapters: Int = 0,
    val totalShlokas: Int = 0,
    val parvas: List<MbhParvaSummary> = emptyList()
)

@Serializable
data class MbhParvaSummary(
    val parva: Int,
    val numeral: String,
    val nameSa: String,
    val nameEn: String,
    val meaningEn: String,
    val meaningHi: String,
    val chaptersCount: Int,
    val shlokasCount: Int,
    val assetFile: String
)

@Serializable
data class MbhParva(
    val p: Int,
    val ch: List<MbhChapter> = emptyList()
)

@Serializable
data class MbhChapter(
    val c: Int,
    val v: List<MbhVerse> = emptyList()
)

@Serializable
data class MbhVerse(
    val n: Int,
    val s: String,
    val r: String = ""
)

@Serializable
data class MbhEnIndex(
    val titleEn: String,
    val titleHi: String,
    val noteEn: String = "",
    val noteHi: String = "",
    val totalSections: Int = 0,
    val parvas: List<MbhEnParvaSummary> = emptyList()
)

@Serializable
data class MbhEnParvaSummary(
    val parva: Int,
    val numeral: String,
    val nameSa: String,
    val nameEn: String,
    val sectionsCount: Int,
    val assetFile: String
)

@Serializable
data class MbhEnParva(
    val p: Int,
    val t: String,
    val ts: String = "",
    val sec: List<MbhEnSection> = emptyList()
)

@Serializable
data class MbhEnSection(
    val n: Int,
    val sub: String = "",
    val sa: Int = 0,
    val p: List<String> = emptyList()
)

@Serializable
data class PuranaIndex(
    val titleHi: String,
    val titleEn: String,
    val attributionEn: String = "",
    val attributionHi: String = "",
    val totalChapters: Int = 0,
    val books: List<PuranaBookSummary> = emptyList()
)

@Serializable
data class PuranaBookSummary(
    val book: Int,
    val numeral: String,
    val nameSa: String,
    val nameEn: String,
    val meaningHi: String,
    val meaningEn: String,
    val chaptersCount: Int,
    val assetFile: String
)

@Serializable
data class PuranaBook(
    val b: Int,
    val ch: List<PuranaChapter> = emptyList()
)

@Serializable
data class PuranaChapter(
    val c: Int,
    val t: String,
    val p: List<String> = emptyList()
)

@Serializable
data class PuranaHubCatalog(
    val puranas: List<PuranaHubEntry> = emptyList(),
    val totalPuranas: Int = 0,
    val totalShlokas: Int = 0
)

@Serializable
data class PuranaHubEntry(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val descHi: String = "",
    val descEn: String = "",
    val hasWilsonEn: Boolean = false,
    val hasFourLang: Boolean = false,
    val englishIndexFile: String = "",
    val englishTabLabel: String = "",
    val booksCount: Int = 0,
    val chaptersCount: Int = 0,
    val shlokasCount: Int = 0,
    val indexFile: String
) {
    val hasEnglish: Boolean
        get() = englishIndexFile.isNotBlank() || hasWilsonEn

    /** True only when full 4-language (SA/HI/EN/GU) inline translations are verified complete. */
    val isFourLangComplete: Boolean
        get() = hasFourLang || id in COMPLETED_FOUR_LANG_IDS

    companion object {
        private val COMPLETED_FOUR_LANG_IDS = setOf(
            "vishnu",
            "garuda",
            "agni",
            "bhagavata",
            "matsya"
        )
    }
}

@Serializable
data class SanskritPuranaIndex(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val hasWilsonEn: Boolean = false,
    val attributionEn: String = "",
    val attributionHi: String = "",
    val totalChapters: Int = 0,
    val totalShlokas: Int = 0,
    val books: List<SanskritPuranaBookSummary> = emptyList()
)

@Serializable
data class SanskritPuranaBookSummary(
    val book: Int,
    val numeral: String,
    val nameSa: String,
    val nameEn: String,
    val chaptersCount: Int,
    val shlokasCount: Int,
    val assetFile: String
)

@Serializable
data class SanskritPuranaBook(
    val b: Int,
    val ch: List<SanskritPuranaChapter> = emptyList()
)

@Serializable
data class SanskritPuranaChapter(
    val c: Int,
    val v: List<SanskritPuranaVerse> = emptyList()
)

@Serializable
data class SanskritPuranaVerse(
    val n: Int,
    val s: String,
    val r: String = "",
    val hi: String = "",
    val en: String = "",
    val gu: String = ""
)

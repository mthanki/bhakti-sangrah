package com.bhaktisangrah.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

@Serializable
data class BookmarkEntry(
    val id: String,
    val kind: String, // "gita" | "mbh_sa" | "mbh_en" | "purana_sa" | "purana_en"
    val puranaId: String = "",
    val parvaOrBook: Int = 0, // 1-indexed parva/book number
    val chapterIndex: Int = 0, // 0-indexed chapter/section index
    val itemIndex: Int = 0, // 0-indexed verse/paragraph index
    val verseNumber: Int = 0, // 1-indexed verse/shloka number (0 if unnumbered/prose)
    val titleEn: String,
    val titleHi: String,
    val snippet: String = "",
    val translationSnippet: String = "",
    val translationLang: String = "", // "hi" | "en" | "gu" | "iast" | ""
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun localizedTitle(isEn: Boolean): String = if (isEn) titleEn else titleHi.ifBlank { titleEn }

    /** Compact reference extracted after the last bullet separator, e.g. "1.4.31". */
    fun shortRef(isEn: Boolean): String {
        val full = localizedTitle(isEn)
        return full.substringAfterLast(" • ", missingDelimiterValue = full).trim()
    }
}

/**
 * Fully offline bookmark & reading-progress store backed by SharedPreferences JSON.
 * Used for Bhagavad Gita, Mahabharata (SA/EN), and all 13 Puranas (SA/EN).
 * Intentionally NOT used for short daily prayers (Hanuman Chalisa / Bajrang Baan).
 */
class BookmarkStore(context: Context) {
    private val prefs = context.getSharedPreferences("bhakti_sangrah_bookmarks", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val listSer = ListSerializer(BookmarkEntry.serializer())
    private val mapSer = MapSerializer(String.serializer(), BookmarkEntry.serializer())

    var bookmarks by mutableStateOf(loadBookmarks())
        private set

    var progressMap by mutableStateOf(loadProgressMap())
        private set

    private fun loadBookmarks(): List<BookmarkEntry> {
        val raw = prefs.getString(KEY_BOOKMARKS, null) ?: return emptyList()
        return try {
            json.decodeFromString(listSer, raw)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun loadProgressMap(): Map<String, BookmarkEntry> {
        val raw = prefs.getString(KEY_PROGRESS, null) ?: return emptyMap()
        return try {
            json.decodeFromString(mapSer, raw)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun persistBookmarks(next: List<BookmarkEntry>) {
        bookmarks = next
        prefs.edit().putString(KEY_BOOKMARKS, json.encodeToString(listSer, next)).apply()
    }

    private fun persistProgress(next: Map<String, BookmarkEntry>) {
        progressMap = next
        prefs.edit().putString(KEY_PROGRESS, json.encodeToString(mapSer, next)).apply()
    }

    fun isBookmarked(id: String): Boolean = bookmarks.any { it.id == id }

    /** Returns true if added, false if removed. */
    fun toggleBookmark(entry: BookmarkEntry): Boolean {
        val exists = bookmarks.any { it.id == entry.id }
        val next = if (exists) {
            bookmarks.filterNot { it.id == entry.id }
        } else {
            (listOf(entry.copy(updatedAt = System.currentTimeMillis())) + bookmarks).take(500)
        }
        persistBookmarks(next)
        return !exists
    }

    fun removeBookmark(id: String) {
        persistBookmarks(bookmarks.filterNot { it.id == id })
    }

    fun saveProgress(trackKey: String, entry: BookmarkEntry) {
        val cur = progressMap[trackKey]
        // Avoid noisy writes if exact same spot
        if (cur != null && cur.id == entry.id && cur.itemIndex == entry.itemIndex) return
        val next = LinkedHashMap(progressMap)
        next[trackKey] = entry.copy(updatedAt = System.currentTimeMillis())
        persistProgress(next)
    }

    fun progressFor(trackKey: String): BookmarkEntry? = progressMap[trackKey]

    /** Most recent reading progress for a Purana (prefers SA, falls back to legacy key if present). */
    fun latestProgressForPurana(puranaId: String): BookmarkEntry? {
        val sa = progressMap[puranaSaTrack(puranaId)]
        val en = progressMap[puranaEnTrack(puranaId)]
        return when {
            sa == null -> en
            en == null -> sa
            sa.updatedAt >= en.updatedAt -> sa
            else -> en
        }
    }

    fun bookmarksForPurana(puranaId: String, kind: String? = null): List<BookmarkEntry> =
        bookmarks.filter { it.puranaId == puranaId && (kind == null || it.kind == kind) }

    fun savedCountForPurana(puranaId: String): Int =
        bookmarks.count { it.puranaId == puranaId }

    fun savedCountForBook(puranaId: String, book: Int, kind: String): Int =
        bookmarks.count { it.puranaId == puranaId && it.parvaOrBook == book && it.kind == kind }

    fun savedCountForChapter(puranaId: String, book: Int, chapterIndex: Int, kind: String): Int =
        bookmarks.count {
            it.puranaId == puranaId &&
                it.parvaOrBook == book &&
                it.chapterIndex == chapterIndex &&
                it.kind == kind
        }

    fun savedItemIndices(kind: String, puranaId: String, parvaOrBook: Int, chapterIndex: Int): Set<Int> =
        bookmarks.asSequence()
            .filter {
                it.kind == kind &&
                    it.puranaId == puranaId &&
                    it.parvaOrBook == parvaOrBook &&
                    it.chapterIndex == chapterIndex
            }
            .map { it.itemIndex }
            .toSet()

    fun clearProgress(trackKey: String) {
        if (!progressMap.containsKey(trackKey)) return
        val next = LinkedHashMap(progressMap)
        next.remove(trackKey)
        persistProgress(next)
    }

    fun recentProgressList(): List<BookmarkEntry> =
        progressMap.values.sortedByDescending { it.updatedAt }

    companion object {
        private const val KEY_BOOKMARKS = "saved_bookmarks_v1"
        private const val KEY_PROGRESS = "last_read_progress_v1"

        fun gitaTrack() = "gita"
        fun mbhSaTrack() = "mbh_sa"
        fun mbhEnTrack() = "mbh_en"
        fun puranaSaTrack(puranaId: String) = "purana_sa:$puranaId"
        fun puranaEnTrack(puranaId: String) = "purana_en:$puranaId"
    }
}

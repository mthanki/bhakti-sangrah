package com.bhaktisangrah.app.data

import android.content.Context
import com.bhaktisangrah.app.R
import kotlinx.serialization.json.Json

class TextRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = false
    }

    fun loadCatalog(): TextCatalog {
        val raw = context.assets.open("texts/catalog.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return json.decodeFromString(raw)
    }

    fun loadSacredText(assetFile: String): SacredText {
        val raw = context.assets.open(assetFile).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return json.decodeFromString(raw)
    }

    fun loadGitaIndex(): GitaIndex {
        val raw = context.assets.open("texts/gita/chapters.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return json.decodeFromString(raw)
    }

    fun loadGitaChapter(assetFile: String): GitaChapter {
        val raw = context.assets.open(assetFile).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return json.decodeFromString(raw)
    }

    fun loadMbhIndex(): MbhIndex {
        val raw = context.assets.open("texts/mahabharata/index.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return json.decodeFromString(raw)
    }

    fun loadMbhParva(assetFile: String): MbhParva {
        val raw = context.assets.open(assetFile).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return json.decodeFromString(raw)
    }

    fun loadMbhEnIndex(): MbhEnIndex {
        val raw = context.assets.open("texts/mbh_en/index.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return json.decodeFromString(raw)
    }

    fun loadMbhEnParva(assetFile: String): MbhEnParva {
        val raw = context.assets.open(assetFile).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return json.decodeFromString(raw)
    }

    fun loadPuranaIndex(assetFile: String): PuranaIndex {
        val raw = context.assets.open(assetFile).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return json.decodeFromString(raw)
    }

    fun loadPuranaBook(assetFile: String): PuranaBook {
        val raw = context.assets.open(assetFile).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return json.decodeFromString(raw)
    }

    fun loadPuranaHubCatalog(): PuranaHubCatalog {
        val raw = context.assets.open("texts/puranas/catalog.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return json.decodeFromString(raw)
    }

    fun loadSanskritPuranaIndex(assetFile: String): SanskritPuranaIndex {
        val raw = context.assets.open(assetFile).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return json.decodeFromString(raw)
    }

    fun loadSanskritPuranaBook(assetFile: String): SanskritPuranaBook {
        val raw = context.assets.open(assetFile).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return json.decodeFromString(raw)
    }

    companion object {
        fun resolveSilhouette(key: String?): Int = when (key) {
            "gada" -> R.drawable.ic_silhouette_hanuman_tile
            "bow_gada" -> R.drawable.ic_silhouette_bajrang
            "gita" -> R.drawable.ic_silhouette_gita
            "mahabharata" -> R.drawable.ic_silhouette_mahabharata
            "vishnu" -> R.drawable.ic_silhouette_vishnu
            "surya" -> R.drawable.ic_silhouette_surya
            "mountain" -> R.drawable.ic_silhouette_mountain
            "diya" -> R.drawable.ic_silhouette_diya
            else -> R.drawable.ic_silhouette_hanuman_tile
        }
    }
}

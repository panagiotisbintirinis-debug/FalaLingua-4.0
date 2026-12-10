package com.falalingua.app.data.local

import android.content.Context
import com.falalingua.app.domain.model.DictionaryCategory
import com.falalingua.app.domain.model.DictionaryEntry
import com.falalingua.app.domain.model.TargetLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONArray
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AssetDictionaryLoader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var cached: List<DictionaryEntry>? = null

    fun loadAll(): List<DictionaryEntry> {
        cached?.let { return it }
        val raw = runCatching {
            context.assets.open("dictionary_multi.json").bufferedReader().use { it.readText() }
        }.getOrNull() ?: return emptyList()

        val arr = JSONArray(raw)
        val result = ArrayList<DictionaryEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            result.add(
                DictionaryEntry(
                    id = o.getInt("id"),
                    language = TargetLanguage.fromCode(o.getString("lang")),
                    unit = o.optInt("unit", 1),
                    category = DictionaryCategory.entries.find { it.name == o.getString("cat") }
                        ?: DictionaryCategory.BASICS,
                    word = o.getString("word"),
                    article = o.optString("art", ""),
                    partOfSpeech = o.optString("pos", ""),
                    phoneticGuide = o.getString("phon"),
                    phoneticXray = o.optString("xray", ""),
                    cognitiveBridge = o.optString("bridge", ""),
                    greekTranslation = o.getString("el"),
                    exampleSentence = o.optString("ex", "")
                )
            )
        }
        cached = result
        return result
    }

    fun entriesFor(language: TargetLanguage): List<DictionaryEntry> =
        loadAll().filter { it.language == language }

    fun entriesForUnit(language: TargetLanguage, unitNumber: Int): List<DictionaryEntry> =
        entriesFor(language).filter { it.unit == unitNumber }
}

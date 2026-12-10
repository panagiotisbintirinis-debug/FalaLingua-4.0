package com.falalingua.app.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONArray
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AssetPhraseLoader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun loadInitialPhrases(): List<PhraseEntity> {
        val rawJson = runCatching {
            context.assets.open("phrases_multi.json").bufferedReader().use { it.readText() }
        }.getOrNull() ?: return emptyList()

        val jsonArray = JSONArray(rawJson)
        val result = ArrayList<PhraseEntity>(jsonArray.length())
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            result.add(
                PhraseEntity(
                    id = obj.getInt("id"),
                    languageCode = obj.getString("lang"),
                    unitNumber = obj.optInt("unit", 1),
                    categoryName = obj.getString("category"),
                    levelCode = obj.getString("level"),
                    targetText = obj.getString("target"),
                    phoneticGuide = obj.getString("phon"),
                    phoneticXray = obj.optString("xray", ""),
                    cognitiveBridge = obj.optString("bridge", ""),
                    greekTranslation = obj.getString("el"),
                    culturalNote = obj.getString("note")
                )
            )
        }
        return result
    }
}

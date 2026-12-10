package com.falalingua.app.data.translation

import com.falalingua.app.domain.model.TargetLanguage
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

enum class TranslationDirection {
    GREEK_TO_TARGET,
    TARGET_TO_GREEK;

    fun labelFor(language: TargetLanguage): String = when (this) {
        GREEK_TO_TARGET -> "Ελληνικά → ${language.shortLabel}"
        TARGET_TO_GREEK -> "${language.shortLabel} → Ελληνικά"
    }
}

sealed interface ModelDownloadStatus {
    data object Checking : ModelDownloadStatus
    data object NotDownloaded : ModelDownloadStatus
    data object Downloading : ModelDownloadStatus
    data object ReadyOffline : ModelDownloadStatus
    data class Error(val message: String) : ModelDownloadStatus
}

@Singleton
class GoogleLanguageLibraryManager @Inject constructor() {

    private val modelManager = RemoteModelManager.getInstance()
    private val translators = mutableMapOf<Pair<String, String>, Translator>()

    private val _modelStatus = MutableStateFlow<ModelDownloadStatus>(ModelDownloadStatus.Checking)
    val modelStatus: StateFlow<ModelDownloadStatus> = _modelStatus.asStateFlow()

    private fun getTranslator(source: String, target: String): Translator {
        return translators.getOrPut(source to target) {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(source)
                .setTargetLanguage(target)
                .build()
            Translation.getClient(options)
        }
    }

    private fun mlKitTargetCode(language: TargetLanguage): String = when (language) {
        TargetLanguage.PORTUGUESE_PT -> TranslateLanguage.PORTUGUESE
        TargetLanguage.FRENCH_FR -> TranslateLanguage.FRENCH
    }

    suspend fun refreshModelStatus(language: TargetLanguage) {
        _modelStatus.value = ModelDownloadStatus.Checking
        val targetCode = mlKitTargetCode(language)
        runCatching {
            val downloaded = suspendCancellableCoroutine<Set<TranslateRemoteModel>> { cont ->
                modelManager.getDownloadedModels(TranslateRemoteModel::class.java)
                    .addOnSuccessListener { models -> cont.resume(models) }
                    .addOnFailureListener { err -> cont.resumeWithException(err) }
            }
            val codes = downloaded.map { it.language }.toSet()
            val hasBoth = codes.contains(TranslateLanguage.GREEK) && codes.contains(targetCode)
            _modelStatus.value = if (hasBoth) {
                ModelDownloadStatus.ReadyOffline
            } else {
                ModelDownloadStatus.NotDownloaded
            }
        }.onFailure { err ->
            _modelStatus.value = ModelDownloadStatus.Error(
                err.localizedMessage ?: "Αδυναμία ελέγχου πακέτων γλώσσας Google."
            )
        }
    }

    suspend fun downloadLanguagePack(language: TargetLanguage): Result<Unit> {
        _modelStatus.value = ModelDownloadStatus.Downloading
        val translator = getTranslator(TranslateLanguage.GREEK, mlKitTargetCode(language))
        return runCatching {
            val conditions = DownloadConditions.Builder().build()
            suspendCancellableCoroutine<Unit> { cont ->
                translator.downloadModelIfNeeded(conditions)
                    .addOnSuccessListener { cont.resume(Unit) }
                    .addOnFailureListener { err -> cont.resumeWithException(err) }
            }
            _modelStatus.value = ModelDownloadStatus.ReadyOffline
        }.onFailure { err ->
            _modelStatus.value = ModelDownloadStatus.Error(
                err.localizedMessage ?: "Αποτυχία λήψης πακέτου γλώσσας Google. Έλεγξε τη σύνδεση."
            )
        }
    }

    suspend fun translate(
        text: String,
        language: TargetLanguage,
        direction: TranslationDirection
    ): Result<String> {
        val cleanText = text.trim()
        if (cleanText.isBlank()) {
            return Result.failure(IllegalArgumentException("Κενό κείμενο προς μετάφραση."))
        }

        val targetCode = mlKitTargetCode(language)
        val translator = when (direction) {
            TranslationDirection.GREEK_TO_TARGET -> getTranslator(TranslateLanguage.GREEK, targetCode)
            TranslationDirection.TARGET_TO_GREEK -> getTranslator(targetCode, TranslateLanguage.GREEK)
        }

        return runCatching {
            if (_modelStatus.value != ModelDownloadStatus.ReadyOffline) {
                _modelStatus.value = ModelDownloadStatus.Downloading
                val conditions = DownloadConditions.Builder().build()
                suspendCancellableCoroutine<Unit> { cont ->
                    translator.downloadModelIfNeeded(conditions)
                        .addOnSuccessListener { cont.resume(Unit) }
                        .addOnFailureListener { err -> cont.resumeWithException(err) }
                }
                _modelStatus.value = ModelDownloadStatus.ReadyOffline
            }

            suspendCancellableCoroutine<String> { cont ->
                translator.translate(cleanText)
                    .addOnSuccessListener { translated -> cont.resume(translated) }
                    .addOnFailureListener { err -> cont.resumeWithException(err) }
            }
        }
    }
}

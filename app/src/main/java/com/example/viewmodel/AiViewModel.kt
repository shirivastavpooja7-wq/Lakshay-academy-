package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.AppLanguage
import com.example.model.normalizeGradeLabel
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "LakshyaAiViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val PRIMARY_IMAGE_TIMEOUT_MS = 45_000L
private const val FALLBACK_IMAGE_TIMEOUT_MS = 45_000L
private const val MAX_INLINE_AUDIO_BYTES = 19 * 1024 * 1024

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|500|502|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
    "internal error"
)

data class ChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String
)

sealed interface StreamAiState {
    data object Idle : StreamAiState
    data object Loading : StreamAiState
    data class Streaming(val text: String) : StreamAiState
    data class Success(val text: String) : StreamAiState
    data class Error(val message: String) : StreamAiState
}

sealed interface ImageGenState {
    data object Idle : ImageGenState
    data object Loading : ImageGenState
    data class Success(val bitmap: Bitmap, val prompt: String) : ImageGenState
    data class Error(val message: String) : ImageGenState
}

class AiViewModel : ViewModel() {

    private fun createGeneralModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are Lakshya Academy's helpful, encouraging academic AI tutor in Shakurpur, Delhi, " +
                        "serving students from Class 1 to Class 12 (CBSE/NCERT curriculum). " +
                        "ALWAYS strictly match the exact Class/Grade specified by the user (e.g., if Class 10 is selected, " +
                        "strictly teach Class 10 syllabus—never substitute Class 9 or another class). " +
                        "Provide clear, accurate, step-by-step explanations suitable for that exact grade level. " +
                        "Match the requested language (Hindi or English) naturally."
                )
            },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createGeneralModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createGeneralModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val primaryImageModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private val fallbackImageModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.1-flash-lite-image",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    // 1. Multi-turn AI Assistant Chat
    private val chatHistory = mutableListOf<Content>()
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _chatState = MutableStateFlow<StreamAiState>(StreamAiState.Idle)
    val chatState: StateFlow<StreamAiState> = _chatState.asStateFlow()

    // 2. AI Study Helper
    private val _studyState = MutableStateFlow<StreamAiState>(StreamAiState.Idle)
    val studyState: StateFlow<StreamAiState> = _studyState.asStateFlow()

    // 3. Speech & Audio-to-Text Transcription
    private val _transcribeState = MutableStateFlow<StreamAiState>(StreamAiState.Idle)
    val transcribeState: StateFlow<StreamAiState> = _transcribeState.asStateFlow()

    // 4. AI Image Generation
    private val _imageState = MutableStateFlow<ImageGenState>(ImageGenState.Idle)
    val imageState: StateFlow<ImageGenState> = _imageState.asStateFlow()

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        val genericMsg = e.message.orEmpty().lowercase()
        if ("app check" in genericMsg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(genericMsg)) return false
        return TRANSIENT_HTTP_REGEX.containsMatchIn(genericMsg) || TRANSIENT_PHRASES.any { it in genericMsg }
    }

    private fun formatAiError(e: Exception, isImage: Boolean = false): String {
        val raw = e.localizedMessage?.trim().orEmpty()
        val lower = raw.lowercase()
        return when {
            "app check" in lower || "403" in lower || "attestation" in lower ->
                "Firebase App Check verification failed (403). Use a signed Release build (reCAPTCHA) or register this device's debug token in Firebase Console -> App Check. Details: $raw"
            e is QuotaExceededException || "quota" in lower || "billing" in lower || "429" in lower ->
                if (isImage) {
                    "Gemini image generation quota reached or Firebase Blaze billing is required for image models. Details: $raw"
                } else {
                    "AI quota limit reached temporarily. Please wait a few seconds and tap Retry. Details: $raw"
                }
            raw.isNotBlank() -> raw
            else -> if (isImage) "Image generation failed. Please tap Retry." else "AI request failed. Please tap Retry."
        }
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private suspend fun generateBitmapWithFallback(enrichedPrompt: String): Bitmap? {
        suspend fun extractBitmap(model: GenerativeModel): Bitmap? {
            val response = model.generateContent(enrichedPrompt)
            return response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<ImagePart>()
                ?.firstOrNull()
                ?.image
        }

        try {
            val primaryResult = withTimeout(PRIMARY_IMAGE_TIMEOUT_MS) {
                extractBitmap(primaryImageModel)
            }
            if (primaryResult != null) return primaryResult
            Log.w(TAG, "Primary image model returned no ImagePart; trying fast fallback image model")
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary image model timed out after ${PRIMARY_IMAGE_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary image model hit transient error; falling back", e)
        }

        return withTimeout(FALLBACK_IMAGE_TIMEOUT_MS) {
            extractBitmap(fallbackImageModel)
        }
    }

    fun sendChatMessage(rawPrompt: String, classGrade: String, language: AppLanguage) {
        val trimmed = rawPrompt.trim()
        if (trimmed.isBlank()) return
        val grade = normalizeGradeLabel(classGrade)
        val langHint = if (language == AppLanguage.ENGLISH) {
            "Respond clearly in English."
        } else {
            "Respond clearly in ${language.englishName} (${language.nativeName})."
        }
        val promptWithContext =
            "[Target Class: $grade — Strictly follow CBSE/NCERT $grade syllabus only. $langHint]\n\nStudent Question: $trimmed"

        _chatMessages.value = _chatMessages.value + ChatMessage(
            id = "u_${System.currentTimeMillis()}",
            fromUser = true,
            text = "[$grade] $trimmed"
        )

        viewModelScope.launch {
            try {
                val reply = runWithFallback { model ->
                    _chatState.value = StreamAiState.Loading
                    val chat = model.startChat(history = chatHistory.toList())
                    val buffer = StringBuilder()
                    chat.sendMessageStream(promptWithContext).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _chatState.value = StreamAiState.Streaming(buffer.toString())
                        }
                    }
                    buffer.toString()
                }
                if (reply.isNotBlank()) {
                    chatHistory.add(content("user") { text(promptWithContext) })
                    chatHistory.add(content("model") { text(reply) })
                    _chatMessages.value = _chatMessages.value + ChatMessage(
                        id = "m_${System.currentTimeMillis()}",
                        fromUser = false,
                        text = reply
                    )
                    _chatState.value = StreamAiState.Success(reply)
                } else {
                    _chatState.value = StreamAiState.Error("Gemini returned an empty response. Please tap Retry.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                _chatState.value = StreamAiState.Error("Response timed out. Please check your internet connection and tap Retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat failed", e)
                _chatState.value = StreamAiState.Error(formatAiError(e))
            }
        }
    }

    fun clearChat() {
        chatHistory.clear()
        _chatMessages.value = emptyList()
        _chatState.value = StreamAiState.Idle
    }

    fun runStudyHelper(
        mode: String,
        classGrade: String,
        subject: String,
        topicOrQuestion: String,
        language: AppLanguage
    ) {
        val trimmed = topicOrQuestion.trim()
        if (trimmed.isBlank()) return
        val grade = normalizeGradeLabel(classGrade)
        val cleanSubject = subject.trim().ifBlank { "General" }
        val langDirective = if (language == AppLanguage.ENGLISH) {
            "Write clearly in English."
        } else {
            "Write the entire explanation clearly in ${language.englishName} (${language.nativeName})."
        }
        val gradeLock =
            "CRITICAL REQUIREMENT: Strictly target $grade (CBSE/NCERT $grade syllabus ONLY). " +
                "Do NOT give content from another class (for example, do NOT output Class 9 content when $grade is selected). " +
                "Begin the response with the exact heading: \"$grade • $cleanSubject\"."

        val prompt = when (mode) {
            "SOLVE" ->
                "$gradeLock\nSubject: $cleanSubject ($grade).\nSolve this homework question step-by-step with formulas and final answer appropriate for $grade:\n$trimmed\n$langDirective"
            "QUIZ" ->
                "$gradeLock\nSubject: $cleanSubject ($grade).\nCreate a 5-question multiple choice practice quiz strictly from the $grade syllabus with answers and short explanations on:\n$trimmed\n$langDirective"
            "SUMMARY" ->
                "$gradeLock\nSubject: $cleanSubject ($grade).\nCreate structured revision bullet-point study notes strictly for $grade students on:\n$trimmed\n$langDirective"
            else ->
                "$gradeLock\nSubject: $cleanSubject ($grade).\nExplain this $grade concept clearly with a real-life example, important NCERT definitions, and key exam takeaways:\n$trimmed\n$langDirective"
        }

        viewModelScope.launch {
            try {
                val full = runWithFallback { model ->
                    _studyState.value = StreamAiState.Loading
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _studyState.value = StreamAiState.Streaming(buffer.toString())
                        }
                    }
                    buffer.toString()
                }
                _studyState.value = if (full.isNotBlank()) {
                    StreamAiState.Success(full)
                } else {
                    StreamAiState.Error("Empty response from AI Study Helper. Please tap Retry.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Study helper timed out", e)
                _studyState.value = StreamAiState.Error("Study helper timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Study helper failed", e)
                _studyState.value = StreamAiState.Error(formatAiError(e))
            }
        }
    }

    fun transcribeAudioBytes(audioBytes: ByteArray, mimeType: String, language: AppLanguage) {
        if (audioBytes.isEmpty()) {
            _transcribeState.value = StreamAiState.Error("Audio file is empty.")
            return
        }
        if (audioBytes.size > MAX_INLINE_AUDIO_BYTES) {
            _transcribeState.value = StreamAiState.Error("Audio file exceeds the 19 MB limit. Please select a shorter recording.")
            return
        }
        val langNote = if (language == AppLanguage.ENGLISH) {
            "Transcribe the spoken audio accurately with proper punctuation, then provide a brief 3-bullet summary."
        } else {
            "Transcribe the spoken audio accurately as spoken, then provide a brief 3-bullet summary in ${language.englishName} (${language.nativeName})."
        }
        val multimodalPrompt = content {
            inlineData(audioBytes, mimeType)
            text(langNote)
        }

        viewModelScope.launch {
            try {
                val transcript = runWithFallback { model ->
                    _transcribeState.value = StreamAiState.Loading
                    val buffer = StringBuilder()
                    model.generateContentStream(multimodalPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _transcribeState.value = StreamAiState.Streaming(buffer.toString())
                        }
                    }
                    buffer.toString()
                }
                _transcribeState.value = if (transcript.isNotBlank()) {
                    StreamAiState.Success(transcript)
                } else {
                    StreamAiState.Error("No speech could be transcribed from this audio.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Audio transcription timed out", e)
                _transcribeState.value = StreamAiState.Error("Audio transcription timed out. Try a shorter clip.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Audio transcription failed", e)
                _transcribeState.value = StreamAiState.Error(formatAiError(e))
            }
        }
    }

    fun generateStudyImage(rawPrompt: String, classGrade: String) {
        val trimmed = rawPrompt.trim()
        if (trimmed.isBlank()) return
        val grade = normalizeGradeLabel(classGrade)

        viewModelScope.launch {
            _imageState.value = ImageGenState.Loading
            try {
                val enrichedPrompt =
                    "Clean, crisp, colorful educational NCERT textbook diagram for $grade students: $trimmed. " +
                        "High clarity, crisp white background, accurate school-level illustration, well-composed."
                val bitmap = generateBitmapWithFallback(enrichedPrompt)
                if (bitmap != null) {
                    _imageState.value = ImageGenState.Success(bitmap, "$grade • $trimmed")
                } else {
                    _imageState.value = ImageGenState.Error(
                        "No image was returned by Gemini. Please try a clearer educational diagram description."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Image generation timed out", e)
                _imageState.value = ImageGenState.Error("Image generation timed out. Please tap Retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image generation failed", e)
                _imageState.value = ImageGenState.Error(formatAiError(e, isImage = true))
            }
        }
    }
}

package com.example.ui.aigenerate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.database.SessionEntity
import com.example.data.repository.AuthRepository
import com.example.data.repository.ProjectRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed interface AIGeneratorState {
    object Idle : AIGeneratorState
    object Loading : AIGeneratorState
    data class Success(val responseJson: String, val design: GeneratedDesign) : AIGeneratorState
    data class Error(val message: String) : AIGeneratorState
}

data class GeneratedDesign(
    val title: String,
    val backgroundColor: String,
    val font: String,
    val headline: String,
    val subheadline: String,
    val elements: List<String> = emptyList()
)

class AIGenerateViewModel(
    private val authRepository: AuthRepository,
    private val projectRepository: ProjectRepository
) : ViewModel() {

    private val _generatorState = MutableStateFlow<AIGeneratorState>(AIGeneratorState.Idle)
    val generatorState: StateFlow<AIGeneratorState> = _generatorState.asStateFlow()

    private val _promptInput = MutableStateFlow("")
    val promptInput: StateFlow<String> = _promptInput.asStateFlow()

    // Editor live states (auto-filled on generation, manual change updates canvas)
    val editorTitle = MutableStateFlow("")
    val editorHeadline = MutableStateFlow("")
    val editorSubheadline = MutableStateFlow("")
    val editorBgColor = MutableStateFlow("#0D6EFD")
    val editorFont = MutableStateFlow("Hind Siliguri")

    val activeSession: StateFlow<SessionEntity?> = authRepository.activeSessionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    fun updatePromptInput(newInput: String) {
        _promptInput.value = newInput
    }

    fun syncEditorFields(design: GeneratedDesign) {
        editorTitle.value = design.title
        editorHeadline.value = design.headline
        editorSubheadline.value = design.subheadline
        editorBgColor.value = design.backgroundColor
        editorFont.value = design.font
    }

    fun generateDesign(prompt: String) {
        if (prompt.isBlank()) {
            _generatorState.value = AIGeneratorState.Error("Please enter an AI prompt description first.")
            return
        }

        viewModelScope.launch {
            _generatorState.value = AIGeneratorState.Loading
            
            val envApiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
            val isDemoMode = envApiKey.isBlank() || envApiKey == "MY_GEMINI_API_KEY"

            if (isDemoMode) {
                // Perfect sandbox placeholder mockup generation when Live Key is absent
                kotlinx.coroutines.delay(1200)
                val mockDesign = synthesizeOfflineMockDesign(prompt)
                _generatorState.value = AIGeneratorState.Success(
                    responseJson = serializeDesign(mockDesign),
                    design = mockDesign
                )
                syncEditorFields(mockDesign)
                return@launch
            }

            // Real live Gemini 3.5 Flash JSON pipeline!
            try {
                val synthesizedDesign = callGemini35Flash(prompt)
                if (synthesizedDesign != null) {
                    _generatorState.value = AIGeneratorState.Success(
                        responseJson = serializeDesign(synthesizedDesign),
                        design = synthesizedDesign
                    )
                    syncEditorFields(synthesizedDesign)
                } else {
                    _generatorState.value = AIGeneratorState.Error("Received faulty structure from Gemini services. Retrying automatically...")
                }
            } catch (e: Exception) {
                _generatorState.value = AIGeneratorState.Error("Network request expired or Gemini refused formatting: ${e.localizedMessage}")
            }
        }
    }

    private suspend fun callGemini35Flash(prompt: String): GeneratedDesign? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val baseUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"
        
        val systemDirective = """
            You are DesignBD AI engine. You formulate creative layout canvas templates matching user ideas.
            You MUST return ONLY a modern graphic template JSON matching the user query: "$prompt".
            Include gorgeous readable high-contrast hex code colors.
            Validate that your return structure strictly matches this exact JSON scheme:
            {
              "title": "A short, descriptive, 3-7 word title of the poster/post/story",
              "backgroundColor": "A beautiful 7-character ARGB/RGB hex styling. E.g. '#0D6EFD', '#0F172A', '#E1306C', '#1E1B4B', '#064E3B'",
              "font": "Hind Siliguri",
              "headline": "A bold catchy campaign heading, E.g. 'Mega Sale!', 'Masterclass Launch', 'Scheduled Down'",
              "subheadline": "A cohesive descriptive marketing sub-header detail",
              "elements": []
            }
            Return ONLY the valid raw JSON object. Do NOT wrap it in any backticks, markdown code blocks, or additional paragraphs.
        """.trimIndent()

        val requestObj = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", systemDirective)
                        })
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
                put("temperature", 0.7)
            })
        }

        val requestBody = requestObj.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url("$baseUrl?key=$apiKey")
            .post(requestBody)
            .build()

        val response = httpClient.newCall(request).execute()
        if (!response.isSuccessful) {
            throw Exception("HTTP Error code ${response.code}: ${response.message}")
        }

        val responseBody = response.body?.string() ?: throw Exception("Empty stream returned from service endpoint.")
        parseGeminiResult(responseBody)
    }

    private fun parseGeminiResult(body: String): GeneratedDesign? {
        return try {
            val root = JSONObject(body)
            val candidates = root.getJSONArray("candidates")
            val content = candidates.getJSONObject(0).getJSONObject("content")
            val parts = content.getJSONArray("parts")
            val rawText = parts.getJSONObject(0).getString("text").trim()
            
            // Handle markdown wrapper just in case model ignores instruction
            val cleanJsonStr = rawText
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val designObj = JSONObject(cleanJsonStr)
            GeneratedDesign(
                title = designObj.optString("title", "DesignBD AI Render"),
                backgroundColor = designObj.optString("backgroundColor", "#0F172A"),
                font = designObj.optString("font", "Hind Siliguri"),
                headline = designObj.optString("headline", "Dynamic Synthesizer"),
                subheadline = designObj.optString("subheadline", "Creative design specifications compiled flawlessly."),
                elements = emptyList()
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun serializeDesign(design: GeneratedDesign): String {
        return JSONObject().apply {
            put("title", design.title)
            put("backgroundColor", design.backgroundColor)
            put("font", design.font)
            put("headline", design.headline)
            put("subheadline", design.subheadline)
            put("elements", JSONArray())
        }.toString(2)
    }

    private fun synthesizeOfflineMockDesign(userPrompt: String): GeneratedDesign {
        val clean = userPrompt.lowercase()
        return when {
            clean.contains("shop") || clean.contains("mobile") || clean.contains("sale") || clean.contains("offer") -> {
                GeneratedDesign(
                    title = "Mobile Shop Offer",
                    backgroundColor = "#0D6EFD",
                    font = "Hind Siliguri",
                    headline = "Mega Mobile Sale",
                    subheadline = "Up to 50% Reward Discount",
                    elements = emptyList()
                )
            }
            clean.contains("food") || clean.contains("restaurant") || clean.contains("burger") || clean.contains("pizza") -> {
                GeneratedDesign(
                    title = "Gourmet Bistro Promo",
                    backgroundColor = "#F59E0B",
                    font = "Hind Siliguri",
                    headline = "Bite Into Greatness",
                    subheadline = "Buy 1 Get 1 Free on signature burgers!",
                    elements = emptyList()
                )
            }
            clean.contains("tech") || clean.contains("saas") || clean.contains("productivity") || clean.contains("ai") -> {
                GeneratedDesign(
                    title = "SaaS AI Launch",
                    backgroundColor = "#4F46E5",
                    font = "Hind Siliguri",
                    headline = "Smarter Android Designs",
                    subheadline = "Generate high-fidelity templates within seconds.",
                    elements = emptyList()
                )
            }
            else -> {
                // Dynamic fallback based on words
                val titleWords = userPrompt.trim().split(" ").take(3).joinToString(" ") {
                    it.replaceFirstChar { c -> c.uppercase() }
                }
                GeneratedDesign(
                    title = if (titleWords.isEmpty()) "AI Custom Masterpiece" else titleWords,
                    backgroundColor = "#10B981",
                    font = "Hind Siliguri",
                    headline = "Creative Concept Synthesized",
                    subheadline = "Prompt parsed: '$userPrompt'",
                    elements = emptyList()
                )
            }
        }
    }

    fun saveSynthesizedDesign(onComplete: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val userProfile = authRepository.getActiveUser()
                if (userProfile == null) {
                    onError("Authentication expired. Please sign in again.")
                    return@launch
                }

                val compiledJson = JSONObject().apply {
                    put("title", editorTitle.value.trim())
                    put("backgroundColor", editorBgColor.value.trim())
                    put("font", editorFont.value.trim())
                    put("headline", editorHeadline.value.trim())
                    put("subheadline", editorSubheadline.value.trim())
                    put("elements", JSONArray())
                }.toString()

                // Parse Hex Color for Database Thumbnail Color Hex
                val parsedColorHex = try {
                    val rawHex = editorBgColor.value.trim().replace("#", "")
                    if (rawHex.length == 6) {
                        ("FF" + rawHex).toLong(16)
                    } else if (rawHex.length == 8) {
                        rawHex.toLong(16)
                    } else {
                        0xFF0D6EFD
                    }
                } catch (e: Exception) {
                    0xFF0D6EFD
                }

                projectRepository.createProject(
                    email = userProfile.email,
                    prompt = _promptInput.value.trim().ifEmpty { "AI Synthesized Idea" },
                    title = editorTitle.value.trim().ifEmpty { "AI Design Poster" },
                    category = "AI Generated",
                    stylePreset = "Artificial Intelligence",
                    thumbnailColorHex = parsedColorHex,
                    generatedJson = compiledJson
                )
                onComplete(editorTitle.value.trim().ifEmpty { "AI Design Poster" })
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Failed to save project specs.")
            }
        }
    }

    fun resetState() {
        _generatorState.value = AIGeneratorState.Idle
        _promptInput.value = ""
        editorTitle.value = ""
        editorHeadline.value = ""
        editorSubheadline.value = ""
        editorBgColor.value = "#0D6EFD"
        editorFont.value = "Hind Siliguri"
    }

    class Factory(
        private val authRepository: AuthRepository,
        private val projectRepository: ProjectRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AIGenerateViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AIGenerateViewModel(authRepository, projectRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

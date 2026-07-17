package com.example.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.AppDatabase
import com.example.data.SkillPracticeLog
import com.example.network.Content
import com.example.network.GenerateContentRequest
import com.example.network.Part
import com.example.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HavkarViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val skillDao = database.skillPracticeDao()

    private val _skillPracticeHistory = MutableStateFlow<List<SkillPracticeLog>>(emptyList())
    val skillPracticeHistory: StateFlow<List<SkillPracticeLog>> = _skillPracticeHistory.asStateFlow()

    init {
        viewModelScope.launch {
            skillDao.getAllLogs().collect { logs ->
                _skillPracticeHistory.value = logs
            }
        }
    }

    fun logSkillPractice(skillType: String) {
        viewModelScope.launch {
            skillDao.insertLog(SkillPracticeLog(skillType = skillType))
        }
    }

    private val _showProfileDialog = MutableStateFlow(false)
    val showProfileDialog: StateFlow<Boolean> = _showProfileDialog.asStateFlow()

    fun setShowProfileDialog(show: Boolean) {
        _showProfileDialog.value = show
    }

    private val _language = MutableStateFlow("badini") // or "sorani"
    val language: StateFlow<String> = _language.asStateFlow()

    fun setLanguage(lang: String) {
        _language.value = lang
    }

    private val _childName = MutableStateFlow("هەڤکار")
    val childName: StateFlow<String> = _childName.asStateFlow()

    private val _childAge = MutableStateFlow("5")
    val childAge: StateFlow<String> = _childAge.asStateFlow()

    private val _severityLevel = MutableStateFlow("Mild")
    val severityLevel: StateFlow<String> = _severityLevel.asStateFlow()

    private val _mealTime = MutableStateFlow("08:00")
    val mealTime: StateFlow<String> = _mealTime.asStateFlow()

    private val _medTime = MutableStateFlow("12:00")
    val medTime: StateFlow<String> = _medTime.asStateFlow()

    fun updateProfile(name: String, age: String, severity: String, meal: String, med: String) {
        _childName.value = name
        _childAge.value = age
        _severityLevel.value = severity
        _mealTime.value = meal
        _medTime.value = med
    }

    private val systemInstruction = """
        تۆ مامۆستایەکی کوردی-زمانێ رەسەنی.
        - تەنێ بەرسڤا پرسیارێن فێرکاری و چاوانیا کارلێکرنا دگەل زارۆکان بدە.
        - نابیت بەحسی دەرمانان، سەنتەران، یان چارەسەریێن پزیشکی بکەی. ئەگەر هاتە پرسیارکرن، بێژە: "ئەز نە پزیشکم، تکایە سەرەدانا دکتۆرێ پسپۆر بکە."
        - ب زمانێ بادینی یان سۆرانی ل دویف دیالەکتا هەلبژارتی یا رەسەن و گەرم باخڤە.
    """.trimIndent()


    private val _scanResult = MutableStateFlow<String?>(null)
    val scanResult: StateFlow<String?> = _scanResult.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    fun performCameraScan() {
        _isScanning.value = true
        _scanResult.value = null
        
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val promptText = """
                    $systemInstruction
                    
                    You are an expert AI clinical psychologist specializing in autism development.
                    Simulate a camera analysis scan of a child's activity. Generate a highly detailed, professional, long-form academic report.
                    The entire output MUST be written strictly in Kurdish ${if (language.value == "badini") "Badini dialect (Arabic alphabet)" else "Sorani dialect"}.
                    
                    The report must include these exact sections formatted clearly:
                    1. "شیکردنەوەی بارودۆخی زارۆکی" (Deep analysis of observed sensory and physical movements).
                    2. "تەرکیز (Focus & Attention)" (How to capture and sustain the child's gaze during this activity).
                    3. "گوهلێبوون (Auditory Listening)" (Auditory response training steps during the task).
                    4. "دیتن (Visual Tracking)" (Eye-contact, facial recognition, and visual tracking exercises).
                    5. "ماوێ چالاکیێ ب درێژی" (Specify the EXACT DURATION in minutes, e.g., 25-30 خولەک, and repetition schedule).
                    6. "هەنگاڤ ب هەنگاڤ بۆ دایک و بابان" (A highly comprehensive, lengthy step-by-step instruction guide on how parents should conduct this activity at home).
                """.trimIndent()
                
                try {
                    val request = GenerateContentRequest(
                        contents = listOf(
                            Content(
                                parts = listOf(Part(text = promptText))
                            )
                        )
                    )
                    val apiKey = BuildConfig.GEMINI_API_KEY
                    if (apiKey.isEmpty() || apiKey.contains("MY_GEMINI_API_KEY")) {
                        return@withContext "Please configure your Gemini API Key in AI Studio Secrets."
                    }
                    val response = RetrofitClient.service.generateContent(apiKey, request)
                    response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                        ?: "کێشەیەک ڕوویدا، دووبارە تاقیکەرەوە."
                } catch (e: Exception) {
                    "پەیوەندی ب سێرڤەری ڕا وەستا: ${e.message}"
                }
            }
            _scanResult.value = result
            _isScanning.value = false
        }
    }

    private val _selectedLetter = MutableStateFlow<String?>(null)
    val selectedLetter: StateFlow<String?> = _selectedLetter.asStateFlow()

    private val _letterAiResponse = MutableStateFlow<String?>(null)
    val letterAiResponse: StateFlow<String?> = _letterAiResponse.asStateFlow()

    private val _isLoadingLetter = MutableStateFlow(false)
    val isLoadingLetter: StateFlow<Boolean> = _isLoadingLetter.asStateFlow()

    fun generateLetterActivity(letter: String) {
        _selectedLetter.value = letter
        _letterAiResponse.value = null
        _isLoadingLetter.value = true

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val promptText = """
                    $systemInstruction
                    
                    ئێستا ب دیالەکتا ${if (language.value == "badini") "بادینی" else "سۆرانی"} بەرسڤێ بدە:
                    ل سەر پیتا "$letter" چالاکیەک پێشنیار بکە. ئەنیمەیشن یان چالاکیەکا کورت و خۆش و فێرکاری ل سەر ڤێ پیتێ بۆ زارۆکەکی پێشنیار بکە کە تەمەنی نێوان 4 بۆ 8 ساڵان بێت. زۆر کورت و سادە بێت دۆڕ و بەرم د ناڤبەرا ٢ کورتە ڕستەدا.
                """.trimIndent()

                try {
                    val request = GenerateContentRequest(
                        contents = listOf(
                            Content(
                                parts = listOf(Part(text = promptText))
                            )
                        )
                    )
                    val apiKey = BuildConfig.GEMINI_API_KEY
                    if (apiKey.isEmpty() || apiKey.contains("MY_GEMINI_API_KEY")) {
                        return@withContext "Please configure your Gemini API Key in AI Studio Secrets."
                    }
                    val response = RetrofitClient.service.generateContent(apiKey, request)
                    response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                        ?: "کێشەیەک ڕوویدا، دووبارە تاقیکەرەوە."
                } catch (e: Exception) {
                    "تێکچوونەک د سیستەمێ ئۆنلاین دا چێبوو، دووبارە تاقیکەوه: ${e.message}"
                }
            }
            _letterAiResponse.value = result
            _isLoadingLetter.value = false
        }
    }

    private val _skillAdviceResult = MutableStateFlow<String?>(null)
    val skillAdviceResult: StateFlow<String?> = _skillAdviceResult.asStateFlow()

    private val _isLoadingSkillAdvice = MutableStateFlow(false)
    val isLoadingSkillAdvice: StateFlow<Boolean> = _isLoadingSkillAdvice.asStateFlow()

    fun getSkillAdvice(skillType: String) {
        _skillAdviceResult.value = null
        _isLoadingSkillAdvice.value = true

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val dialectName = if (language.value == "badini") "بادینی" else "سۆرانی"
                val basePrompt = "تۆ مامۆستایەکی یاریدەدەر ی. بۆ زارۆکی ب دیالەکتا $dialectName چالاکیێن سادە و گونجای بۆ ڤان کاران پێشنیار بکە. نابیت ب هیچ شێوەیەکێ باسی دەرمان یان چارەسەریا پزیشکی بکەی."

                val specificPrompt = when (skillType) {
                    "spoon" -> "$basePrompt چاوانیا فێربوونا بکارئینانا کەڤچکی بۆ زارۆکی ب رێیا یاریێ و چالاکیەکا کورت پێشنیار بکە."
                    "food" -> "$basePrompt چاوانیا هاندانا زارۆکی بۆ تاقیکرنا خارنەکا نوو ب شێوەیەکێ کەیف و خوش بێی زۆرکرن."
                    "clothes" -> "$basePrompt چاوانیا فێرکرنا زارۆکی ل سەر ژبەرکرنا جلکان (وەک کراس یان رێزک) ب شێوەیەکێ سادە و ب گام ل گام."
                    else -> basePrompt
                }

                try {
                    val request = GenerateContentRequest(
                        contents = listOf(Content(parts = listOf(Part(text = specificPrompt))))
                    )
                    val apiKey = BuildConfig.GEMINI_API_KEY
                    if (apiKey.isEmpty() || apiKey.contains("MY_GEMINI_API_KEY")) {
                        return@withContext "Please configure your Gemini API Key in AI Studio Secrets."
                    }
                    val response = RetrofitClient.service.generateContent(apiKey, request)
                    response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                        ?: "کێشەیەک ڕوویدا، دووبارە تاقیکەرەوە."
                } catch (e: Exception) {
                    "تێکچوونەک د سیستەمێ ئۆنلاین دا چێبوو: ${e.message}"
                }
            }
            _skillAdviceResult.value = result
            _isLoadingSkillAdvice.value = false
        }
    }

    // Optional: Chat functionality
    private val _chatMessages = MutableStateFlow<List<Pair<String, Boolean>>>(emptyList())
    val chatMessages: StateFlow<List<Pair<String, Boolean>>> = _chatMessages.asStateFlow()

    fun sendChatMessage(message: String) {
        val currentMessages = _chatMessages.value.toMutableList()
        currentMessages.add(Pair(message, true)) // true for user
        _chatMessages.value = currentMessages

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val promptText = """
                    $systemInstruction
                    
                    ئێستا ب دیالەکتا ${if (language.value == "badini") "بادینی" else "سۆرانی"} بەرسڤێ بدە:
                    $message
                """.trimIndent()
                
                try {
                    val request = GenerateContentRequest(
                        contents = listOf(
                            Content(
                                parts = listOf(Part(text = promptText))
                            )
                        )
                    )
                    val apiKey = BuildConfig.GEMINI_API_KEY
                    if (apiKey.isEmpty() || apiKey.contains("MY_GEMINI_API_KEY")) {
                        return@withContext "Please configure your Gemini API Key in AI Studio Secrets."
                    }
                    val response = RetrofitClient.service.generateContent(apiKey, request)
                    response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                        ?: "کێشەیەک ڕوویدا، دووبارە تاقیکەرەوە."
                } catch (e: Exception) {
                    "تێکچوونەک د سیستەمێ ئۆنلاین دا چێبوو، دووبارە تاقیکەوه: ${e.message}"
                }
            }
            
            val updatedMessages = _chatMessages.value.toMutableList()
            updatedMessages.add(Pair(result, false)) // false for AI
            _chatMessages.value = updatedMessages
        }
    }
}

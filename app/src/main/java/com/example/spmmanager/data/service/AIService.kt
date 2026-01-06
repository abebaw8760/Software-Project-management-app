package com.example.spmmanager.data.service

import com.example.spmmanager.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONException
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Service for interacting with Groq API (OpenAI-compatible)
 */
object AIService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    private val apiUrl = BuildConfig.GROQ_API_URL
    private val apiKey = BuildConfig.GROQ_API_KEY
    private val model = BuildConfig.GROQ_MODEL
    
    private val jsonMediaType = "application/json".toMediaType()
    
    /**
     * Suggest optimal duration for a task based on PERT estimates
     */
    suspend fun suggestDuration(
        title: String,
        description: String,
        durationDays: Int?,
        optimisticDays: Int?,
        mostLikelyDays: Int?,
        pessimisticDays: Int?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildString {
                append("Suggest optimal duration for task '$title'")
                if (description.isNotBlank()) {
                    append(" with description '$description'")
                }
                if (durationDays != null) {
                    append(". Current: $durationDays days.")
                }
                if (optimisticDays != null && mostLikelyDays != null && pessimisticDays != null) {
                    append(" PERT: O=$optimisticDays, ML=$mostLikelyDays, P=$pessimisticDays.")
                }
                append(" Keep response under 50 words.")
            }
            
            val response = callGroqAPI(prompt)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Explain EVM and PERT metrics in simple terms
     */
    suspend fun explainMetrics(
        cpi: Double?,
        spi: Double?,
        expectedDuration: Double?,
        riskLevel: String?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildString {
                append("Explain in simple terms: ")
                if (cpi != null && spi != null) {
                    append("EVM=[CPI $cpi, SPI $spi]. ")
                }
                if (expectedDuration != null && riskLevel != null) {
                    append("PERT=[Expected ${expectedDuration.toInt()} days, Risk $riskLevel]. ")
                }
                append("Is project on track? 2 bullet points max.")
            }
            
            val response = callGroqAPI(prompt)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get AI insight for high-risk scenarios
     */
    suspend fun getRiskInsight(
        cv: Double?,
        spi: Double?,
        riskLevel: String?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildString {
                append("Why is this high risk? Suggest one fix.")
                if (cv != null && spi != null) {
                    append(" EVM=[CV $cv, SPI $spi]. ")
                }
                if (riskLevel != null) {
                    append(" Risk: $riskLevel. ")
                }

            }

            val response = callGroqAPI(prompt)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Analyze project data and provide AI suggestions
     */
    suspend fun analyzeProject(
        projectTitle: String,
        projectDescription: String,
        projectStatus: String,
        projectBudget: Double,
        totalTasks: Int,
        completedTasks: Int,
        evmCpi: Double?,
        evmSpi: Double?,
        evmCv: Double?,
        evmSv: Double?,
        criticalPathTasks: Int,
        highRiskTasks: Int,
        pertAverageExpectedDuration: Double?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildString {
                append("Analyze this project and provide actionable suggestions:\n\n")
                append("Project: $projectTitle\n")
                append("Description: $projectDescription\n")
                append("Status: $projectStatus\n")
                append("Budget: $${String.format("%.2f", projectBudget)}\n")
                append("Tasks: $completedTasks/$totalTasks completed\n")
                
                if (evmCpi != null && evmSpi != null) {
                    append("\nEVM Metrics:\n")
                    append("- CPI (Cost Performance Index): ${String.format("%.2f", evmCpi)}")
                    if (evmCpi < 1.0) append(" ⚠️ Under budget")
                    else append(" ✅ On/under budget")
                    append("\n")
                    
                    append("- SPI (Schedule Performance Index): ${String.format("%.2f", evmSpi)}")
                    if (evmSpi < 1.0) append(" ⚠️ Behind schedule")
                    else append(" ✅ On/ahead of schedule")
                    append("\n")
                    
                    if (evmCv != null) {
                        append("- Cost Variance (CV): $${String.format("%.2f", evmCv)}\n")
                    }
                    if (evmSv != null) {
                        append("- Schedule Variance (SV): $${String.format("%.2f", evmSv)}\n")
                    }
                }
                
                append("\nRisk Analysis:\n")
                append("- Critical Path Tasks: $criticalPathTasks\n")
                append("- High Risk Tasks: $highRiskTasks\n")
                
                if (pertAverageExpectedDuration != null) {
                    append("- Average Expected Duration: ${String.format("%.1f", pertAverageExpectedDuration)} days\n")
                }
                
                append("\nProvide 3-5 specific, actionable suggestions to improve project performance. Focus on:")
                append(" cost management, schedule optimization, risk mitigation, and resource allocation.")
            }
            
            val response = callGroqAPI(prompt, maxTokens = 400)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private suspend fun callGroqAPI(prompt: String, maxTokens: Int = 150): String {
        if (apiKey.isBlank()) {
            throw IllegalStateException("Groq API key not configured. Please add GROQ_API_KEY to gradle.properties")
        }
        
        // Groq API uses OpenAI-compatible chat completions format
        val messagesArray = org.json.JSONArray().apply {
            put(JSONObject().apply {
                put("role", "user")
                put("content", prompt)
            })
        }
        
        // Build request body - ensure all parameters are valid for Groq API
        val requestBody = JSONObject().apply {
            put("model", model)
            put("messages", messagesArray)
            put("max_tokens", maxTokens)
            put("temperature", 0.7)
            // Groq API doesn't support 'n' parameter > 1, so we don't include it
        }.toString()
        
        val request = Request.Builder()
            .url(apiUrl)
            .addHeader("Content-Type", "application/json")
            .addHeader("Authorization", "Bearer $apiKey")
            .post(requestBody.toRequestBody(jsonMediaType))
            .build()
        
        val response = client.newCall(request).execute()
        
        if (!response.isSuccessful) {
            val errorBody = response.body?.string() ?: ""
            
            val errorMessage = try {
                val errorJson = JSONObject(errorBody)
                val error = errorJson.optJSONObject("error")
                when {
                    error != null -> {
                        val message = error.optString("message", "")
                        val type = error.optString("type", "")
                        val code = error.optString("code", "")
                        "Type: $type, Code: $code, Message: $message"
                    }
                    else -> errorJson.optString("message", errorBody.take(500))
                }
            } catch (e: Exception) {
                errorBody.take(500) // Show more error details
            }
            
            throw Exception("Groq API call failed (${response.code}): $errorMessage\nRequest body: $requestBody")
        }
        
        val responseBody = response.body?.string() ?: throw Exception("Empty response body")
        
        try {
            val jsonResponse = JSONObject(responseBody)
            
            // Check for error in response
            if (jsonResponse.has("error")) {
                val error = jsonResponse.getJSONObject("error")
                throw Exception("Groq API Error: ${error.optString("message", "Unknown error")}")
            }
            
            // Extract content from OpenAI-compatible response format
            if (!jsonResponse.has("choices")) {
                throw Exception("No choices in response. Response: $responseBody")
            }
            
            val choices = jsonResponse.getJSONArray("choices")
            if (choices.length() == 0) {
                throw Exception("No choices in response array. Response: $responseBody")
            }
            
            val firstChoice = choices.getJSONObject(0)
            if (!firstChoice.has("message")) {
                throw Exception("No message in choice. Response: $responseBody")
            }
            
            val message = firstChoice.getJSONObject("message")
            if (!message.has("content")) {
                throw Exception("No content in message. Response: $responseBody")
            }
            
            return message.getString("content").trim()
        } catch (e: JSONException) {
            throw Exception("Failed to parse Groq API response: $responseBody", e)
        }
    }
}


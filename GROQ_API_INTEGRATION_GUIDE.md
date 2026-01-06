# Groq API Integration Guide

## 📚 How the Groq API Integration Works in Your Android App

This guide explains how the AI features work in your SPM Manager app using Groq's API.

---

## 🏗️ Architecture Overview

```
User Interface (UI)
    ↓ (clicks button)
Composable Function (TaskDetailScreen)
    ↓ (calls suspend function)
AIService (Service Layer)
    ↓ (makes HTTP request)
Groq API (Cloud Service)
    ↓ (returns JSON response)
AIService (parses response)
    ↓ (returns Result<String>)
UI (displays result)
```

---

## 🔧 Component Breakdown

### 1. **Configuration Layer** (`build.gradle.kts`)

**Purpose**: Sets up API credentials and endpoints at build time

```kotlin
// Step 1: Read API key from gradle.properties
val groqApiKey = project.findProperty("GROQ_API_KEY") as String? ?: ""

// Step 2: Inject into BuildConfig (accessible at runtime)
buildConfigField("String", "GROQ_API_KEY", "\"$groqApiKey\"")
buildConfigField("String", "GROQ_API_URL", "\"https://api.groq.com/openai/v1/chat/completions\"")
buildConfigField("String", "GROQ_MODEL", "\"llama-3.1-8b-instant\"")
```

**Why this approach?**
- ✅ API key stored in `gradle.properties` (not committed to git)
- ✅ BuildConfig makes it accessible in code as `BuildConfig.GROQ_API_KEY`
- ✅ Secure: Key never hardcoded in source code

---

### 2. **Service Layer** (`AIService.kt`)

**Purpose**: Handles all API communication

#### A. **HTTP Client Setup**

```kotlin
private val client = OkHttpClient.Builder()
    .connectTimeout(30, TimeUnit.SECONDS)  // Wait max 30s to connect
    .readTimeout(60, TimeUnit.SECONDS)     // Wait max 60s for response
    .writeTimeout(30, TimeUnit.SECONDS)     // Wait max 30s to send request
    .build()
```

**What this does:**
- Creates a reusable HTTP client
- Sets timeouts to prevent hanging requests
- Used for all API calls

#### B. **API Configuration**

```kotlin
private val apiUrl = BuildConfig.GROQ_API_URL      // From build.gradle.kts
private val apiKey = BuildConfig.GROQ_API_KEY      // From gradle.properties
private val model = BuildConfig.GROQ_MODEL          // Model to use
```

**What this does:**
- Loads configuration from BuildConfig
- Makes code cleaner and easier to change

#### C. **Public Functions** (What your UI calls)

**Three main functions:**

1. **`suggestDuration()`** - Suggests task duration
2. **`explainMetrics()`** - Explains EVM/PERT metrics
3. **`getRiskInsight()`** - Provides risk analysis

**Example: `suggestDuration()`**

```kotlin
suspend fun suggestDuration(
    title: String,
    description: String,
    durationDays: Int?,
    optimisticDays: Int?,
    mostLikelyDays: Int?,
    pessimisticDays: Int?
): Result<String> = withContext(Dispatchers.IO) {
    // Step 1: Build the prompt
    val prompt = buildString {
        append("Suggest optimal duration for task '$title'")
        if (description.isNotBlank()) {
            append(" with description '$description'")
        }
        // ... more prompt building
    }
    
    // Step 2: Call the API
    val response = callGroqAPI(prompt)
    
    // Step 3: Return success or failure
    Result.success(response)
}
```

**Key Points:**
- `suspend fun` = Can be called from coroutines (non-blocking)
- `withContext(Dispatchers.IO)` = Runs on background thread (not UI thread)
- `Result<String>` = Returns success or failure (type-safe)

---

### 3. **Core API Call Function** (`callGroqAPI()`)

This is where the magic happens! Let's break it down step by step:

#### **Step 1: Validate API Key**

```kotlin
if (apiKey.isBlank()) {
    throw IllegalStateException("Groq API key not configured...")
}
```

**Why?** Prevents making requests without authentication.

---

#### **Step 2: Build Request Body**

```kotlin
// Create messages array (OpenAI-compatible format)
val messagesArray = org.json.JSONArray().apply {
    put(JSONObject().apply {
        put("role", "user")           // User's message
        put("content", prompt)         // The actual prompt text
    })
}

// Build the complete request
val requestBody = JSONObject().apply {
    put("model", model)                // Which AI model to use
    put("messages", messagesArray)      // Conversation messages
    put("max_tokens", 150)             // Max response length
    put("temperature", 0.7)            // Creativity (0.0-1.0)
}.toString()
```

**What this creates:**
```json
{
  "model": "llama-3.1-8b-instant",
  "messages": [
    {
      "role": "user",
      "content": "Suggest optimal duration for task 'Design UI'..."
    }
  ],
  "max_tokens": 150,
  "temperature": 0.7
}
```

**Why OpenAI-compatible format?**
- Groq uses OpenAI's API format
- Makes it easy to switch between providers
- Standard format that many AI services use

---

#### **Step 3: Build HTTP Request**

```kotlin
val request = Request.Builder()
    .url(apiUrl)                                    // API endpoint
    .addHeader("Content-Type", "application/json") // Tell server we're sending JSON
    .addHeader("Authorization", "Bearer $apiKey")  // Authenticate with API key
    .post(requestBody.toRequestBody(jsonMediaType)) // POST request with body
    .build()
```

**Headers explained:**
- `Content-Type`: Server knows how to parse our data
- `Authorization`: Proves we have permission (Bearer token format)

---

#### **Step 4: Execute Request**

```kotlin
val response = client.newCall(request).execute()
```

**What happens:**
1. Client sends HTTP POST request to Groq's servers
2. Waits for response (up to 60 seconds)
3. Returns response object

---

#### **Step 5: Handle Errors**

```kotlin
if (!response.isSuccessful) {
    // Parse error message
    val errorBody = response.body?.string() ?: ""
    val errorJson = JSONObject(errorBody)
    val error = errorJson.optJSONObject("error")
    
    // Extract helpful error info
    val message = error.optString("message", "")
    val type = error.optString("type", "")
    val code = error.optString("code", "")
    
    // Throw exception with details
    throw Exception("Groq API call failed (${response.code}): ...")
}
```

**Common error codes:**
- `400` = Bad request (wrong format)
- `401` = Unauthorized (invalid API key)
- `429` = Too many requests (rate limit)
- `500` = Server error

---

#### **Step 6: Parse Success Response**

```kotlin
val responseBody = response.body?.string() ?: throw Exception("Empty response body")

val jsonResponse = JSONObject(responseBody)

// Groq returns OpenAI-compatible format:
// {
//   "choices": [
//     {
//       "message": {
//         "content": "The AI's response text here..."
//       }
//     }
//   ]
// }

val choices = jsonResponse.getJSONArray("choices")
val firstChoice = choices.getJSONObject(0)
val message = firstChoice.getJSONObject("message")
val content = message.getString("content")

return content.trim()
```

**Response structure:**
```
Response
└── choices (array)
    └── [0] (first choice)
        └── message
            └── content (the actual text we want!)
```

---

### 4. **UI Layer** (`TaskDetailScreen.kt`)

**How the UI uses the service:**

```kotlin
@Composable
private fun AISuggestDurationCard(task: Task) {
    // State management
    var isLoading by remember { mutableStateOf(false) }
    var suggestion by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    
    // Coroutine scope for async operations
    val scope = rememberCoroutineScope()
    
    Button(
        onClick = {
            isLoading = true  // Show loading spinner
            error = null
            suggestion = null
            
            // Launch coroutine (non-blocking)
            scope.launch {
                try {
                    // Call the service
                    val result = AIService.suggestDuration(
                        title = task.title,
                        description = task.description,
                        // ... other params
                    )
                    
                    // Handle result
                    result.onSuccess { response ->
                        suggestion = response  // Show AI response
                        isLoading = false
                    }.onFailure { exception ->
                        error = exception.message  // Show error
                        isLoading = false
                    }
                } catch (e: Exception) {
                    error = e.message
                    isLoading = false
                }
            }
        }
    ) {
        // Button UI
    }
    
    // Display results
    if (suggestion != null) {
        Text(text = suggestion)  // Show AI response
    }
    
    if (error != null) {
        Text(text = "Error: $error", color = Red)  // Show error
    }
}
```

**Flow:**
1. User clicks button
2. `isLoading = true` → Shows spinner
3. `scope.launch` → Starts coroutine (doesn't block UI)
4. `AIService.suggestDuration()` → Calls API (background thread)
5. `result.onSuccess` → Updates UI with response
6. `isLoading = false` → Hides spinner

---

## 🔄 Complete Flow Example

**Scenario: User clicks "AI Suggest Duration" button**

```
1. User clicks button
   ↓
2. UI: isLoading = true (show spinner)
   ↓
3. UI: scope.launch { ... } (start coroutine)
   ↓
4. UI: AIService.suggestDuration(...)
   ↓
5. AIService: Build prompt string
   ↓
6. AIService: callGroqAPI(prompt)
   ↓
7. AIService: Create HTTP request
   ↓
8. Network: POST to https://api.groq.com/openai/v1/chat/completions
   ↓
9. Groq API: Process request with AI model
   ↓
10. Groq API: Return JSON response
    ↓
11. AIService: Parse JSON → Extract content
    ↓
12. AIService: Return Result.success(content)
    ↓
13. UI: result.onSuccess { suggestion = it }
    ↓
14. UI: isLoading = false (hide spinner)
    ↓
15. UI: Display suggestion text
```

---

## 🎯 Key Concepts Explained

### **1. Suspend Functions & Coroutines**

```kotlin
suspend fun callGroqAPI(prompt: String): String {
    // This can be paused and resumed
    // Doesn't block the UI thread
}
```

**Why use suspend?**
- Network calls take time (seconds)
- Can't block UI thread (app would freeze)
- Suspend functions run on background threads
- UI stays responsive

### **2. Result Type**

```kotlin
Result<String>
```

**Two possibilities:**
- `Result.success("AI response text")` ✅
- `Result.failure(exception)` ❌

**Benefits:**
- Type-safe error handling
- Clear success/failure distinction
- Easy to chain operations

### **3. withContext(Dispatchers.IO)**

```kotlin
withContext(Dispatchers.IO) {
    // Network operations here
}
```

**What it does:**
- Runs code on background thread
- Perfect for network/disk operations
- Doesn't block UI thread

### **4. JSON Parsing**

```kotlin
val jsonResponse = JSONObject(responseBody)
val content = jsonResponse
    .getJSONArray("choices")
    .getJSONObject(0)
    .getJSONObject("message")
    .getString("content")
```

**Why parse JSON?**
- API returns structured data (JSON)
- Need to extract specific fields
- Handle different response formats

---

## 🛠️ How to Modify/Customize

### **Change the AI Model**

Edit `app/build.gradle.kts`:
```kotlin
buildConfigField("String", "GROQ_MODEL", "\"llama-3.1-70b-versatile\"")
```

### **Adjust Response Length**

Edit `AIService.kt`:
```kotlin
put("max_tokens", 300)  // Increase from 150 to 300
```

### **Change Temperature (Creativity)**

Edit `AIService.kt`:
```kotlin
put("temperature", 0.9)  // More creative (0.0-1.0)
```

### **Add a New AI Function**

1. Add function to `AIService.kt`:
```kotlin
suspend fun myNewFunction(input: String): Result<String> = withContext(Dispatchers.IO) {
    try {
        val prompt = "Your prompt here: $input"
        val response = callGroqAPI(prompt)
        Result.success(response)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

2. Call from UI:
```kotlin
val result = AIService.myNewFunction("some input")
```

---

## 🔒 Security Best Practices

1. ✅ **API key in `gradle.properties`** (not in code)
2. ✅ **Never commit `gradle.properties`** to git
3. ✅ **Use HTTPS** (all Groq requests are encrypted)
4. ✅ **Validate API key** before making requests
5. ✅ **Handle errors gracefully** (don't expose sensitive info)

---

## 📊 API Request/Response Examples

### **Request Example:**
```http
POST https://api.groq.com/openai/v1/chat/completions
Content-Type: application/json
Authorization: Bearer gsk_xxxxxxxxxxxxx

{
  "model": "llama-3.1-8b-instant",
  "messages": [
    {
      "role": "user",
      "content": "Suggest optimal duration for task 'Design UI' with description 'Create wireframes'. Current: 5 days. PERT: O=3, ML=5, P=8. Keep response under 50 words."
    }
  ],
  "max_tokens": 150,
  "temperature": 0.7
}
```

### **Response Example:**
```json
{
  "id": "chatcmpl-abc123",
  "object": "chat.completion",
  "created": 1234567890,
  "model": "llama-3.1-8b-instant",
  "choices": [
    {
      "index": 0,
      "message": {
        "role": "assistant",
        "content": "Based on PERT analysis, the optimal duration is approximately 5.2 days, aligning with your most likely estimate. Consider allocating 6 days to account for potential delays."
      },
      "finish_reason": "stop"
    }
  ],
  "usage": {
    "prompt_tokens": 45,
    "completion_tokens": 32,
    "total_tokens": 77
  }
}
```

---

## 🎓 Summary

**What you learned:**

1. **Configuration**: API keys stored securely in `gradle.properties`
2. **Service Layer**: `AIService` handles all API communication
3. **HTTP Requests**: Using OkHttp to make POST requests
4. **JSON Parsing**: Extracting data from API responses
5. **UI Integration**: Using coroutines to call APIs from UI
6. **Error Handling**: Gracefully handling failures
7. **Result Type**: Type-safe success/failure handling

**The flow:**
```
UI Button Click → Coroutine → AIService → HTTP Request → Groq API → 
JSON Response → Parse → Extract Content → Return to UI → Display
```

**Key takeaway:**
Everything runs asynchronously (non-blocking) so your UI stays responsive while waiting for AI responses!

---

## 🚀 Next Steps

- Try modifying prompts to get different responses
- Experiment with different models
- Add more AI features using the same pattern
- Learn about rate limiting and caching
- Explore streaming responses for real-time updates

Happy coding! 🎉


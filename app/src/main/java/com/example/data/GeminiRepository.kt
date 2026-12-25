package com.example.data

import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GeminiRepository {
    private const val TAG = "GeminiRepository"

    suspend fun callGemini(
        prompt: String,
        systemInstruction: String = "",
        useSearch: Boolean = false
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "YOUR_GEMINI_API_KEY_HERE") {
            return@withContext "Error: Gemini API Key is not configured. Please add your key in the Secrets panel in AI Studio."
        }

        val urlString = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3-flash-preview:generateContent?key=$apiKey"
        val url = URL(urlString)
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
            connectTimeout = 30000
            readTimeout = 30000
        }

        val jsonBody = JSONObject().apply {
            val contentsArray = JSONArray().put(
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            )
            put("contents", contentsArray)

            if (systemInstruction.isNotBlank()) {
                put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstruction))))
            }

            if (useSearch) {
                put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
            }
        }

        connection.outputStream.use { os ->
            os.write(jsonBody.toString().toByteArray(Charsets.UTF_8))
        }

        val responseCode = connection.responseCode
        val responseStream = if (responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val responseString = responseStream?.bufferedReader()?.use { it.readText() } ?: "No response stream"

        if (responseCode !in 200..299) {
            Log.e(TAG, "Gemini API error ($responseCode): $responseString")
            return@withContext "API Error ($responseCode): $responseString"
        }

        val rootJson = JSONObject(responseString)
        val candidates = rootJson.optJSONArray("candidates")
        val firstCandidate = candidates?.optJSONObject(0)
        val content = firstCandidate?.optJSONObject("content")
        val parts = content?.optJSONArray("parts")
        val text = parts?.optJSONObject(0)?.optString("text") ?: "No text returned."

        // Check grounding attributions if any
        val groundingMeta = firstCandidate?.optJSONObject("groundingMetadata")
        val attributions = groundingMeta?.optJSONArray("groundingAttributions")
        val sources = mutableListOf<String>()
        if (attributions != null) {
            for (i in 0 until attributions.length()) {
                val attr = attributions.optJSONObject(i)
                val web = attr?.optJSONObject("web")
                val title = web?.optString("title")
                val uri = web?.optString("uri")
                if (!title.isNullOrBlank() && !uri.isNullOrBlank()) {
                    sources.add("$title ($uri)")
                }
            }
        }

        if (sources.isNotEmpty()) {
            return@withContext text + "\n\nSources:\n" + sources.joinToString("\n")
        }

        return@withContext text
    }

    suspend fun generateImage(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "YOUR_GEMINI_API_KEY_HERE") {
            throw Exception("Gemini API Key is not configured.")
        }

        val urlString = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.1-flash-lite-image:generateContent?key=$apiKey"
        val url = URL(urlString)
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
            connectTimeout = 45000
            readTimeout = 45000
        }

        val jsonBody = JSONObject().apply {
            val contentsArray = JSONArray().put(
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            )
            put("contents", contentsArray)
            put("generationConfig", JSONObject().put("responseModalities", JSONArray().put("TEXT").put("IMAGE")))
        }

        connection.outputStream.use { os ->
            os.write(jsonBody.toString().toByteArray(Charsets.UTF_8))
        }

        val responseCode = connection.responseCode
        val responseStream = if (responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val responseString = responseStream?.bufferedReader()?.use { it.readText() } ?: throw Exception("Empty response stream")

        if (responseCode !in 200..299) {
            throw Exception("Image Gen Error ($responseCode): $responseString")
        }

        val rootJson = JSONObject(responseString)
        val candidates = rootJson.optJSONArray("candidates")
        val parts = candidates?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")

        var base64Data: String? = null
        if (parts != null) {
            for (i in 0 until parts.length()) {
                val part = parts.optJSONObject(i)
                val inlineData = part?.optJSONObject("inlineData")
                if (inlineData != null) {
                    base64Data = inlineData.optString("data")
                    break
                }
            }
        }

        if (base64Data.isNullOrBlank()) {
            throw Exception("No image data returned from Gemini.")
        }

        return@withContext base64Data
    }
}

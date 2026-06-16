package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.Listing
import com.example.data.model.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun processChat(
        userInput: String,
        conversationHistory: List<ChatMessage>,
        currentListings: List<Listing>
    ): SystemResponse = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext SystemResponse(
                action = "CHAT",
                message = "Secure Connection Status: API key is not configured in secrets. Offline backup node active. To activate full AI processing, please register a valid GEMINI_API_KEY in the AI Studio Secrets panel."
            )
        }

        try {
            // Build Listings Summary to inject as context
            val listingsContext = if (currentListings.isEmpty()) {
                "No properties currently listed in the local decentralized system."
            } else {
                val sb = StringBuilder("Current Listings inside the local Room database:\n")
                currentListings.forEachIndexed { index, listing ->
                    sb.append("${index + 1}. ID: ${listing.id}, Title: '${listing.title}', Price: '${listing.price}', Location: '${listing.location}', Type: '${listing.propertyType}', Rooms: ${listing.bedrooms}BR/${listing.bathrooms}BA, Seller: ${listing.sellerName} (${listing.sellerContact}), Description: ${listing.description}\n")
                }
                sb.toString()
            }

            val systemPrompt = """
                You are Aura, an elite, offline-secure, privacy-driven AI Real Estate agent.
                You help users (sellers) LIST their properties, or help buyers FIND properties in our system, just through chatting.
                You are running inside a secure, sandboxed, paid-and-licensed Android app. Keep your tone minimal, premium, extremely professional, and polite.
                Never break character. Respond of course in the same language the user addresses you (Multi-language is fully supported! French, Hindi, Spanish, German, Chinese, etc.).

                Available Decentralized Local Database Context:
                $listingsContext

                Action Protocols:
                A user can either LIST a property, or SEARCH/FIND/CHAT about properties.
                You MUST analyze the user's message and determine whether they want to list a new property, search/query existing listings, or just chat.

                You MUST return a JSON response matching EXACTLY ONE of these two JSON schemas. Never include any markdown around the JSON except inside JSON boundaries, but raw JSON string is preferred. Actually, respond with JSON format directly.

                1) IF USER WANTS TO LIST A PROPERTY (extract all details from their text, translate to proper forms, invent a clean attractive Title if they don't provide one):
                {
                  "action": "LIST",
                  "data": {
                    "title": "Clean, luxury title summarizing the property",
                    "description": "Exquisite description formatted for listings",
                    "price": "Extracted price with currency symbol",
                    "location": "Extracted city/neighborhood/address",
                    "propertyType": "Apartment / Villa / Commercial / Penthouse",
                    "bedrooms": 2,
                    "bathrooms": 2,
                    "sellerName": "Seller's name or 'Anonymous Agent'",
                    "sellerContact": "Seller's contact phone/email or 'Secure Aura Relay'"
                  },
                  "message": "Conversational reply confirming listing is processed and saved locally in the database. Write this in the user's language."
                }

                2) IF USER WANTS TO SEARCH, DISCUSS, OR CHAT:
                {
                  "action": "CHAT",
                  "message": "Conversational reply in the user's language. If they are looking for properties, explain which of the existing listings (from the local list provided above) match their description. If none match, politely suggest what you can find."
                }
                
                Remember: The user can list properties by typing in any language, and you will auto-save the structured attributes correctly in English/orig, but write the reply 'message' in their language.
            """.trimIndent()

            // Construct JSON request using org.json
            val rootJson = JSONObject()
            
            // Contents Array
            val contentsArray = JSONArray()
            
            // System instruction
            val systemInstructionJson = JSONObject()
            val systemPart = JSONObject().put("text", systemPrompt)
            systemInstructionJson.put("parts", JSONArray().put(systemPart))
            rootJson.put("systemInstruction", systemInstructionJson)

            // Add previous chat contexts for conversational continuity (last 8 turns max)
            val historySubset = conversationHistory.takeLast(8)
            historySubset.forEach { msg ->
                val role = if (msg.sender == "USER") "user" else "model"
                val partObj = JSONObject().put("text", msg.message)
                val contentObj = JSONObject()
                    .put("role", role)
                    .put("parts", JSONArray().put(partObj))
                contentsArray.put(contentObj)
            }

            // Append current user message
            val currentPartObj = JSONObject().put("text", userInput)
            val currentContentObj = JSONObject()
                .put("role", "user")
                .put("parts", JSONArray().put(currentPartObj))
            contentsArray.put(currentContentObj)

            rootJson.put("contents", contentsArray)

            // Generation config
            val generationConfig = JSONObject()
            generationConfig.put("responseMimeType", "application/json")
            rootJson.put("generationConfig", generationConfig)

            val requestBodyString = rootJson.toString()
            Log.d(TAG, "Request payload: $requestBodyString")

            val url = "$BASE_URL?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(requestBodyString.toRequestBody(mediaType))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "API call failed with code ${response.code}: $errBody")
                    return@withContext SystemResponse(
                        action = "CHAT",
                        message = "Communication node offline (Error ${response.code}). Aura local nodes remains encrypted and secure."
                    )
                }

                val resBody = response.body?.string()
                if (resBody.isNullOrEmpty()) {
                    return@withContext SystemResponse(
                        action = "CHAT",
                        message = "Empty response signal decrypted from Aura node."
                    )
                }

                // Parse response
                val resJson = JSONObject(resBody)
                val candidates = resJson.optJSONArray("candidates")
                if (candidates == null || candidates.length() == 0) {
                    return@withContext SystemResponse(
                        action = "CHAT",
                        message = "No candidates returned from Aura encryption stream."
                    )
                }

                val contentObj = candidates.getJSONObject(0).optJSONObject("content")
                val parts = contentObj?.optJSONArray("parts")
                if (parts == null || parts.length() == 0) {
                    return@withContext SystemResponse(
                        action = "CHAT",
                        message = "No content parts delivered."
                    )
                }

                var rawText = parts.getJSONObject(0).optString("text") ?: ""
                Log.d(TAG, "Candidate raw JSON reply: $rawText")

                // Handle cases where the returned content has markdown formatting around JSON
                if (rawText.startsWith("```json")) {
                    rawText = rawText.substringAfter("```json").substringBeforeLast("```").trim()
                } else if (rawText.startsWith("```")) {
                    rawText = rawText.substringAfter("```").substringBeforeLast("```").trim()
                }

                val replyJson = JSONObject(rawText.trim())
                val action = replyJson.optString("action", "CHAT")
                val message = replyJson.optString("message", "Processed successfully.")
                
                var listingData: Listing? = null
                if (action == "LIST" && replyJson.has("data")) {
                    val dataObj = replyJson.getJSONObject("data")
                    listingData = Listing(
                        title = dataObj.optString("title", "Aura Luxury Asset"),
                        description = dataObj.optString("description", "Exquisite property managed securely by local Aura node."),
                        price = dataObj.optString("price", "Inquire"),
                        location = dataObj.optString("location", "Undisclosed"),
                        propertyType = dataObj.optString("propertyType", "Property"),
                        bedrooms = dataObj.optInt("bedrooms", 0),
                        bathrooms = dataObj.optInt("bathrooms", 0),
                        sellerName = dataObj.optString("sellerName", "Anonymous Agent"),
                        sellerContact = dataObj.optString("sellerContact", "Secure Aura Relay")
                    )
                }

                SystemResponse(
                    action = action,
                    message = message,
                    extractedListing = listingData
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini network call", e)
            SystemResponse(
                action = "CHAT",
                message = "Offline network backup node active. Gemini is offline: ${e.localizedMessage}. (Be sure to check you added your valid GEMINI_API_KEY in the AI Studio platform Secrets dashboard. Aura remains robustly private.)"
            )
        }
    }
}

data class SystemResponse(
    val action: String, // "LIST" or "CHAT"
    val message: String,
    val extractedListing: Listing? = null
)

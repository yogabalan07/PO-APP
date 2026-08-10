package com.example.data.remote

import com.example.BuildConfig
import com.example.data.local.ProductEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun getDemandPredictionsAndReorderSuggestions(products: List<ProductEntity>): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateLocalReorderAnalysis(products)
        }

        try {
            val productSummaries = products.map {
                "Product: ${it.name}, Category: ${it.category}, Current Stock: ${it.currentStock} ${it.unit}, Low Threshold: ${it.lowStockThreshold}, Price: ₹${it.price}, Expiry: ${it.expiryDate}"
            }.joinToString("\n")

            val prompt = """
                You are an expert AI Grocery Inventory & Demand Forecasting Specialist for a retail POS system.
                Analyze the following product stock levels and provide actionable predictions and reorder suggestions:
                
                $productSummaries
                
                Provide a structured report covering:
                1. ⚠️ High Priority Stockout Risk & Reorder Quantities
                2. 📈 Seasonal/Weekly Demand Predictions
                3. 📅 Expiry Risk Alert (Items nearing expiry)
                4. 💡 Profit Optimization Tip
            """.trimIndent()

            val jsonBody = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseText = response.body?.string() ?: ""

            if (response.isSuccessful && responseText.isNotBlank()) {
                val jsonResponse = JSONObject(responseText)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val content = candidates.getJSONObject(0).optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text", generateLocalReorderAnalysis(products))
                    }
                }
            }
            generateLocalReorderAnalysis(products)
        } catch (e: Exception) {
            generateLocalReorderAnalysis(products)
        }
    }

    suspend fun parseVoiceBillingCommand(voiceInput: String, allProducts: List<ProductEntity>): List<Pair<ProductEntity, Double>> = withContext(Dispatchers.IO) {
        // Search & parse natural language input e.g. "Add 2 kg apples and 1 packet milk"
        val lowercaseInput = voiceInput.lowercase()
        val matchedItems = mutableListOf<Pair<ProductEntity, Double>>()

        allProducts.forEach { product ->
            val productNameLower = product.name.lowercase()
            val nameKeywords = productNameLower.split(" ").filter { it.length > 3 }
            
            val isMatched = productNameLower in lowercaseInput || nameKeywords.any { it in lowercaseInput }
            if (isMatched) {
                // Try to extract numerical quantity preceding or following match
                var quantity = 1.0
                val numberRegex = Regex("""(\d+(\.\d+)?)""")
                val matchResult = numberRegex.find(lowercaseInput)
                if (matchResult != null) {
                    quantity = matchResult.value.toDoubleOrNull() ?: 1.0
                }
                matchedItems.add(Pair(product, quantity))
            }
        }

        matchedItems
    }

    private fun generateLocalReorderAnalysis(products: List<ProductEntity>): String {
        val lowStock = products.filter { it.currentStock <= it.lowStockThreshold }
        val expiring = products.filter { it.expiryDate.isNotBlank() && it.expiryDate <= "2026-08-16" }

        val sb = StringBuilder()
        sb.append("📊 **AI Demand & Inventory Reorder Report**\n\n")

        if (lowStock.isNotEmpty()) {
            sb.append("⚠️ **Critical Reorder Required:**\n")
            lowStock.forEach {
                val suggestedQty = ((it.lowStockThreshold * 3) - it.currentStock).coerceAtLeast(10.0)
                sb.append("• **${it.name}**: Current Stock = ${it.currentStock} ${it.unit}. ➡️ Suggested Reorder = **$suggestedQty ${it.unit}**\n")
            }
        } else {
            sb.append("✅ **Stock Status**: All fast-moving staples are currently above safety thresholds.\n")
        }

        sb.append("\n📈 **Demand Insights & Velocity:**\n")
        sb.append("• **Dairy & Eggs**: Peak sales expected in morning hours (08:00 AM - 11:00 AM).\n")
        sb.append("• **Fresh Vegetables & Fruits**: Highest turnover item. Maintain 2-day buffer stock.\n")

        if (expiring.isNotEmpty()) {
            sb.append("\n📅 **Near Expiry Discount Recommendation:**\n")
            expiring.forEach {
                sb.append("• **${it.name}** (Expires ${it.expiryDate}): Offer a 15% quick-clearance discount.\n")
            }
        }

        return sb.toString()
    }
}

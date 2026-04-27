package com.example.tickeitingapp.util

import com.example.tickeitingapp.data.remote.api.PexelsApi
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
class ImageGenerator @Inject constructor(
    private val pexelsApi: com.example.tickeitingapp.data.remote.api.PexelsApi,
    private val freepikApi: com.example.tickeitingapp.data.remote.api.FreepikApi,
    private val generativeModel: com.google.ai.client.generativeai.GenerativeModel
) {
    
    /**
     * Uses Gemini to translate and optimize the search query.
     */
    private suspend fun getOptimizedQuery(name: String, detail: String?): String {
        return try {
            val prompt = """
                Sen bir stok fotoğraf arama uzmanısın. Kullanıcının projesi için en uygun görseli bulmalıyız.
                Proje Adı: $name
                Proje Detayı: ${detail ?: ""}
                
                Lütfen bu projeyi en iyi temsil eden, profesyonel ve yüksek kaliteli bir stok fotoğraf bulmak için 3-5 kelimelik İngilizce bir arama terimi oluştur.
                Önemli: Sadece terimi yaz, başka hiçbir açıklama veya tırnak işareti ekleme. 
                Örn: 'modern office desk laptop', 'red sports car mountain road'
            """.trimIndent()
            
            val response = generativeModel.generateContent(prompt)
            val optimized = response.text?.trim()?.removeSurrounding("'")?.removeSurrounding("\"")
            if (!optimized.isNullOrBlank()) {
                android.util.Log.d("ImageGenerator", "Gemini Optimized Query: $optimized (Original: $name)")
                optimized
            } else {
                name
            }
        } catch (e: Exception) {
            android.util.Log.e("ImageGenerator", "Gemini optimization failed", e)
            name
        }
    }

    /**
     * Searches for a professional photo using AI-optimized query or direct query.
     */
    suspend fun generateProjectImageUrl(
        name: String, 
        detail: String? = null, 
        useAi: Boolean = true
    ): String {
        val safeName = if (name.isBlank()) "TaskFlow" else name
        val optimizedQuery = if (useAi) getOptimizedQuery(safeName, detail) else safeName
        
        val pexelsKey = "7UDRmCXDIpNd1H29S3aTFyltX1RCXD1xuKc6V1wL9pHmzjWXvpswNkqF"
        val freepikKey = "FPSX47d004725c28f2da0e9de45914b0d26a"
        val randomPage = (1..10).random()
        val fallbackUrl = "https://images.unsplash.com/photo-1540959733332-e94e770af3af?auto=format&fit=crop&w=1024&q=80"
        
        // Use clean query terms
        val finalSearchQuery = optimizedQuery.trim()
        
        // 1. Try Freepik
        try {
            val freepikResponse = freepikApi.searchResources(query = finalSearchQuery, apiKey = freepikKey, page = randomPage)
            if (freepikResponse.isSuccessful) {
                val resource = freepikResponse.body()?.data?.firstOrNull()
                if (resource != null) {
                    android.util.Log.d("ImageGenerator", "Freepik success for $finalSearchQuery: ${resource.image.source}")
                    return resource.image.source
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ImageGenerator", "Freepik failed for $finalSearchQuery", e)
        }

        // 2. Try Pexels
        try {
            val pexelsResponse = pexelsApi.searchPhotos(query = finalSearchQuery, apiKey = pexelsKey, page = randomPage)
            if (pexelsResponse.isSuccessful) {
                val photo = pexelsResponse.body()?.photos?.firstOrNull()
                if (photo != null) {
                    android.util.Log.d("ImageGenerator", "Pexels success for $finalSearchQuery: ${photo.src.large}")
                    return photo.src.large
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ImageGenerator", "Pexels failed for $finalSearchQuery", e)
        }

        return fallbackUrl
    }
}

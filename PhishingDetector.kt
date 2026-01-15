/**
 * Android Phishing Detector
 * Offline çalışan, internetsiz kullanılabilen phishing tespit sınıfı
 * 
 * Kullanım:
 * 1. tfidf_android.json ve model_android.json dosyalarını assets klasörüne ekleyin
 * 2. PhishingDetector'ı initialize edin
 * 3. checkUrl() metodunu kullanın
 */

package com.example.phishingdetector

import android.content.Context
import org.json.JSONObject
import java.io.InputStream
import kotlin.math.exp

data class PredictionResult(
    val status: String,  // "PHISHING" veya "SAFE"
    val probability: Double,  // 0.0 - 1.0 arası
    val url: String
)

class PhishingDetector(context: Context) {
    private val appContext = context.applicationContext
    
    // TF-IDF parametreleri
    private lateinit var vocabulary: List<String>
    private lateinit var idfValues: DoubleArray
    private var ngramMin: Int = 3
    private var ngramMax: Int = 5
    
    // Model parametreleri
    private lateinit var coefficients: DoubleArray
    private var intercept: Double = 0.0
    
    // Vocabulary index map (hızlı arama için)
    private val vocabularyMap = mutableMapOf<String, Int>()
    
    private var isInitialized = false
    
    /**
     * Model ve TF-IDF parametrelerini yükle
     * Bu işlem biraz zaman alabilir, arka planda yapılmalıdır
     */
    fun initialize() {
        if (isInitialized) return
        
        try {
            // TF-IDF parametrelerini yükle
            loadTfidfParams()
            
            // Model parametrelerini yükle
            loadModelParams()
            
            isInitialized = true
        } catch (e: Exception) {
            throw RuntimeException("Model yüklenemedi: ${e.message}", e)
        }
    }
    
    private fun loadTfidfParams() {
        val inputStream: InputStream = appContext.assets.open("tfidf_android.json")
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(jsonString)
        
        val config = json.getJSONObject("config")
        ngramMin = config.getJSONArray("ngram_range").getInt(0)
        ngramMax = config.getJSONArray("ngram_range").getInt(1)
        
        val vocabArray = json.getJSONArray("vocabulary")
        vocabulary = List(vocabArray.length()) { vocabArray.getString(it) }
        
        val idfArray = json.getJSONArray("idf")
        idfValues = DoubleArray(idfArray.length()) { idfArray.getDouble(it) }
        
        // Vocabulary map oluştur (hızlı arama için)
        vocabulary.forEachIndexed { index, term ->
            vocabularyMap[term] = index
        }
    }
    
    private fun loadModelParams() {
        val inputStream: InputStream = appContext.assets.open("model_android.json")
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(jsonString)
        
        intercept = json.getDouble("intercept")
        
        val coeffArray = json.getJSONArray("coefficients")
        coefficients = DoubleArray(coeffArray.length()) { coeffArray.getDouble(it) }
    }
    
    /**
     * URL'i kontrol et
     * @param url Kontrol edilecek URL
     * @param threshold Eşik değeri (varsayılan 0.7)
     * @return PredictionResult
     */
    fun checkUrl(url: String, threshold: Double = 0.7): PredictionResult {
        if (!isInitialized) {
            throw IllegalStateException("Detector initialize edilmedi. initialize() metodunu çağırın.")
        }
        
        // TF-IDF vektörleştirme
        val tfidfVector = computeTfidf(url)
        
        // Logistic Regression tahmin
        val probability = predictProbability(tfidfVector)
        
        val status = if (probability > threshold) "PHISHING" else "SAFE"
        
        return PredictionResult(status, probability, url)
    }
    
    /**
     * URL'i TF-IDF vektörüne çevir
     */
    private fun computeTfidf(url: String): DoubleArray {
        // Boş vektör oluştur
        val vector = DoubleArray(vocabulary.size) { 0.0 }
        
        // N-gram'ları oluştur ve say
        val ngramCounts = mutableMapOf<String, Int>()
        
        for (n in ngramMin..ngramMax) {
            for (i in 0..(url.length - n)) {
                val ngram = url.substring(i, i + n)
                ngramCounts[ngram] = ngramCounts.getOrDefault(ngram, 0) + 1
            }
        }
        
        // TF-IDF hesapla
        val totalNgrams = ngramCounts.values.sum().toDouble()
        
        ngramCounts.forEach { (ngram, count) ->
            val vocabIndex = vocabularyMap[ngram]
            if (vocabIndex != null) {
                // TF (Term Frequency)
                val tf = count / totalNgrams
                
                // IDF (Inverse Document Frequency)
                val idf = idfValues[vocabIndex]
                
                // TF-IDF
                vector[vocabIndex] = tf * idf
            }
        }
        
        return vector
    }
    
    /**
     * Logistic Regression ile olasılık tahmin et
     */
    private fun predictProbability(features: DoubleArray): Double {
        // Decision function: z = w0 + w1*x1 + w2*x2 + ... + wn*xn
        var decision = intercept
        
        for (i in features.indices) {
            decision += coefficients[i] * features[i]
        }
        
        // Sigmoid: P = 1 / (1 + e^(-z))
        val probability = 1.0 / (1.0 + exp(-decision))
        
        return probability
    }
    
    /**
     * Modelin hazır olup olmadığını kontrol et
     */
    fun isReady(): Boolean = isInitialized
}

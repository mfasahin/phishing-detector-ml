/**
 * Android MainActivity Örnek Kullanım
 * 
 * Adımlar:
 * 1. tfidf_android.json ve model_android.json dosyalarını app/src/main/assets/ klasörüne ekleyin
 * 2. PhishingDetector.kt dosyasını projenize ekleyin
 * 3. Bu kodu MainActivity'nize entegre edin
 */

package com.example.phishingdetector

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    
    private lateinit var detector: PhishingDetector
    private lateinit var urlEditText: EditText
    private lateinit var checkButton: Button
    private lateinit var statusTextView: TextView
    private lateinit var probabilityTextView: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // UI elementlerini bağla (ID'leri layout dosyanıza göre ayarlayın)
        urlEditText = findViewById(R.id.urlEditText)
        checkButton = findViewById(R.id.checkButton)
        statusTextView = findViewById(R.id.statusTextView)
        probabilityTextView = findViewById(R.id.probabilityTextView)
        
        // Detector'ı initialize et
        detector = PhishingDetector(this)
        
        // Model yükleme (arka planda)
        lifecycleScope.launch {
            loadModel()
        }
        
        // Check butonuna tıklama
        checkButton.setOnClickListener {
            val url = urlEditText.text.toString().trim()
            if (url.isEmpty()) {
                Toast.makeText(this, "Lütfen bir URL girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            checkUrl(url)
        }
    }
    
    private suspend fun loadModel() {
        withContext(Dispatchers.IO) {
            try {
                detector.initialize()
                withContext(Dispatchers.Main) {
                    checkButton.isEnabled = true
                    Toast.makeText(this@MainActivity, "Model yüklendi", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@MainActivity,
                        "Model yüklenemedi: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
    
    private fun checkUrl(url: String) {
        if (!detector.isReady()) {
            Toast.makeText(this, "Model henüz yüklenmedi, lütfen bekleyin", Toast.LENGTH_SHORT).show()
            return
        }
        
        lifecycleScope.launch {
            withContext(Dispatchers.Default) {
                try {
                    val result = detector.checkUrl(url, threshold = 0.7)
                    
                    withContext(Dispatchers.Main) {
                        // Sonuçları göster
                        statusTextView.text = "Durum: ${result.status}"
                        probabilityTextView.text = "Olasılık: ${(result.probability * 100).toInt()}%"
                        
                        // Renk ayarla
                        if (result.status == "PHISHING") {
                            statusTextView.setTextColor(getColor(android.R.color.holo_red_dark))
                        } else {
                            statusTextView.setTextColor(getColor(android.R.color.holo_green_dark))
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@MainActivity,
                            "Hata: ${e.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }
}

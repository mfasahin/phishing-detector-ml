# Android Phishing Detector - Kullanım Rehberi

Bu rehber, phishing tespit modelinizi Android uygulamanıza nasıl entegre edeceğinizi adım adım açıklar.

## 📋 Gereksinimler

- Android Studio
- Minimum SDK: 21 (Android 5.0)
- Kotlin desteği
- Coroutines desteği

## 🚀 Kurulum Adımları

### 1. Model Dosyalarını Hazırlayın

Eğer henüz yapmadıysanız, model dosyalarını export edin:

```bash
python export_for_android.py
```

Bu script şu dosyaları oluşturur:
- `tfidf_android.json` - TF-IDF vocabulary ve IDF değerleri (~5-10 MB)
- `model_android.json` - Model katsayıları ve bias (~2-3 MB)

### 2. Dosyaları Android Projesine Ekleyin

#### 2.1 Assets Klasörü Oluşturun

1. Android Studio'da projenizi açın
2. `app/src/main/` klasörüne sağ tıklayın
3. **New > Folder > Assets Folder** seçin
4. Varsayılan ayarlarla oluşturun

**Alternatif:** Manuel olarak `app/src/main/assets/` klasörünü oluşturun.

#### 2.2 Model Dosyalarını Ekleyin

1. `tfidf_android.json` dosyasını `app/src/main/assets/` klasörüne kopyalayın
2. `model_android.json` dosyasını `app/src/main/assets/` klasörüne kopyalayın

**Kontrol:** Android Studio'da `app/src/main/assets/` klasörünü açtığınızda her iki JSON dosyasını görmelisiniz.

### 3. Kotlin Dosyalarını Ekleyin

#### 3.1 PhishingDetector.kt

1. `PhishingDetector.kt` dosyasını projenize ekleyin
2. Paket adını projenizin paket adına göre değiştirin:
   ```kotlin
   package com.example.phishingdetector  // Buraya kendi paket adınızı yazın
   ```

#### 3.2 MainActivity.kt (Opsiyonel - Örnek)

`MainActivity.kt` dosyasındaki kodu kendi MainActivity'nize entegre edin veya referans olarak kullanın.

#### 3.3 Layout Dosyası (Opsiyonel - Örnek)

`activity_main.xml` dosyasını `app/src/main/res/layout/` klasörüne ekleyin veya kendi layout'unuzu kullanın.

### 4. Gradle Ayarları

`app/build.gradle` dosyasına Coroutines ekleyin (genellikle zaten ekli olur):

```gradle
dependencies {
    // Coroutines
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3'
    
    // Lifecycle (Coroutines için)
    implementation 'androidx.lifecycle:lifecycle-runtime-ktx:2.6.2'
}
```

### 5. AndroidManifest.xml

Herhangi bir özel izin gerekmez (internet izni gerekmez çünkü offline çalışıyor).

## 💻 Kullanım

### Temel Kullanım

```kotlin
// 1. Context'i alın (Activity veya Application context)
val detector = PhishingDetector(context)

// 2. Modeli yükleyin (arka planda yapılmalı)
detector.initialize()

// 3. URL kontrol edin
val result = detector.checkUrl("https://example.com", threshold = 0.7)

println("Durum: ${result.status}")  // "PHISHING" veya "SAFE"
println("Olasılık: ${result.probability}")  // 0.0 - 1.0 arası
```

### Coroutines ile Kullanım (Önerilen)

```kotlin
class MyActivity : AppCompatActivity() {
    private lateinit var detector: PhishingDetector
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        detector = PhishingDetector(this)
        
        // Model yükleme (arka planda)
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                detector.initialize()
            }
            // Model yüklendi, kullanıma hazır
        }
    }
    
    private fun checkUrl(url: String) {
        lifecycleScope.launch {
            withContext(Dispatchers.Default) {
                val result = detector.checkUrl(url)
                
                withContext(Dispatchers.Main) {
                    // UI güncelleme
                    statusTextView.text = result.status
                    probabilityTextView.text = "${(result.probability * 100).toInt()}%"
                }
            }
        }
    }
}
```

### ViewModel ile Kullanım

```kotlin
class PhishingViewModel(application: Application) : AndroidViewModel(application) {
    private val detector = PhishingDetector(application)
    private val _isLoading = MutableStateFlow(false)
    private val _result = MutableStateFlow<PredictionResult?>(null)
    
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    val result: StateFlow<PredictionResult?> = _result.asStateFlow()
    
    init {
        viewModelScope.launch {
            _isLoading.value = true
            withContext(Dispatchers.IO) {
                detector.initialize()
            }
            _isLoading.value = false
        }
    }
    
    fun checkUrl(url: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = withContext(Dispatchers.Default) {
                detector.checkUrl(url)
            }
            _result.value = result
            _isLoading.value = false
        }
    }
}
```

## 📁 Dosya Yapısı

```
app/
├── src/
│   ├── main/
│   │   ├── assets/
│   │   │   ├── tfidf_android.json      ← Model dosyaları
│   │   │   └── model_android.json      ← Model dosyaları
│   │   ├── java/
│   │   │   └── com/example/phishingdetector/
│   │   │       ├── PhishingDetector.kt ← Ana sınıf
│   │   │       └── MainActivity.kt     ← Örnek kullanım
│   │   └── res/
│   │       └── layout/
│   │           └── activity_main.xml   ← UI layout
```

## ⚙️ Parametreler

### Threshold (Eşik Değeri)

Threshold, phishing tespiti için kullanılan eşik değeridir:

- **Varsayılan:** 0.7
- **Düşük threshold (0.5):** Daha hassas, daha fazla phishing yakalar ama daha fazla false positive olabilir
- **Yüksek threshold (0.8):** Daha az hassas, daha az false positive ama bazı phishing'leri kaçırabilir

```kotlin
// Daha hassas
val result = detector.checkUrl(url, threshold = 0.5)

// Daha az hassas
val result = detector.checkUrl(url, threshold = 0.8)
```

## 🧪 Test

Test için şu URL'leri kullanabilirsiniz:

```kotlin
// Güvenli URL'ler
detector.checkUrl("https://google.com")        // SAFE
detector.checkUrl("https://github.com")        // SAFE
detector.checkUrl("https://microsoft.com")     // SAFE

// Şüpheli URL'ler
detector.checkUrl("http://paypal-secure-login.com")  // PHISHING
detector.checkUrl("http://secure-update-login-paypal.com")  // PHISHING
```

## ⚠️ Önemli Notlar

### 1. İlk Yükleme
- Model dosyaları büyük olduğu için (yaklaşık 137K feature) ilk yükleme biraz zaman alabilir
- Bu işlemi **mutlaka arka planda** yapın (Dispatchers.IO)
- Kullanıcıya loading göstergesi gösterin

### 2. Memory
- Model bellekte yaklaşık 2-3 MB yer kaplar
- Bu normal bir değerdir, çoğu cihazda sorun olmaz

### 3. Performance
- Model yükleme: 1-3 saniye (cihaza bağlı)
- Tahmin işlemi: 10-50ms (cihaza bağlı)
- Tahmin işlemini de arka planda yapmanız önerilir

### 4. Thread Safety
- `PhishingDetector` sınıfı thread-safe değildir
- Aynı anda birden fazla thread'den kullanmayın
- Her thread için ayrı instance oluşturun veya mutex kullanın

## 🔧 Sorun Giderme

### Model yüklenemiyor

**Hata:** `FileNotFoundException` veya `Model yüklenemedi`

**Çözüm:**
1. `assets` klasörünün doğru yerde olduğundan emin olun (`app/src/main/assets/`)
2. Dosya isimlerinin tam olarak `tfidf_android.json` ve `model_android.json` olduğundan emin olun
3. Dosyaların projeye eklendiğinden emin olun (Android Studio'da görünür olmalı)
4. Dosyaların build'e dahil edildiğinden emin olun (Build > Clean Project, sonra Rebuild)

### OutOfMemoryError

**Hata:** `OutOfMemoryError` veya uygulama çöküyor

**Çözüm:**
1. Model büyük olduğu için eski cihazlarda sorun olabilir
2. ProGuard/R8 optimizasyonlarını kontrol edin
3. `build.gradle`'da `minifyEnabled true` yapın
4. Gerekirse model yükleme işlemini daha sonra yapın (lazy loading)

### Yavaş performans

**Sorun:** Model yükleme veya tahmin çok yavaş

**Çözüm:**
1. Model yükleme işlemini arka planda yapın (Dispatchers.IO)
2. Tahmin işlemini de arka planda yapıp sonucu UI thread'de gösterin
3. Model yüklendikten sonra cache'leyin (singleton pattern kullanın)

### JSON parsing hatası

**Hata:** `JSONException` veya parsing hatası

**Çözüm:**
1. JSON dosyalarının bozuk olmadığından emin olun
2. `export_for_android.py` scriptini tekrar çalıştırın
3. JSON dosyalarının UTF-8 encoding ile kaydedildiğinden emin olun

## 📊 Model Bilgileri

- **Model Tipi:** Logistic Regression
- **Feature Sayısı:** 136,992
- **TF-IDF:** Character n-gram (3-5 karakter)
- **Dosya Boyutu:** 
  - `tfidf_android.json`: ~5-10 MB
  - `model_android.json`: ~2-3 MB
- **Bellek Kullanımı:** ~2-3 MB (yüklendikten sonra)

## 🎯 Sonraki Adımlar

1. ✅ Model dosyalarını projenize ekleyin
2. ✅ `PhishingDetector.kt` sınıfını ekleyin
3. ✅ Modeli initialize edin
4. ✅ URL kontrol fonksiyonunu implement edin
5. ✅ UI'ınızı oluşturun
6. ✅ Test edin!

Herhangi bir sorunla karşılaşırsanız, yukarıdaki sorun giderme bölümüne bakın veya hata mesajlarını kontrol edin.

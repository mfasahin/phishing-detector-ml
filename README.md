# Phishing Detector - Machine Learning Model

URL tabanlı phishing tespit modeli. Logistic Regression ve TF-IDF karakter n-gram özellikleri kullanır.

## 📁 Proje Yapısı

```
phishing-detector-ml/
├── main.ipynb                 # Model eğitim notebook'u
├── export_for_android.py      # Android için model export scripti
├── phishing_model.pkl          # Eğitilmiş model (scikit-learn)
├── tfidf.pkl                  # TF-IDF vektörleştirici
├── tfidf_android.json          # Android için TF-IDF parametreleri (export sonrası)
├── model_android.json          # Android için model parametreleri (export sonrası)
├── final_dataset.csv           # Eğitim verisi
├── .gitignore                 # Git ignore dosyası
└── README.md                   # Bu dosya
```

## 🚀 Model Eğitimi

Model eğitimi `main.ipynb` notebook'unda yapılmıştır.

### Model Özellikleri

- **Model Tipi:** Logistic Regression
- **Özellik Çıkarımı:** TF-IDF (Character n-gram, 3-5 karakter)
- **Feature Sayısı:** 136,992
- **Doğruluk:** ~99.98%

### Veri Seti

- Phishing URL'ler: 15,926
- Güvenli URL'ler: 15,926
- Toplam: 31,852 URL

## 📱 Android Entegrasyonu

Model Android uygulamalarında offline kullanım için hazırlanmıştır.

### Android için Model Export

```bash
python export_for_android.py
```

Bu script şu dosyaları oluşturur:
- `tfidf_android.json` - TF-IDF vocabulary ve IDF değerleri
- `model_android.json` - Model katsayıları ve bias

### Android'de Kullanım

**📚 [Detaylı Kullanım Rehberi](ANDROID_KULLANIM_REHBERI.md)** - Adım adım kurulum ve kullanım kılavuzu

**Hızlı Başlangıç:**

1. Model dosyalarını export edin:
   ```bash
   python export_for_android.py
   ```

2. Android projenize ekleyin:
   - `tfidf_android.json` ve `model_android.json` dosyalarını `app/src/main/assets/` klasörüne ekleyin
   - `PhishingDetector.kt` dosyasını projenize ekleyin

3. Kullanın:
   ```kotlin
   val detector = PhishingDetector(context)
   detector.initialize()
   val result = detector.checkUrl("https://example.com")
   // result.status = "PHISHING" veya "SAFE"
   // result.probability = 0.0 - 1.0 arası
   ```

**Özellikler:**
- ✅ Offline çalışır - İnternet bağlantısı gerekmez
- ✅ Hızlı - Tahmin genellikle 10-50ms sürer
- ✅ Hafif - Model yaklaşık 2-3 MB bellek kullanır

## 📊 Model Performansı

```
              precision    recall  f1-score   support

           0       1.00      1.00      1.00      3186
           1       1.00      1.00      1.00      3185

    accuracy                           1.00      6371
```

## 🔧 Gereksinimler

```python
pandas
scikit-learn
numpy
joblib
jupyter
```

## 📝 Kullanım Örneği (Python)

```python
import joblib

# Model ve vektörleştiriciyi yükle
model = joblib.load("phishing_model.pkl")
tfidf = joblib.load("tfidf.pkl")

# URL tahmin et
def predict_url(url, threshold=0.7):
    vec = tfidf.transform([url])
    proba = model.predict_proba(vec)[0][1]  # phishing olasılığı
    return "PHISHING" if proba > threshold else "SAFE", proba

# Test
print(predict_url("https://google.com"))           # ('SAFE', 0.007)
print(predict_url("http://paypal-secure-login.com"))  # ('PHISHING', 0.925)
```

## 📄 Lisans

Bu proje eğitim amaçlıdır.

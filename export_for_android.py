"""
Android için model ve TF-IDF parametrelerini export eder
"""

import joblib
import json
import numpy as np

# Model ve TF-IDF'i yükle
print("Model ve TF-IDF yükleniyor...")
model = joblib.load("phishing_model.pkl")
tfidf = joblib.load("tfidf.pkl")
print("Yüklendi!")

# TF-IDF parametrelerini export et
print("\nTF-IDF parametreleri export ediliyor...")

# Vocabulary (feature isimleri)
vocabulary = tfidf.vocabulary_
vocabulary_list = sorted(vocabulary.items(), key=lambda x: x[1])
feature_names = [item[0] for item in vocabulary_list]

# IDF değerleri
idf_values = tfidf.idf_.tolist()

# TF-IDF ayarları
tfidf_config = {
    "analyzer": tfidf.analyzer,
    "ngram_range": list(tfidf.ngram_range),
    "min_df": tfidf.min_df,
    "vocabulary_size": len(vocabulary)
}

# Vocabulary ve IDF'yi kaydet
tfidf_data = {
    "config": tfidf_config,
    "vocabulary": feature_names,  # Sıralı feature isimleri
    "idf": idf_values
}

with open("tfidf_android.json", "w", encoding="utf-8") as f:
    json.dump(tfidf_data, f, ensure_ascii=False, indent=2)

print(f"TF-IDF vocabulary boyutu: {len(feature_names)}")
print(f"TF-IDF config: {tfidf_config}")

# Logistic Regression model parametrelerini export et
print("\nModel parametreleri export ediliyor...")

# Model katsayıları (weights)
coefficients = model.coef_[0].tolist()

# Bias (intercept)
intercept = model.intercept_[0]

# Model ayarları
model_data = {
    "coefficients": coefficients,
    "intercept": intercept,
    "classes": model.classes_.tolist(),
    "feature_count": len(coefficients)
}

with open("model_android.json", "w", encoding="utf-8") as f:
    json.dump(model_data, f, ensure_ascii=False, indent=2)

print(f"Model katsayı sayısı: {len(coefficients)}")
print(f"Intercept: {intercept}")

# Test: Python'da tahmin yap ve sonucu kontrol et
print("\nTest ediliyor...")
test_urls = [
    "https://google.com",
    "http://paypal-secure-login.com"
]

for url in test_urls:
    try:
        # TF-IDF transform
        vec = tfidf.transform([url])
        
        # Model tahmin
        # predict_proba yerine manuel hesaplama yapalım
        decision = model.decision_function(vec)[0]
        proba = 1.0 / (1.0 + np.exp(-decision))  # sigmoid
        
        status = "PHISHING" if proba > 0.7 else "SAFE"
        print(f"  {url[:40]:40} -> {status:8} ({proba:.4f})")
    except Exception as e:
        print(f"  {url[:40]:40} -> Test hatasi: {str(e)[:30]}")

print("\nExport tamamlandi!")
print("\nOlusturulan dosyalar:")
print("  - tfidf_android.json (TF-IDF vocabulary ve IDF degerleri)")
print("  - model_android.json (Model katsayilari ve bias)")

# AI Diyet Kocu (Bitirme Projesi)

Yapay zeka destekli, kisiye ozel beslenme ve antrenman plani olusturan mobil uygulama.

## Ozellikler

- Firebase Authentication ile guvenli kullanici yonetimi
- Kullanicidan yas, cinsiyet, boy, kilo, kronik hastalik ve hedef bilgilerini toplama
- OpenAI GPT-4o-mini ile kisiye ozel haftalik Turk mutfagina uygun diyet plani olusturma
- GPT-4o Vision ile yemek fotografi karsilastirma
- Firebase Firestore ile bulut veri depolama

## Teknolojiler

- **Dil:** Kotlin
- **Mimari:** Android (ViewBinding)
- **Backend/Servisler:** Firebase Authentication, Firebase Firestore
- **Yapay Zeka:** OpenAI API (GPT-4o-mini, GPT-4o Vision)
- **Networking:** OkHttp

## Kurulum

1. Android Studio'da `local.properties` dosyasina OpenAI API anahtarini ekleyin:
   ```
   OPENAI_API_KEY=sk-proj-...
   ```
2. Firebase projesi olusturup `google-services.json` dosyasini `app/` klasorune kopyalayin.
3. Projeyi Android Studio'da acin ve calistirin.

## Ekran Goruntuleri

*(Eklenecek)*

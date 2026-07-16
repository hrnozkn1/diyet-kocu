package com.example.yapayzekadesteklidiyetuygulamasi

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.yapayzekadesteklidiyetuygulamasi.databinding.ActivityDietPlanBinding
import com.google.firebase.firestore.FirebaseFirestore
import okhttp3.*
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class DietPlanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDietPlanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDietPlanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val age = intent.getStringExtra("age") ?: ""
        val gender = intent.getStringExtra("gender") ?: ""
        val height = intent.getStringExtra("height") ?: ""
        val weight = intent.getStringExtra("weight") ?: ""
        val chronicDiseases = intent.getStringExtra("chronicDiseases") ?: ""
        val goal = intent.getStringExtra("goal") ?: ""

        val prompt = """
            Yaş: $age
            Cinsiyet: $gender
            Boy: $height cm
            Kilo: $weight kg
            Kronik hastalıklar: $chronicDiseases
            Hedef: $goal

            Yukarıdaki bilgilere göre detaylı bir haftalık diyet planı oluştur. 
            Sabah, öğle, akşam ve ara öğünleri listele. Kalori bilgisi ver. Türk yemek kültürüne uygun olsun.
        """.trimIndent()

        callOpenAi(prompt) { diyetPlani ->
            binding.tvDiyetPlan.text = diyetPlani
            saveDietPlanToFirebaseStructured(age, gender, height, weight, chronicDiseases, goal, diyetPlani)
        }

        binding.btnBack.setOnClickListener {
            onBackPressed()
        }
    }

    private fun callOpenAi(prompt: String, onResult: (String) -> Unit) {
        val apiKey = BuildConfig.OPENAI_API_KEY
        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        val mediaType = "application/json".toMediaType()

        val json = JSONObject().apply {
            put("model", "gpt-4o-mini")
            put("temperature", 0)

            val messagesArray = org.json.JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", "Kullanıcının verdiği bilgiler ışığında haftalık bir diyet listesi oluştur...")
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            }

            put("messages", messagesArray)
        }

        val requestBody = json.toString().toRequestBody(mediaType)

        val request = Request.Builder()
            .url("https://api.openai.com/v1/chat/completions")
            .post(requestBody)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@DietPlanActivity, "API hatası: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string() ?: ""

                try {
                    val json = JSONObject(body)
                    if (json.has("choices")) {
                        val plan = json.getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content")

                        runOnUiThread {
                            onResult(plan)
                        }
                    } else {
                        val errorMsg = json.optJSONObject("error")?.optString("message") ?: "Bilinmeyen hata"
                        runOnUiThread {
                            Toast.makeText(this@DietPlanActivity, "API Hatası: $errorMsg", Toast.LENGTH_LONG).show()
                        }
                    }

                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this@DietPlanActivity, "JSON ayrıştırma hatası: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        })
    }

    private fun saveDietPlanToFirebaseStructured(
        age: String,
        gender: String,
        height: String,
        weight: String,
        chronicDiseases: String,
        goal: String,
        dietPlanText: String
    ) {
        val db = FirebaseFirestore.getInstance()

        val lines = dietPlanText.split("\n")
        val weeklyPlan = mutableMapOf<String, MutableMap<String, String>>()
        var currentDay = ""
        var currentMeal = ""

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.contains("Pazartesi", true) || trimmed.contains("Salı", true) ||
                trimmed.contains("Çarşamba", true) || trimmed.contains("Perşembe", true) ||
                trimmed.contains("Cuma", true) || trimmed.contains("Cumartesi", true) ||
                trimmed.contains("Pazar", true)
            ) {
                currentDay = trimmed
                weeklyPlan[currentDay] = mutableMapOf()
            } else if (trimmed.lowercase().contains("sabah")) {
                currentMeal = "sabah"
                weeklyPlan[currentDay]?.put(currentMeal, "")
            } else if (trimmed.lowercase().contains("ara öğün")) {
                currentMeal = "ara öğün"
                weeklyPlan[currentDay]?.put(currentMeal, "")
            } else if (trimmed.lowercase().contains("öğle")) {
                currentMeal = "öğle"
                weeklyPlan[currentDay]?.put(currentMeal, "")
            } else if (trimmed.lowercase().contains("akşam")) {
                currentMeal = "akşam"
                weeklyPlan[currentDay]?.put(currentMeal, "")
            } else {
                val existing = weeklyPlan[currentDay]?.get(currentMeal) ?: ""
                weeklyPlan[currentDay]?.put(currentMeal, existing + "\n" + trimmed)
            }
        }

        val dietPlanDocument = hashMapOf(
            "age" to age,
            "gender" to gender,
            "height" to height,
            "weight" to weight,
            "chronicDiseases" to chronicDiseases,
            "goal" to goal,
            "weeklyPlan" to weeklyPlan
        )

        db.collection("structuredDietPlans")
            .add(dietPlanDocument)
            .addOnSuccessListener {
                Toast.makeText(this, "Diyet planı detaylı şekilde kaydedildi.", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Veri kaydedilirken hata oluştu.", Toast.LENGTH_SHORT).show()
                Log.e("FirebaseSave", "Hata: ", e)
            }
    }
}

package com.example.yapayzekadesteklidiyetuygulamasi

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.yapayzekadesteklidiyetuygulamasi.databinding.ActivityUserInputBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UserInputActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserInputBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserInputBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Hedef spinner verileri
        val goals = resources.getStringArray(R.array.goals)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, goals)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerGoal.adapter = adapter

        binding.btnSave.setOnClickListener {
            val age = binding.etAge.text.toString().trim()
            val gender = binding.etGender.text.toString().trim()
            val height = binding.etHeight.text.toString().trim()
            val weight = binding.etWeight.text.toString().trim()
            val chronicDiseases = binding.etChronicDiseases.text.toString().trim()
            val goal = binding.spinnerGoal.selectedItem.toString()

            // Boş alan kontrolü
            if (age.isEmpty() || gender.isEmpty() || height.isEmpty() || weight.isEmpty()) {
                Toast.makeText(this, "Lütfen tüm alanları doldurun", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userId = auth.currentUser?.uid
            if (userId == null) {
                Toast.makeText(this, "Kullanıcı bulunamadı", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userData = hashMapOf(
                "age" to age,
                "gender" to gender,
                "height" to height,
                "weight" to weight,
                "chronicDiseases" to chronicDiseases,
                "goal" to goal
            )

            db.collection("users").document(userId)
                .set(userData)
                .addOnSuccessListener {
                    Toast.makeText(this, "Veriler başarıyla kaydedildi", Toast.LENGTH_SHORT).show()

                    // DietPlanActivity'e geçiş
                    val intent = Intent(this, DietPlanActivity::class.java).apply {
                        putExtra("age", age)
                        putExtra("gender", gender)
                        putExtra("height", height)
                        putExtra("weight", weight)
                        putExtra("chronicDiseases", chronicDiseases)
                        putExtra("goal", goal)
                    }
                    startActivity(intent)
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Hata oluştu: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}

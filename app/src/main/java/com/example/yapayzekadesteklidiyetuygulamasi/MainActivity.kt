package com.example.yapayzekadesteklidiyetuygulamasi

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.yapayzekadesteklidiyetuygulamasi.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnUserInfo.setOnClickListener {
            startActivity(Intent(this, UserInputActivity::class.java))
        }

        binding.btnViewPlans.setOnClickListener {
            startActivity(Intent(this, DietPlanActivity::class.java))
        }

        binding.btnComparePhoto.setOnClickListener {
            startActivity(Intent(this, ComparePhotoActivity::class.java))
        }
    }
}

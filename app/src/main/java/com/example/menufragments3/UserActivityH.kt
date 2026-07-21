package com.example.menufragments3

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.menufragments3.databinding.ActivityUserListBinding

class UserActivityH : AppCompatActivity() {

    private lateinit var binding: ActivityUserListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Correctly inflating the layout
        binding = ActivityUserListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Using safe fallback strings to prevent NullPointer crashes
        val name = intent.getStringExtra("name") ?: "No Name Provided"
        val phone = intent.getStringExtra("phone") ?: "No Phone Provided"
        val country = intent.getStringExtra("country") ?: "No Country Provided"

        val date = intent.getStringExtra("date") ?: ""
        val emotion = intent.getStringExtra("emotion") ?: ""
        val topic = intent.getStringExtra("topic") ?: ""

        // Safely assigning texts to your XML Views
        binding.nameProfileH.text = name
        binding.phoneProfileH.text = phone
        binding.countryProfileH.text = country
    }
}

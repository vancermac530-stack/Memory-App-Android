package com.example.menufragments3

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.menufragments3.databinding.ActivityUserListBinding
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.FileNotFoundException
import java.io.IOException
import kotlin.toString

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
        val idNum  = intent.getStringExtra("id") ?: "No id Provided"

        val date = intent.getStringExtra("date") ?: ""
        val emotion = intent.getStringExtra("emotion") ?: ""
        val topic = intent.getStringExtra("topic") ?: ""

        // Safely assigning texts to your XML Views
        binding.nameProfileH.text = name
        binding.phoneProfileH.text = phone
        binding.countryProfileH.text = country



        // ##############################################

        // Find the button inside the activity layout
        val delButton: Button = findViewById(R.id.deleteButton)

        val message = "ID to delete: $idNum"
        // Handle the button click here
        delButton.setOnClickListener {
            // Your custom action when the activity button is pressed
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()


            // #########  Adding to the record WebServer #####################################

            val client = OkHttpClient()
            val mediaType = "application/json; charset=utf-8".toMediaType()

// 1. Build the JSON Object securely
            val jsonObject = JSONObject().apply {
                put("id", idNum)
            }
            val body = jsonObject.toString().toRequestBody(mediaType)

// 2. Build the request pointing to your local PHP script
            val request = Request.Builder()
                .url("http://192.168.12.216/delete.php")
                .post(body)
                .build()

// 3. Execute the network call asynchronously
            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    e.printStackTrace()
                    // Optional: Show a failure toast on the UI thread if needed
                }

                override fun onResponse(call: Call, response: Response) {
                    // Always close response bodies to prevent OkHttp memory leaks
                    response.use {
                        if (response.isSuccessful) {
                            // Use the hosting activity's UI thread context safely
                            runOnUiThread {
                                Toast.makeText(this@UserActivityH, "Record deleted", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            })
            // ###############################################################################

            // #######  Deleting the Item in the file  ####################
            //readUserNoteFile(name.toString())
            // #############################################################

            finish()
        }


    //}

    /*private fun readUserNoteFile(subject: String) {
        val fileName = "user_note2.txt"

        val content = try {
            // Open and read the internal storage file
            openFileInput(fileName).bufferedReader().use { it.readText() }

        } catch (e: FileNotFoundException) {
            // Return an empty JSON object layout structure if file doesn't exist yet
            "{\"Memory\":[]}"
        }
        catch (e: Exception) {
            e.printStackTrace()
            "{\"Memory\":[]}"
        }

        val rootJsonObject = JSONObject(content)

        // Get existing array or create a new one if missing
        val memoryArray = if (rootJsonObject.has("Memory") && !rootJsonObject.isNull("Memory")) {
            rootJsonObject.getJSONArray("Memory")
        } else {
            JSONArray().also { rootJsonObject.put("Memory", it) }
        }

        for (i in memoryArray.length() - 1 downTo 0) {
            val currentObject = memoryArray.getJSONObject(i)

            // 4. Check if the "subject" field matches "Subject"
            if (currentObject.optString("subject") == subject) {
                memoryArray.remove(i)
            }
        }

        // Write it back to the file
        try {
            openFileOutput(fileName, Context.MODE_PRIVATE).use { output ->
                output.write(rootJsonObject.toString().toByteArray())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }


    } */

        // ##############################################


    }
}

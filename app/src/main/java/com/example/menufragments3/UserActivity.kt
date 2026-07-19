package com.example.menufragments3

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.savedstate.SavedState
import com.example.menufragments3.databinding.ActivityUserBinding
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.io.FileNotFoundException
import android.content.Context
import android.util.Log.e
import androidx.core.content.ContentProviderCompat.requireContext

class UserActivity : AppCompatActivity() {

    private lateinit var binding : ActivityUserBinding

    override fun onCreate(saveInstanceState: Bundle?) {
        super.onCreate(saveInstanceState)
        binding = ActivityUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val name = intent.getStringExtra("name")
        val phone = intent.getStringExtra("phone")
        val country = intent.getStringExtra("country")

        // extra from the first
        val date = intent.getStringExtra("date")
        val emotion = intent.getStringExtra("emotion")
       // need to implement topic possibly a queue
         val topic = intent.getStringExtra("topic")

        binding.nameProfile.text = name // subject
        binding.phoneProfile.text = phone
        binding.countryProfile.text = country




        // Find the button inside the activity layout
        val postButton: Button = findViewById(R.id.postButton1)

        val message = "Name: $name Topic: $topic Phone: $phone Emotion: $emotion\nCountry: $country"
        // Handle the button click here
        postButton.setOnClickListener {
            // Your custom action when the activity button is pressed
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()


            // #########  Adding to the record WebServer #####################################

            val client = OkHttpClient()
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val jsonObject = JSONObject().apply {
                put("topic", topic) // topic
                put("subject", name) // subject
                put("note", phone) // note
                put("xtra", country) // xtra
                put("emotion", emotion) // emotion
            }
            val body = jsonObject.toString().toRequestBody(mediaType)
            val request = Request.Builder()
                .url("http://192.168.12.216/post.php")
                .post(body)
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    e.printStackTrace()
                }
                override fun onResponse(call: Call, response: Response) {
                    if (response.isSuccessful) {
                        runOnUiThread {
                        Toast.makeText(this@UserActivity, "Record update", Toast.LENGTH_SHORT).show()

                        }
                        // Thread Fix: Fragments use activity?.runOnUiThread instead of runOnUiThread
                       // activity?.runOnUiThread {
                       //     textView.text = response.body?.string().orEmpty()
                       // }
                    }
                }
            })

            // ###############################################################################

            // #######  Deleting the Item in the file  ####################
            readUserNoteFile(name.toString())
            // #############################################################

            finish()
        }


    }

    private fun readUserNoteFile(subject: String) {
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


    }



}




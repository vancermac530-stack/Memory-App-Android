package com.example.menufragments3

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.util.Locale
import android.speech.SpeechRecognizer
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.FileNotFoundException
import java.time.LocalDate

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [add.newInstance] factory method to
 * create an instance of this fragment.
 */
class add : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private val RQ_SPEECH_REC = 102
    private lateinit var textNote: EditText
    private lateinit var textXtra: EditText
    private lateinit var spinner2: Spinner

    private var activeEditText: EditText? = null
    private var selectedText2 = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add, container, false)
    }


    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment add.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            add().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Find views using the 'view' parameter passed into this lifecycle method
        val textTopic = view.findViewById<EditText>(R.id.editTopic)
        val textSubject = view.findViewById<EditText>(R.id.editSubject)
        textNote = view.findViewById(R.id.editNote)
        textXtra = view.findViewById(R.id.editXtra)
        val textEmotion = view.findViewById<EditText>(R.id.editEmotion)
        val postButton = view.findViewById<Button>(R.id.postMemory)
        val textView = view.findViewById<TextView>(R.id.textView)
        val spinner = view.findViewById<Spinner>(R.id.spinner)
        val imageButton1 = view.findViewById<ImageButton>(R.id.imageButtonNote)
        val imageButton2 = view.findViewById<ImageButton>(R.id.imageButtonXtra)
        spinner2 = view.findViewById(R.id.spinner2)
        val postFileButton = view.findViewById<Button>(R.id.postFileButton)

        val spinnerData = listOf(
            SpinnerItem(R.drawable.happy, "Happy"),
            SpinnerItem(R.drawable.sad, "Sad"),
            SpinnerItem(R.drawable.ok, "Ok"),
            SpinnerItem(R.drawable.mad, "mad")
        )

        // Context Fix: Pass requireContext() to the adapter instead of 'this'
        val customAdapter = CustomSpinnerAdapter(requireContext(), spinnerData)
        spinner2.adapter = customAdapter
        spinner2.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val plus1 = 1 + position
                textEmotion.setText(plus1.toString())
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val categories = arrayOf(
            "Appointments", "Bet", "Bible", "Boo", "Books", "Coupons", "Custom", "Divorce", "Events",
            "Food Tracker", "Gym", "Ideas", "Kids", "Kids2", "Memories", "People",
            "Places", "Recipe", "Remember me", "Remember area", "Restaurants", "Sports", "Work"
        )

        // Context Fix: Pass requireContext() to the ArrayAdapter
        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            categories
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = spinnerAdapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedText2 = parent?.getItemAtPosition(position).toString()
                textTopic.setText(selectedText2)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {
                textTopic.setText("Please select an option")
            }
        }

        imageButton1.setOnClickListener {
            activeEditText = textNote
            checkAudioPermissionAndStart()
        }

        imageButton2.setOnClickListener {
            activeEditText = textXtra
            checkAudioPermissionAndStart()
        }

        postButton.setOnClickListener {
            val client = OkHttpClient()
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val jsonObject = JSONObject().apply {
                put("topic", selectedText2)
                put("subject", textSubject.text.toString())
                put("note", textNote.text.toString())
                put("xtra", textXtra.text.toString())
                put("emotion", textEmotion.text.toString())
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
                        // Thread Fix: Fragments use activity?.runOnUiThread instead of runOnUiThread
                        activity?.runOnUiThread {
                            textView.text = response.body?.string().orEmpty()
                        }
                    }
                }
            })
        }

        postFileButton.setOnClickListener{

            val client = OkHttpClient()

            val fileName = "user_note2.txt"

            val savedData = readTextFile(fileName)


                // 1. Context Fix: Use requireContext() to open internal files for reading
                val content = try {
                    requireContext().openFileInput(fileName).bufferedReader().use { it.readText() }
                } catch (fileNotFound: java.io.FileNotFoundException) {
                    "{}" // Fallback if file hasn't been created yet
                }

              /*  val rootJsonObject = JSONObject(content)

                // Get existing array or create a new one if missing
                val dataArray =
                    if (rootJsonObject.has("Memory") && !rootJsonObject.isNull("Memory")) {
                        rootJsonObject.getJSONArray("Memory")
                    } else {
                        JSONArray().also { rootJsonObject.put("Memory", it) }
                    }


                val mediaType = "application/json; charset=utf-8".toMediaType()


                for (i in 0 until dataArray.length()) {
                    val obj = dataArray.getJSONObject(i)


                    val jsonObject = JSONObject().apply {
                        put("topic", obj.getString("topic"))
                        put("subject", obj.getString("subject"))
                        put("note", obj.getString("note"))
                        put("xtra", obj.getString("xtra"))
                        put("emotion", obj.getString("emotion"))
                        put("date", LocalDate.now().toString())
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
                                // Thread Fix: Fragments use activity?.runOnUiThread instead of runOnUiThread
                                activity?.runOnUiThread {
                                    textView.text = response.body?.string().orEmpty()
                                }
                            }
                        }
                    })
                } // end of for loop */

            val rootJsonObject = JSONObject(content)

            val dataArray = if (rootJsonObject.has("Memory") && !rootJsonObject.isNull("Memory")) {
                rootJsonObject.getJSONArray("Memory")
            } else {
                JSONArray().also { rootJsonObject.put("Memory", it) }
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()

          /*  for (i in 0 until dataArray.length()) {
                val obj = dataArray.getJSONObject(i)

                // Using optString protects your loop from crashing midway if a key is missing
                val jsonObject = JSONObject().apply {
                    put("topic", obj.optString("topic", ""))
                    put("subject", obj.optString("subject", ""))
                    put("note", obj.optString("note", ""))
                    put("xtra", obj.optString("xtra", ""))
                    put("emotion", obj.optString("emotion", ""))
                    put("date", LocalDate.now().toString())
                }

                val body = jsonObject.toString().toRequestBody(mediaType)
                val request = Request.Builder()
                    .url("http://192.168.12.216/post.php")
                    .post(body)
                    .build()

                client.newCall(request).enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        Log.e("MyTag Network", "Failed to upload item index $i", e)
                    }

                    override fun onResponse(call: Call, response: Response) {
                        // 1. ALWAYS extract the body text immediately on the background thread!
                        val responseString = try {
                            response.use { it.body?.string().orEmpty() }
                        } catch (e: IOException) {
                            ""
                        }

                        if (response.isSuccessful) {
                            activity?.runOnUiThread {
                                // 2. APPEND the text instead of resetting it so you can see every upload success
                                textView.append("\nUploaded item $i: $responseString")
                            }
                        }
                    }
                })


            } // end of for loop */

            // Wrap your loop inside the lifecyclescope
            viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {

                for (i in 0 until dataArray.length()) {
                    val obj = dataArray.getJSONObject(i)

                    val jsonObject = JSONObject().apply {
                        put("topic", obj.optString("topic", ""))
                        put("subject", obj.optString("subject", ""))
                        put("note", obj.optString("note", ""))
                        put("xtra", obj.optString("xtra", ""))
                        put("emotion", obj.optString("emotion", ""))
                        put("date", LocalDate.now().toString())
                    }

                    val body = jsonObject.toString().toRequestBody(mediaType)
                    val request = Request.Builder()
                        .url("http://192.168.12.216/post.php")
                        .post(body)
                        .build()

                    try {
                        // 1. Use synchronous .execute() instead of .enqueue()
                        val response = client.newCall(request).execute()
                        val responseString = response.use { it.body?.string().orEmpty() }

                        if (response.isSuccessful) {
                            // 2. Switch back to the Main UI thread to update your TextView safely
                            withContext(Dispatchers.Main) {
                                textView.append("\nUploaded item $i: $responseString")
                            }
                        } else {
                            Log.e("MyTag Network", "Server error for index $i: ${response.code}")
                        }
                    } catch (e: IOException) {
                        Log.e("MyTag Network", "Failed to upload item index $i", e)
                    }

                    // 3. Pause the loop here before moving to the next array item (e.g., 1.5 seconds)
                    delay(1500)
                }
            } // end of coroutine launch


            //Clear the Textfile after read
            //clearTextFile("user_note1.txt")
            // ############################################
            // Put this directly inside your button.setOnClickListener { ... } block:
            // ##################################################


            // 2. Use your exact snippet to embed a fresh, empty array
           /* JSONArray().also { rootJsonObject.put("Memory", it) }

            // 3. Convert the clean JSON skeleton structure into text strings
            val emptyJsonString = rootJsonObject.toString()

            // 4. Overwrite the text file completely in PRIVATE mode
            context?.openFileOutput(fileName, Context.MODE_PRIVATE).use { outputStream ->
                outputStream?.write(emptyJsonString.toByteArray())
            } */
            // ##################################################


        }

    }

    private fun readTextFile(fileName: String): String {
        try {
            val fileInput = context?.openFileInput(fileName) ?: return ""
            val fileContent = fileInput.bufferedReader().use { it.readText() }

            // 🔥 CRITICAL SAFETY CHECK: If the file is completely empty, stop here safely!
            if (fileContent.trim().isEmpty()) {
                Log.d("MyTag File", "File is empty. Skipping parse.")
                return ""
            }

            return fileContent
        } catch (e: FileNotFoundException) {
            Log.w("MyTag File", "File not found yet, which is fine for first run.")
            return ""
        } catch (e: Exception) {
            Log.e("MyTag File Error", "Error reading file", e)
            return ""
        }
    }


    private fun clearTextFile(fileName: String) {
        try {
            // Opening the file in MODE_PRIVATE without writing data wipes it completely
            context?.openFileOutput(fileName, Context.MODE_PRIVATE).use { outputStream ->
                outputStream?.write("".toByteArray())
            }
            Log.d("MyTag File", "$fileName cleared successfully.")
        } catch (e: Exception) {
            Log.e("MyTag File Error", "Failed to clear file: $fileName", e)
        }
    }
    private fun askSpeechInput() {
        // Context Fix: Pass requireContext() to check speech availability
        if (!SpeechRecognizer.isRecognitionAvailable(requireContext())) {
            Toast.makeText(requireContext(), "Speech recognition is not available", Toast.LENGTH_SHORT).show()
        } else {
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Say something for notes!")
            }
            startActivityForResult(i, RQ_SPEECH_REC)
        }
    }

    private fun checkAudioPermissionAndStart() {
        // Context Fix: Pass requireContext() to check permissions
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            // Permission Request Fix: Use requestPermissions directly inside Fragments instead of ActivityCompat
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), RQ_SPEECH_REC)
        } else {
            askSpeechInput()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == RQ_SPEECH_REC) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                askSpeechInput()
            } else {
                Toast.makeText(requireContext(), "Microphone permission is required for voice notes", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RQ_SPEECH_REC && resultCode == Activity.RESULT_OK) {
            val result = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!result.isNullOrEmpty()) {
                val spokenText = result[0]
                activeEditText?.setText(spokenText)
            }
        }
    }


    private fun safeClearJsonFile(fileName: String) {
        try {
            // Define a safe fallback JSON format instead of a blank "" string
            val defaultJson = "{\"Memory\":[]}"

            context?.openFileOutput(fileName, Context.MODE_PRIVATE).use { outputStream ->
                outputStream?.write(defaultJson.toByteArray())
            }
            Log.d("MyTag File", "$fileName safely reset with default structure.")
        } catch (e: Exception) {
            Log.e("MyTag File Error", "Failed to clear file safely: $fileName", e)
        }
    }




}
package com.example.menufragments3

import android.content.Context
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
import org.json.JSONObject
import java.io.IOException
import java.util.Locale
import android.speech.SpeechRecognizer
import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.util.Log.e
import androidx.core.content.ContextCompat
import org.json.JSONArray
import java.io.FileNotFoundException
import java.time.LocalDate

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [addoff.newInstance] factory method to
 * create an instance of this fragment.
 */
class addoff : Fragment() {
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
        return inflater.inflate(R.layout.fragment_addoff, container, false)
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment addoff.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            addoff().apply {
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

        postButton.setOnClickListener {  // load the file to send as a post of the records

            try {
                val fileName = "user_note2.txt"

                //val savedData = readTextFile(fileName)

                //if (savedData.isNotEmpty()) {
                    // 1. Context Fix: Use requireContext() to open internal files for reading
                    val content = try {
                        requireContext().openFileInput(fileName).bufferedReader()
                            .use { it.readText() }
                    } catch (fileNotFound: java.io.FileNotFoundException) {
                        "{}" // Fallback if file hasn't been created yet
                    }

                    val rootJsonObject = JSONObject(content)

                    // Get existing array or create a new one if missing
                    val dataArray =
                        if (rootJsonObject.has("Memory") && !rootJsonObject.isNull("Memory")) {
                            rootJsonObject.getJSONArray("Memory")
                        } else {
                            JSONArray().also { rootJsonObject.put("Memory", it) }
                        }

                    // Append new data object
                    dataArray.put(
                        JSONObject().apply {
                            put("topic", selectedText2)
                            put("subject", textSubject.text.toString())
                            put("note", textNote.text.toString())
                            put("xtra", textXtra.text.toString())
                            put("emotion", textEmotion.text.toString())
                            put("date", LocalDate.now().toString())
                        }
                    )

                    // 2. Context Fix: Use requireContext() to open files for writing
                    requireContext().openFileOutput(fileName, Context.MODE_PRIVATE).use { output ->
                        output.write(rootJsonObject.toString().toByteArray())
                    }

                    // 3. Context Fix: Replace 'this' with requireContext() for the notification popup
                    Toast.makeText(requireContext(), "Updated $fileName", Toast.LENGTH_SHORT).show()

                    // Clear input layout fields safely
                    //addTopic.setText("")
                    textSubject.setText("")
                    textNote.setText("")
                    textXtra.setText("")
                    textEmotion.setText("")

                    textView.text = rootJsonObject.toString()
            } catch (e: Exception) {
                e.printStackTrace()
                // If loadText is a TextView, make sure it is accessible globally or bound locally
                textView.text = "Error updating file"
            }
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






}
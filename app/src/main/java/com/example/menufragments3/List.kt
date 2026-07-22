package com.example.menufragments3

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.menufragments3.databinding.ActivityMainBinding
import org.json.JSONArray
import org.json.JSONObject

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [List.newInstance] factory method to
 * create an instance of this fragment.
 */
class List : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null


    //####################
    private lateinit var adapter: MyAdapter
    private lateinit var recyclerView: RecyclerView
    //private lateinit var newsArrayList: ArrayList<News>
    private lateinit var memoryArrayList: ArrayList<Memory>

    lateinit var imageId: Array<Int>
    lateinit var subject: Array<String>
    lateinit var news: Array<String>

    lateinit var topic: Array<String>

    lateinit var idRec: Array<String>


    private lateinit var binding : ActivityMainBinding

    lateinit var date: Array<String>
    lateinit var note: Array<String>
    lateinit var xtra: Array<String>
    lateinit var emotion: Array<String>

    private lateinit var userArrayList: ArrayList<User>


    //###################

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_list, container, false)
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment List.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            List().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onResume() {
        super.onResume()
        // This runs automatically whenever the user backs out of UserActivity
        // and returns to this fragment frame.
        readTextFileJSON()

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)

        //dataInitialize()
        readTextFileJSON()

        val layoutManager = LinearLayoutManager(context)
        recyclerView = view.findViewById(R.id.recycler_view)
        recyclerView.layoutManager = layoutManager
        recyclerView.setHasFixedSize(true)

        // Updated RecyclerView with a click on record
        adapter = MyAdapter(memoryArrayList)
        recyclerView.adapter = adapter

        adapter.setOnclickListner(object : MyAdapter.onItemClickListener {

            // 1. THIS RUNS WHEN THE WHOLE ITEM ROW IS CLICKED
            override fun onItemClick(position: Int) {
                Toast.makeText(requireContext(), "You clicked on item: $position", Toast.LENGTH_SHORT).show()

                val itemDate = subject[subject.size - position - 1] // topic
                val itemNote = note[note.size - position - 1] // note
                val itemXtra = xtra[note.size - position - 1] // xtra

                // Added to the Intent to send
                val itemDate2 = date[date.size - position - 1] // date
                val itemTopic = topic[topic.size - position - 1] // topic
                val itemEmotion = emotion[emotion.size - position - 1] // emotion
                val itemID = idRec[idRec.size - position - 1]  // id

                val i = Intent(requireContext(), UserActivity::class.java)
                i.putExtra("name", itemDate)
                i.putExtra("phone", itemNote)
                i.putExtra("country", itemXtra)

                // Added to the Intent to send
                i.putExtra("date", itemDate2)
                i.putExtra("emotion", itemEmotion)
                i.putExtra ("topic", itemTopic)

                startActivity(i)
            }

            // 2. THIS RUNS ONLY WHEN THE NEW BUTTON INSIDE THE ITEM IS CLICKED
           /* override fun onButtonClick(position: Int) {
                // Get the specific Memory object that was clicked
                val clickedMemory = memoryArrayList[position]

                // Example action: Show a toast message with the subject of the clicked item
                Toast.makeText(requireContext(), "Button clicked for: ${clickedMemory.subject}", Toast.LENGTH_SHORT).show()

                // TODO: Put the rest of your button click logic here!
                // (e.g., delete item, share item, edit item, etc.)
            } */
        })
    }


    // Old version
    /*override fun onViewCreated(view: View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)
        //dataInitialize()
        readTextFileJSON()
        val layoutManager = LinearLayoutManager(context)
        recyclerView = view.findViewById(R.id.recycler_view)
        recyclerView.layoutManager = layoutManager
        recyclerView.setHasFixedSize(true)


        // Updated RecyclerView with a click on record
        adapter = MyAdapter(memoryArrayList)
        recyclerView.adapter = adapter

        adapter.setOnclickListner(object : MyAdapter.onItemClickListener {
            override fun onItemClick(position: Int) {
                Toast.makeText(requireContext(), "You clicked on item: $position", Toast.LENGTH_SHORT).show()

                // Shows on the on clicked of the recyclerview
                val itemDate = subject[subject.size - position - 1] // topic
                val itemNote = note[note.size - position - 1] // note
                val itemXtra = xtra[note.size - position - 1] // xtra


                val i = Intent(requireContext(), UserActivity::class.java)

// 3. Put your extras safely (these should now turn green)
                i.putExtra("name", itemDate)
                i.putExtra("phone", itemNote)
                i.putExtra("country", itemXtra)

// 4. Start the activity directly from the fragment context
                startActivity(i)


            }
        })



    } */

    private fun readTextFileJSON(){
        memoryArrayList = arrayListOf<Memory>()

        try {
            val fileName = "user_note2.txt"

            // 1. Context Fix: Use requireContext() to open internal files for reading
            val content = try {
                requireContext().openFileInput(fileName).bufferedReader().use { it.readText() }
            } catch (fileNotFound: java.io.FileNotFoundException) {
                "{}" // Fallback if file hasn't been created yet
            }

            val rootJsonObject = JSONObject(content)

            // Get existing array or create a new one if missing
            val dataArray = if (rootJsonObject.has("Memory") && !rootJsonObject.isNull("Memory")) {
                rootJsonObject.getJSONArray("Memory")
            } else {
                JSONArray().also { rootJsonObject.put("Memory", it) }
            }

            val localImageId = arrayListOf<Int>()
            var tempSubject = emptyArray<String>()
            var tempNews = emptyArray<String>()

            var tempID = emptyArray<String>()

            var tempDate = emptyArray<String>()
            var tempNote = emptyArray<String>()
            var tempXtra = emptyArray<String>()
            var tempEmotion = emptyArray<String>()

            var tempTopic = emptyArray<String>()



            for (i in 0 until dataArray.length()) {
                val obj = dataArray.getJSONObject(i)

                // Load Picture Icon
                val topic = obj.getString("topic")

                val drawableId = when (topic) {
                    "Appointments" -> R.drawable.b
                    "Bible"        -> R.drawable.v
                    "Boo"          -> R.drawable.q
                    "Coupons"       -> R.drawable.w
                    "Custom"       -> R.drawable.c
                    "Divorce"      -> R.drawable.d
                    "Events"       -> R.drawable.e
                    "Food_Tracker" -> R.drawable.f
                    "Gym"          -> R.drawable.g
                    "Ideas"        -> R.drawable.h
                    "Kids"         -> R.drawable.p
                    "Kids2"        -> R.drawable.r
                    "Memories"     -> R.drawable.i
                    "People"       -> R.drawable.j
                    "Sports"       -> R.drawable.s
                    "Bet"          -> R.drawable.t
                    "Places"       -> R.drawable.k
                    "Recipe"       -> R.drawable.l
                    "Remember me"  -> R.drawable.m
                    "Android"      -> R.drawable.u
                    "Restaurant"  -> R.drawable.n
                    "Work"         -> R.drawable.o
                    else           -> R.drawable.c // Fallback default image
                }

                // Append the resource ID dynamically
                localImageId.add(drawableId)


                tempID = tempID + obj.optString("id", "no ID")

                tempSubject = tempSubject + obj.optString("subject", "No Subject")
                tempNews = tempNews + obj.optString("note", "No Note")

                tempDate = tempDate + obj.optString("date", "No Date")
                tempNote = tempNote + obj.optString("note", "No Note")
                tempXtra = tempXtra + obj.optString("xtra", "No Xtra")
                tempEmotion = tempEmotion+ obj.optString("emotion", "No Emotion")

                tempTopic = tempTopic + obj.optString("topic", "No Topic")
            }

            activity?.runOnUiThread {
                if (isAdded) {
                    subject = tempSubject
                    news = tempNews
                    //imageId = localImageId

                    idRec = tempID

                    date = tempDate
                    note = tempNote
                    xtra = tempXtra
                    emotion = tempEmotion

                    topic = tempTopic

                    imageId = localImageId.toTypedArray()

                    memoryArrayList.clear()

                    val finalLimit = minOf(imageId.size, subject.size)


                    val lastIndex = finalLimit - 1

                    //for (i in 0 until finalLimit) { // read from top to bottom which is the latest
                    for (i in lastIndex downTo 0) {  // read the latest entry at the top
                        //val memoryItem = Memory(imageId[i], "2026-05-30", subject[i], subject[i], note[i], xtra[i], emotion[i])
                        val memoryItem = Memory( idRec[i], imageId[i], date[i], topic[i], subject[i], note[i], xtra[i], emotion[i])
                        memoryArrayList.add(memoryItem)
                    }

                    Log.d("MyTag memoryArrayList after", memoryArrayList.toString())

                    // 🔥 CRITICAL FIX 1: Tell the adapter to refresh the screen with new data!
                    adapter.notifyDataSetChanged()

                }
            }


        } catch (e: Exception) {
            e.printStackTrace()
            // If loadText is a TextView, make sure it is accessible globally or bound locally
            //textView.text = "Error updating file"
            Toast.makeText(requireContext(), "Error reading file", Toast.LENGTH_SHORT).show()

        }
    }

    private fun dataInitialize() {
        memoryArrayList = arrayListOf<Memory>()
        imageId = arrayOf(
            R.drawable.a,
            R.drawable.b,
            R.drawable.c,
            R.drawable.d,
            R.drawable.e,
            R.drawable.f,
            R.drawable.g,
            R.drawable.h,
            R.drawable.i,
            R.drawable.j
        )

        subject = arrayOf(
            getString(R.string.head_1),
            getString(R.string.head_2),
            getString(R.string.head_3),
            getString(R.string.head_4),
            getString(R.string.head_5),
            getString(R.string.head_6),
            getString(R.string.head_7),
            getString(R.string.head_8),
            getString(R.string.head_9),
            getString(R.string.head_10)

        )

        news = arrayOf(
            getString(R.string.news_a),
            getString(R.string.news_b),
            getString(R.string.news_c),
            getString(R.string.news_d),
            getString(R.string.news_e),
            getString(R.string.news_f),
            getString(R.string.news_g),
            getString(R.string.news_h),
            getString(R.string.news_i),
            getString(R.string.news_j)

        )

        for (i in imageId.indices) {
            val memoryItem = Memory(idRec[i],imageId[i], "2026-05-30", topic[i], subject[i], note[i], xtra[i], emotion[i])
            memoryArrayList.add(memoryItem)
        }
    }

}
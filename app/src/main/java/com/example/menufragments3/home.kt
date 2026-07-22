package com.example.menufragments3

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SearchView
import android.widget.Toast
import androidx.compose.foundation.gestures.snapping.SnapPosition.Center.position
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.menufragments3.databinding.ActivityMainBinding

import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONObject
import java.io.IOException
import java.util.HashMap

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [home.newInstance] factory method to
 * create an instance of this fragment.
 */
class home : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    //####################
    private lateinit var adapter: MyAdapter
    private lateinit var recyclerView: RecyclerView
    //private lateinit var newsArrayList: ArrayList<News>
    private lateinit var memoryArrayList: ArrayList<Memory>

    lateinit var imageId: Array<Int>
    lateinit var subject: Array<String> // heading -> subject
    lateinit var news: Array<String>  // Note

    lateinit var topic: Array<String>  // topic

    lateinit var idRec: Array<String>

    // Search View
    private lateinit var searchView: SearchView
    private lateinit var searchList: ArrayList<Memory>

    private val searchHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private var searchRunnable: Runnable? = null


    private lateinit var binding : ActivityMainBinding
    lateinit var date: Array<String>
    lateinit var note: Array<String> // Note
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
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment home.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            home().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)

        //dataInitialize()
        //readTextFileJSON()
        dataInitializeJSON()

        val layoutManager = LinearLayoutManager(context)
        recyclerView = view.findViewById(R.id.recycler_view)
        recyclerView.layoutManager = layoutManager
        recyclerView.setHasFixedSize(true)

        // Adding Search View
        searchView = view.findViewById(R.id.search_view)
        searchList = arrayListOf<Memory>()


        // Adding Search View
        searchView = view.findViewById(R.id.search_view)
        searchList = arrayListOf<Memory>() // Fixed typo: capitalized 'O' in arrayListOf

// Listen for typing events in the SearchView
// 2nd try to improve search
// ################################################
// Inside your onViewCreated function:
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                searchView.clearFocus()
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                // Cancel the previous pending search task if the user is still actively typing
                searchRunnable?.let { searchHandler.removeCallbacks(it) }

                // Schedule a new search task 300ms from now
                searchRunnable = Runnable {
                    searchList.clear()
                    val searchText = newText?.lowercase()?.trim() ?: ""

                    if (searchText.isNotEmpty()) {
                        // Safeguard check: make sure the array isn't being modified by network threads
                        synchronized(memoryArrayList) {
                            for (item in memoryArrayList) {
                                if (item.subject.lowercase().contains(searchText) ||
                                    item.note.lowercase().contains(searchText) ||
                                    item.topic.lowercase().contains(searchText)) {
                                    searchList.add(item)
                                }
                            }
                        }
                        val filterAdapter = MyAdapter(searchList)
                        recyclerView.adapter = filterAdapter
                        setupAdapterClickListener(filterAdapter, searchList)
                    } else {
                        val originalAdapter = MyAdapter(memoryArrayList)
                        recyclerView.adapter = originalAdapter
                        setupAdapterClickListener(originalAdapter, memoryArrayList)
                    }
                }

                searchHandler.postDelayed(searchRunnable!!, 300)
                return true
            }
        })

// ################################################

// 1st try
// ################################################
      /*  searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                // Automatically close keyboard when pressing search button
                searchView.clearFocus()
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                searchList.clear()
                val searchText = newText?.lowercase() ?: ""

                if (searchText.isNotEmpty()) {
                    // Loop through all data to find matches
                    for (item in memoryArrayList) {
                        // Filters by Subject or Note. You can add item.topic too!
                        if (item.subject.lowercase().contains(searchText) ||
                            item.note.lowercase().contains(searchText)) {
                            searchList.add(item)
                        }
                    }

                    // Swap the adapter's data structure with the filtered list
                    val filterAdapter = MyAdapter(searchList)
                    recyclerView.adapter = filterAdapter

                    // Re-apply click listener logic for the filtered list items
                    setupAdapterClickListener(filterAdapter, searchList)
                } else {
                    // If search text is empty, reset back to the original full list
                    val originalAdapter = MyAdapter(memoryArrayList)
                    recyclerView.adapter = originalAdapter
                    setupAdapterClickListener(originalAdapter, memoryArrayList)
                }
                return true
            }
        }) */
// ###########################################################


        // Updated RecyclerView with a click on record
        adapter = MyAdapter(memoryArrayList)
        // Initial startup hook for your adapter click mapping
        recyclerView.adapter = adapter

        setupAdapterClickListener(adapter, memoryArrayList)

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

                val i = Intent(requireContext(), UserActivityH::class.java)
                i.putExtra("name", itemDate)
                i.putExtra("phone", itemNote)
                i.putExtra("country", itemXtra)

                // Added to the Intent to send
                i.putExtra("date", itemDate2)
                i.putExtra("emotion", itemEmotion)
                i.putExtra ("topic", itemTopic)

                i.putExtra("id", itemID)

                startActivity(i)
            }

            // 2. THIS RUNS ONLY WHEN THE NEW BUTTON INSIDE THE ITEM IS CLICKED
          /*  override fun onButtonClick(position: Int) {
                // Get the specific Memory object that was clicked
                val clickedMemory = memoryArrayList[position]

                // Example action: Show a toast message with the subject of the clicked item
                Toast.makeText(requireContext(), "Button clicked for: ${clickedMemory.subject}", Toast.LENGTH_SHORT).show()

                // TODO: Put the rest of your button click logic here!
                // (e.g., delete item, share item, edit item, etc.)
            } */
        })



    }


    /*override fun onViewCreated(view: View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)
        //dataInitialize()
        dataInitializeJSON()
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
                //if (position >= 0 && position < subject.size) {
                 //   val data = subject[position]
                    // Your intent logic here
                    val itemDate = subject[subject.size - position - 1] // topic
                    val itemNote = note[note.size - position - 1] // note
                    val itemXtra = xtra[xtra.size - position - 1] // xtra

                //}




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


    // Make sure your adapter variable is accessible globally in your class
// For example: private lateinit var myAdapter: MyAdapter

    private fun dataInitializeJSON() {
        memoryArrayList = arrayListOf<Memory>()

        val client = OkHttpClient()
        val url = "http://192.168.12.216/index8.php"
        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("MyTag Network", "Network request failed", e)
            }

            override fun onResponse(call: Call, response: Response) {
                if (!isAdded) return

                val bodyText = try {
                    response.use { it.body?.string().orEmpty() }
                } catch (e: IOException) {
                    Log.e("OkHttp", "read body failed", e)
                    ""
                }

                if (response.isSuccessful && bodyText.isNotEmpty()) {
                    try {
                        val jObj = JSONObject(bodyText)
                        val jsonArry = jObj.getJSONArray("Memory")


                        val localImageId = arrayListOf<Int>()

                        var tempID = emptyArray<String>()

                        var tempSubject = emptyArray<String>()
                        var tempNews = emptyArray<String>()

                        var tempDate = emptyArray<String>()
                        var tempNote = emptyArray<String>()
                        var tempXtra = emptyArray<String>()
                        var tempEmotion = emptyArray<String>()

                        var tempTopic = emptyArray<String>()

                        //val limit = minOf(jsonArry.length(), 10)
                        //for (i in 0 until limit) {
                        for (i in 0 until jsonArry.length()) {
                            //for (i in jsonArry.length()  downTo 0) {
                            val obj = jsonArry.getJSONObject(i)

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

                                idRec = tempID

                                subject = tempSubject
                                news = tempNews
                                //imageId = localImageId

                                date = tempDate
                                note = tempNote
                                xtra = tempXtra
                                emotion = tempEmotion

                                topic = tempTopic

                                imageId = localImageId.toTypedArray()

                                memoryArrayList.clear()

                                val finalLimit = minOf(imageId.size, subject.size)

                                val lastIndex = finalLimit - 1

                               // for (i in 0 until finalLimit) {  // reading from the start to end at bottom
                                    for (i in lastIndex downTo 0) { // would liike to read from latest on top
                                    //val memoryItem = Memory(imageId[i], "2026-05-30", subject[i], subject[i], note[i], xtra[i], emotion[i])
                                        val memoryItem = Memory(idRec[i], imageId[i], date[i], topic[i], subject[i], note[i], xtra[i], emotion[i])


                                        memoryArrayList.add(memoryItem)
                                }

                                Log.d("MyTag memoryArrayList after", memoryArrayList.toString())

                                // 🔥 CRITICAL FIX 1: Tell the adapter to refresh the screen with new data!
                                adapter.notifyDataSetChanged()

                            }
                        }
                    } catch (e: Exception) {
                        Log.e("MyTag JSON Error", "Failed to parse data safely", e)
                    }
                }
            }
        })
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
            val memory = Memory(idRec[i], imageId[i], "2026-05-30", topic[i], subject[i], note[i], xtra[i], emotion[i])
            memoryArrayList.add(memory)
        }
    }

    // Second Try with improvement
    // #######################################################
    private fun setupAdapterClickListener(targetAdapter: MyAdapter, currentList: ArrayList<Memory>) {
        targetAdapter.setOnclickListner(object : MyAdapter.onItemClickListener {
            override fun onItemClick(position: Int) {
                if (position >= 0 && position < currentList.size) {
                    // Read directly from the memory object instead of calculating array offsets
                    val clickedItem = currentList[position]

                    val i = Intent(requireContext(), UserActivityH::class.java).apply {
                        putExtra("name", clickedItem.subject)
                        putExtra("phone", clickedItem.note)
                        putExtra("country", clickedItem.xtra)
                        putExtra("date", clickedItem.date)
                        putExtra("emotion", clickedItem.emotion)
                        putExtra("topic", clickedItem.topic)
                        putExtra("id", clickedItem.idRec)
                    }
                    startActivity(i)
                }
            }
        })
    }
    // #######################################################

    // First Try
    //##################################
    /*private fun setupAdapterClickListener(targetAdapter: MyAdapter, currentList: ArrayList<Memory>) {
        targetAdapter.setOnclickListner(object : MyAdapter.onItemClickListener {
            override fun onItemClick(position: Int) {
                if (position >= 0 && position < currentList.size) {
                    // Grab data directly from the active list item object to avoid array index math bugs!
                    val clickedItem = currentList[position]

                    Toast.makeText(requireContext(), "You clicked on item: ${clickedItem.subject}", Toast.LENGTH_SHORT).show()

                    val i = Intent(requireContext(), UserActivity::class.java).apply {
                        putExtra("name", clickedItem.subject)
                        putExtra("phone", clickedItem.note)
                        putExtra("country", clickedItem.xtra)
                        putExtra("date", clickedItem.date)
                        putExtra("emotion", clickedItem.emotion)
                        putExtra("topic", clickedItem.topic)
                    }
                    startActivity(i)
                }
            }
        })
    } */
  //##############################################################



}
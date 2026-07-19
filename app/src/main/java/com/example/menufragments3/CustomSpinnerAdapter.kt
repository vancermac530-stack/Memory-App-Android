package com.example.menufragments3

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import kotlin.collections.List

class CustomSpinnerAdapter(
    private val context: Context,
    private val itemList: List<SpinnerItem>
) : BaseAdapter() {

    override fun getCount(): Int = itemList.size
    override fun getItem(position: Int): Any = itemList[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        return createViewFromResource(position, convertView, parent)
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup?): View {
        return createViewFromResource(position, convertView, parent)
    }

    private fun createViewFromResource(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.emotion_spinner_row, parent, false)

        val imageView = view.findViewById<ImageView>(R.id.image_view_emotion)
        val textView = view.findViewById<TextView>(R.id.text_view_name)

        val currentItem = itemList[position]

        imageView.setImageResource(currentItem.imageResId)
        textView.text = currentItem.title

        return view
    }
}

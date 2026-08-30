package com.example.fitnessapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class RecordsAdapter(
    private val onDeleteClick: (ActivityRecord) -> Unit
) : RecyclerView.Adapter<RecordsAdapter.ViewHolder>() {

    private var records = listOf<ActivityRecord>()

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvDetails: TextView = view.findViewById(R.id.tvDetails)
        val tvCalories: TextView = view.findViewById(R.id.tvCalories)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val btnDelete: Button = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_record, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val record = records[position]

        holder.tvTitle.text = record.title
        holder.tvDetails.text = record.details
        holder.tvCalories.text = "Calories: ${record.calories} kcal"
        holder.tvDate.text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            .format(SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .parse(record.recordedAt)!!)

        holder.btnDelete.setOnClickListener {
            onDeleteClick(record)
        }
    }

    override fun getItemCount() = records.size

    fun submitList(newList: List<ActivityRecord>) {
        records = newList
        notifyDataSetChanged()
    }
}
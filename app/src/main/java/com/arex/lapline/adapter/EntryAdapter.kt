package com.arex.lapline.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.arex.lapline.databinding.ItemEntryBinding
import com.arex.lapline.model.Entry

private val TYPE_COLORS = mapOf(
    "Running" to "#C6FF3D",
    "Walking" to "#8FD11A",
    "Cycling" to "#4FA8FF",
    "Strength" to "#FF5A36",
    "Yoga" to "#C98BFF",
    "Swimming" to "#3DDCFF",
    "Sports" to "#FFCC4D",
    "Other" to "#8B9199"
)

class EntryAdapter(
    private val onDelete: (Entry) -> Unit
) : RecyclerView.Adapter<EntryAdapter.EntryViewHolder>() {

    private val items = mutableListOf<Entry>()

    fun submitList(newItems: List<Entry>) {
        val diff = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = items.size
            override fun getNewListSize() = newItems.size
            override fun areItemsTheSame(oldPos: Int, newPos: Int) =
                items[oldPos].id == newItems[newPos].id
            override fun areContentsTheSame(oldPos: Int, newPos: Int) =
                items[oldPos] == newItems[newPos]
        })
        items.clear()
        items.addAll(newItems)
        diff.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntryViewHolder {
        val binding = ItemEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EntryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EntryViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class EntryViewHolder(private val binding: ItemEntryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: Entry) {
            binding.entryName.text = entry.type
            val stepsPart = if (entry.steps > 0) " · ${entry.steps} steps" else ""
            binding.entryMeta.text = "${entry.duration}min · ${entry.calories}kcal$stepsPart"
            val color = TYPE_COLORS[entry.type] ?: TYPE_COLORS["Other"]!!
            binding.entryDot.background.setTint(Color.parseColor(color))
            binding.entryDelete.setOnClickListener { onDelete(entry) }
        }
    }
}

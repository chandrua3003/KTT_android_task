package com.example.ktt_task.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.ktt_task.databinding.ItemLocationBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LocationItem(
    val id: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
)

class LocationAdapter(
    private val onClick: (LocationItem) -> Unit,
) : ListAdapter<LocationItem, LocationAdapter.LocationViewHolder>(DIFF) {

    private val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    inner class LocationViewHolder(val binding: ItemLocationBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: LocationItem) {
            binding.tvCoordinates.text = String.format(
                Locale.getDefault(), "%.5f, %.5f", item.latitude, item.longitude
            )
            binding.tvTime.text = formatter.format(Date(item.timestamp))
            binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LocationViewHolder {
        val binding = ItemLocationBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LocationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LocationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<LocationItem>() {
            override fun areItemsTheSame(old: LocationItem, new: LocationItem) = old.id == new.id
            override fun areContentsTheSame(old: LocationItem, new: LocationItem) = old == new
        }
    }
}

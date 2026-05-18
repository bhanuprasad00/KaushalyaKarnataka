package com.example.kaushalyakarnataka.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.kaushalyakarnataka.databinding.ItemWorkerBinding
import com.example.kaushalyakarnataka.model.Worker

class WorkerAdapter(
    private val context: Context,
    private var workerList: List<Worker>,
    private val onItemClick: (Worker) -> Unit
) : RecyclerView.Adapter<WorkerAdapter.WorkerViewHolder>() {

    inner class WorkerViewHolder(val binding: ItemWorkerBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkerViewHolder {
        val binding = ItemWorkerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WorkerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WorkerViewHolder, position: Int) {
        val worker = workerList[position]
        holder.binding.apply {
            tvWorkerName.text = worker.name
            tvWorkerCategory.text = worker.category
            tvWorkerExperience.text = "${worker.experience} Experience"
            
            // Rating and Text will be updated if we fetch it, for now using placeholders
            tvRatingText.text = "4.5" 
            workerRating.rating = 4.5f

            Glide.with(context)
                .load(worker.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(ivWorkerImage)

            root.setOnClickListener { onItemClick(worker) }
        }
    }

    override fun getItemCount(): Int = workerList.size

    fun updateList(newList: List<Worker>) {
        workerList = newList
        notifyDataSetChanged()
    }
}


package com.example.kaushalyakarnataka.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.kaushalyakarnataka.databinding.ItemServiceBinding
import com.example.kaushalyakarnataka.model.Service

class ServiceAdapter(
    private var services: List<Service>,
    private val onEdit: (Service) -> Unit,
    private val onDelete: (Service) -> Unit
) : RecyclerView.Adapter<ServiceAdapter.ServiceViewHolder>() {

    inner class ServiceViewHolder(val binding: ItemServiceBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceViewHolder {
        val binding = ItemServiceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ServiceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
        val service = services[position]
        holder.binding.apply {
            tvServiceName.text = service.serviceName
            tvServicePrice.text = service.price
            tvServiceDesc.text = service.description
            
            if (service.workImageUrl.isNotEmpty()) {
                ivServiceWork.visibility = android.view.View.VISIBLE
                com.bumptech.glide.Glide.with(ivServiceWork.context)
                    .load(service.workImageUrl)
                    .into(ivServiceWork)
            } else {
                ivServiceWork.visibility = android.view.View.GONE
            }

            btnEdit.setOnClickListener { onEdit(service) }
            btnDelete.setOnClickListener { onDelete(service) }
        }
    }


    override fun getItemCount(): Int = services.size

    fun updateList(newList: List<Service>) {
        services = newList
        notifyDataSetChanged()
    }
}



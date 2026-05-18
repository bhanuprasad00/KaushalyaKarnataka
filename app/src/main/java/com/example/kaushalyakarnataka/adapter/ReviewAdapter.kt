package com.example.kaushalyakarnataka.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.kaushalyakarnataka.databinding.ItemReviewBinding
import com.example.kaushalyakarnataka.model.Review

class ReviewAdapter(private var reviews: List<Review>) : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {
    inner class ReviewViewHolder(val binding: ItemReviewBinding) : RecyclerView.ViewHolder(binding.root)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val binding = ItemReviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReviewViewHolder(binding)
    }
    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        val review = reviews[position]
        holder.binding.reviewRating.rating = review.rating
        holder.binding.tvReviewComment.text = review.comment
        holder.binding.tvReviewDate.text = review.date
    }
    override fun getItemCount(): Int = reviews.size
    fun updateList(newList: List<Review>) {
        reviews = newList
        notifyDataSetChanged()
    }
}

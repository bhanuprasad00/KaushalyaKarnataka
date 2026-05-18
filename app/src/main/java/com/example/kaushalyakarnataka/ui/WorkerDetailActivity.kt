package com.example.kaushalyakarnataka.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.RatingBar
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.kaushalyakarnataka.adapter.ReviewAdapter
import com.example.kaushalyakarnataka.adapter.ServiceAdapter
import com.example.kaushalyakarnataka.databinding.ActivityWorkerDetailBinding
import com.example.kaushalyakarnataka.model.Review
import com.example.kaushalyakarnataka.model.Service
import com.example.kaushalyakarnataka.viewmodel.WorkerViewModel

import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class WorkerDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWorkerDetailBinding
    private val viewModel: WorkerViewModel by viewModels()
    private var workerId: Int = -1
    private lateinit var serviceAdapter: ServiceAdapter
    private lateinit var reviewAdapter: ReviewAdapter
    // Portfolio adapter would go here if implemented, for now I'll use a simple placeholder logic or implement it

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWorkerDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        workerId = intent.getIntExtra("WORKER_ID", -1)
        if (workerId == -1) {
            finish()
            return
        }

        setupAdapters()
        loadWorkerData()
        setupDeleteButton()

        binding.btnAddReview.setOnClickListener { showReviewDialog() }
        binding.fabHireMe.setOnClickListener { simulateCall() }
        binding.detailToolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupDeleteButton() {
        val prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE)
        val role = prefs.getString("USER_ROLE", "")
        val userPhone = prefs.getString("USER_PHONE", "")

        lifecycleScope.launch {
            val worker = viewModel.getWorkerById(workerId)
            
            // Logic:
            // Admin can delete ANY worker.
            // Worker can only delete THEMSELVES.
            if (role == "ADMIN") {
                binding.btnDeleteWorker.visibility = android.view.View.VISIBLE
                binding.btnDeleteWorker.text = "Delete Worker Profile"
            } else if (role == "WORKER" && worker.phone == userPhone) {
                binding.btnDeleteWorker.visibility = android.view.View.VISIBLE
                binding.btnDeleteWorker.text = "Delete My Application"
            }

            binding.btnDeleteWorker.setOnClickListener {
                showDeleteConfirmationDialog(worker, role == "ADMIN")
            }
        }
    }

    private fun showDeleteConfirmationDialog(worker: com.example.kaushalyakarnataka.model.Worker, isAdmin: Boolean) {
        if (isAdmin) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Admin Deletion")
                .setMessage("Are you sure you want to delete this worker's application? This cannot be undone.")
                .setPositiveButton("Delete") { _, _ ->
                    viewModel.deleteWorker(worker)
                    Toast.makeText(this, "Worker application deleted.", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        } else {
            // Feedback Dialog for Applicant
            val container = android.widget.LinearLayout(this).apply {
                orientation = android.widget.LinearLayout.VERTICAL
                setPadding(64, 32, 64, 32)
            }

            val tvReason = android.widget.TextView(this).apply {
                text = "Why do you want to delete your account?"
                setPadding(0, 0, 0, 16)
            }

            val rgReasons = android.widget.RadioGroup(this)
            val reasons = listOf("Found a job elsewhere", "Not getting enough work", "Technical issues", "Other")
            reasons.forEach { reason ->
                val rb = android.widget.RadioButton(this).apply { text = reason }
                rgReasons.addView(rb)
            }

            val feedbackInput = EditText(this).apply {
                hint = "Additional feedback (Optional)"
                setPadding(16, 32, 16, 32)
            }

            container.addView(tvReason)
            container.addView(rgReasons)
            container.addView(feedbackInput)

            MaterialAlertDialogBuilder(this)
                .setTitle("Confirm Deletion")
                .setView(container)
                .setPositiveButton("Submit & Delete") { _, _ ->
                    viewModel.deleteWorker(worker)
                    Toast.makeText(this, "Your account and data have been removed.", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Keep Account", null)
                .show()
        }
    }


    private fun setupAdapters() {
        serviceAdapter = ServiceAdapter(
            emptyList(),
            onEdit = { service -> showEditServiceDialog(service) },
            onDelete = { service -> 
                MaterialAlertDialogBuilder(this)
                    .setTitle("Delete Service")
                    .setMessage("Are you sure you want to delete this service?")
                    .setPositiveButton("Delete") { _, _ -> viewModel.deleteService(service) }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )
        binding.rvServices.layoutManager = LinearLayoutManager(this)
        binding.rvServices.adapter = serviceAdapter

        reviewAdapter = ReviewAdapter(emptyList())
        binding.rvReviews.layoutManager = LinearLayoutManager(this)
        binding.rvReviews.adapter = reviewAdapter

        viewModel.getServices(workerId).observe(this) { serviceAdapter.updateList(it) }
        viewModel.getReviews(workerId).observe(this) { reviewAdapter.updateList(it) }
        viewModel.getAverageRating(workerId).observe(this) { rating ->
            binding.detailRatingBar.rating = rating ?: 0f
        }
    }

    private fun loadWorkerData() {
        lifecycleScope.launch {
            val worker = viewModel.getWorkerById(workerId)
            binding.collapsingToolbar.title = worker.name
            binding.tvDetailCategory.text = worker.category
            binding.tvDetailExperience.text = "Experience: ${worker.experience}"
            binding.tvDetailAddress.text = "📍 ${worker.address}"
            binding.tvDescription.text = worker.description

            Glide.with(this@WorkerDetailActivity)
                .load(worker.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(binding.ivDetailWorker)
        }
    }

    private fun showReviewDialog() {
        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(64, 32, 64, 32)
        }

        val ratingBar = RatingBar(this).apply {
            numStars = 5
            stepSize = 1f
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { gravity = android.view.Gravity.CENTER_HORIZONTAL }
        }

        val commentInput = EditText(this).apply {
            hint = "Share your experience..."
            setPadding(16, 32, 16, 32)
        }

        container.addView(ratingBar)
        container.addView(commentInput)

        MaterialAlertDialogBuilder(this)
            .setTitle("Rate & Review")
            .setView(container)
            .setPositiveButton("Submit") { _, _ ->
                val review = Review(
                    workerId = workerId,
                    rating = ratingBar.rating,
                    comment = commentInput.text.toString(),
                    date = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
                )
                viewModel.insertReview(review)
                Toast.makeText(this, "Review submitted!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditServiceDialog(service: Service) {
        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(64, 32, 64, 32)
        }

        val nameInput = EditText(this).apply {
            setText(service.serviceName)
            hint = "Service Name"
        }
        val priceInput = EditText(this).apply {
            setText(service.price.replace("₹", ""))
            hint = "Price"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        val descInput = EditText(this).apply {
            setText(service.description)
            hint = "Description"
        }

        container.addView(nameInput)
        container.addView(priceInput)
        container.addView(descInput)

        MaterialAlertDialogBuilder(this)
            .setTitle("Edit Service")
            .setView(container)
            .setPositiveButton("Save") { _, _ ->
                val updated = service.copy(
                    serviceName = nameInput.text.toString(),
                    price = "₹${priceInput.text}",
                    description = descInput.text.toString()
                )
                viewModel.updateService(updated)
                Toast.makeText(this, "Service updated!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun simulateCall() {

        lifecycleScope.launch {
            val worker = viewModel.getWorkerById(workerId)
            Toast.makeText(this@WorkerDetailActivity, "Calling ${worker.category}...", Toast.LENGTH_SHORT).show()
            
            // Actually opening the dialer as a "simulation" of calling
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = Uri.parse("tel:${worker.phone}")
            startActivity(intent)
        }
    }
}


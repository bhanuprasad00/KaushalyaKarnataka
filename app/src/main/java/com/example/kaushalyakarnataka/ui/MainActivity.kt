package com.example.kaushalyakarnataka.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kaushalyakarnataka.R
import com.example.kaushalyakarnataka.adapter.WorkerAdapter
import com.example.kaushalyakarnataka.databinding.ActivityMainBinding
import com.example.kaushalyakarnataka.viewmodel.WorkerViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: WorkerViewModel by viewModels()
    private lateinit var adapter: WorkerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearchView()
        setupBottomNavigation()
        setupCategoryChips()

        viewModel.allWorkers.observe(this) { workers ->
            adapter.updateList(workers)
        }


        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        adapter = WorkerAdapter(this, emptyList()) { worker ->
            val intent = Intent(this, WorkerDetailActivity::class.java)
            intent.putExtra("WORKER_ID", worker.id)
            startActivity(intent)
        }
        binding.rvWorkers.layoutManager = LinearLayoutManager(this)
        binding.rvWorkers.adapter = adapter
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.setSearchQuery(query ?: "")
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearchQuery(newText ?: "")
                return true
            }
        })
    }

    private fun setupCategoryChips() {
        binding.chipGroupCategories.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isEmpty()) {
                viewModel.setSearchQuery("")
                return@setOnCheckedStateChangeListener
            }
            
            val checkedId = checkedIds[0]
            val chip = group.findViewById<com.google.android.material.chip.Chip>(checkedId)
            
            chip?.let {
                val category = it.text.toString()
                if (category == "All") {
                    viewModel.setSearchQuery("")
                } else {
                    viewModel.setSearchQuery(category)
                }
            }
        }
    }

    private fun setupBottomNavigation() {

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    viewModel.setSearchQuery("")
                    true
                }
                R.id.nav_search -> {
                    binding.searchView.requestFocus()
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }

                else -> false
            }
        }
    }
}


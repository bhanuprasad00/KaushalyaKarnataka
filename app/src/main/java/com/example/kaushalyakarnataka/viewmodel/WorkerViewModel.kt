package com.example.kaushalyakarnataka.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.kaushalyakarnataka.model.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import androidx.lifecycle.asLiveData

class WorkerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WorkerRepository
    private val searchQuery = MutableStateFlow("")

    init {
        val workerDao = AppDatabase.getDatabase(application).workerDao()
        repository = WorkerRepository(workerDao)

        viewModelScope.launch {
            // Check if DB is empty to insert sample data
            try {
                val workers = repository.allWorkers.first()
                if (workers.isEmpty()) {
                    com.example.kaushalyakarnataka.utils.SampleData.insertSampleData(this@WorkerViewModel)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val allWorkers: LiveData<List<Worker>> = searchQuery.flatMapLatest { query ->
        if (query.isEmpty()) {
            repository.allWorkers
        } else {
            repository.searchWorkers(query)
        }
    }.asLiveData()

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun getWorkersByCategory(category: String): LiveData<List<Worker>> {
        return repository.getWorkersByCategory(category).asLiveData()
    }

    fun insertWorker(worker: Worker, onComplete: (Long) -> Unit) = viewModelScope.launch {
        val id = repository.insert(worker)
        onComplete(id)
    }

    suspend fun getWorkerByPhone(phone: String): Worker? {
        return repository.getWorkerByPhone(phone)
    }

    fun deleteWorker(worker: Worker) = viewModelScope.launch {

        repository.deleteWorker(worker)
    }


    fun insertService(service: Service) = viewModelScope.launch {
        repository.insertService(service)
    }

    fun updateService(service: Service) = viewModelScope.launch {
        repository.updateService(service)
    }

    fun getServices(workerId: Int): LiveData<List<Service>> {
        return repository.getServices(workerId).asLiveData()
    }

    fun deleteService(service: Service) = viewModelScope.launch {
        repository.deleteService(service)
    }

    fun insertReview(review: Review) = viewModelScope.launch {
        repository.insertReview(review)
    }

    fun getReviews(workerId: Int): LiveData<List<Review>> {
        return repository.getReviews(workerId).asLiveData()
    }

    fun getAverageRating(workerId: Int): LiveData<Float?> {
        return repository.getAverageRating(workerId).asLiveData()
    }

    fun insertPortfolioImage(image: PortfolioImage) = viewModelScope.launch {
        repository.insertPortfolioImage(image)
    }

    fun getPortfolio(workerId: Int): LiveData<List<PortfolioImage>> {
        return repository.getPortfolio(workerId).asLiveData()
    }

    suspend fun getWorkerById(workerId: Int): Worker {
        return repository.getWorkerById(workerId)
    }
}

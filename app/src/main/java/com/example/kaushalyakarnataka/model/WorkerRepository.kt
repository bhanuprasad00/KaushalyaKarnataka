package com.example.kaushalyakarnataka.model

import kotlinx.coroutines.flow.Flow

class WorkerRepository(private val workerDao: WorkerDao) {
    val allWorkers: Flow<List<Worker>> = workerDao.getAllWorkers()

    fun searchWorkers(query: String): Flow<List<Worker>> {
        return workerDao.searchWorkers(query)
    }

    fun getWorkersByCategory(category: String): Flow<List<Worker>> {
        return workerDao.getWorkersByCategory(category)
    }

    suspend fun insert(worker: Worker): Long {
        return workerDao.insertWorker(worker)
    }

    suspend fun getWorkerById(workerId: Int): Worker {
        return workerDao.getWorkerById(workerId)
    }

    suspend fun getWorkerByPhone(phone: String): Worker? {
        return workerDao.getWorkerByPhone(phone)
    }

    suspend fun deleteWorker(worker: Worker) {

        workerDao.deleteWorker(worker)
    }


    suspend fun insertService(service: Service) {
        workerDao.insertService(service)
    }

    suspend fun updateService(service: Service) {
        workerDao.updateService(service)
    }

    fun getServices(workerId: Int): Flow<List<Service>> {
        return workerDao.getServicesForWorker(workerId)
    }

    suspend fun deleteService(service: Service) {
        workerDao.deleteService(service)
    }

    suspend fun insertReview(review: Review) {
        workerDao.insertReview(review)
    }

    fun getReviews(workerId: Int): Flow<List<Review>> {
        return workerDao.getReviewsForWorker(workerId)
    }

    fun getAverageRating(workerId: Int): Flow<Float?> {
        return workerDao.getAverageRating(workerId)
    }

    suspend fun insertPortfolioImage(image: PortfolioImage) {
        workerDao.insertPortfolioImage(image)
    }

    fun getPortfolio(workerId: Int): Flow<List<PortfolioImage>> {
        return workerDao.getPortfolioForWorker(workerId)
    }
}


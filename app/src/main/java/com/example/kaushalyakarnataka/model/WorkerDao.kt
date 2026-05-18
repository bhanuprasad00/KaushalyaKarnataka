package com.example.kaushalyakarnataka.model

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkerDao {
    @Query("SELECT * FROM workers ORDER BY id DESC")
    fun getAllWorkers(): Flow<List<Worker>>

    @Query("SELECT * FROM workers WHERE name LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%'")
    fun searchWorkers(query: String): Flow<List<Worker>>

    @Query("SELECT * FROM workers WHERE category = :category")
    fun getWorkersByCategory(category: String): Flow<List<Worker>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorker(worker: Worker): Long

    @Query("SELECT * FROM workers WHERE id = :workerId")
    suspend fun getWorkerById(workerId: Int): Worker

    @Query("SELECT * FROM workers WHERE phone = :phone")
    suspend fun getWorkerByPhone(phone: String): Worker?


    @Delete
    suspend fun deleteWorker(worker: Worker)


    // Services
    @Insert
    suspend fun insertService(service: Service)

    @Update
    suspend fun updateService(service: Service)


    @Query("SELECT * FROM services WHERE workerId = :workerId")
    fun getServicesForWorker(workerId: Int): Flow<List<Service>>

    @Delete
    suspend fun deleteService(service: Service)

    // Reviews
    @Insert
    suspend fun insertReview(review: Review)

    @Query("SELECT * FROM reviews WHERE workerId = :workerId")
    fun getReviewsForWorker(workerId: Int): Flow<List<Review>>

    @Query("SELECT AVG(rating) FROM reviews WHERE workerId = :workerId")
    fun getAverageRating(workerId: Int): Flow<Float?>

    // Portfolio
    @Insert
    suspend fun insertPortfolioImage(image: PortfolioImage)

    @Query("SELECT * FROM portfolio_images WHERE workerId = :workerId")
    fun getPortfolioForWorker(workerId: Int): Flow<List<PortfolioImage>>
}


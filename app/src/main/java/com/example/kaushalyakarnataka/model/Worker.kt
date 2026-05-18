package com.example.kaushalyakarnataka.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "workers",
    indices = [androidx.room.Index(value = ["phone"], unique = true)]
)
data class Worker(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,
    val phone: String,
    val category: String, // Electrician, Plumber, Carpenter, etc.
    val experience: String,
    val address: String,
    val email: String = "",
    val password: String = "",
    val imageUrl: String = "",

    val description: String = "Professional service provider."
)

@Entity(
    tableName = "services",
    foreignKeys = [ForeignKey(
        entity = Worker::class,
        parentColumns = ["id"],
        childColumns = ["workerId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Service(
    @PrimaryKey(autoGenerate = true)
    val serviceId: Int = 0,
    val workerId: Int,
    val serviceName: String,
    val description: String,
    val price: String,
    val workImageUrl: String = ""
)

@Entity(
    tableName = "reviews",
    foreignKeys = [ForeignKey(
        entity = Worker::class,
        parentColumns = ["id"],
        childColumns = ["workerId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Review(
    @PrimaryKey(autoGenerate = true)
    val reviewId: Int = 0,
    val workerId: Int,
    val rating: Float,
    val comment: String,
    val date: String
)

@Entity(
    tableName = "portfolio_images",
    foreignKeys = [ForeignKey(
        entity = Worker::class,
        parentColumns = ["id"],
        childColumns = ["workerId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class PortfolioImage(
    @PrimaryKey(autoGenerate = true)
    val imageId: Int = 0,
    val workerId: Int,
    val imageUrl: String
)


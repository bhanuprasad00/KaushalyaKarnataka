package com.example.kaushalyakarnataka.utils

import com.example.kaushalyakarnataka.model.Service
import com.example.kaushalyakarnataka.model.Worker
import com.example.kaushalyakarnataka.viewmodel.WorkerViewModel

object SampleData {
    fun insertSampleData(viewModel: WorkerViewModel) {
        val workers = listOf(
            Worker(
                name = "Ravi Kumar",
                phone = "9876543210",
                category = "Electrician",
                experience = "10 Years",
                address = "Jayanagar, Bengaluru",
                description = "Expert in house wiring and appliance repair."
            ),
            Worker(
                name = "Manjunath S",
                phone = "9988776655",
                category = "Plumber",
                experience = "8 Years",
                address = "Indiranagar, Bengaluru",
                description = "Specialist in leakage fixing and pipe installation."
            ),
            Worker(
                name = "Suresh Raina",
                phone = "9123456789",
                category = "Carpenter",
                experience = "15 Years",
                address = "Malleshwaram, Bengaluru",
                description = "Custom furniture and wood repair expert."
            )
        )

        workers.forEach { worker ->
            viewModel.insertWorker(worker) { id ->
                viewModel.insertService(Service(
                    workerId = id.toInt(),
                    serviceName = "General Inspection",
                    description = "Full system checkup",
                    price = "₹200"
                ))
            }
        }
    }
}

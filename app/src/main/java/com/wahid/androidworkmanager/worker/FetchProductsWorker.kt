package com.wahid.androidworkmanager.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.wahid.androidworkmanager.data.ProductDatabase
import com.wahid.androidworkmanager.network.RetrofitClient

class FetchProductsWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val KEY_ERROR_MESSAGE = "error_message"
    }

    override suspend fun doWork(): Result {
        return try {
            val response = RetrofitClient.apiService.getProducts()

            val database = ProductDatabase.getInstance(applicationContext)
            database.productDao().deleteAll()
            database.productDao().insertAll(response.products)

            Result.success()
        } catch (e: Exception) {
            val outputData = workDataOf(
                KEY_ERROR_MESSAGE to (e.message ?: "Unknown error")
            )
            Result.failure(outputData)
        }
    }
}


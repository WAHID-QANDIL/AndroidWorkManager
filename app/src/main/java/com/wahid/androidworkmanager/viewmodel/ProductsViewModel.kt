package com.wahid.androidworkmanager.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.wahid.androidworkmanager.data.ProductDatabase
import com.wahid.androidworkmanager.model.Product
import com.wahid.androidworkmanager.network.RetrofitClient
import com.wahid.androidworkmanager.worker.FetchProductsWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.math.log

data class ProductsUiState(
    val workStatus: String = "Idle",
    val products: List<Product> = emptyList(),
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)

class ProductsViewModel(application: Application) : AndroidViewModel(application) {
    companion object{
        private const val TAG = "ProductsViewModel"
    }
//    private val workManager = WorkManager.getInstance(application)

    private val productDao = ProductDatabase.getInstance(application).productDao()

    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState: StateFlow<ProductsUiState> = _uiState.asStateFlow()

//    private var hasStarted = false

    init {
        runBlocking {
            fetchProducts(application)
        }
        viewModelScope.launch {
            productDao.getAllProducts().collect { products ->
                _uiState.value = _uiState.value.copy(products = products)
                Log.d(TAG, "ui state updated : get products frm local database")
            }
        }
    }

    private fun isOnline(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)
        return capabilities?.let {
            it.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    it.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    it.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        } ?: false
    }

    fun fetchProducts(context: Context) {
        Log.d(TAG, "fetchProducts: ")
        if (isOnline(context)){
            Log.d(TAG, "fetchProducts: online")
            viewModelScope.launch {
                Log.d(TAG, "Fetching from network: get products from the api")
                val response = RetrofitClient.apiService.getProducts()
                productDao.deleteAll()
                productDao.insertAll(response.products)
            }
        }
    }

//    fun fetchProducts() {
//        if (hasStarted) return
//        hasStarted = true
//
//        val constraints = Constraints.Builder()
//            .setRequiredNetworkType(NetworkType.CONNECTED)
//            .build()
//
//        val workRequest = OneTimeWorkRequestBuilder<FetchProductsWorker>()
//            .setConstraints(constraints)
//            .addTag("fetch_products")
//            .build()
//
//        workManager.enqueue(workRequest)
//
//        workManager.getWorkInfoByIdLiveData(workRequest.id).observeForever { workInfo ->
//            if (workInfo == null) return@observeForever
//
//            when (workInfo.state) {
//                WorkInfo.State.ENQUEUED -> {
//                    _uiState.value = _uiState.value.copy(
//                        workStatus = "Enqueued",
//                        isLoading = true
//                    )
//                }
//
//                WorkInfo.State.RUNNING -> {
//                    _uiState.value = _uiState.value.copy(
//                        workStatus = "Running...",
//                        isLoading = true
//                    )
//                }
//
//                WorkInfo.State.SUCCEEDED -> {
//                    _uiState.value = _uiState.value.copy(
//                        workStatus = "Succeeded",
//                        isLoading = false
//                    )
//                }
//
//                WorkInfo.State.FAILED -> {
//                    val errorMsg = workInfo.outputData.getString(
//                        FetchProductsWorker.KEY_ERROR_MESSAGE
//                    ) ?: "Unknown error"
//                    _uiState.value = _uiState.value.copy(
//                        workStatus = "Failed",
//                        errorMessage = errorMsg,
//                        isLoading = false
//                    )
//                }
//
//                WorkInfo.State.CANCELLED -> {
//                    _uiState.value = _uiState.value.copy(
//                        workStatus = "Cancelled",
//                        isLoading = false
//                    )
//                }
//
//                WorkInfo.State.BLOCKED -> {
//                    _uiState.value = _uiState.value.copy(
//                        workStatus = "Blocked",
//                        isLoading = true
//                    )
//                }
//            }
//        }
//    }
}


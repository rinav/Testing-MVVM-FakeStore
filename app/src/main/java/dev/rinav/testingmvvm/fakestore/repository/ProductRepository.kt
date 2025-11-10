package dev.rinav.testingmvvm.fakestore.repository

import dev.rinav.testingmvvm.fakestore.api.ProductsAPI
import dev.rinav.testingmvvm.fakestore.di.IoDispatcher
import dev.rinav.testingmvvm.fakestore.model.ProductListItem
import dev.rinav.testingmvvm.fakestore.utils.NetworkResult
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class ProductRepository(
    private val productsAPI: ProductsAPI,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    suspend fun getProducts(): NetworkResult<List<ProductListItem>> = withContext(ioDispatcher) {
        NetworkResult.Loading<Unit>()
        delay(5000)
        val response = productsAPI.getProducts()

        if (response.isSuccessful) {
            val responseBody = response.body()
            if (responseBody != null) {
                NetworkResult.Success(responseBody)
            } else {
                NetworkResult.Error("Something went wrong")
            }
        } else {
            val errorMessage: String = response
                .errorBody()?.string() ?: "Something went wrong"
            NetworkResult.Error(
                message = errorMessage,
                data = emptyList()
            )
        }
    }
}
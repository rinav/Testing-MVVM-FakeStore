package dev.rinav.testingmvvm.fakestore.repository

import dev.rinav.testingmvvm.fakestore.api.ProductsAPI
import dev.rinav.testingmvvm.fakestore.model.ProductListItem
import dev.rinav.testingmvvm.fakestore.utils.NetworkResult

class ProductRepository(
    private val productsAPI: ProductsAPI
) {
    suspend fun getProducts(): NetworkResult<List<ProductListItem>> {
        val response = productsAPI.getProducts()
        return if (response.isSuccessful) {
            val responseBody = response.body()
            if (responseBody != null) {
                NetworkResult.Success(responseBody)
            } else {
                NetworkResult.Error("Something went wrong")
            }
        } else {
            NetworkResult.Error("Something went wrong")
        }
    }
}
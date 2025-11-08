package dev.rinav.testingmvvm.fakestore.api

import dev.rinav.testingmvvm.fakestore.model.ProductListItem
import retrofit2.Response
import retrofit2.http.GET

interface ProductsAPI {

    @GET("/products")
    suspend fun getProducts() : Response<List<ProductListItem>>

}
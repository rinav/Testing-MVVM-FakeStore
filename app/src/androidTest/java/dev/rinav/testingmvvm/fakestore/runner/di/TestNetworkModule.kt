package dev.rinav.testingmvvm.fakestore.runner.di

import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import dev.rinav.testingmvvm.fakestore.api.ProductsAPI
import dev.rinav.testingmvvm.fakestore.di.NetworkModule
import mockwebserver3.MockWebServer
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [NetworkModule::class]
)
object TestNetworkModule {

    // provides a single MockWebServer instance
    @Provides
    @Singleton
    fun provideMockWebServer(): MockWebServer {
        return MockWebServer().apply {
            start() // Start it immediately
        }
    }

    @Provides
    @Singleton
    fun providesStoreApiService(
        mockWebServer: MockWebServer
    ): ProductsAPI {
        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        return retrofit.create(ProductsAPI::class.java)
    }

//    @Provides
//    @Singleton
//    fun provideProductRepository(
//        apiService: ProductsAPI,
//        @IoDispatcher ioDispatcher: CoroutineDispatcher
//    ): ProductRepository = ProductRepository(
//        productsAPI = apiService,
//        ioDispatcher = ioDispatcher
//    )
}
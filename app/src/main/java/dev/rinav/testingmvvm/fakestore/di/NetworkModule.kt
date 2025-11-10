package dev.rinav.testingmvvm.fakestore.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.rinav.testingmvvm.fakestore.BuildConfig
import dev.rinav.testingmvvm.fakestore.api.ProductsAPI
import dev.rinav.testingmvvm.fakestore.repository.ProductRepository
import kotlinx.coroutines.CoroutineDispatcher
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
        else HttpLoggingInterceptor.Level.NONE
    }

    private val client: OkHttpClient = OkHttpClient
        .Builder()
        .addInterceptor(interceptor = loggingInterceptor)
        .build()

    @Provides
    @Singleton
    fun providesStoreApiService(): ProductsAPI {
        val retrofit = Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl("https://fakestoreapi.com/")
            .client(client)
            .build()

        return retrofit.create(ProductsAPI::class.java)
    }

    @Provides
    @Singleton
    fun provideProductRepository(
        apiService: ProductsAPI,
        @IoDispatcher ioDispatcher: CoroutineDispatcher
    ): ProductRepository = ProductRepository(
        productsAPI = apiService,
        ioDispatcher = ioDispatcher
    )
}

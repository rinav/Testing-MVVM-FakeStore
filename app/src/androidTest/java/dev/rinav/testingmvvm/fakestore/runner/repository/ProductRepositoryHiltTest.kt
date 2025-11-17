package dev.rinav.testingmvvm.fakestore.runner.repository

import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import dev.rinav.testingmvvm.fakestore.api.ProductsAPI
import dev.rinav.testingmvvm.fakestore.repository.ProductRepository
import dev.rinav.testingmvvm.fakestore.runner.testutils.Helper
import dev.rinav.testingmvvm.fakestore.runner.testutils.MainCoroutineRule
import dev.rinav.testingmvvm.fakestore.storehome.StoreHomeViewModel_HiltModules
import dev.rinav.testingmvvm.fakestore.utils.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltAndroidTest
@UninstallModules(StoreHomeViewModel_HiltModules.BindsModule::class)
class ProductRepositoryHiltTest {

    @get:Rule
    val hiltAndroidRule = HiltAndroidRule(this)

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    lateinit var productsRepository: ProductRepository

    @Inject
    lateinit var mockWebServer: MockWebServer

    @Inject
    lateinit var productsAPI: ProductsAPI

    @Before
    fun setup() {
        hiltAndroidRule.inject()
        Dispatchers.setMain(mainCoroutineRule.testDispatcher)
        productsRepository = ProductRepository(
            productsAPI = productsAPI,
            ioDispatcher = mainCoroutineRule.testDispatcher
        )

    }

    @Test
    fun test_getProducts_when_success_expected_network_result_with_products() = runTest {
        val responseBody = Helper.readFileResource(fileName = "/mock_200_products.json")
        val mockResponse = MockResponse.Builder()
            .addHeader(name = "Content-Type", value = "application/json; charset=utf-8")
            .body(body = responseBody)
            .build()
        mockWebServer.enqueue(mockResponse)

        val result = productsRepository.getProducts()

        mockWebServer.takeRequest()
        advanceUntilIdle()
        Assert.assertTrue(result is NetworkResult.Success)
        Assert.assertEquals(2, (result as NetworkResult.Success).data?.size)
    }
}
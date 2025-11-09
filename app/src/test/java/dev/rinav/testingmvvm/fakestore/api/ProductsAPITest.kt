package dev.rinav.testingmvvm.fakestore.api

import android.util.Log
import dev.rinav.testingmvvm.fakestore.repository.ProductRepository
import dev.rinav.testingmvvm.fakestore.testutils.Helper
import dev.rinav.testingmvvm.fakestore.utils.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.Mockito.mockStatic
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@OptIn(ExperimentalCoroutinesApi::class)
class ProductsAPITest {
    private lateinit var logMock: MockedStatic<Log>
    lateinit var mockWebServer: MockWebServer
    lateinit var productsAPI: ProductsAPI
    val testDispatcher: TestDispatcher = StandardTestDispatcher()


    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockWebServer = MockWebServer()
        mockWebServer.start()

        // Mock the Log class
        logMock = mockStatic(Log::class.java)
        logMock
            .`when`<Boolean> { Log.isLoggable(Mockito.anyString(), Mockito.anyInt()) }
            .thenReturn(false)

        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        productsAPI = retrofit.create(ProductsAPI::class.java)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
        logMock.close() // Close the mock
        mockWebServer.close()
    }

    @Test
    fun test_getProducts_when_success_expected_empty_body() = runTest {
        val mockResponse = MockResponse.Builder()
            .addHeader("Content-Type", "application/json; charset=utf-8")
            .body("[]")
            .build()
        mockWebServer.enqueue(mockResponse)

        val response = productsAPI.getProducts()
        mockWebServer.takeRequest()

        Assert.assertEquals(true, response.isSuccessful)
        Assert.assertEquals(0, response.body()!!.size)
    }

    @Test
    fun test_getProducts_when_success_expected_products() = runTest {
        val responseBody = Helper.readFileResource(fileName = "/mock_200_products.json")
        val mockResponse = MockResponse.Builder()
            .addHeader(name = "Content-Type", value = "application/json; charset=utf-8")
            .body(body = responseBody)
            .build()
        mockWebServer.enqueue(response = mockResponse)

        val response = productsAPI.getProducts()
        mockWebServer.takeRequest()

        Assert.assertEquals(true, response.isSuccessful)
        Assert.assertEquals(2, response.body()?.size)
        Assert.assertEquals("Bag", response.body()?.get(0)?.title)
        Assert.assertEquals("laptop", response.body()?.get(1)?.title)
    }

    @Test
    fun test_getProducts_when_error_expected_error_message_from_body() = runTest {
        val mockResponse = MockResponse.Builder()
            .code(401)
            .body("Unauthorized")
            .build()
        mockWebServer.enqueue(response = mockResponse)

        val response = productsAPI.getProducts()
        mockWebServer.takeRequest()

        Assert.assertEquals(false, response.isSuccessful)
        Assert.assertEquals(401, response.code())
        Assert.assertEquals("Unauthorized", response.errorBody()?.string())
    }

    @Test
    fun test_getProducts_from_repository_when_success_expected_network_result_with_products() =
        runTest {
            val responseBody = Helper.readFileResource(fileName = "/mock_200_products.json")
            val mockResponse = MockResponse.Builder()
                .addHeader(name = "Content-Type", value = "application/json; charset=utf-8")
                .code(code = 200)
                .body(body = responseBody)
                .build()
            mockWebServer.enqueue(mockResponse)

            val repository = ProductRepository(
                productsAPI = productsAPI,
                ioDispatcher = testDispatcher
            )

            val result = repository.getProducts()
            mockWebServer.takeRequest()

            Assert.assertEquals(true, result is NetworkResult.Success)
            Assert.assertEquals(2, result.data?.size)
            Assert.assertEquals("Bag", result.data?.get(0)?.title)

        }

}
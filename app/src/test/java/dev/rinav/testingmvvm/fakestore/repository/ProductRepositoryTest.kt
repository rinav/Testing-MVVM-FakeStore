package dev.rinav.testingmvvm.fakestore.repository

import dev.rinav.testingmvvm.fakestore.api.ProductsAPI
import dev.rinav.testingmvvm.fakestore.model.ProductListItem
import dev.rinav.testingmvvm.fakestore.testutils.MainCoroutineRule
import dev.rinav.testingmvvm.fakestore.utils.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class ProductRepositoryTest {
    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    @Mock
    lateinit var productsAPI: ProductsAPI

    lateinit var productsRepository: ProductRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(mainCoroutineRule.testDispatcher)

        MockitoAnnotations.openMocks(this)
        productsRepository = ProductRepository(
            productsAPI = productsAPI,
            ioDispatcher = mainCoroutineRule.testDispatcher
        )
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun test_getProducts_when_success_with_empty_body_expected_network_result_products() = runTest {
        Mockito.`when`(productsAPI.getProducts())
            .thenReturn(Response.success(emptyList<ProductListItem>()))

        val result = productsRepository.getProducts()
        Assert.assertEquals(true, result is NetworkResult.Success)
        Assert.assertEquals(0, result.data!!.size)
    }

    @Test
    fun test_getProducts_when_success_expected_network_result_with_products() = runTest {
        val products = listOf(
            ProductListItem(
                id = 1,
                title = "Bag",
                description = "Super Bag",
                price = 5.0,
                image = "https://example.com/item/1",
                category = "personal",
            ),
            ProductListItem(
                id = 2,
                title = "laptop",
                description = "business laptop",
                price = 5.0,
                image = "https://example.com/item/2",
                category = "business",
            )
        )
        Mockito.`when`(productsAPI.getProducts())
            .thenReturn(Response.success(products))

        val result = productsRepository.getProducts()
        Assert.assertEquals(true, result is NetworkResult.Success)
        Assert.assertEquals(2, result.data!!.size)
        Assert.assertEquals(products, result.data)
    }

    @Test
    fun test_getProducts_when_body_isNull_expected_network_result_error() = runTest {
        Mockito
            .`when`(productsAPI.getProducts())
            .thenReturn(Response.success(null))

        val result = productsRepository.getProducts()
        Assert.assertEquals(true, result is NetworkResult.Error)
        Assert.assertEquals("Something went wrong", result.message)
    }

    @Test
    fun test_getProducts_when_error_expected_network_result_error_with_message() = runTest {
        Mockito.`when`(productsAPI.getProducts())
            .thenReturn(Response.error(401, "Unauthorized".toResponseBody()))

        val result = productsRepository.getProducts()
        Assert.assertEquals(true, result is NetworkResult.Error)
        Assert.assertEquals("Unauthorized", result.message)
    }
}
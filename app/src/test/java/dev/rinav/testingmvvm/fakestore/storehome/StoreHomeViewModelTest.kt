package dev.rinav.testingmvvm.fakestore.storehome

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import dev.rinav.testingmvvm.fakestore.model.ProductListItem
import dev.rinav.testingmvvm.fakestore.repository.ProductRepository
import dev.rinav.testingmvvm.fakestore.testutils.MainCoroutineRule
import dev.rinav.testingmvvm.fakestore.testutils.getOrAwaitValue
import dev.rinav.testingmvvm.fakestore.utils.NetworkResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class StoreHomeViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    @Mock
    lateinit var productRepository: ProductRepository

    lateinit var storeHomeViewModel: StoreHomeViewModel


    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        storeHomeViewModel = StoreHomeViewModel(productRepository)
    }

    @Test
    fun test_getProducts_when_success_expected_empty_product_list() = runTest {
        Mockito
            .`when`(productRepository.getProducts())
            .thenReturn(NetworkResult.Success(emptyList()))

        storeHomeViewModel.getProducts()
        advanceUntilIdle()

        val result = storeHomeViewModel.products.getOrAwaitValue()
        assertNotNull(result.data)
        assertEquals(0, result.data!!.size)
    }

    @Test
    fun test_getProducts_when_success_expected_product_list() = runTest {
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
        Mockito
            .`when`(productRepository.getProducts())
            .thenReturn(NetworkResult.Success(products))
        storeHomeViewModel.getProducts()
        advanceUntilIdle()

        val result = storeHomeViewModel.products.getOrAwaitValue()
        assertEquals(true, result is NetworkResult.Success)
        assertEquals(2, result.data!!.size)
        assertEquals(
            ProductListItem(
                id = 1,
                title = "Bag",
                description = "Super Bag",
                price = 5.0,
                image = "https://example.com/item/1",
                category = "personal",
            ),
            result.data[0]
        )
    }

    @Test
    fun test_getProducts_when_error_expected_correct_error_message() = runTest {
        Mockito
            .`when`(productRepository.getProducts())
            .thenReturn(
                NetworkResult.Error(
                    data = emptyList(),
                    message = "Something went wrong"
                )
            )

        storeHomeViewModel.getProducts()
        advanceUntilIdle()

        val result = storeHomeViewModel.products.getOrAwaitValue()
        assertEquals(true, result is NetworkResult.Error)
        assertEquals(result.message, "Something went wrong")
    }
}
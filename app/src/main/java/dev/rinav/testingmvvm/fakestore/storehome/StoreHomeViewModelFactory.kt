package dev.rinav.testingmvvm.fakestore.storehome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import dev.rinav.testingmvvm.fakestore.repository.ProductRepository

class StoreHomeViewModelFactory(
    private val productRepository: ProductRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return StoreHomeViewModel(productRepository) as T
    }
}
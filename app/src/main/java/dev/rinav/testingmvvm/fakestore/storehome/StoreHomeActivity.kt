package dev.rinav.testingmvvm.fakestore.storehome

import android.os.Bundle
import android.util.Log
import android.widget.ProgressBar
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import dev.rinav.testingmvvm.fakestore.R
import dev.rinav.testingmvvm.fakestore.adapter.ProductAdapter
import dev.rinav.testingmvvm.fakestore.utils.NetworkResult

@AndroidEntryPoint
class StoreHomeActivity : AppCompatActivity(R.layout.activity_store_home) {
    private val mainViewModel: StoreHomeViewModel by viewModels()

    lateinit var recyclerView: RecyclerView
    lateinit var loadingIndicator: ProgressBar
    lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadingIndicator = findViewById(R.id.loading_indicator)

        recyclerView = findViewById(R.id.rvProductList)
        recyclerView.layoutManager = GridLayoutManager(this, 2)

        mainViewModel.getProducts()

        mainViewModel.products.observe(this, Observer {
            when (it) {
                is NetworkResult.Loading -> {
                    Log.d("XXX", it.data.toString())
                    loadingIndicator.isVisible = true
                }

                is NetworkResult.Success -> {
                    Log.d("XXX", it.data.toString())
                    loadingIndicator.isVisible = false
                    adapter = ProductAdapter(it.data!!)
                    recyclerView.adapter = adapter
                }

                is NetworkResult.Error -> {
                    Log.e("XXX", it.message.toString())
                    loadingIndicator.isVisible = false
                }
            }
        })
    }
}
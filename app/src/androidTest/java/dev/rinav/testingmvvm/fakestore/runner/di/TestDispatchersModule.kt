package dev.rinav.testingmvvm.fakestore.runner.di

import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import dev.rinav.testingmvvm.fakestore.di.DefaultDispatcher
import dev.rinav.testingmvvm.fakestore.di.DispatchersModule
import dev.rinav.testingmvvm.fakestore.di.IoDispatcher
import dev.rinav.testingmvvm.fakestore.di.MainDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher

val testDispatcher = StandardTestDispatcher() // Define the single dispatcher

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [DispatchersModule::class] // Replaces the original dispatcher module
)
object TestDispatchersModule {
    // All dispatchers return the same TestDispatcher
    @Provides
    @DefaultDispatcher
    fun providesTestDefaultDispatcher(): CoroutineDispatcher = testDispatcher

    @IoDispatcher
    @Provides
    fun providesTestIoDispatcher(): CoroutineDispatcher = testDispatcher

    @MainDispatcher
    @Provides
    fun providesTestMainDispatcher(): CoroutineDispatcher = testDispatcher
}
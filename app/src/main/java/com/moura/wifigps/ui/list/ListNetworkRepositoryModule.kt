package com.moura.wifigps.ui.list

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ListNetworkRepositoryModule {
    @Binds
    abstract fun bindListNetworkRepository(
        adapter: ListNetworkRepositoryAdapter
    ): ListNetworkRepository
}

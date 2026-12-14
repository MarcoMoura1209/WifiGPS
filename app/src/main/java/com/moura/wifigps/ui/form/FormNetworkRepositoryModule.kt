package com.moura.wifigps.ui.form

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class FormNetworkRepositoryModule {
    @Binds
    abstract fun bindFormNetworkRepository(
        adapter: FormNetworkRepositoryAdapter
    ): FormNetworkRepository
}

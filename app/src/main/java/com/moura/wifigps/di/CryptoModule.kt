package com.moura.wifigps.di

import com.moura.wifigps.util.crypto.CryptoManager
import com.moura.wifigps.util.crypto.PasswordCipher
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CryptoModule {
    @Binds
    @Singleton
    abstract fun bindPasswordCipher(cryptoManager: CryptoManager): PasswordCipher
}

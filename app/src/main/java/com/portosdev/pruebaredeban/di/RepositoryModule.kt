package com.portosdev.pruebaredeban.di

import com.portosdev.pruebaredeban.data.repository.PaymentRepositoryImpl
import com.portosdev.pruebaredeban.domain.repository.PaymentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPaymentRepository(
        implementation: PaymentRepositoryImpl
    ): PaymentRepository
}

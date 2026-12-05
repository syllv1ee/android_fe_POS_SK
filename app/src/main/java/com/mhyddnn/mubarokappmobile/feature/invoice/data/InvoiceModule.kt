
package com.mhyddnn.mubarokappmobile.feature.invoice.data

import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class InvoiceModule {

    @Binds
    @Singleton
    abstract fun bindInvoiceRepository(
        impl: InvoiceRepositoryImpl,
    ): InvoiceRepository

    companion object {

        @Provides
        @Singleton
        fun provideInvoiceApi(
            retrofit: Retrofit,
        ): InvoiceApi =
            retrofit.create(InvoiceApi::class.java)
    }
}

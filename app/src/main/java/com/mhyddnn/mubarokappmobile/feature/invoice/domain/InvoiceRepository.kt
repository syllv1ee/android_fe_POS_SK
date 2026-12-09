
package com.mhyddnn.mubarokappmobile.feature.invoice.domain

import com.mhyddnn.mubarokappmobile.core.common.Page
import com.mhyddnn.mubarokappmobile.core.common.Result

interface InvoiceRepository {

    suspend fun getInvoices(
        page: Int = 1,
        limit: Int = 20,
        outletId: Int? = null,
        planId: Int? = null,
    ): Result<Page<Invoice>>

    suspend fun cachedInvoices(): List<Invoice>

    suspend fun cachedInvoice(id: Int): Invoice?

    suspend fun getInvoice(id: Int): Result<Invoice>

    suspend fun getMasterData(): Result<InvoiceMasterData>

    suspend fun cachedMasterData(): InvoiceMasterData?

    suspend fun createInvoice(
        invoice: NewInvoice,
    ): Result<Invoice>

    suspend fun deleteInvoice(id: Int): Result<Invoice>
}

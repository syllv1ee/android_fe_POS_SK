
package com.mhyddnn.mubarokappmobile.feature.invoice.domain

import com.mhyddnn.mubarokappmobile.core.common.Result

interface InvoiceRepository {

    suspend fun getInvoices(
        outletId: Int? = null,
        planId: Int? = null,
    ): Result<List<Invoice>>

    suspend fun getInvoice(id: Int): Result<Invoice>

    suspend fun getMasterData(): Result<InvoiceMasterData>

    suspend fun createInvoice(
        invoice: NewInvoice,
    ): Result<Invoice>

    suspend fun deleteInvoice(id: Int): Result<Invoice>
}


package com.mhyddnn.mubarokappmobile.feature.invoice.domain

data class Invoice(
    val id: Int,
    val invoiceNo: String?,
    val date: String?,
    val outletId: Int,
    val salesKanvasPlanId: Int?,
    val paymentType: String?,
    val topDays: Int?,
    val dueDate: String?,
    val total: Double,
    val outlet: InvoiceOutlet?,
    val details: List<InvoiceDetail> = emptyList(),
    val payments: List<InvoicePayment> = emptyList(),
    val syncStatus: String = "SYNCED",
)

data class InvoiceOutlet(
    val id: Int,
    val code: String?,
    val name: String?,
)

data class InvoiceProduct(
    val id: Int,
    val code: String?,
    val name: String?,
    val unit: String?,
)

data class InvoiceDetail(
    val id: Int,
    val invoiceOutletId: Int,
    val productId: Int,
    val batch: String?,
    val qty: Int,
    val price: Double,
    val subtotal: Double,
    val product: InvoiceProduct?,
)

data class InvoicePayment(
    val id: Int,
    val invoiceOutletId: Int,
    val date: String?,
    val amount: Double,
)

data class InvoiceOption(
    val id: Int,
    val name: String,
    val code: String? = null,
)

data class InvoiceMasterData(
    val outlets: List<InvoiceOption> = emptyList(),
    val products: List<InvoiceProduct> = emptyList(),
    val plans: List<InvoiceOption> = emptyList(),
    val marketAreas: List<InvoiceOption> = emptyList(),
    val offlineMessage: String? = null,
)

data class NewInvoice(
    val date: String,
    val outletId: Int,
    val salesKanvasPlanId: Int,
    val paymentType: String,
    val topDays: Int = 0,
    val details: List<NewInvoiceDetail>,
)

data class NewInvoiceDetail(
    val productId: Int,
    val batch: String? = null,
    val qty: Int,
    val price: Double? = null,
)

data class PendingInvoice(
    val id: String,
    val outletId: Int,
    val date: String,
    val failedMessage: String?,
)

object InvoicePaymentType {
    const val CASH = "CASH"
    const val TOP = "TOP"

    val selectable = listOf(CASH, TOP)
}

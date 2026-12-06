package com.mhyddnn.mubarokappmobile.feature.invoice.data

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.mhyddnn.mubarokappmobile.core.common.Page
import com.mhyddnn.mubarokappmobile.core.sync.SyncQueueEntity
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.Invoice
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceDetail
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceMasterData
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceOption
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceOutlet
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoicePayment
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceProduct
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.NewInvoice
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.NewInvoiceDetail
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.PendingInvoice

// ============================================================
// INVOICE RESPONSE DTO
// ============================================================

data class InvoiceDto(
    val id: Int = 0,

    @SerializedName("invoice_no")
    val invoiceNo: String? = null,

    val date: String? = null,

    @SerializedName("outlet_id")
    val outletId: Int = 0,

    @SerializedName("sales_kanvas_plan_id")
    val salesKanvasPlanId: Int? = null,

    @SerializedName("payment_type")
    val paymentType: String? = null,

    @SerializedName("top_days")
    val topDays: Int? = null,

    @SerializedName("due_date")
    val dueDate: String? = null,

    val total: Double = 0.0,

    val outlet: InvoiceOutletDto? = null,

    val details: List<InvoiceDetailDto> = emptyList(),

    val payments: List<InvoicePaymentDto> = emptyList(),
)

// ============================================================
// PAGINATION DTO
// ============================================================

data class InvoicePageDto(
    val items: List<InvoiceDto>? = null,
    val meta: InvoiceMetaDto? = null,
)

data class InvoiceMetaDto(
    val page: Int? = null,
    val limit: Int? = null,
    val total: Int? = null,
    val totalPages: Int? = null,
)

// ============================================================
// OUTLET RESPONSE DTO
// ============================================================

data class InvoiceOutletDto(
    val id: Int = 0,
    val code: String? = null,
    val name: String? = null,
)

// ============================================================
// PRODUCT RESPONSE DTO
// ============================================================

data class InvoiceProductOptionDto(
    val id: Int = 0,
    val code: String? = null,
    val name: String? = null,
    val unit: String? = null,
)

// ============================================================
// INVOICE DETAIL RESPONSE DTO
// ============================================================

data class InvoiceDetailDto(
    val id: Int = 0,

    @SerializedName("invoice_outlet_id")
    val invoiceOutletId: Int = 0,

    @SerializedName("product_id")
    val productId: Int = 0,

    val batch: String? = null,

    val qty: Int = 0,

    val price: Double = 0.0,

    val subtotal: Double = 0.0,

    val product: InvoiceProductOptionDto? = null,
)

// ============================================================
// INVOICE PAYMENT RESPONSE DTO
// ============================================================

data class InvoicePaymentDto(
    val id: Int = 0,

    @SerializedName("invoice_outlet_id")
    val invoiceOutletId: Int = 0,

    val date: String? = null,

    val amount: Double = 0.0,
)

// ============================================================
// MASTER DATA CACHE DTO
// ============================================================

data class InvoiceMasterCacheDto(
    val outlets: List<InvoiceOptionCacheDto>? = null,
    val products: List<InvoiceProductOptionDto>? = null,
    val plans: List<InvoiceOptionCacheDto>? = null,
    val marketAreas: List<InvoiceOptionCacheDto>? = null,
)

data class InvoiceOptionCacheDto(
    val id: Int = 0,
    val name: String? = null,
    val code: String? = null,
)

// ============================================================
// CREATE INVOICE REQUEST
// ============================================================

data class CreateInvoiceRequest(
    val date: String,

    @SerializedName("outlet_id")
    val outletId: Int,

    @SerializedName("sales_kanvas_plan_id")
    val salesKanvasPlanId: Int,

    @SerializedName("payment_type")
    val paymentType: String,

    @SerializedName("top_days")
    val topDays: Int = 0,

    val details: List<CreateInvoiceDetailRequest>,
)

// ============================================================
// CREATE INVOICE DETAIL REQUEST
// ============================================================

data class CreateInvoiceDetailRequest(
    @SerializedName("product_id")
    val productId: Int,

    val batch: String? = null,

    val qty: Int,

    val price: Double? = null,
)

// ============================================================
// PAGINATION MAPPER
// ============================================================

fun InvoicePageDto.toPage(): Page<InvoiceDto> {
    val list = items.orEmpty()
    return Page(
        items = list,
        page = meta?.page ?: 1,
        limit = meta?.limit ?: list.size,
        total = meta?.total ?: list.size,
        totalPages = meta?.totalPages ?: 1,
    )
}

// ============================================================
// DTO TO DOMAIN
// ============================================================

fun InvoiceDto.toDomain(): Invoice = Invoice(
    id = id,
    invoiceNo = invoiceNo,
    date = date?.take(10), // "yyyy-MM-dd"
    outletId = outletId,
    salesKanvasPlanId = salesKanvasPlanId,
    paymentType = paymentType,
    topDays = topDays,
    dueDate = dueDate?.take(10), // "yyyy-MM-dd"
    total = total,
    outlet = outlet?.let {
        InvoiceOutlet(
            id = it.id,
            code = it.code,
            name = it.name,
        )
    },
    details = details.map { it.toDomain() },
    payments = payments.map { it.toDomain() },
)

fun InvoiceDetailDto.toDomain(): InvoiceDetail = InvoiceDetail(
    id = id,
    invoiceOutletId = invoiceOutletId,
    productId = productId,
    batch = batch,
    qty = qty,
    price = price,
    subtotal = subtotal,
    product = product?.toDomain(),
)

fun InvoiceProductOptionDto.toDomain(): InvoiceProduct = InvoiceProduct(
    id = id,
    code = code,
    name = name,
    unit = unit,
)

fun InvoicePaymentDto.toDomain(): InvoicePayment = InvoicePayment(
    id = id,
    invoiceOutletId = invoiceOutletId,
    date = date,
    amount = amount,
)

fun InvoiceOptionCacheDto.toDomain(): InvoiceOption = InvoiceOption(
    id = id,
    name = name ?: "#$id",
    code = code,
)

fun InvoiceMasterCacheDto.toDomain(
    offlineMessage: String? = null,
): InvoiceMasterData = InvoiceMasterData(
    outlets = outlets.orEmpty().map { it.toDomain() },
    products = products.orEmpty().map { it.toDomain() },
    plans = plans.orEmpty().map { it.toDomain() },
    marketAreas = marketAreas.orEmpty().map { it.toDomain() },
    offlineMessage = offlineMessage,
)

// ============================================================
// DOMAIN TO REQUEST
// ============================================================

fun NewInvoice.toRequest(): CreateInvoiceRequest =
    CreateInvoiceRequest(
        date = date,
        outletId = outletId,
        salesKanvasPlanId = salesKanvasPlanId,
        paymentType = paymentType,
        topDays = topDays,
        details = details.map { it.toRequest() },
    )

fun NewInvoiceDetail.toRequest(): CreateInvoiceDetailRequest =
    CreateInvoiceDetailRequest(
        productId = productId,
        batch = batch,
        qty = qty,
        price = price,
    )

// ============================================================
// SYNC QUEUE TO PENDING INVOICE
// ============================================================

private val gson = Gson()

/** Item antrean sinkron `POST invoices` → ringkasan "Belum terkirim" di daftar. */
fun SyncQueueEntity.toPendingInvoice(): PendingInvoice {
    val req = gson.fromJson(body, CreateInvoiceRequest::class.java)
    return PendingInvoice(
        id = id,
        outletId = req.outletId,
        date = req.date,
        failedMessage = error.takeIf { status == SyncQueueEntity.STATUS_FAILED },
    )
}
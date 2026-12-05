
package com.mhyddnn.mubarokappmobile.feature.invoice.data

import com.google.gson.annotations.SerializedName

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

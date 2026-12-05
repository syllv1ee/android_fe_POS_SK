
package com.mhyddnn.mubarokappmobile.feature.invoice.data

import com.mhyddnn.mubarokappmobile.core.network.ApiResponse
import com.mhyddnn.mubarokappmobile.feature.plan.data.MasterOptionDto
import com.mhyddnn.mubarokappmobile.feature.plan.data.PlanDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface InvoiceApi {

    // ============================================================
    // INVOICE
    // ============================================================

    @GET("invoices")
    suspend fun getInvoices(
        @Query("outlet_id") outletId: Int? = null,
        @Query("sales_kanvas_plan_id") planId: Int? = null,
    ): Response<ApiResponse<List<InvoiceDto>>>

    @GET("invoices/{id}")
    suspend fun getInvoice(
        @Path("id") id: Int,
    ): Response<ApiResponse<InvoiceDto>>

    @POST("invoices")
    suspend fun createInvoice(
        @Body body: CreateInvoiceRequest,
    ): Response<ApiResponse<InvoiceDto>>

    @DELETE("invoices/{id}")
    suspend fun deleteInvoice(
        @Path("id") id: Int,
    ): Response<ApiResponse<InvoiceDto>>


    // ============================================================
    // MASTER DATA
    // ============================================================

    @GET("outlets")
    suspend fun getOutlets(): Response<ApiResponse<List<MasterOptionDto>>>

    @GET("products")
    suspend fun getProducts(): Response<ApiResponse<List<InvoiceProductOptionDto>>>

    @GET("sales-kanvas-plans")
    suspend fun getSalesKanvasPlans(): Response<ApiResponse<List<PlanDto>>>

    @GET("market-areas")
    suspend fun getMarketAreas(): Response<ApiResponse<List<MasterOptionDto>>>
}

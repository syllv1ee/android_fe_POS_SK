package com.mhyddnn.mubarokappmobile.feature.invoice.data

import com.google.gson.Gson
import com.mhyddnn.mubarokappmobile.core.common.Page
import com.mhyddnn.mubarokappmobile.core.common.Result
import com.mhyddnn.mubarokappmobile.core.common.map
import com.mhyddnn.mubarokappmobile.core.common.mapItems
import com.mhyddnn.mubarokappmobile.core.datastore.SessionManager
import com.mhyddnn.mubarokappmobile.core.network.safeApiCall
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.Invoice
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceMasterData
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceOption
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceRepository
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.NewInvoice
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class InvoiceOutletRepoImpl @Inject constructor(
    private val api: InvoiceApi,
    private val invoiceDao: InvoiceDao,
    private val masterDataDao: InvoiceMasterDataDao,
    private val sessionManager: SessionManager,
) : InvoiceRepository {

    private val gson = Gson()

    private suspend fun owner(): String? =
        sessionManager.session.first()?.username
            ?.takeIf { it.isNotBlank() }

    private fun decodeInvoice(entity: InvoiceEntity): InvoiceDto? =
        runCatching {
            gson.fromJson(entity.json, InvoiceDto::class.java)
        }.getOrNull()

    private suspend fun saveInvoice(
        username: String,
        dto: InvoiceDto,
    ) {
        val existing = invoiceDao.getById(username, dto.id)
        val all = invoiceDao.getAll(username)

        invoiceDao.upsert(
            InvoiceEntity(
                owner = username,
                id = dto.id,
                position = existing?.position
                    ?: ((all.maxOfOrNull { it.position } ?: -1) + 1),
                json = gson.toJson(dto),
            ),
        )
    }

    private suspend fun cachedInvoices(
        username: String,
        outletId: Int?,
        planId: Int?,
    ): List<InvoiceDto> =
        invoiceDao.getAll(username)
            .mapNotNull { decodeInvoice(it) }
            .filter { dto ->
                (outletId == null || dto.outletId == outletId) &&
                        (planId == null || dto.salesKanvasPlanId == planId)
            }

    /** Ambil dari server lalu simpan ke cache; jika gagal, pakai data cache. */
    private suspend fun fetchInvoices(
        outletId: Int?,
        planId: Int?,
    ): Result<List<InvoiceDto>> {
        val result = safeApiCall {
            api.getInvoices(
                outletId = outletId,
                planId = planId,
            )
        }

        if (result is Result.Success) {
            val username = owner()

            if (username != null) {
                val entities = result.data.mapIndexed { index, dto ->
                    val existing = invoiceDao.getById(username, dto.id)

                    InvoiceEntity(
                        owner = username,
                        id = dto.id,
                        position = existing?.position ?: index,
                        json = gson.toJson(dto),
                    )
                }

                if (outletId == null && planId == null) {
                    invoiceDao.replaceAll(username, entities)
                } else {
                    invoiceDao.upsertAll(entities)
                }
            }

            return result
        }

        if (result is Result.Loading) return result

        val error = result as Result.Error
        val username = owner() ?: return error
        val cached = cachedInvoices(username, outletId, planId)

        return if (cached.isNotEmpty()) {
            Result.Success(cached)
        } else {
            error
        }
    }

    override suspend fun getInvoices(
        outletId: Int?,
        planId: Int?,
    ): Result<List<Invoice>> =
        fetchInvoices(outletId, planId).map { invoices ->
            invoices.map { it.toDomain() }
        }

    override suspend fun getInvoicesPage(
        page: Int,
        limit: Int,
        outletId: Int?,
        planId: Int?,
    ): Result<Page<Invoice>> {
        val safePage = page.coerceAtLeast(1)
        val safeLimit = limit.coerceAtLeast(1)

        return fetchInvoices(outletId, planId).map { all ->
            val totalPages = ((all.size + safeLimit - 1) / safeLimit)
                .coerceAtLeast(1)

            InvoicePageDto(
                items = all.drop((safePage - 1) * safeLimit).take(safeLimit),
                meta = InvoiceMetaDto(
                    page = safePage,
                    limit = safeLimit,
                    total = all.size,
                    totalPages = totalPages,
                ),
            ).toPage().mapItems { it.toDomain() }
        }
    }

    override suspend fun getInvoice(id: Int): Result<Invoice> {
        val username = owner()

        val result = safeApiCall {
            api.getInvoice(id)
        }

        if (result is Result.Success) {
            if (username != null) {
                saveInvoice(username, result.data)
            }

            return result.map { it.toDomain() }
        }

        if (result is Result.Loading) return result

        val error = result as Result.Error
        val cached = username?.let {
            invoiceDao.getById(it, id)
        }

        val invoice = cached?.let {
            decodeInvoice(it)?.toDomain()
        }

        return if (invoice != null) {
            Result.Success(invoice)
        } else {
            error
        }
    }

    override suspend fun getMasterData(): Result<InvoiceMasterData> =
        coroutineScope {
            val username = owner()

            val outletsDeferred = async {
                safeApiCall { api.getOutlets() }
            }
            val productsDeferred = async {
                safeApiCall { api.getProducts() }
            }
            val plansDeferred = async {
                safeApiCall { api.getSalesKanvasPlans() }
            }
            val areasDeferred = async {
                safeApiCall { api.getMarketAreas() }
            }

            val outlets = outletsDeferred.await()
            val products = productsDeferred.await()
            val plans = plansDeferred.await()
            val areas = areasDeferred.await()

            val error = listOf(outlets, products, plans, areas)
                .filterIsInstance<Result.Error>()
                .firstOrNull()

            val loading = listOf(outlets, products, plans, areas)
                .any { it is Result.Loading }

            if (error != null || loading) {
                val cached = username?.let {
                    masterDataDao.get(it)
                }

                val cachedData = cached?.let {
                    runCatching {
                        gson.fromJson(
                            it.json,
                            InvoiceMasterCacheDto::class.java,
                        ).toDomain(
                            offlineMessage = "Mode offline: menampilkan data tersimpan.",
                        )
                    }.getOrNull()
                }

                if (cachedData != null) {
                    return@coroutineScope Result.Success(cachedData)
                }

                return@coroutineScope error
                    ?: Result.Loading
            }

            val outletData = (outlets as Result.Success).data
            val productData = (products as Result.Success).data
            val planData = (plans as Result.Success).data
            val areaData = (areas as Result.Success).data

            val masterData = InvoiceMasterData(
                outlets = outletData.map {
                    InvoiceOption(
                        id = it.id,
                        name = it.name?.takeIf(String::isNotBlank)
                            ?: "Outlet ${it.id}",
                        code = it.code,
                    )
                },
                products = productData.map { it.toDomain() },
                plans = planData.map {
                    InvoiceOption(
                        id = it.id,
                        name = it.planNo?.takeIf(String::isNotBlank)
                            ?: "PLAN-${it.id}",
                        code = it.status,
                    )
                },
                marketAreas = areaData.map {
                    InvoiceOption(
                        id = it.id,
                        name = it.name?.takeIf(String::isNotBlank)
                            ?: "Area ${it.id}",
                        code = it.code,
                    )
                },
            )

            if (username != null) {
                masterDataDao.upsert(
                    InvoiceMasterDataEntity(
                        owner = username,
                        json = gson.toJson(masterData),
                    ),
                )
            }

            Result.Success(masterData)
        }

    override suspend fun createInvoice(
        invoice: NewInvoice,
    ): Result<Invoice> {
        val result = safeApiCall {
            api.createInvoice(invoice.toRequest())
        }

        if (result is Result.Success) {
            owner()?.let { username ->
                saveInvoice(username, result.data)
            }
        }

        return result.map { it.toDomain() }
    }

    override suspend fun deleteInvoice(id: Int): Result<Invoice> {
        val result = safeApiCall {
            api.deleteInvoice(id)
        }

        if (result is Result.Success) {
            owner()?.let { username ->
                invoiceDao.deleteById(username, id)
            }
        }

        return result.map { it.toDomain() }
    }
}
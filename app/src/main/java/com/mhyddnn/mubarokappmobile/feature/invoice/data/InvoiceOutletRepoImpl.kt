
package com.mhyddnn.mubarokappmobile.feature.invoice.data

import com.google.gson.Gson
import com.mhyddnn.mubarokappmobile.core.common.Page
import com.mhyddnn.mubarokappmobile.core.common.Result
import com.mhyddnn.mubarokappmobile.core.common.map
import com.mhyddnn.mubarokappmobile.core.datastore.SessionManager
import com.mhyddnn.mubarokappmobile.core.network.safeApiCall
import com.mhyddnn.mubarokappmobile.core.sync.SyncQueueDao
import com.mhyddnn.mubarokappmobile.core.sync.SyncQueueEntity
import com.mhyddnn.mubarokappmobile.core.sync.SyncScheduler
import com.mhyddnn.mubarokappmobile.core.sync.isTransient
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.Invoice
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceMasterData
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceOption
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceRepository
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.NewInvoice
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject

class InvoiceOutletRepoImpl @Inject constructor(
    private val api: InvoiceApi,
    private val invoiceDao: InvoiceDao,
    private val masterDataDao: InvoiceMasterDataDao,
    private val syncQueueDao: SyncQueueDao,
    private val sessionManager: SessionManager,
    private val syncScheduler: SyncScheduler,
) : InvoiceRepository {

    private val gson = Gson()

    private suspend fun owner(): String? =
        sessionManager.session.first()?.username
            ?.takeIf { it.isNotBlank() }

    private fun decodeInvoice(entity: InvoiceEntity): InvoiceDto? =
        runCatching {
            gson.fromJson(entity.json, InvoiceDto::class.java)
                .copy(syncStatus = entity.syncStatus)
        }.getOrNull()

    private fun nextPosition(items: List<InvoiceEntity>): Int =
        (items.maxOfOrNull { it.position } ?: -1) + 1

    private suspend fun saveServerInvoice(
        username: String,
        dto: InvoiceDto,
    ) {
        val existing = invoiceDao.getByServerId(username, dto.id)
        val all = invoiceDao.getAll(username)

        invoiceDao.upsert(
            InvoiceEntity(
                owner = username,
                localId = existing?.localId ?: dto.id,
                serverId = dto.id,
                idempotencyKey = existing?.idempotencyKey,
                position = existing?.position ?: nextPosition(all),
                json = gson.toJson(dto),
                syncStatus = "SYNCED",
            ),
        )
    }

    private suspend fun cachedInvoices(
        username: String,
        outletId: Int?,
        planId: Int?,
    ): List<InvoiceDto> =
        invoiceDao.getAll(username)
            .mapNotNull { entity ->
                decodeInvoice(entity)
            }
            .filter { dto ->
                (outletId == null || dto.outletId == outletId) &&
                        (planId == null || dto.salesKanvasPlanId == planId)
            }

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
            val username = owner() ?: return result

            val all = invoiceDao.getAll(username)

            val entities = result.data.mapIndexed { index, dto ->
                val existing = invoiceDao.getByServerId(username, dto.id)

                InvoiceEntity(
                    owner = username,
                    localId = existing?.localId ?: dto.id,
                    serverId = dto.id,
                    idempotencyKey = existing?.idempotencyKey,
                    position = existing?.position ?: index,
                    json = gson.toJson(dto),
                    syncStatus = "SYNCED",
                )
            }

            if (outletId == null && planId == null) {
                invoiceDao.replaceSyncedInvoices(username, entities)
            } else {
                invoiceDao.upsertAll(entities)
            }

            // Invoice lokal yang belum terkirim tetap ditampilkan.
            val localInvoices = invoiceDao.getAll(username)
                .filter { it.localId < 0 && it.serverId == null }
                .mapNotNull { entity ->
                    decodeInvoice(entity)
                }
                .filter { dto ->
                    (outletId == null || dto.outletId == outletId) &&
                            (planId == null || dto.salesKanvasPlanId == planId)
                }

            val combined = (result.data + localInvoices)
                .distinctBy { it.id }

            return Result.Success(combined)
        }

        if (result is Result.Loading) {
            return result
        }

        val error = result as Result.Error
        val username = owner() ?: return error

        val cached = cachedInvoices(
            username = username,
            outletId = outletId,
            planId = planId,
        )

        return if (cached.isNotEmpty()) {
            Result.Success(cached)
        } else {
            error
        }
    }

    override suspend fun getInvoices(
        page: Int,
        limit: Int,
        outletId: Int?,
        planId: Int?,
    ): Result<Page<Invoice>> {
        val safePage = page.coerceAtLeast(1)
        val safeLimit = limit.coerceAtLeast(1)

        return fetchInvoices(
            outletId = outletId,
            planId = planId,
        ).map { invoices ->
            val total = invoices.size
            val totalPages = ((total + safeLimit - 1) / safeLimit)
                .coerceAtLeast(1)

            val offset = (
                    (safePage.toLong() - 1L) * safeLimit
                    ).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

            Page(
                items = invoices
                    .drop(offset)
                    .take(safeLimit)
                    .map { it.toDomain() },
                page = safePage,
                limit = safeLimit,
                total = total,
                totalPages = totalPages,
            )
        }
    }

    override suspend fun getInvoice(id: Int): Result<Invoice> {
        val username = owner()

        val cachedEntity = if (username != null) {
            if (id < 0) {
                invoiceDao.getByLocalId(username, id)
            } else {
                invoiceDao.getByServerId(username, id)
                    ?: invoiceDao.getByLocalId(username, id)
            }
        } else {
            null
        }

        // Invoice lokal yang belum memiliki ID server langsung dibuka dari Room.
        if (cachedEntity != null && cachedEntity.serverId == null) {
            val local = decodeInvoice(cachedEntity)

            return local?.let {
                Result.Success(it.toDomain(cachedEntity.syncStatus))
            } ?: Result.Error("Data Invoice lokal tidak dapat dibaca.")
        }

        val serverId = if (id < 0) {
            cachedEntity?.serverId
        } else {
            id
        } ?: return Result.Error("Data Invoice tidak ditemukan.")

        val result = safeApiCall {
            api.getInvoice(serverId)
        }

        if (result is Result.Success) {
            if (username != null) {
                saveServerInvoice(username, result.data)
            }

            return result.map { it.toDomain() }
        }

        if (result is Result.Loading) {
            return result
        }

        val error = result as Result.Error

        val fallback = cachedEntity
            ?: if (username != null) {
                invoiceDao.getByServerId(username, serverId)
            } else {
                null
            }

        val cached = fallback?.let { entity ->
            decodeInvoice(entity)?.toDomain(entity.syncStatus)
        }

        return if (cached != null) {
            Result.Success(cached)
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

                return@coroutineScope error ?: Result.Loading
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
        val idempotencyKey = UUID.randomUUID().toString()
        val request = invoice.toRequest()
        val username = owner()

        val result = safeApiCall {
            api.createInvoice(
                idempotencyKey = idempotencyKey,
                body = request,
            )
        }

        if (result is Result.Success) {
            if (username != null) {
                saveServerInvoice(username, result.data)
            }

            return result.map { it.toDomain() }
        }

        val error = result as Result.Error

        // Kesalahan validasi/izin tidak boleh dimasukkan ke antrean.
        if (!error.isTransient()) {
            return error
        }

        if (username == null) {
            return error.copy(
                message = "${error.message} Login diperlukan untuk menyimpan Invoice offline.",
            )
        }

        val existing = invoiceDao.getByIdempotencyKey(
            owner = username,
            key = idempotencyKey,
        )

        val all = invoiceDao.getAll(username)
        val localId = existing?.localId
            ?: ((all.minOfOrNull { it.localId } ?: 0) - 1)

        val masterData = masterDataDao.get(username)?.let { cached ->
            runCatching {
                gson.fromJson(
                    cached.json,
                    InvoiceMasterData::class.java,
                )
            }.getOrNull()
        }

        val outletOption = masterData?.outlets
            ?.firstOrNull { it.id == invoice.outletId }

        val localDetails = invoice.details.mapIndexed { index, detail ->
            val product = masterData?.products
                ?.firstOrNull { it.id == detail.productId }

            val price = detail.price ?: 0.0

            InvoiceDetailDto(
                id = -(index + 1),
                invoiceOutletId = localId,
                productId = detail.productId,
                batch = detail.batch,
                qty = detail.qty,
                price = price,
                subtotal = detail.qty * price,
                product = product?.let {
                    InvoiceProductOptionDto(
                        id = it.id,
                        code = it.code,
                        name = it.name,
                        unit = it.unit,
                    )
                },
            )
        }

        val localDto = InvoiceDto(
            id = localId,
            invoiceNo = null,
            date = invoice.date,
            outletId = invoice.outletId,
            salesKanvasPlanId = invoice.salesKanvasPlanId,
            paymentType = invoice.paymentType,
            topDays = invoice.topDays,
            dueDate = null,
            total = localDetails.sumOf { it.subtotal },
            outlet = outletOption?.let {
                InvoiceOutletDto(
                    id = it.id,
                    code = it.code,
                    name = it.name,
                )
            },
            details = localDetails,
            payments = emptyList(),
            syncStatus = "PENDING",
        )

        invoiceDao.upsert(
            InvoiceEntity(
                owner = username,
                localId = localId,
                serverId = null,
                idempotencyKey = idempotencyKey,
                position = nextPosition(all),
                json = gson.toJson(localDto),
                syncStatus = "PENDING",
            ),
        )

        syncQueueDao.insert(
            SyncQueueEntity(
                id = idempotencyKey,
                owner = username,
                kind = "invoice-create",
                path = "invoices",
                body = gson.toJson(request),
                method = SyncQueueEntity.METHOD_POST,
            ),
        )

        syncScheduler.schedule()

        return Result.Success(
            localDto.toDomain(syncStatus = "PENDING"),
        )
    }

    override suspend fun deleteInvoice(id: Int): Result<Invoice> {
        val username = owner()

        val cachedEntity = if (username != null) {
            if (id < 0) {
                invoiceDao.getByLocalId(username, id)
            } else {
                invoiceDao.getByServerId(username, id)
                    ?: invoiceDao.getByLocalId(username, id)
            }
        } else {
            null
        }

        if (cachedEntity != null && cachedEntity.serverId == null) {
            return Result.Error(
                "Invoice masih menunggu sinkronisasi. Hapus belum dapat dilakukan offline.",
            )
        }

        val serverId = if (id < 0) {
            cachedEntity?.serverId
        } else {
            id
        } ?: return Result.Error("ID Invoice server tidak ditemukan.")

        val result = safeApiCall {
            api.deleteInvoice(serverId)
        }

        if (result is Result.Success && username != null) {
            val localId = cachedEntity?.localId ?: serverId
            invoiceDao.deleteByLocalId(username, localId)
        }

        return result.map { it.toDomain() }
    }
}


package com.mhyddnn.mubarokappmobile.feature.invoice.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

@Entity(
    tableName = "invoice_cache",
    primaryKeys = ["owner", "localId"],
)
data class InvoiceEntity(
    val owner: String,
    val localId: Int,
    val serverId: Int?,
    val idempotencyKey: String?,
    val position: Int,
    val json: String,
    val syncStatus: String,
)

@Dao
interface InvoiceDao {

    @Query(
        """
        SELECT * FROM invoice_cache
        WHERE owner = :owner
        ORDER BY position ASC
        """
    )
    suspend fun getAll(owner: String): List<InvoiceEntity>

    @Query(
        """
        SELECT * FROM invoice_cache
        WHERE owner = :owner AND localId = :localId
        LIMIT 1
        """
    )
    suspend fun getByLocalId(
        owner: String,
        localId: Int,
    ): InvoiceEntity?

    @Query(
        """
        SELECT * FROM invoice_cache
        WHERE owner = :owner AND serverId = :serverId
        LIMIT 1
        """
    )
    suspend fun getByServerId(
        owner: String,
        serverId: Int,
    ): InvoiceEntity?

    @Query(
        """
        SELECT * FROM invoice_cache
        WHERE owner = :owner AND idempotencyKey = :key
        LIMIT 1
        """
    )
    suspend fun getByIdempotencyKey(
        owner: String,
        key: String,
    ): InvoiceEntity?

    @Upsert
    suspend fun upsert(item: InvoiceEntity)

    @Upsert
    suspend fun upsertAll(items: List<InvoiceEntity>)

    @Query(
        """
        DELETE FROM invoice_cache
        WHERE owner = :owner AND localId = :localId
        """
    )
    suspend fun deleteByLocalId(
        owner: String,
        localId: Int,
    )

    @Query("DELETE FROM invoice_cache WHERE owner = :owner")
    suspend fun clear(owner: String)

    @Query(
        """
        UPDATE invoice_cache
        SET serverId = :serverId,
            json = :json,
            syncStatus = :syncStatus
        WHERE owner = :owner AND localId = :localId
        """
    )
    suspend fun markAsSynced(
        owner: String,
        localId: Int,
        serverId: Int,
        json: String,
        syncStatus: String = "SYNCED",
    )

    @Query(
        """
        UPDATE invoice_cache
        SET syncStatus = 'FAILED'
        WHERE owner = :owner AND idempotencyKey = :key
        """
    )
    suspend fun markAsFailed(
        owner: String,
        key: String,
    )

    /**
     * Mengganti data Invoice server tanpa menghapus Invoice lokal
     * yang masih menunggu sinkronisasi atau sudah direkonsiliasi.
     */
    @Transaction
    suspend fun replaceSyncedInvoices(
        owner: String,
        items: List<InvoiceEntity>,
    ) {
        deleteCanonicalSyncedInvoices(owner)
        upsertAll(items)
    }

    @Query(
        """
        DELETE FROM invoice_cache
        WHERE owner = :owner
          AND syncStatus = 'SYNCED'
          AND localId = serverId
        """
    )
    suspend fun deleteCanonicalSyncedInvoices(owner: String)
}

/**
 * Cache master data untuk form Invoice.
 */
@Entity(tableName = "invoice_master_data_cache")
data class InvoiceMasterDataEntity(
    @PrimaryKey
    val owner: String,
    val json: String,
)

@Dao
interface InvoiceMasterDataDao {

    @Query(
        """
        SELECT * FROM invoice_master_data_cache
        WHERE owner = :owner
        LIMIT 1
        """
    )
    suspend fun get(owner: String): InvoiceMasterDataEntity?

    @Upsert
    suspend fun upsert(item: InvoiceMasterDataEntity)

    @Query(
        """
        DELETE FROM invoice_master_data_cache
        WHERE owner = :owner
        """
    )
    suspend fun clear(owner: String)
}

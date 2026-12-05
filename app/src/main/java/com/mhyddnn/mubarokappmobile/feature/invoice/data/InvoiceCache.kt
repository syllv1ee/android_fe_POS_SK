
package com.mhyddnn.mubarokappmobile.feature.invoice.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

/**
 * Cache daftar dan detail Invoice per pengguna.
 * JSON menyimpan InvoiceDto lengkap.
 */
@Entity(
    tableName = "invoice_cache",
    primaryKeys = ["owner", "id"],
)
data class InvoiceEntity(
    val owner: String,
    val id: Int,
    val position: Int,
    val json: String,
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
        WHERE owner = :owner AND id = :id
        LIMIT 1
        """
    )
    suspend fun getById(owner: String, id: Int): InvoiceEntity?

    @Upsert
    suspend fun upsert(item: InvoiceEntity)

    @Upsert
    suspend fun upsertAll(items: List<InvoiceEntity>)

    @Query(
        """
        DELETE FROM invoice_cache
        WHERE owner = :owner AND id = :id
        """
    )
    suspend fun deleteById(owner: String, id: Int)

    @Query("DELETE FROM invoice_cache WHERE owner = :owner")
    suspend fun clear(owner: String)

    @Transaction
    suspend fun replaceAll(
        owner: String,
        items: List<InvoiceEntity>,
    ) {
        clear(owner)
        upsertAll(items)
    }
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


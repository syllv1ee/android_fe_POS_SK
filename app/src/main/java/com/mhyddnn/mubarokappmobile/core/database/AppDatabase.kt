
package com.mhyddnn.mubarokappmobile.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mhyddnn.mubarokappmobile.core.sync.SyncQueueApi
import com.mhyddnn.mubarokappmobile.core.sync.SyncQueueDao
import com.mhyddnn.mubarokappmobile.core.sync.SyncQueueEntity
import com.mhyddnn.mubarokappmobile.feature.plan.data.MasterDataEntity
import com.mhyddnn.mubarokappmobile.feature.plan.data.PlanDao
import com.mhyddnn.mubarokappmobile.feature.plan.data.PlanEntity
import com.mhyddnn.mubarokappmobile.feature.visit.data.VisitDao
import com.mhyddnn.mubarokappmobile.feature.visit.data.VisitEntity
import com.mhyddnn.mubarokappmobile.feature.visit.data.VisitMarketAreaDao
import com.mhyddnn.mubarokappmobile.feature.visit.data.VisitMarketAreaEntity
import com.mhyddnn.mubarokappmobile.feature.invoice.data.InvoiceDao
import com.mhyddnn.mubarokappmobile.feature.invoice.data.InvoiceEntity
import com.mhyddnn.mubarokappmobile.feature.invoice.data.InvoiceMasterDataDao
import com.mhyddnn.mubarokappmobile.feature.invoice.data.InvoiceMasterDataEntity
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

/**
 * Database lokal mubarok.db.
 *
 * Versi 2: visit_cache.
 * Versi 3: visit_market_area_cache.
 * Versi 4: invoice_cache dan invoice_master_data_cache.
 * Versi 5: struktur invoice_cache untuk offline dan sinkronisasi.
 */
@Database(
    entities = [
        SyncQueueEntity::class,
        PlanEntity::class,
        MasterDataEntity::class,
        VisitEntity::class,
        VisitMarketAreaEntity::class,
        InvoiceEntity::class,
        InvoiceMasterDataEntity::class,
    ],
    version = 5,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun syncQueueDao(): SyncQueueDao

    abstract fun planDao(): PlanDao

    abstract fun visitDao(): VisitDao

    abstract fun visitMarketAreaDao(): VisitMarketAreaDao

    abstract fun invoiceDao(): InvoiceDao

    abstract fun invoiceMasterDataDao(): InvoiceMasterDataDao
}

/**
 * Migrasi database versi 1 ke versi 2.
 */
internal val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `visit_cache` (
                `owner` TEXT NOT NULL,
                `localId` INTEGER NOT NULL,
                `serverId` INTEGER,
                `idempotencyKey` TEXT,
                `position` INTEGER NOT NULL,
                `json` TEXT NOT NULL,
                `syncStatus` TEXT NOT NULL,
                PRIMARY KEY(`owner`, `localId`)
            )
            """.trimIndent()
        )
    }
}

/**
 * Migrasi database versi 2 ke versi 3.
 */
internal val MIGRATION_2_3 = object : Migration(2, 3) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `visit_market_area_cache` (
                `owner` TEXT NOT NULL,
                `id` INTEGER NOT NULL,
                `name` TEXT NOT NULL,
                `code` TEXT,
                `position` INTEGER NOT NULL,
                PRIMARY KEY(`owner`, `id`)
            )
            """.trimIndent()
        )
    }
}

/**
 * Migrasi database versi 3 ke versi 4.
 */
internal val MIGRATION_3_4 = object : Migration(3, 4) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `invoice_cache` (
                `owner` TEXT NOT NULL,
                `id` INTEGER NOT NULL,
                `position` INTEGER NOT NULL,
                `json` TEXT NOT NULL,
                PRIMARY KEY(`owner`, `id`)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `invoice_master_data_cache` (
                `owner` TEXT NOT NULL,
                `json` TEXT NOT NULL,
                PRIMARY KEY(`owner`)
            )
            """.trimIndent()
        )
    }
}

/**
 * Migrasi database versi 4 ke versi 5.
 *
 * Data Invoice lama dipertahankan:
 * - id lama menjadi localId.
 * - id lama juga menjadi serverId.
 * - seluruh data lama diberi status SYNCED.
 */
internal val MIGRATION_4_5 = object : Migration(4, 5) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE `invoice_cache_new` (
                `owner` TEXT NOT NULL,
                `localId` INTEGER NOT NULL,
                `serverId` INTEGER,
                `idempotencyKey` TEXT,
                `position` INTEGER NOT NULL,
                `json` TEXT NOT NULL,
                `syncStatus` TEXT NOT NULL,
                PRIMARY KEY(`owner`, `localId`)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO `invoice_cache_new` (
                `owner`,
                `localId`,
                `serverId`,
                `idempotencyKey`,
                `position`,
                `json`,
                `syncStatus`
            )
            SELECT
                `owner`,
                `id`,
                `id`,
                NULL,
                `position`,
                `json`,
                'SYNCED'
            FROM `invoice_cache`
            """.trimIndent()
        )

        db.execSQL("DROP TABLE `invoice_cache`")

        db.execSQL(
            """
            ALTER TABLE `invoice_cache_new`
            RENAME TO `invoice_cache`
            """.trimIndent()
        )
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "mubarok.db",
        )
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
            )
            .build()

    @Provides
    fun provideSyncQueueDao(db: AppDatabase): SyncQueueDao =
        db.syncQueueDao()

    @Provides
    fun providePlanDao(db: AppDatabase): PlanDao =
        db.planDao()

    @Provides
    fun provideVisitDao(db: AppDatabase): VisitDao =
        db.visitDao()

    @Provides
    fun provideVisitMarketAreaDao(db: AppDatabase): VisitMarketAreaDao =
        db.visitMarketAreaDao()

    @Provides
    fun provideInvoiceDao(db: AppDatabase): InvoiceDao =
        db.invoiceDao()

    @Provides
    fun provideInvoiceMasterDataDao(db: AppDatabase): InvoiceMasterDataDao =
        db.invoiceMasterDataDao()

    @Provides
    @Singleton
    fun provideSyncQueueApi(retrofit: Retrofit): SyncQueueApi =
        retrofit.create(SyncQueueApi::class.java)
}

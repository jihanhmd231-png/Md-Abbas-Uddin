package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StaffProfileEntity::class,
        AreaEntity::class,
        RouteEntity::class,
        ClusterEntity::class,
        ShopEntity::class,
        SaleEntryEntity::class,
        StockEntryEntity::class,
        OfficeDepositEntity::class,
        DayClosingEntity::class,
        PricingConfigEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun staffProfileDao(): StaffProfileDao
    abstract fun locationDao(): LocationDao
    abstract fun shopDao(): ShopDao
    abstract fun saleEntryDao(): SaleEntryDao
    abstract fun stockDao(): StockDao
    abstract fun officeDepositDao(): OfficeDepositDao
    abstract fun dayClosingDao(): DayClosingDao
    abstract fun pricingConfigDao(): PricingConfigDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "akij_khata_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StaffProfileDao {
    @Query("SELECT * FROM staff_profiles ORDER BY id ASC")
    fun observeAll(): Flow<List<StaffProfileEntity>>

    @Query("SELECT * FROM staff_profiles ORDER BY id ASC")
    suspend fun getAllOnce(): List<StaffProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: StaffProfileEntity): Long

    @Update
    suspend fun update(profile: StaffProfileEntity)

    @Query("DELETE FROM staff_profiles WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM staff_profiles WHERE isSample = 1")
    suspend fun deleteAllSamples()
}

@Dao
interface LocationDao {
    @Query("SELECT * FROM areas ORDER BY name ASC")
    fun observeAreas(): Flow<List<AreaEntity>>

    @Query("SELECT * FROM routes ORDER BY name ASC")
    fun observeRoutes(): Flow<List<RouteEntity>>

    @Query("SELECT * FROM clusters ORDER BY name ASC")
    fun observeClusters(): Flow<List<ClusterEntity>>

    @Query("SELECT * FROM areas ORDER BY name ASC")
    suspend fun getAreasOnce(): List<AreaEntity>

    @Query("SELECT * FROM routes ORDER BY name ASC")
    suspend fun getRoutesOnce(): List<RouteEntity>

    @Query("SELECT * FROM clusters ORDER BY name ASC")
    suspend fun getClustersOnce(): List<ClusterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArea(area: AreaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoute(route: RouteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCluster(cluster: ClusterEntity): Long

    @Query("DELETE FROM areas WHERE id = :id")
    suspend fun deleteArea(id: Long)

    @Query("DELETE FROM routes WHERE id = :id")
    suspend fun deleteRoute(id: Long)

    @Query("DELETE FROM clusters WHERE id = :id")
    suspend fun deleteCluster(id: Long)

    @Query("DELETE FROM clusters WHERE isSample = 1")
    suspend fun deleteSampleClusters()

    @Query("DELETE FROM routes WHERE isSample = 1")
    suspend fun deleteSampleRoutes()

    @Query("DELETE FROM areas WHERE isSample = 1")
    suspend fun deleteSampleAreas()
}

@Dao
interface ShopDao {
    @Query("SELECT * FROM shops ORDER BY name ASC")
    fun observeAll(): Flow<List<ShopEntity>>

    @Query("SELECT * FROM shops ORDER BY name ASC")
    suspend fun getAllOnce(): List<ShopEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(shop: ShopEntity): Long

    @Update
    suspend fun update(shop: ShopEntity)

    @Query("DELETE FROM shops WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM shops WHERE isSample = 1")
    suspend fun deleteAllSamples()
}

@Dao
interface SaleEntryDao {
    @Query("SELECT * FROM sale_entries WHERE dayClosingId IS NULL ORDER BY timestamp DESC")
    fun observeActiveDaySales(): Flow<List<SaleEntryEntity>>

    @Query("SELECT * FROM sale_entries ORDER BY timestamp DESC")
    fun observeAllSales(): Flow<List<SaleEntryEntity>>

    @Query("SELECT * FROM sale_entries ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<SaleEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(sale: SaleEntryEntity): Long

    @Update
    suspend fun update(sale: SaleEntryEntity)

    @Query("DELETE FROM sale_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE sale_entries SET dayClosingId = :closingId WHERE dayClosingId IS NULL")
    suspend fun archiveActiveSales(closingId: Long)

    @Query("DELETE FROM sale_entries WHERE isSample = 1")
    suspend fun deleteAllSamples()
}

@Dao
interface StockDao {
    @Query("SELECT * FROM stock_entries")
    fun observeAll(): Flow<List<StockEntryEntity>>

    @Query("SELECT * FROM stock_entries")
    suspend fun getAllOnce(): List<StockEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: StockEntryEntity)

    @Query("DELETE FROM stock_entries")
    suspend fun clearAll()
}

@Dao
interface OfficeDepositDao {
    @Query("SELECT * FROM office_deposits WHERE dayClosingId IS NULL ORDER BY timestamp DESC")
    fun observeActiveDeposits(): Flow<List<OfficeDepositEntity>>

    @Query("SELECT * FROM office_deposits ORDER BY timestamp DESC")
    fun observeAllDeposits(): Flow<List<OfficeDepositEntity>>

    @Query("SELECT * FROM office_deposits ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<OfficeDepositEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(deposit: OfficeDepositEntity): Long

    @Query("DELETE FROM office_deposits WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE office_deposits SET dayClosingId = :closingId WHERE dayClosingId IS NULL")
    suspend fun archiveActiveDeposits(closingId: Long)

    @Query("DELETE FROM office_deposits WHERE isSample = 1")
    suspend fun deleteAllSamples()
}

@Dao
interface DayClosingDao {
    @Query("SELECT * FROM day_closings ORDER BY closedAt DESC")
    fun observeAll(): Flow<List<DayClosingEntity>>

    @Query("SELECT * FROM day_closings ORDER BY closedAt DESC")
    suspend fun getAllOnce(): List<DayClosingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(closing: DayClosingEntity): Long

    @Query("DELETE FROM day_closings WHERE isSample = 1")
    suspend fun deleteAllSamples()
}

@Dao
interface PricingConfigDao {
    @Query("SELECT * FROM pricing_config WHERE id = 1")
    fun observeConfig(): Flow<PricingConfigEntity?>

    @Query("SELECT * FROM pricing_config WHERE id = 1")
    suspend fun getConfigOnce(): PricingConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(config: PricingConfigEntity)
}

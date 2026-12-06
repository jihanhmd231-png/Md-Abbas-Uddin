package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ProductPricingConfig
import com.example.data.model.SaleQuantities

@Entity(tableName = "staff_profiles")
data class StaffProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String, // "SR" or "VP"
    val phone: String = "",
    val defaultDivision: String = "ঢাকা",
    val defaultDistrict: String = "ঢাকা",
    val defaultArea: String = "সাভার",
    val lastBackupAt: Long = 0L,
    val isSample: Boolean = false
)

@Entity(tableName = "areas")
data class AreaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val division: String,
    val district: String,
    val name: String,
    val isSample: Boolean = false
)

@Entity(tableName = "routes")
data class RouteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val areaId: Long,
    val name: String,
    val isSample: Boolean = false
)

@Entity(tableName = "clusters")
data class ClusterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routeId: Long,
    val name: String,
    val isSample: Boolean = false
)

@Entity(tableName = "shops")
data class ShopEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val division: String,
    val district: String,
    val areaName: String,
    val routeName: String,
    val clusterName: String,
    val notes: String = "",
    val isSample: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sale_entries")
data class SaleEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shopId: Long,
    val shopName: String,
    val shopPhone: String,
    val areaName: String,
    val routeName: String,
    val clusterName: String,
    val ab10: Int = 0,
    val ab12: Int = 0,
    val ab25: Int = 0,
    val akijKing: Int = 0,
    val polli25: Int = 0,
    val prime10: Int = 0,
    val prime20: Int = 0,
    val rain10: Int = 0,
    val ullash: Int = 0,
    val rainEmptyPackets: Int = 0,
    val rainFreeSticks: Int = 0,
    val ullashEmptyPackets: Int = 0,
    val ullashOfferMode: String = "FREE_STICKS",
    val ullashPacketPrintedValue: Double = 10.0,
    val ullashFreeSticks: Int = 0,
    val ullashCashDeduction: Double = 0.0,
    val totalBill: Double = 0.0,
    val cashPaid: Double = 0.0,
    val dueAmount: Double = 0.0,
    val paymentStatus: String = "CASH", // "CASH", "DUE", "BILL_PAID"
    val collectedByRole: String? = null, // "SR" or "VP" when bill paid / collected
    val collectedByName: String? = null,
    val createdByRole: String = "SR",
    val createdByName: String = "",
    val dayClosingId: Long? = null, // null = active day sheet, non-null = archived
    val timestamp: Long = System.currentTimeMillis(),
    val isSample: Boolean = false
) {
    fun toQuantities(): SaleQuantities = SaleQuantities(
        ab10 = ab10,
        ab12 = ab12,
        ab25 = ab25,
        akijKing = akijKing,
        polli25 = polli25,
        prime10 = prime10,
        prime20 = prime20,
        rain10 = rain10,
        ullash = ullash
    )
}

@Entity(tableName = "stock_entries")
data class StockEntryEntity(
    @PrimaryKey val productKey: String,
    val takenQty: Int = 0,
    val returnedQty: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "office_deposits")
data class OfficeDepositEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val note: String = "",
    val depositedByRole: String = "SR",
    val depositedByName: String = "",
    val dayClosingId: Long? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isSample: Boolean = false
)

@Entity(tableName = "day_closings")
data class DayClosingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateLabel: String,
    val closedAt: Long = System.currentTimeMillis(),
    val totalSales: Double,
    val cashCollected: Double,
    val newDue: Double,
    val billPaidCollected: Double,
    val officeDeposited: Double,
    val cashInHand: Double,
    val closedByRole: String,
    val closedByName: String,
    val salesCount: Int,
    val stockSummaryJson: String = "[]",
    val isSample: Boolean = false
)

@Entity(tableName = "pricing_config")
data class PricingConfigEntity(
    @PrimaryKey val id: Int = 1,
    val ab10PackSize: Int = 250,
    val ab10Rate: Double = 215.0,
    val ab12PackSize: Int = 300,
    val ab12Rate: Double = 250.0,
    val ab25Rate500: Double = 440.0,
    val ab25Rate250: Double = 220.0,
    val akijKingPackSize: Int = 20,
    val akijKingRate: Double = 25.0,
    val polli25PackSize: Int = 500,
    val polli25Rate: Double = 260.0,
    val prime10Rate210: Double = 1000.0,
    val prime10Rate110: Double = 525.0,
    val prime10Rate50: Double = 240.0,
    val prime10Rate10: Double = 50.0,
    val prime20Rate210: Double = 1000.0,
    val prime20Rate110: Double = 525.0,
    val prime20Rate50: Double = 240.0,
    val prime20Rate10: Double = 50.0,
    val rain10PackSize: Int = 10,
    val rain10Rate: Double = 51.0,
    val rain10FreePerEmptyPacket: Int = 2,
    val ullashPackSize: Int = 300,
    val ullashRate: Double = 200.0,
    val ullashFreeSticksPer5Packets: Int = 12,
    val ullashDefaultPacketPrintedValue: Double = 10.0
) {
    fun toModel(): ProductPricingConfig = ProductPricingConfig(
        ab10PackSize = ab10PackSize,
        ab10Rate = ab10Rate,
        ab12PackSize = ab12PackSize,
        ab12Rate = ab12Rate,
        ab25Rate500 = ab25Rate500,
        ab25Rate250 = ab25Rate250,
        akijKingPackSize = akijKingPackSize,
        akijKingRate = akijKingRate,
        polli25PackSize = polli25PackSize,
        polli25Rate = polli25Rate,
        prime10Rate210 = prime10Rate210,
        prime10Rate110 = prime10Rate110,
        prime10Rate50 = prime10Rate50,
        prime10Rate10 = prime10Rate10,
        prime20Rate210 = prime20Rate210,
        prime20Rate110 = prime20Rate110,
        prime20Rate50 = prime20Rate50,
        prime20Rate10 = prime20Rate10,
        rain10PackSize = rain10PackSize,
        rain10Rate = rain10Rate,
        rain10FreePerEmptyPacket = rain10FreePerEmptyPacket,
        ullashPackSize = ullashPackSize,
        ullashRate = ullashRate,
        ullashFreeSticksPer5Packets = ullashFreeSticksPer5Packets,
        ullashDefaultPacketPrintedValue = ullashDefaultPacketPrintedValue
    )

    companion object {
        fun fromModel(c: ProductPricingConfig): PricingConfigEntity = PricingConfigEntity(
            id = 1,
            ab10PackSize = c.ab10PackSize,
            ab10Rate = c.ab10Rate,
            ab12PackSize = c.ab12PackSize,
            ab12Rate = c.ab12Rate,
            ab25Rate500 = c.ab25Rate500,
            ab25Rate250 = c.ab25Rate250,
            akijKingPackSize = c.akijKingPackSize,
            akijKingRate = c.akijKingRate,
            polli25PackSize = c.polli25PackSize,
            polli25Rate = c.polli25Rate,
            prime10Rate210 = c.prime10Rate210,
            prime10Rate110 = c.prime10Rate110,
            prime10Rate50 = c.prime10Rate50,
            prime10Rate10 = c.prime10Rate10,
            prime20Rate210 = c.prime20Rate210,
            prime20Rate110 = c.prime20Rate110,
            prime20Rate50 = c.prime20Rate50,
            prime20Rate10 = c.prime20Rate10,
            rain10PackSize = c.rain10PackSize,
            rain10Rate = c.rain10Rate,
            rain10FreePerEmptyPacket = c.rain10FreePerEmptyPacket,
            ullashPackSize = c.ullashPackSize,
            ullashRate = c.ullashRate,
            ullashFreeSticksPer5Packets = c.ullashFreeSticksPer5Packets,
            ullashDefaultPacketPrintedValue = c.ullashDefaultPacketPrintedValue
        )
    }
}

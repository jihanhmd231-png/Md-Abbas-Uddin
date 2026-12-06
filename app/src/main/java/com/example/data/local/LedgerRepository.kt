package com.example.data.local

import com.example.data.model.PaymentStatus
import com.example.data.model.PricingEngine
import com.example.data.model.ProductId
import com.example.data.model.ProductPricingConfig
import com.example.data.model.SaleQuantities
import com.example.data.model.UllashOfferMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LedgerRepository(
    private val db: AppDatabase,
    private val prefs: UserPrefsRepository
) {
    private val staffDao = db.staffProfileDao()
    private val locationDao = db.locationDao()
    private val shopDao = db.shopDao()
    private val saleDao = db.saleEntryDao()
    private val stockDao = db.stockDao()
    private val depositDao = db.officeDepositDao()
    private val dayClosingDao = db.dayClosingDao()
    private val pricingDao = db.pricingConfigDao()

    val profilesFlow: Flow<List<StaffProfileEntity>> = staffDao.observeAll()
    val areasFlow: Flow<List<AreaEntity>> = locationDao.observeAreas()
    val routesFlow: Flow<List<RouteEntity>> = locationDao.observeRoutes()
    val clustersFlow: Flow<List<ClusterEntity>> = locationDao.observeClusters()
    val shopsFlow: Flow<List<ShopEntity>> = shopDao.observeAll()
    val activeSalesFlow: Flow<List<SaleEntryEntity>> = saleDao.observeActiveDaySales()
    val allSalesFlow: Flow<List<SaleEntryEntity>> = saleDao.observeAllSales()
    val stockFlow: Flow<List<StockEntryEntity>> = stockDao.observeAll()
    val activeDepositsFlow: Flow<List<OfficeDepositEntity>> = depositDao.observeActiveDeposits()
    val allDepositsFlow: Flow<List<OfficeDepositEntity>> = depositDao.observeAllDeposits()
    val dayClosingsFlow: Flow<List<DayClosingEntity>> = dayClosingDao.observeAll()
    val pricingConfigFlow: Flow<ProductPricingConfig> = pricingDao.observeConfig().map {
        it?.toModel() ?: ProductPricingConfig()
    }
    val userPrefsFlow: Flow<UserPreferencesState> = prefs.preferencesFlow

    suspend fun ensureInitialized() {
        if (pricingDao.getConfigOnce() == null) {
            pricingDao.upsert(PricingConfigEntity())
        }
        val prefState = prefs.preferencesFlow.first()
        val existingProfiles = staffDao.getAllOnce()
        if (!prefState.sampleDataSeeded && !prefState.sampleDataCleared && existingProfiles.isEmpty()) {
            seedSampleData()
        } else if (existingProfiles.isNotEmpty() && prefState.activeProfileId == 0L) {
            prefs.setActiveProfileId(existingProfiles.first().id)
        }
    }

    suspend fun seedSampleData() {
        val srId = staffDao.insert(
            StaffProfileEntity(
                name = "মোঃ রফিকুল ইসলাম",
                role = "SR",
                phone = "01711223344",
                defaultDivision = "ঢাকা",
                defaultDistrict = "ঢাকা",
                defaultArea = "সাভার",
                isSample = true
            )
        )
        staffDao.insert(
            StaffProfileEntity(
                name = "মোঃ কামরুল হাসান",
                role = "VP",
                phone = "01819556677",
                defaultDivision = "ঢাকা",
                defaultDistrict = "ঢাকা",
                defaultArea = "সাভার",
                isSample = true
            )
        )
        prefs.setActiveProfileId(srId)

        val areaSavarId = locationDao.insertArea(
            AreaEntity(division = "ঢাকা", district = "ঢাকা", name = "সাভার", isSample = true)
        )
        val route1Id = locationDao.insertRoute(
            RouteEntity(areaId = areaSavarId, name = "রুট-১ (হেমায়েতপুর)", isSample = true)
        )
        val route2Id = locationDao.insertRoute(
            RouteEntity(areaId = areaSavarId, name = "রুট-২ (আশুলিয়া)", isSample = true)
        )
        locationDao.insertCluster(ClusterEntity(routeId = route1Id, name = "ক্লাস্টার ক (বাজার)", isSample = true))
        locationDao.insertCluster(ClusterEntity(routeId = route1Id, name = "ক্লাস্টার খ (বাসস্ট্যান্ড)", isSample = true))
        locationDao.insertCluster(ClusterEntity(routeId = route2Id, name = "ক্লাস্টার গ (ইপিজেড)", isSample = true))

        prefs.setLastRouteAndCluster("রুট-১ (হেমায়েতপুর)", "ক্লাস্টার ক (বাজার)")

        val shop1 = shopDao.insert(
            ShopEntity(
                name = "বিসমিল্লাহ স্টোর",
                phone = "01712345601",
                division = "ঢাকা",
                district = "ঢাকা",
                areaName = "সাভার",
                routeName = "রুট-১ (হেমায়েতপুর)",
                clusterName = "ক্লাস্টার ক (বাজার)",
                notes = "নিয়মিত পাইকারি ক্রেতা",
                isSample = true
            )
        )
        val shop2 = shopDao.insert(
            ShopEntity(
                name = "মা বাবার দোয়া টি স্টল",
                phone = "01812345602",
                division = "ঢাকা",
                district = "ঢাকা",
                areaName = "সাভার",
                routeName = "রুট-১ (হেমায়েতপুর)",
                clusterName = "ক্লাস্টার খ (বাসস্ট্যান্ড)",
                notes = "প্রতিদিন প্রাইম ও রেইন নেয়",
                isSample = true
            )
        )
        val shop3 = shopDao.insert(
            ShopEntity(
                name = "করিম ভ্যারাইটিজ",
                phone = "01912345603",
                division = "ঢাকা",
                district = "ঢাকা",
                areaName = "সাভার",
                routeName = "রুট-২ (আশুলিয়া)",
                clusterName = "ক্লাস্টার গ (ইপিজেড)",
                isSample = true
            )
        )
        val shop4 = shopDao.insert(
            ShopEntity(
                name = "জনতা পান বিতান",
                phone = "01612345604",
                division = "ঢাকা",
                district = "ঢাকা",
                areaName = "সাভার",
                routeName = "রুট-১ (হেমায়েতপুর)",
                clusterName = "ক্লাস্টার ক (বাজার)",
                isSample = true
            )
        )
        val shop5 = shopDao.insert(
            ShopEntity(
                name = "রহমান সুপার শপ",
                phone = "01512345605",
                division = "ঢাকা",
                district = "ঢাকা",
                areaName = "সাভার",
                routeName = "রুট-২ (আশুলিয়া)",
                clusterName = "ক্লাস্টার গ (ইপিজেড)",
                isSample = true
            )
        )

        val config = pricingDao.getConfigOnce()?.toModel() ?: ProductPricingConfig()
        val now = System.currentTimeMillis()

        // Sample 1: Cash sale
        val q1 = SaleQuantities(ab10 = 250, ab12 = 300, prime10 = 110, rain10 = 20)
        val c1 = PricingEngine.calculateSaleTotal(q1, 2, 0, UllashOfferMode.FREE_STICKS, 10.0, config)
        saleDao.insert(
            SaleEntryEntity(
                shopId = shop1,
                shopName = "বিসমিল্লাহ স্টোর",
                shopPhone = "01712345601",
                areaName = "সাভার",
                routeName = "রুট-১ (হেমায়েতপুর)",
                clusterName = "ক্লাস্টার ক (বাজার)",
                ab10 = q1.ab10, ab12 = q1.ab12, prime10 = q1.prime10, rain10 = q1.rain10,
                rainEmptyPackets = 2, rainFreeSticks = c1.rainFreeSticks,
                totalBill = c1.netPayable, cashPaid = c1.netPayable, dueAmount = 0.0,
                paymentStatus = PaymentStatus.CASH.key,
                createdByRole = "SR", createdByName = "মোঃ রফিকুল ইসলাম",
                timestamp = now - 3600_000L * 4,
                isSample = true
            )
        )

        // Sample 2: Due sale (বাকি)
        val q2 = SaleQuantities(ab25 = 500, prime10 = 210, prime20 = 50, ullash = 300)
        val c2 = PricingEngine.calculateSaleTotal(q2, 0, 5, UllashOfferMode.FREE_STICKS, 10.0, config)
        saleDao.insert(
            SaleEntryEntity(
                shopId = shop2,
                shopName = "মা বাবার দোয়া টি স্টল",
                shopPhone = "01812345602",
                areaName = "সাভার",
                routeName = "রুট-১ (হেমায়েতপুর)",
                clusterName = "ক্লাস্টার খ (বাসস্ট্যান্ড)",
                ab25 = q2.ab25, prime10 = q2.prime10, prime20 = q2.prime20, ullash = q2.ullash,
                ullashEmptyPackets = 5, ullashOfferMode = UllashOfferMode.FREE_STICKS.key,
                ullashFreeSticks = c2.ullashFreeSticks,
                totalBill = c2.netPayable, cashPaid = 500.0,
                dueAmount = PricingEngine.round2(c2.netPayable - 500.0),
                paymentStatus = PaymentStatus.DUE.key,
                createdByRole = "SR", createdByName = "মোঃ রফিকুল ইসলাম",
                timestamp = now - 3600_000L * 3,
                isSample = true
            )
        )

        // Sample 3: Bill Paid collected by VP
        val q3 = SaleQuantities(akijKing = 40, polli25 = 500, prime20 = 110)
        val c3 = PricingEngine.calculateSaleTotal(q3, 0, 0, UllashOfferMode.FREE_STICKS, 10.0, config)
        saleDao.insert(
            SaleEntryEntity(
                shopId = shop3,
                shopName = "করিম ভ্যারাইটিজ",
                shopPhone = "01912345603",
                areaName = "সাভার",
                routeName = "রুট-২ (আশুলিয়া)",
                clusterName = "ক্লাস্টার গ (ইপিজেড)",
                akijKing = q3.akijKing, polli25 = q3.polli25, prime20 = q3.prime20,
                totalBill = c3.netPayable, cashPaid = c3.netPayable, dueAmount = 0.0,
                paymentStatus = PaymentStatus.BILL_PAID.key,
                collectedByRole = "VP", collectedByName = "মোঃ কামরুল হাসান",
                createdByRole = "SR", createdByName = "মোঃ রফিকুল ইসলাম",
                timestamp = now - 3600_000L * 2,
                isSample = true
            )
        )

        // Sample 4: Ullash cash deduction sale
        val q4 = SaleQuantities(ab10 = 500, rain10 = 30, ullash = 600)
        val c4 = PricingEngine.calculateSaleTotal(q4, 1, 4, UllashOfferMode.CASH_DEDUCTION, 10.0, config)
        saleDao.insert(
            SaleEntryEntity(
                shopId = shop4,
                shopName = "জনতা পান বিতান",
                shopPhone = "01612345604",
                areaName = "সাভার",
                routeName = "রুট-১ (হেমায়েতপুর)",
                clusterName = "ক্লাস্টার ক (বাজার)",
                ab10 = q4.ab10, rain10 = q4.rain10, ullash = q4.ullash,
                rainEmptyPackets = 1, rainFreeSticks = c4.rainFreeSticks,
                ullashEmptyPackets = 4, ullashOfferMode = UllashOfferMode.CASH_DEDUCTION.key,
                ullashPacketPrintedValue = 10.0, ullashCashDeduction = c4.ullashCashDeduction,
                totalBill = c4.netPayable, cashPaid = c4.netPayable, dueAmount = 0.0,
                paymentStatus = PaymentStatus.CASH.key,
                createdByRole = "SR", createdByName = "মোঃ রফিকুল ইসলাম",
                timestamp = now - 3600_000L,
                isSample = true
            )
        )

        // Sample 5: Full Due (বাকি)
        val q5 = SaleQuantities(ab12 = 600, prime10 = 50, akijKing = 20)
        val c5 = PricingEngine.calculateSaleTotal(q5, 0, 0, UllashOfferMode.FREE_STICKS, 10.0, config)
        saleDao.insert(
            SaleEntryEntity(
                shopId = shop5,
                shopName = "রহমান সুপার শপ",
                shopPhone = "01512345605",
                areaName = "সাভার",
                routeName = "রুট-২ (আশুলিয়া)",
                clusterName = "ক্লাস্টার গ (ইপিজেড)",
                ab12 = q5.ab12, prime10 = q5.prime10, akijKing = q5.akijKing,
                totalBill = c5.netPayable, cashPaid = 0.0, dueAmount = c5.netPayable,
                paymentStatus = PaymentStatus.DUE.key,
                createdByRole = "VP", createdByName = "মোঃ কামরুল হাসান",
                timestamp = now - 1800_000L,
                isSample = true
            )
        )

        // Sample Stock from Godown
        val sampleStocks = mapOf(
            ProductId.AB_10.key to 1500,
            ProductId.AB_12.key to 1200,
            ProductId.AB_25.key to 1000,
            ProductId.AKIJ_KING.key to 200,
            ProductId.POLLI_25.key to 1000,
            ProductId.PRIME_10.key to 600,
            ProductId.PRIME_20.key to 400,
            ProductId.RAIN_10.key to 200,
            ProductId.ULLASH.key to 1200
        )
        sampleStocks.forEach { (k, qty) ->
            stockDao.upsert(StockEntryEntity(productKey = k, takenQty = qty, returnedQty = 0))
        }

        // Sample Office Deposit
        depositDao.insert(
            OfficeDepositEntity(
                amount = 1500.0,
                note = "দুপুরের প্রথম ক্যাশ জমা",
                depositedByRole = "SR",
                depositedByName = "মোঃ রফিকুল ইসলাম",
                isSample = true
            )
        )

        prefs.markSampleSeeded()
    }

    suspend fun clearSampleData() {
        saleDao.deleteAllSamples()
        depositDao.deleteAllSamples()
        dayClosingDao.deleteAllSamples()
        shopDao.deleteAllSamples()
        locationDao.deleteSampleClusters()
        locationDao.deleteSampleRoutes()
        locationDao.deleteSampleAreas()
        staffDao.deleteAllSamples()
        stockDao.clearAll()
        prefs.markSampleCleared()
        prefs.setActiveProfileId(0L)
    }

    suspend fun saveProfile(profile: StaffProfileEntity): Long {
        val id = if (profile.id == 0L) {
            staffDao.insert(profile)
        } else {
            staffDao.update(profile)
            profile.id
        }
        prefs.setActiveProfileId(id)
        return id
    }

    suspend fun setActiveProfile(id: Long) = prefs.setActiveProfileId(id)

    suspend fun deleteProfile(id: Long) = staffDao.deleteById(id)

    suspend fun addArea(division: String, district: String, name: String): Long =
        locationDao.insertArea(AreaEntity(division = division, district = district, name = name.trim()))

    suspend fun addRoute(areaId: Long, name: String): Long =
        locationDao.insertRoute(RouteEntity(areaId = areaId, name = name.trim()))

    suspend fun addCluster(routeId: Long, name: String): Long =
        locationDao.insertCluster(ClusterEntity(routeId = routeId, name = name.trim()))

    suspend fun deleteArea(id: Long) = locationDao.deleteArea(id)
    suspend fun deleteRoute(id: Long) = locationDao.deleteRoute(id)
    suspend fun deleteCluster(id: Long) = locationDao.deleteCluster(id)

    suspend fun saveShop(shop: ShopEntity): Long {
        val id = if (shop.id == 0L) shopDao.insert(shop) else {
            shopDao.update(shop)
            shop.id
        }
        if (shop.routeName.isNotBlank() || shop.clusterName.isNotBlank()) {
            prefs.setLastRouteAndCluster(shop.routeName, shop.clusterName)
        }
        return id
    }

    suspend fun deleteShop(id: Long) = shopDao.deleteById(id)

    suspend fun saveSale(sale: SaleEntryEntity): Long {
        val id = if (sale.id == 0L) saleDao.insert(sale) else {
            saleDao.update(sale)
            sale.id
        }
        if (sale.routeName.isNotBlank() || sale.clusterName.isNotBlank()) {
            prefs.setLastRouteAndCluster(sale.routeName, sale.clusterName)
        }
        return id
    }

    suspend fun deleteSale(id: Long) = saleDao.deleteById(id)

    suspend fun updateSalePaymentStatus(
        sale: SaleEntryEntity,
        newStatus: PaymentStatus,
        collectorRole: String?,
        collectorName: String?
    ) {
        val updated = when (newStatus) {
            PaymentStatus.CASH -> sale.copy(
                paymentStatus = PaymentStatus.CASH.key,
                cashPaid = sale.totalBill,
                dueAmount = 0.0,
                collectedByRole = collectorRole,
                collectedByName = collectorName
            )
            PaymentStatus.BILL_PAID -> sale.copy(
                paymentStatus = PaymentStatus.BILL_PAID.key,
                cashPaid = sale.totalBill,
                dueAmount = 0.0,
                collectedByRole = collectorRole ?: sale.createdByRole,
                collectedByName = collectorName ?: sale.createdByName
            )
            PaymentStatus.DUE -> sale.copy(
                paymentStatus = PaymentStatus.DUE.key,
                cashPaid = 0.0,
                dueAmount = sale.totalBill,
                collectedByRole = null,
                collectedByName = null
            )
        }
        saleDao.update(updated)
    }

    suspend fun updateStockEntry(productKey: String, takenQty: Int, returnedQty: Int) {
        stockDao.upsert(
            StockEntryEntity(
                productKey = productKey,
                takenQty = takenQty.coerceAtLeast(0),
                returnedQty = returnedQty.coerceAtLeast(0),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun returnAllRemainingStock(activeSales: List<SaleEntryEntity>) {
        val currentStocks = stockDao.getAllOnce().associateBy { it.productKey }
        for (product in ProductId.entries) {
            val taken = currentStocks[product.key]?.takenQty ?: 0
            val sold = activeSales.sumOf { sale ->
                val base = sale.toQuantities().get(product)
                val free = when (product) {
                    ProductId.RAIN_10 -> sale.rainFreeSticks
                    ProductId.ULLASH -> sale.ullashFreeSticks
                    else -> 0
                }
                base + free
            }
            val remaining = (taken - sold).coerceAtLeast(0)
            stockDao.upsert(
                StockEntryEntity(
                    productKey = product.key,
                    takenQty = taken,
                    returnedQty = remaining,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun addOfficeDeposit(amount: Double, note: String, role: String, name: String): Long {
        return depositDao.insert(
            OfficeDepositEntity(
                amount = PricingEngine.round2(amount),
                note = note.trim(),
                depositedByRole = role,
                depositedByName = name
            )
        )
    }

    suspend fun deleteDeposit(id: Long) = depositDao.deleteById(id)

    suspend fun updatePricingConfig(config: ProductPricingConfig) {
        pricingDao.upsert(PricingConfigEntity.fromModel(config))
    }

    suspend fun setTableZoom(zoom: Float) = prefs.setTableZoom(zoom)

    suspend fun closeCurrentDay(closedByRole: String, closedByName: String): DayClosingEntity {
        val activeSales = saleDao.observeActiveDaySales().first()
        val activeDeposits = depositDao.observeActiveDeposits().first()
        val stocks = stockDao.getAllOnce().associateBy { it.productKey }

        val totalSales = PricingEngine.round2(activeSales.sumOf { it.totalBill })
        val cashCollected = PricingEngine.round2(activeSales.sumOf { it.cashPaid })
        val newDue = PricingEngine.round2(activeSales.sumOf { it.dueAmount })
        val billPaidCollected = PricingEngine.round2(
            activeSales.filter { it.paymentStatus == PaymentStatus.BILL_PAID.key }.sumOf { it.cashPaid }
        )
        val officeDeposited = PricingEngine.round2(activeDeposits.sumOf { it.amount })
        val cashInHand = PricingEngine.round2(cashCollected - officeDeposited)

        val stockArr = JSONArray()
        for (product in ProductId.entries) {
            val taken = stocks[product.key]?.takenQty ?: 0
            val returned = stocks[product.key]?.returnedQty ?: 0
            val sold = activeSales.sumOf { sale ->
                val base = sale.toQuantities().get(product)
                val free = when (product) {
                    ProductId.RAIN_10 -> sale.rainFreeSticks
                    ProductId.ULLASH -> sale.ullashFreeSticks
                    else -> 0
                }
                base + free
            }
            val remaining = (taken - sold - returned).coerceAtLeast(0)
            stockArr.put(
                JSONObject().apply {
                    put("product", product.banglaName)
                    put("taken", taken)
                    put("sold", sold)
                    put("returned", returned)
                    put("remaining", remaining)
                }
            )
        }

        val dateLabel = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        val closing = DayClosingEntity(
            dateLabel = dateLabel,
            closedAt = System.currentTimeMillis(),
            totalSales = totalSales,
            cashCollected = cashCollected,
            newDue = newDue,
            billPaidCollected = billPaidCollected,
            officeDeposited = officeDeposited,
            cashInHand = cashInHand,
            closedByRole = closedByRole,
            closedByName = closedByName,
            salesCount = activeSales.size,
            stockSummaryJson = stockArr.toString()
        )
        val closingId = dayClosingDao.insert(closing)
        saleDao.archiveActiveSales(closingId)
        depositDao.archiveActiveDeposits(closingId)
        stockDao.clearAll()
        return closing.copy(id = closingId)
    }

    suspend fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val profilesJson = JSONArray()
        staffDao.getAllOnce().forEach { p ->
            profilesJson.put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("role", p.role)
                put("phone", p.phone)
                put("defaultDivision", p.defaultDivision)
                put("defaultDistrict", p.defaultDistrict)
                put("defaultArea", p.defaultArea)
            })
        }
        root.put("profiles", profilesJson)

        val shopsJson = JSONArray()
        shopDao.getAllOnce().forEach { s ->
            shopsJson.put(JSONObject().apply {
                put("id", s.id)
                put("name", s.name)
                put("phone", s.phone)
                put("division", s.division)
                put("district", s.district)
                put("areaName", s.areaName)
                put("routeName", s.routeName)
                put("clusterName", s.clusterName)
                put("notes", s.notes)
            })
        }
        root.put("shops", shopsJson)

        val salesJson = JSONArray()
        saleDao.getAllOnce().forEach { e ->
            salesJson.put(JSONObject().apply {
                put("shopId", e.shopId)
                put("shopName", e.shopName)
                put("shopPhone", e.shopPhone)
                put("areaName", e.areaName)
                put("routeName", e.routeName)
                put("clusterName", e.clusterName)
                put("ab10", e.ab10)
                put("ab12", e.ab12)
                put("ab25", e.ab25)
                put("akijKing", e.akijKing)
                put("polli25", e.polli25)
                put("prime10", e.prime10)
                put("prime20", e.prime20)
                put("rain10", e.rain10)
                put("ullash", e.ullash)
                put("rainEmptyPackets", e.rainEmptyPackets)
                put("rainFreeSticks", e.rainFreeSticks)
                put("ullashEmptyPackets", e.ullashEmptyPackets)
                put("ullashOfferMode", e.ullashOfferMode)
                put("ullashPacketPrintedValue", e.ullashPacketPrintedValue)
                put("ullashFreeSticks", e.ullashFreeSticks)
                put("ullashCashDeduction", e.ullashCashDeduction)
                put("totalBill", e.totalBill)
                put("cashPaid", e.cashPaid)
                put("dueAmount", e.dueAmount)
                put("paymentStatus", e.paymentStatus)
                put("collectedByRole", e.collectedByRole ?: "")
                put("collectedByName", e.collectedByName ?: "")
                put("createdByRole", e.createdByRole)
                put("createdByName", e.createdByName)
                put("timestamp", e.timestamp)
            })
        }
        root.put("sales", salesJson)

        val now = System.currentTimeMillis()
        prefs.setLastBackupAt(now)
        return root.toString(2)
    }

    suspend fun importBackupJson(jsonText: String): Int {
        val root = JSONObject(jsonText)
        var count = 0
        val profilesArr = root.optJSONArray("profiles")
        if (profilesArr != null) {
            for (i in 0 until profilesArr.length()) {
                val obj = profilesArr.getJSONObject(i)
                staffDao.insert(
                    StaffProfileEntity(
                        name = obj.getString("name"),
                        role = obj.optString("role", "SR"),
                        phone = obj.optString("phone", ""),
                        defaultDivision = obj.optString("defaultDivision", "ঢাকা"),
                        defaultDistrict = obj.optString("defaultDistrict", "ঢাকা"),
                        defaultArea = obj.optString("defaultArea", "")
                    )
                )
                count++
            }
        }
        val shopsArr = root.optJSONArray("shops")
        if (shopsArr != null) {
            for (i in 0 until shopsArr.length()) {
                val obj = shopsArr.getJSONObject(i)
                shopDao.insert(
                    ShopEntity(
                        name = obj.getString("name"),
                        phone = obj.optString("phone", ""),
                        division = obj.optString("division", "ঢাকা"),
                        district = obj.optString("district", "ঢাকা"),
                        areaName = obj.optString("areaName", ""),
                        routeName = obj.optString("routeName", ""),
                        clusterName = obj.optString("clusterName", ""),
                        notes = obj.optString("notes", "")
                    )
                )
                count++
            }
        }
        val salesArr = root.optJSONArray("sales")
        if (salesArr != null) {
            for (i in 0 until salesArr.length()) {
                val obj = salesArr.getJSONObject(i)
                saleDao.insert(
                    SaleEntryEntity(
                        shopId = obj.optLong("shopId", 0L),
                        shopName = obj.getString("shopName"),
                        shopPhone = obj.optString("shopPhone", ""),
                        areaName = obj.optString("areaName", ""),
                        routeName = obj.optString("routeName", ""),
                        clusterName = obj.optString("clusterName", ""),
                        ab10 = obj.optInt("ab10", 0),
                        ab12 = obj.optInt("ab12", 0),
                        ab25 = obj.optInt("ab25", 0),
                        akijKing = obj.optInt("akijKing", 0),
                        polli25 = obj.optInt("polli25", 0),
                        prime10 = obj.optInt("prime10", 0),
                        prime20 = obj.optInt("prime20", 0),
                        rain10 = obj.optInt("rain10", 0),
                        ullash = obj.optInt("ullash", 0),
                        rainEmptyPackets = obj.optInt("rainEmptyPackets", 0),
                        rainFreeSticks = obj.optInt("rainFreeSticks", 0),
                        ullashEmptyPackets = obj.optInt("ullashEmptyPackets", 0),
                        ullashOfferMode = obj.optString("ullashOfferMode", "FREE_STICKS"),
                        ullashPacketPrintedValue = obj.optDouble("ullashPacketPrintedValue", 10.0),
                        ullashFreeSticks = obj.optInt("ullashFreeSticks", 0),
                        ullashCashDeduction = obj.optDouble("ullashCashDeduction", 0.0),
                        totalBill = obj.optDouble("totalBill", 0.0),
                        cashPaid = obj.optDouble("cashPaid", 0.0),
                        dueAmount = obj.optDouble("dueAmount", 0.0),
                        paymentStatus = obj.optString("paymentStatus", "CASH"),
                        collectedByRole = obj.optString("collectedByRole").ifBlank { null },
                        collectedByName = obj.optString("collectedByName").ifBlank { null },
                        createdByRole = obj.optString("createdByRole", "SR"),
                        createdByName = obj.optString("createdByName", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
                count++
            }
        }
        prefs.setLastBackupAt(System.currentTimeMillis())
        return count
    }
}

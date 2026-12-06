package com.example.ui.state

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AkijAiAssistant
import com.example.data.ai.ChatMessage
import com.example.data.ai.ConnectivityMonitor
import com.example.data.local.AppDatabase
import com.example.data.local.AreaEntity
import com.example.data.local.ClusterEntity
import com.example.data.local.DayClosingEntity
import com.example.data.local.LedgerRepository
import com.example.data.local.OfficeDepositEntity
import com.example.data.local.RouteEntity
import com.example.data.local.SaleEntryEntity
import com.example.data.local.ShopEntity
import com.example.data.local.StaffProfileEntity
import com.example.data.local.StockEntryEntity
import com.example.data.local.UserPreferencesState
import com.example.data.local.UserPrefsRepository
import com.example.data.model.PaymentStatus
import com.example.data.model.PricingEngine
import com.example.data.model.ProductId
import com.example.data.model.ProductPricingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "LedgerViewModel"

enum class AppTab(val banglaTitle: String) {
    LEDGER("খাতা"),
    STOCK_CASH("স্টক ও ক্যাশ"),
    SHOPS_AREAS("দোকান ও এরিয়া"),
    AI_ASSISTANT("এআই সহকারী"),
    SETTINGS("সেটিংস")
}

data class StockSummaryItem(
    val product: ProductId,
    val takenQty: Int,
    val soldQty: Int,
    val freeGivenQty: Int,
    val returnedQty: Int,
    val remainingQty: Int
)

data class DashboardMetrics(
    val totalSalesToday: Double = 0.0,
    val cashCollectedToday: Double = 0.0,
    val billPaidToday: Double = 0.0,
    val newDueToday: Double = 0.0,
    val totalMarketDueAllTime: Double = 0.0,
    val officeDepositedToday: Double = 0.0,
    val cashInHand: Double = 0.0
)

data class LedgerUiState(
    val profiles: List<StaffProfileEntity> = emptyList(),
    val activeProfile: StaffProfileEntity? = null,
    val areas: List<AreaEntity> = emptyList(),
    val routes: List<RouteEntity> = emptyList(),
    val clusters: List<ClusterEntity> = emptyList(),
    val shops: List<ShopEntity> = emptyList(),
    val activeSales: List<SaleEntryEntity> = emptyList(),
    val allSales: List<SaleEntryEntity> = emptyList(),
    val filteredSales: List<SaleEntryEntity> = emptyList(),
    val filteredShops: List<ShopEntity> = emptyList(),
    val stockItems: List<StockSummaryItem> = emptyList(),
    val activeDeposits: List<OfficeDepositEntity> = emptyList(),
    val dayClosings: List<DayClosingEntity> = emptyList(),
    val pricingConfig: ProductPricingConfig = ProductPricingConfig(),
    val prefs: UserPreferencesState = UserPreferencesState(),
    val metrics: DashboardMetrics = DashboardMetrics(),
    val searchQuery: String = "",
    val selectedAreaFilter: String = "",
    val selectedRouteFilter: String = "",
    val selectedClusterFilter: String = "",
    val selectedStatusFilter: String = "", // "", "CASH", "DUE", "BILL_PAID"
    val hasSampleData: Boolean = false,
    val isOnline: Boolean = false
)

sealed interface PendingConfirmation {
    data class DeleteSale(val sale: SaleEntryEntity) : PendingConfirmation
    data class DeleteShop(val shop: ShopEntity) : PendingConfirmation
    data class DeleteDeposit(val deposit: OfficeDepositEntity) : PendingConfirmation
    data class ChangePaymentStatus(
        val sale: SaleEntryEntity,
        val targetStatus: PaymentStatus
    ) : PendingConfirmation
    data object ClearSampleData : PendingConfirmation
    data object CloseDay : PendingConfirmation
}

data class AiChatUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            isUser = false,
            text = "আসসালামু আলাইকুম! আমি আপনার আকিজ খাতা এআই সহকারী। আজকের বিক্রি, বাকি, স্টক, হাতে নগদ টাকা বা যেকোনো দোকান সম্পর্কে বাংলায় জিজ্ঞাসা করুন।"
        )
    ),
    val isStreaming: Boolean = false,
    val streamingText: String = "",
    val errorMessage: String? = null
)

class LedgerViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val prefsRepo = UserPrefsRepository(application)
    private val repository = LedgerRepository(db, prefsRepo)
    private val connectivityMonitor = ConnectivityMonitor(application)
    private val aiAssistant = AkijAiAssistant()

    private val _searchQuery = MutableStateFlow("")
    private val _areaFilter = MutableStateFlow("")
    private val _routeFilter = MutableStateFlow("")
    private val _clusterFilter = MutableStateFlow("")
    private val _statusFilter = MutableStateFlow("")

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _pendingConfirmation = MutableStateFlow<PendingConfirmation?>(null)
    val pendingConfirmation: StateFlow<PendingConfirmation?> = _pendingConfirmation.asStateFlow()

    private val _aiState = MutableStateFlow(AiChatUiState())
    val aiState: StateFlow<AiChatUiState> = _aiState.asStateFlow()

    private val _exportedBackupJson = MutableStateFlow<String?>(null)
    val exportedBackupJson: StateFlow<String?> = _exportedBackupJson.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    private data class FilterState(
        val search: String,
        val area: String,
        val route: String,
        val cluster: String,
        val status: String
    )

    private val filterFlow = combine(
        _searchQuery,
        _areaFilter,
        _routeFilter,
        _clusterFilter,
        _statusFilter
    ) { search, area, route, cluster, status ->
        FilterState(search, area, route, cluster, status)
    }

    private val coreDataFlow = combine(
        repository.profilesFlow,
        repository.areasFlow,
        repository.routesFlow,
        repository.clustersFlow,
        repository.shopsFlow
    ) { profiles, areas, routes, clusters, shops ->
        listOf(profiles, areas, routes, clusters, shops)
    }

    private val ledgerDataFlow = combine(
        repository.activeSalesFlow,
        repository.allSalesFlow,
        repository.stockFlow,
        repository.activeDepositsFlow,
        repository.dayClosingsFlow
    ) { activeSales, allSales, stocks, deposits, closings ->
        listOf(activeSales, allSales, stocks, deposits, closings)
    }

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<LedgerUiState> = combine(
        coreDataFlow,
        ledgerDataFlow,
        repository.pricingConfigFlow,
        repository.userPrefsFlow,
        combine(filterFlow, connectivityMonitor.isOnlineFlow) { f, online -> f to online }
    ) { coreList, ledgerList, pricing, prefs, (filters, isOnline) ->
        val profiles = coreList[0] as List<StaffProfileEntity>
        val areas = coreList[1] as List<AreaEntity>
        val routes = coreList[2] as List<RouteEntity>
        val clusters = coreList[3] as List<ClusterEntity>
        val shops = coreList[4] as List<ShopEntity>

        val activeSales = ledgerList[0] as List<SaleEntryEntity>
        val allSales = ledgerList[1] as List<SaleEntryEntity>
        val stocks = ledgerList[2] as List<StockEntryEntity>
        val activeDeposits = ledgerList[3] as List<OfficeDepositEntity>
        val dayClosings = ledgerList[4] as List<DayClosingEntity>

        val activeProfile = profiles.firstOrNull { it.id == prefs.activeProfileId }
            ?: profiles.firstOrNull()

        val filteredSales = activeSales.filter { sale ->
            val matchQuery = filters.search.isBlank() ||
                sale.shopName.contains(filters.search, ignoreCase = true) ||
                sale.shopPhone.contains(filters.search, ignoreCase = true)
            val matchArea = filters.area.isBlank() || sale.areaName == filters.area
            val matchRoute = filters.route.isBlank() || sale.routeName == filters.route
            val matchCluster = filters.cluster.isBlank() || sale.clusterName == filters.cluster
            val matchStatus = filters.status.isBlank() || sale.paymentStatus == filters.status
            matchQuery && matchArea && matchRoute && matchCluster && matchStatus
        }

        val filteredShops = shops.filter { shop ->
            val matchQuery = filters.search.isBlank() ||
                shop.name.contains(filters.search, ignoreCase = true) ||
                shop.phone.contains(filters.search, ignoreCase = true)
            val matchArea = filters.area.isBlank() || shop.areaName == filters.area
            val matchRoute = filters.route.isBlank() || shop.routeName == filters.route
            val matchCluster = filters.cluster.isBlank() || shop.clusterName == filters.cluster
            matchQuery && matchArea && matchRoute && matchCluster
        }

        val stockMap = stocks.associateBy { it.productKey }
        val stockItems = ProductId.entries.map { product ->
            val entry = stockMap[product.key]
            val taken = entry?.takenQty ?: 0
            val returned = entry?.returnedQty ?: 0
            val soldPaid = activeSales.sumOf { it.toQuantities().get(product) }
            val freeGiven = activeSales.sumOf {
                when (product) {
                    ProductId.RAIN_10 -> it.rainFreeSticks
                    ProductId.ULLASH -> it.ullashFreeSticks
                    else -> 0
                }
            }
            val totalSoldOut = soldPaid + freeGiven
            val remaining = (taken - totalSoldOut - returned).coerceAtLeast(0)
            StockSummaryItem(
                product = product,
                takenQty = taken,
                soldQty = soldPaid,
                freeGivenQty = freeGiven,
                returnedQty = returned,
                remainingQty = remaining
            )
        }

        val totalSalesToday = PricingEngine.round2(activeSales.sumOf { it.totalBill })
        val cashCollectedToday = PricingEngine.round2(activeSales.sumOf { it.cashPaid })
        val billPaidToday = PricingEngine.round2(
            activeSales.filter { it.paymentStatus == PaymentStatus.BILL_PAID.key }.sumOf { it.cashPaid }
        )
        val newDueToday = PricingEngine.round2(activeSales.sumOf { it.dueAmount })
        val totalMarketDueAllTime = PricingEngine.round2(allSales.sumOf { it.dueAmount })
        val officeDepositedToday = PricingEngine.round2(activeDeposits.sumOf { it.amount })
        val cashInHand = PricingEngine.round2(cashCollectedToday - officeDepositedToday)

        val hasSample = profiles.any { it.isSample } ||
            shops.any { it.isSample } ||
            allSales.any { it.isSample }

        LedgerUiState(
            profiles = profiles,
            activeProfile = activeProfile,
            areas = areas,
            routes = routes,
            clusters = clusters,
            shops = shops,
            activeSales = activeSales,
            allSales = allSales,
            filteredSales = filteredSales,
            filteredShops = filteredShops,
            stockItems = stockItems,
            activeDeposits = activeDeposits,
            dayClosings = dayClosings,
            pricingConfig = pricing,
            prefs = prefs,
            metrics = DashboardMetrics(
                totalSalesToday = totalSalesToday,
                cashCollectedToday = cashCollectedToday,
                billPaidToday = billPaidToday,
                newDueToday = newDueToday,
                totalMarketDueAllTime = totalMarketDueAllTime,
                officeDepositedToday = officeDepositedToday,
                cashInHand = cashInHand
            ),
            searchQuery = filters.search,
            selectedAreaFilter = filters.area,
            selectedRouteFilter = filters.route,
            selectedClusterFilter = filters.cluster,
            selectedStatusFilter = filters.status,
            hasSampleData = hasSample,
            isOnline = isOnline
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LedgerUiState()
    )

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun setSearchQuery(q: String) { _searchQuery.value = q }
    fun setAreaFilter(area: String) {
        _areaFilter.value = area
        _routeFilter.value = ""
        _clusterFilter.value = ""
    }
    fun setRouteFilter(route: String) {
        _routeFilter.value = route
        _clusterFilter.value = ""
    }
    fun setClusterFilter(cluster: String) { _clusterFilter.value = cluster }
    fun setStatusFilter(status: String) { _statusFilter.value = status }
    fun clearAllFilters() {
        _searchQuery.value = ""
        _areaFilter.value = ""
        _routeFilter.value = ""
        _clusterFilter.value = ""
        _statusFilter.value = ""
    }

    fun zoomIn() {
        val current = uiState.value.prefs.tableZoom
        viewModelScope.launch { repository.setTableZoom(current + 0.1f) }
    }

    fun zoomOut() {
        val current = uiState.value.prefs.tableZoom
        viewModelScope.launch { repository.setTableZoom(current - 0.1f) }
    }

    fun resetZoom() {
        viewModelScope.launch { repository.setTableZoom(1.0f) }
    }

    fun saveSale(sale: SaleEntryEntity) {
        viewModelScope.launch {
            repository.saveSale(sale)
            showMessage("বিক্রয়ের হিসাব সংরক্ষিত হয়েছে")
        }
    }

    fun saveShop(shop: ShopEntity, onSaved: (ShopEntity) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveShop(shop)
            onSaved(shop.copy(id = id))
            showMessage("দোকানের তথ্য সংরক্ষিত হয়েছে")
        }
    }

    fun saveProfile(profile: StaffProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            showMessage("প্রোফাইল সংরক্ষিত হয়েছে")
        }
    }

    fun switchProfile(id: Long) {
        viewModelScope.launch {
            repository.setActiveProfile(id)
            showMessage("সক্রিয় প্রোফাইল পরিবর্তন করা হয়েছে")
        }
    }

    fun deleteProfile(id: Long) {
        viewModelScope.launch {
            repository.deleteProfile(id)
            showMessage("প্রোফাইল মুছে ফেলা হয়েছে")
        }
    }

    fun addArea(division: String, district: String, name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addArea(division, district, name)
            showMessage("নতুন এরিয়া যোগ করা হয়েছে")
        }
    }

    fun addRoute(areaId: Long, name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addRoute(areaId, name)
            showMessage("নতুন রুট যোগ করা হয়েছে")
        }
    }

    fun addCluster(routeId: Long, name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addCluster(routeId, name)
            showMessage("নতুন ক্লাস্টার যোগ করা হয়েছে")
        }
    }

    fun deleteArea(id: Long) { viewModelScope.launch { repository.deleteArea(id) } }
    fun deleteRoute(id: Long) { viewModelScope.launch { repository.deleteRoute(id) } }
    fun deleteCluster(id: Long) { viewModelScope.launch { repository.deleteCluster(id) } }

    fun updateStock(productKey: String, takenQty: Int, returnedQty: Int) {
        viewModelScope.launch {
            repository.updateStockEntry(productKey, takenQty, returnedQty)
        }
    }

    fun returnAllRemainingStock() {
        viewModelScope.launch {
            repository.returnAllRemainingStock(uiState.value.activeSales)
            showMessage("অবশিষ্ট সব স্টক ফেরত হিসেবে যুক্ত হয়েছে")
        }
    }

    fun addOfficeDeposit(amount: Double, note: String) {
        if (amount <= 0) return
        val profile = uiState.value.activeProfile
        viewModelScope.launch {
            repository.addOfficeDeposit(
                amount = amount,
                note = note,
                role = profile?.role ?: "SR",
                name = profile?.name ?: ""
            )
            showMessage("অফিস জমা ${PricingEngine.formatTaka(amount)} যুক্ত হয়েছে")
        }
    }

    fun savePricingConfig(config: ProductPricingConfig) {
        viewModelScope.launch {
            repository.updatePricingConfig(config)
            showMessage("দামের তালিকা আপডেট করা হয়েছে")
        }
    }

    fun resetPricingToDefaults() {
        viewModelScope.launch {
            repository.updatePricingConfig(ProductPricingConfig())
            showMessage("ডিফল্ট মূল্য পুনঃস্থাপন করা হয়েছে")
        }
    }

    // Confirmation triggers ("আপনি কি নিশ্চিত?")
    fun requestConfirmation(confirmation: PendingConfirmation) {
        _pendingConfirmation.value = confirmation
    }

    fun dismissConfirmation() {
        _pendingConfirmation.value = null
    }

    fun executeConfirmation(collectorRole: String? = null) {
        val pending = _pendingConfirmation.value ?: return
        _pendingConfirmation.value = null
        viewModelScope.launch {
            when (pending) {
                is PendingConfirmation.DeleteSale -> {
                    repository.deleteSale(pending.sale.id)
                    showMessage("বিক্রয়ের এন্ট্রি মুছে ফেলা হয়েছে")
                }
                is PendingConfirmation.DeleteShop -> {
                    repository.deleteShop(pending.shop.id)
                    showMessage("দোকান মুছে ফেলা হয়েছে")
                }
                is PendingConfirmation.DeleteDeposit -> {
                    repository.deleteDeposit(pending.deposit.id)
                    showMessage("অফিস জমার এন্ট্রি মুছে ফেলা হয়েছে")
                }
                is PendingConfirmation.ChangePaymentStatus -> {
                    val activeProfile = uiState.value.activeProfile
                    val role = collectorRole ?: activeProfile?.role ?: "SR"
                    val matchingProfile = uiState.value.profiles.firstOrNull { it.role == role }
                        ?: activeProfile
                    repository.updateSalePaymentStatus(
                        sale = pending.sale,
                        newStatus = pending.targetStatus,
                        collectorRole = role,
                        collectorName = matchingProfile?.name ?: ""
                    )
                    showMessage("পেমেন্ট স্ট্যাটাস '${pending.targetStatus.banglaLabel}' করা হয়েছে ($role)")
                }
                is PendingConfirmation.ClearSampleData -> {
                    repository.clearSampleData()
                    showMessage("সব নমুনা ডেটা মুছে ফেলা হয়েছে। এখন আসল হিসাব শুরু করুন!")
                }
                is PendingConfirmation.CloseDay -> {
                    val profile = uiState.value.activeProfile
                    repository.closeCurrentDay(
                        closedByRole = profile?.role ?: "SR",
                        closedByName = profile?.name ?: ""
                    )
                    showMessage("আজকের দিন ক্লোজ করে সংরক্ষণ করা হয়েছে")
                }
            }
        }
    }

    fun exportBackup() {
        viewModelScope.launch {
            try {
                val json = repository.exportBackupJson()
                _exportedBackupJson.value = json
                showMessage("ব্যাকআপ JSON তৈরি হয়েছে")
            } catch (e: Exception) {
                Log.e(TAG, "Backup export failed", e)
                showMessage("ব্যাকআপ তৈরি করতে সমস্যা হয়েছে")
            }
        }
    }

    fun dismissExportedBackup() {
        _exportedBackupJson.value = null
    }

    fun importBackup(jsonText: String) {
        viewModelScope.launch {
            try {
                val count = repository.importBackupJson(jsonText)
                showMessage("$count টি রেকর্ড সফলভাবে রিস্টোর করা হয়েছে")
            } catch (e: Exception) {
                Log.e(TAG, "Backup import failed", e)
                showMessage("ভুল ব্যাকআপ ফরম্যাট: রিস্টোর করা যায়নি")
            }
        }
    }

    fun sendAiMessage(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return
        if (!uiState.value.isOnline) {
            _aiState.update {
                it.copy(errorMessage = "আপনি বর্তমানে অফলাইনে আছেন। ইন্টারনেট সংযোগ চালু হলে এআই সহকারী কাজ করবে।")
            }
            return
        }

        val currentHistory = _aiState.value.messages
        val userMsg = ChatMessage(isUser = true, text = trimmed)
        _aiState.update {
            it.copy(
                messages = it.messages + userMsg,
                isStreaming = true,
                streamingText = "",
                errorMessage = null
            )
        }

        val liveContext = buildLiveAiContext(uiState.value)

        viewModelScope.launch {
            try {
                var finalReply = ""
                aiAssistant.streamReply(
                    userQuestion = trimmed,
                    liveContextSummary = liveContext,
                    history = currentHistory
                ).collect { accumulated ->
                    finalReply = accumulated
                    _aiState.update { it.copy(streamingText = accumulated) }
                }

                if (finalReply.isNotBlank()) {
                    _aiState.update {
                        it.copy(
                            messages = it.messages + ChatMessage(isUser = false, text = finalReply),
                            isStreaming = false,
                            streamingText = ""
                        )
                    }
                } else {
                    _aiState.update {
                        it.copy(
                            isStreaming = false,
                            streamingText = "",
                            errorMessage = "এআই থেকে খালি উত্তর এসেছে। আবার চেষ্টা করুন।"
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI response timed out", e)
                _aiState.update {
                    it.copy(
                        isStreaming = false,
                        streamingText = "",
                        errorMessage = "সময় শেষ হয়ে গেছে (Timeout)। অনুগ্রহ করে আবার চেষ্টা করুন।"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI assistant failed", e)
                _aiState.update {
                    it.copy(
                        isStreaming = false,
                        streamingText = "",
                        errorMessage = "এআই ত্রুটি: ${e.localizedMessage ?: "সার্ভারের সাথে সংযোগ ব্যর্থ হয়েছে"}"
                    )
                }
            }
        }
    }

    fun clearAiChat() {
        _aiState.value = AiChatUiState()
    }

    private fun buildLiveAiContext(state: LedgerUiState): String {
        val sb = StringBuilder()
        sb.appendLine("সক্রিয় ব্যবহারকারী: ${state.activeProfile?.role ?: "SR"} - ${state.activeProfile?.name ?: "অজানা"}")
        sb.appendLine("আজকের সারসংক্ষেপ:")
        sb.appendLine("- আজকের মোট বিক্রি: ${PricingEngine.formatTaka(state.metrics.totalSalesToday)}")
        sb.appendLine("- আজকে নগদ আদায়: ${PricingEngine.formatTaka(state.metrics.cashCollectedToday)}")
        sb.appendLine("- আজকের নতুন বাকি: ${PricingEngine.formatTaka(state.metrics.newDueToday)}")
        sb.appendLine("- আজকে বিল পে আদায়: ${PricingEngine.formatTaka(state.metrics.billPaidToday)}")
        sb.appendLine("- অফিসে জমা: ${PricingEngine.formatTaka(state.metrics.officeDepositedToday)}")
        sb.appendLine("- আমার হাতে নগদ টাকা: ${PricingEngine.formatTaka(state.metrics.cashInHand)}")
        sb.appendLine("- মার্কেটে মোট বাকি (সর্বমোট): ${PricingEngine.formatTaka(state.metrics.totalMarketDueAllTime)}")
        sb.appendLine()

        sb.appendLine("আজকের প্রোডাক্টভিত্তিক বিক্রি ও স্টক:")
        state.stockItems.forEach { item ->
            sb.appendLine(
                "- ${item.product.banglaName}: নিয়েছি=${item.takenQty}, বিক্রি=${item.soldQty}, ফ্রি=${item.freeGivenQty}, ফেরত=${item.returnedQty}, হাতে অবশিষ্ট=${item.remainingQty}"
            )
        }
        sb.appendLine()

        sb.appendLine("আজকের বিক্রয়ের খাতা (${state.activeSales.size}টি এন্ট্রি):")
        state.activeSales.take(40).forEach { s ->
            val itemsSummary = ProductId.entries.mapNotNull { p ->
                val q = s.toQuantities().get(p)
                if (q > 0) "${p.banglaName}=$q" else null
            }.joinToString(", ")
            sb.appendLine(
                "- দোকান: ${s.shopName} (${s.areaName}/${s.routeName}/${s.clusterName}), ফোন: ${s.shopPhone}, স্ট্যাটাস: ${PaymentStatus.fromKey(s.paymentStatus).banglaLabel}, মোট বিল: ${PricingEngine.formatAmount(s.totalBill)}৳, নগদ: ${PricingEngine.formatAmount(s.cashPaid)}৳, বাকি: ${PricingEngine.formatAmount(s.dueAmount)}৳, আদায়কারী: ${s.collectedByRole ?: s.createdByRole}, পণ্য: [$itemsSummary]"
            )
        }
        sb.appendLine()

        val dueByShop = state.allSales.filter { it.dueAmount > 0 }
            .groupBy { it.shopName }
            .mapValues { (_, list) -> list.sumOf { it.dueAmount } }
        sb.appendLine("দোকানভিত্তিক বকেয়া বাকি (${dueByShop.size}টি দোকান):")
        dueByShop.forEach { (shopName, due) ->
            sb.appendLine("- $shopName: ${PricingEngine.formatTaka(due)}")
        }
        sb.appendLine()

        sb.appendLine("আজকের অফিস জমা (${state.activeDeposits.size}টি):")
        state.activeDeposits.forEach { d ->
            sb.appendLine("- ${PricingEngine.formatTaka(d.amount)} (${d.depositedByRole} ${d.depositedByName}) নোট: ${d.note}")
        }
        return sb.toString()
    }
}

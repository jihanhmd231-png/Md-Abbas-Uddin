package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.configureAppCheck
import com.example.data.local.SaleEntryEntity
import com.example.data.local.ShopEntity
import com.example.data.model.PaymentStatus
import com.example.ui.components.ConfirmationModal
import com.example.ui.components.SaleEntryModalSheet
import com.example.ui.components.ShopProfileModalSheet
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.screens.SettingsAndProfileScreen
import com.example.ui.screens.ShopsAndLocationsScreen
import com.example.ui.screens.StockAndCashScreen
import com.example.ui.state.AppTab
import com.example.ui.state.LedgerViewModel
import com.example.ui.state.PendingConfirmation
import com.example.ui.theme.AkijKhataTheme
import com.example.ui.theme.StatusCashBg
import com.example.ui.theme.StatusCashText

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            AkijKhataTheme {
                AkijKhataApp()
            }
        }
    }
}

private data class ShopProfileTarget(
    val shop: ShopEntity?,
    val fallbackName: String,
    val fallbackPhone: String,
    val fallbackLocation: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AkijKhataApp(
    viewModel: LedgerViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val pendingConfirmation by viewModel.pendingConfirmation.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val exportedBackupJson by viewModel.exportedBackupJson.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppTab.LEDGER) }
    var showSaleSheet by remember { mutableStateOf(false) }
    var editingSale by remember { mutableStateOf<SaleEntryEntity?>(null) }
    var preselectedShop by remember { mutableStateOf<ShopEntity?>(null) }
    var shopProfileTarget by remember { mutableStateOf<ShopProfileTarget?>(null) }
    var profileMenuExpanded by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMsg) {
        val msg = snackbarMsg
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Handle system Back naturally when on secondary tabs or modals
    BackHandler(enabled = currentTab != AppTab.LEDGER) {
        currentTab = AppTab.LEDGER
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    title = {
                        Column {
                            Text(
                                text = "আকিজ খাতা",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = if (state.isOnline) "অফলাইন সংরক্ষিত • অনলাইন এআই প্রস্তুত"
                                else "অফলাইন মোড (সকল হিসাব সংরক্ষিত)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        val active = state.activeProfile
                        Surface(
                            onClick = { profileMenuExpanded = true },
                            color = StatusCashBg,
                            contentColor = StatusCashText,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .testTag("active_profile_chip")
                        ) {
                            Text(
                                text = if (active != null) "${active.role}: ${active.name.substringBefore(" ")}"
                                else "SR/VP বাছুন",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = profileMenuExpanded,
                            onDismissRequest = { profileMenuExpanded = false }
                        ) {
                            state.profiles.forEach { profile ->
                                DropdownMenuItem(
                                    text = {
                                        Text("${profile.role}: ${profile.name}")
                                    },
                                    onClick = {
                                        viewModel.switchProfile(profile.id)
                                        profileMenuExpanded = false
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("প্রোফাইল ও সেটিংসে যান") },
                                onClick = {
                                    profileMenuExpanded = false
                                    currentTab = AppTab.SETTINGS
                                }
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                if (currentTab == AppTab.LEDGER) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            editingSale = null
                            preselectedShop = null
                            showSaleSheet = true
                        },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("বিক্রি যোগ") },
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.testTag("fab_add_sale")
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.banglaTitle
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.banglaTitle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_${tab.name}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.banglaTitle
                                    )
                                },
                                label = { Text(tab.banglaTitle, maxLines = 1) }
                            )
                        }
                    }
                }

                val contentModifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .padding(top = 6.dp)

                when (currentTab) {
                    AppTab.LEDGER -> {
                        LedgerScreen(
                            state = state,
                            onSearchChange = viewModel::setSearchQuery,
                            onAreaFilterChange = viewModel::setAreaFilter,
                            onRouteFilterChange = viewModel::setRouteFilter,
                            onClusterFilterChange = viewModel::setClusterFilter,
                            onStatusFilterChange = viewModel::setStatusFilter,
                            onClearFilters = viewModel::clearAllFilters,
                            onZoomIn = viewModel::zoomIn,
                            onZoomOut = viewModel::zoomOut,
                            onResetZoom = viewModel::resetZoom,
                            onShopClick = { sale ->
                                val matchedShop = state.shops.firstOrNull {
                                    it.id == sale.shopId || it.name == sale.shopName
                                }
                                shopProfileTarget = ShopProfileTarget(
                                    shop = matchedShop,
                                    fallbackName = sale.shopName,
                                    fallbackPhone = sale.shopPhone,
                                    fallbackLocation = listOf(
                                        sale.areaName, sale.routeName, sale.clusterName
                                    ).filter { it.isNotBlank() }.joinToString(" > ")
                                )
                            },
                            onEditSale = { sale ->
                                editingSale = sale
                                preselectedShop = null
                                showSaleSheet = true
                            },
                            onDeleteSale = { sale ->
                                viewModel.requestConfirmation(PendingConfirmation.DeleteSale(sale))
                            },
                            onStatusBadgeClick = { sale ->
                                val current = PaymentStatus.fromKey(sale.paymentStatus)
                                val next = when (current) {
                                    PaymentStatus.DUE -> PaymentStatus.BILL_PAID
                                    PaymentStatus.CASH -> PaymentStatus.DUE
                                    PaymentStatus.BILL_PAID -> PaymentStatus.DUE
                                }
                                viewModel.requestConfirmation(
                                    PendingConfirmation.ChangePaymentStatus(sale, next)
                                )
                            },
                            onClearSampleData = {
                                viewModel.requestConfirmation(PendingConfirmation.ClearSampleData)
                            },
                            modifier = contentModifier
                        )
                    }

                    AppTab.STOCK_CASH -> {
                        StockAndCashScreen(
                            state = state,
                            onUpdateStock = viewModel::updateStock,
                            onReturnAllRemaining = viewModel::returnAllRemainingStock,
                            onAddDeposit = viewModel::addOfficeDeposit,
                            onDeleteDeposit = { dep ->
                                viewModel.requestConfirmation(PendingConfirmation.DeleteDeposit(dep))
                            },
                            onRequestCloseDay = {
                                viewModel.requestConfirmation(PendingConfirmation.CloseDay)
                            },
                            modifier = contentModifier
                        )
                    }

                    AppTab.SHOPS_AREAS -> {
                        ShopsAndLocationsScreen(
                            state = state,
                            onOpenShopProfile = { shop ->
                                shopProfileTarget = ShopProfileTarget(
                                    shop = shop,
                                    fallbackName = shop.name,
                                    fallbackPhone = shop.phone,
                                    fallbackLocation = ""
                                )
                            },
                            onSaveShop = { shop -> viewModel.saveShop(shop) },
                            onDeleteShop = { shop ->
                                viewModel.requestConfirmation(PendingConfirmation.DeleteShop(shop))
                            },
                            onAddArea = viewModel::addArea,
                            onAddRoute = viewModel::addRoute,
                            onAddCluster = viewModel::addCluster,
                            onDeleteArea = viewModel::deleteArea,
                            onDeleteRoute = viewModel::deleteRoute,
                            onDeleteCluster = viewModel::deleteCluster,
                            modifier = contentModifier
                        )
                    }

                    AppTab.AI_ASSISTANT -> {
                        AiAssistantScreen(
                            isOnline = state.isOnline,
                            aiState = aiState,
                            onSendQuestion = viewModel::sendAiMessage,
                            onClearChat = viewModel::clearAiChat,
                            modifier = contentModifier
                        )
                    }

                    AppTab.SETTINGS -> {
                        SettingsAndProfileScreen(
                            state = state,
                            exportedBackupJson = exportedBackupJson,
                            onSwitchProfile = viewModel::switchProfile,
                            onSaveProfile = viewModel::saveProfile,
                            onDeleteProfile = viewModel::deleteProfile,
                            onSavePricing = viewModel::savePricingConfig,
                            onResetPricing = viewModel::resetPricingToDefaults,
                            onRequestClearSample = {
                                viewModel.requestConfirmation(PendingConfirmation.ClearSampleData)
                            },
                            onExportBackup = viewModel::exportBackup,
                            onDismissBackupDialog = viewModel::dismissExportedBackup,
                            onImportBackup = viewModel::importBackup,
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }

    // Sale Entry / Edit Modal Sheet
    if (showSaleSheet) {
        SaleEntryModalSheet(
            editingSale = editingSale,
            preselectedShop = preselectedShop,
            shops = state.shops,
            areas = state.areas,
            routes = state.routes,
            clusters = state.clusters,
            activeProfile = state.activeProfile,
            lastRouteName = state.prefs.lastRouteName,
            lastClusterName = state.prefs.lastClusterName,
            pricingConfig = state.pricingConfig,
            onSaveShopAndSale = { newShop, sale ->
                if (newShop != null) {
                    viewModel.saveShop(newShop) { savedShop ->
                        viewModel.saveSale(sale.copy(shopId = savedShop.id))
                    }
                } else {
                    viewModel.saveSale(sale)
                }
                showSaleSheet = false
                editingSale = null
                preselectedShop = null
            },
            onDismiss = {
                showSaleSheet = false
                editingSale = null
                preselectedShop = null
            }
        )
    }

    // Shop Profile & Transaction History Modal Sheet
    shopProfileTarget?.let { target ->
        val history = state.allSales.filter {
            (target.shop != null && it.shopId == target.shop.id) ||
                it.shopName == target.fallbackName
        }
        ShopProfileModalSheet(
            shop = target.shop,
            shopNameFallback = target.fallbackName,
            shopPhoneFallback = target.fallbackPhone,
            locationFallback = target.fallbackLocation,
            salesHistory = history,
            onDismiss = { shopProfileTarget = null },
            onNewSaleForShop = { shop ->
                shopProfileTarget = null
                editingSale = null
                preselectedShop = shop
                showSaleSheet = true
            },
            onCollectDue = { dueSale ->
                viewModel.requestConfirmation(
                    PendingConfirmation.ChangePaymentStatus(dueSale, PaymentStatus.BILL_PAID)
                )
            }
        )
    }

    // Second Confirmation Modal ("আপনি কি নিশ্চিত?")
    pendingConfirmation?.let { pending ->
        ConfirmationModal(
            pending = pending,
            activeProfile = state.activeProfile,
            metrics = state.metrics,
            onConfirm = { collectorRole ->
                viewModel.executeConfirmation(collectorRole)
            },
            onDismiss = viewModel::dismissConfirmation
        )
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.LEDGER -> if (selected) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong
    AppTab.STOCK_CASH -> if (selected) Icons.Filled.Inventory2 else Icons.Outlined.Inventory2
    AppTab.SHOPS_AREAS -> if (selected) Icons.Filled.Store else Icons.Outlined.Store
    AppTab.AI_ASSISTANT -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
    AppTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
}

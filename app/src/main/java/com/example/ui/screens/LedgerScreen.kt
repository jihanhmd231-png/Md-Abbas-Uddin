package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SaleEntryEntity
import com.example.data.model.PaymentStatus
import com.example.data.model.PricingEngine
import com.example.ui.components.LabeledDropdown
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.components.dialPhoneNumber
import com.example.ui.state.LedgerUiState
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.StatusCashText
import com.example.ui.theme.StatusDueText
import kotlin.math.roundToInt

@Composable
fun LedgerScreen(
    state: LedgerUiState,
    onSearchChange: (String) -> Unit,
    onAreaFilterChange: (String) -> Unit,
    onRouteFilterChange: (String) -> Unit,
    onClusterFilterChange: (String) -> Unit,
    onStatusFilterChange: (String) -> Unit,
    onClearFilters: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onResetZoom: () -> Unit,
    onShopClick: (SaleEntryEntity) -> Unit,
    onEditSale: (SaleEntryEntity) -> Unit,
    onDeleteSale: (SaleEntryEntity) -> Unit,
    onStatusBadgeClick: (SaleEntryEntity) -> Unit,
    onClearSampleData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val horizontalScrollState = rememberScrollState()
    var showFilters by remember { mutableStateOf(false) }

    val zoom = state.prefs.tableZoom.coerceIn(0.70f, 1.55f)
    val sales = state.filteredSales

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (state.hasSampleData) {
            Surface(
                color = AmberContainer,
                contentColor = AmberOnContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "নমুনা ডেটা চালু আছে",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = onClearSampleData,
                        colors = ButtonDefaults.textButtonColors(contentColor = AmberOnContainer),
                        modifier = Modifier.testTag("clear_sample_banner_btn")
                    ) {
                        Text("নমুনা মুছুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Quick Insights KPI Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KpiMiniCard(
                label = "আজকের বিক্রি",
                value = PricingEngine.formatTaka(state.metrics.totalSalesToday),
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            KpiMiniCard(
                label = "হাতে নগদ",
                value = PricingEngine.formatTaka(state.metrics.cashInHand),
                accent = StatusCashText,
                modifier = Modifier.weight(1f)
            )
            KpiMiniCard(
                label = "মার্কেটে বাকি",
                value = PricingEngine.formatTaka(state.metrics.totalMarketDueAllTime),
                accent = StatusDueText,
                modifier = Modifier.weight(1f)
            )
        }

        // Search + Filter Toggle + Zoom Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("দোকান বা নম্বর খুঁজুন...", maxLines = 1) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "মুছুন")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            Surface(
                color = if (showFilters || state.selectedAreaFilter.isNotBlank() ||
                    state.selectedRouteFilter.isNotBlank() ||
                    state.selectedClusterFilter.isNotBlank() ||
                    state.selectedStatusFilter.isNotBlank()
                ) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp)
            ) {
                IconButton(
                    onClick = { showFilters = !showFilters },
                    modifier = Modifier.testTag("toggle_filters_button")
                ) {
                    Icon(Icons.Default.FilterList, contentDescription = "ফিল্টার")
                }
            }
        }

        if (showFilters) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val areaNames = listOf("সব এরিয়া") + state.areas.map { it.name }.distinct()
                    val selectedAreaObj = state.areas.firstOrNull { it.name == state.selectedAreaFilter }
                    val routeOptions = listOf("সব রুট") + state.routes
                        .filter { selectedAreaObj == null || it.areaId == selectedAreaObj.id }
                        .map { it.name }.distinct()
                    val selectedRouteObj = state.routes.firstOrNull { it.name == state.selectedRouteFilter }
                    val clusterOptions = listOf("সব ক্লাস্টার") + state.clusters
                        .filter { selectedRouteObj == null || it.routeId == selectedRouteObj.id }
                        .map { it.name }.distinct()

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LabeledDropdown(
                            label = "এরিয়া",
                            selectedValue = state.selectedAreaFilter.ifBlank { "সব এরিয়া" },
                            options = areaNames,
                            onSelected = { onAreaFilterChange(if (it == "সব এরিয়া") "" else it) },
                            modifier = Modifier.weight(1f)
                        )
                        LabeledDropdown(
                            label = "রুট",
                            selectedValue = state.selectedRouteFilter.ifBlank { "সব রুট" },
                            options = routeOptions,
                            onSelected = { onRouteFilterChange(if (it == "সব রুট") "" else it) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LabeledDropdown(
                            label = "ক্লাস্টার",
                            selectedValue = state.selectedClusterFilter.ifBlank { "সব ক্লাস্টার" },
                            options = clusterOptions,
                            onSelected = { onClusterFilterChange(if (it == "সব ক্লাস্টার") "" else it) },
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onClearFilters) {
                            Text("ফিল্টার রিসেট")
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("" to "সব", "CASH" to "নগদ", "DUE" to "বাকি", "BILL_PAID" to "বিল পে").forEach { (key, label) ->
                            FilterChip(
                                selected = state.selectedStatusFilter == key,
                                onClick = { onStatusFilterChange(key) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        // Zoom Controls Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "দৈনিক খাতা (${sales.size}টি এন্ট্রি) • ডানে স্ক্রল করুন",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    IconButton(
                        onClick = onZoomOut,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("table_zoom_out")
                    ) {
                        Icon(Icons.Default.ZoomOut, contentDescription = "জুম আউট", modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = "${(zoom * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { onResetZoom() }
                            .padding(horizontal = 4.dp)
                    )
                    IconButton(
                        onClick = onZoomIn,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("table_zoom_in")
                    ) {
                        Icon(Icons.Default.ZoomIn, contentDescription = "জুম ইন", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Interactive 13-Column Ledger Table
        val colStatus = 88.dp * zoom
        val colShop = 152.dp * zoom
        val colQty = 68.dp * zoom
        val colMoney = 82.dp * zoom
        val colActions = 84.dp * zoom

        val headerBg = MaterialTheme.colorScheme.primary
        val headerFg = MaterialTheme.colorScheme.onPrimary
        val borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

        Surface(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, borderColor),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Sticky Table Header (synchronized horizontal scroll)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(horizontalScrollState)
                        .background(headerBg)
                ) {
                    HeaderCell("বাকি", colStatus, zoom, headerFg, borderColor)
                    HeaderCell("দোকানের নাম", colShop, zoom, headerFg, borderColor, align = TextAlign.Start)
                    HeaderCell("এবি ১০", colQty, zoom, headerFg, borderColor)
                    HeaderCell("এবি ১২", colQty, zoom, headerFg, borderColor)
                    HeaderCell("এবি ২৫", colQty, zoom, headerFg, borderColor)
                    HeaderCell("আকিজ কিং", colQty, zoom, headerFg, borderColor)
                    HeaderCell("পল্লী ২৫", colQty, zoom, headerFg, borderColor)
                    HeaderCell("প্রাইম ১০", colQty, zoom, headerFg, borderColor)
                    HeaderCell("প্রাইম ২০", colQty, zoom, headerFg, borderColor)
                    HeaderCell("রেইন ১০", colQty, zoom, headerFg, borderColor)
                    HeaderCell("উল্লাস", colQty, zoom, headerFg, borderColor)
                    HeaderCell("টাকা", colMoney, zoom, headerFg, borderColor)
                    HeaderCell("নগদ", colMoney, zoom, headerFg, borderColor)
                    HeaderCell("অ্যাকশন", colActions, zoom, headerFg, borderColor)
                }

                // Vertical Scrollable Data Rows
                if (sales.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "আজকের খাতায় কোনো বিক্রি নেই।\nনিচের '+ বিক্রি যোগ করুন' বাটনে চাপ দিন।",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        itemsIndexed(sales, key = { _, item -> item.id }) { index, sale ->
                            val rowBg = if (index % 2 == 0) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f)
                            }
                            Row(
                                modifier = Modifier
                                    .horizontalScroll(horizontalScrollState)
                                    .background(rowBg),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 1. বাকি (Status badge)
                                Box(
                                    modifier = Modifier
                                        .width(colStatus)
                                        .border(0.5.dp, borderColor)
                                        .padding(horizontal = 4.dp * zoom, vertical = 8.dp * zoom),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PaymentStatusBadge(
                                        statusKey = sale.paymentStatus,
                                        collectedByRole = sale.collectedByRole,
                                        dueAmount = sale.dueAmount,
                                        scale = zoom,
                                        onClick = { onStatusBadgeClick(sale) },
                                        modifier = Modifier.testTag("row_status_${sale.id}")
                                    )
                                }

                                // 2. দোকানের নাম (Clickable -> Shop Profile, phone -> tel:)
                                Column(
                                    modifier = Modifier
                                        .width(colShop)
                                        .border(0.5.dp, borderColor)
                                        .clickable { onShopClick(sale) }
                                        .padding(horizontal = 6.dp * zoom, vertical = 6.dp * zoom)
                                        .testTag("row_shop_${sale.id}")
                                ) {
                                    Text(
                                        text = sale.shopName,
                                        fontSize = (12.5f * zoom).coerceIn(10f, 18f).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (sale.shopPhone.isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.clickable {
                                                dialPhoneNumber(context, sale.shopPhone)
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Call,
                                                contentDescription = "কল করুন",
                                                tint = StatusCashText,
                                                modifier = Modifier.size((11f * zoom).dp)
                                            )
                                            Spacer(Modifier.width(2.dp))
                                            Text(
                                                text = sale.shopPhone,
                                                fontSize = (10f * zoom).coerceIn(8.5f, 14f).sp,
                                                color = StatusCashText,
                                                textDecoration = TextDecoration.Underline,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                // 3-11. Products
                                QtyCell(sale.ab10, colQty, zoom, borderColor)
                                QtyCell(sale.ab12, colQty, zoom, borderColor)
                                QtyCell(sale.ab25, colQty, zoom, borderColor)
                                QtyCell(sale.akijKing, colQty, zoom, borderColor)
                                QtyCell(sale.polli25, colQty, zoom, borderColor)
                                QtyCell(sale.prime10, colQty, zoom, borderColor)
                                QtyCell(sale.prime20, colQty, zoom, borderColor)
                                QtyCell(
                                    qty = sale.rain10,
                                    width = colQty,
                                    zoom = zoom,
                                    borderColor = borderColor,
                                    freeBonus = sale.rainFreeSticks
                                )
                                QtyCell(
                                    qty = sale.ullash,
                                    width = colQty,
                                    zoom = zoom,
                                    borderColor = borderColor,
                                    freeBonus = sale.ullashFreeSticks
                                )

                                // 12. টাকা (Total Bill)
                                MoneyCell(
                                    amount = sale.totalBill,
                                    width = colMoney,
                                    zoom = zoom,
                                    borderColor = borderColor,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                // 13. নগদ (Cash Paid)
                                MoneyCell(
                                    amount = sale.cashPaid,
                                    width = colMoney,
                                    zoom = zoom,
                                    borderColor = borderColor,
                                    color = StatusCashText
                                )

                                // Actions (Edit / Delete)
                                Row(
                                    modifier = Modifier
                                        .width(colActions)
                                        .border(0.5.dp, borderColor)
                                        .padding(vertical = 2.dp * zoom),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { onEditSale(sale) },
                                        modifier = Modifier
                                            .size((36f * zoom).coerceAtLeast(32f).dp)
                                            .testTag("edit_sale_${sale.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "এডিট",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size((17f * zoom).dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteSale(sale) },
                                        modifier = Modifier
                                            .size((36f * zoom).coerceAtLeast(32f).dp)
                                            .testTag("delete_sale_${sale.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "মুছুন",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size((17f * zoom).dp)
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(thickness = 0.5.dp, color = borderColor)
                        }
                    }
                }

                // Pinned Total Footer Row
                val totalDueSum = sales.sumOf { it.dueAmount }
                val totalBillSum = sales.sumOf { it.totalBill }
                val totalCashSum = sales.sumOf { it.cashPaid }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(horizontalScrollState)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FooterTextCell(
                        text = if (totalDueSum > 0) "বাকি ${PricingEngine.formatAmount(totalDueSum)}" else "বাকি 0",
                        width = colStatus,
                        zoom = zoom,
                        borderColor = borderColor,
                        color = StatusDueText
                    )
                    FooterTextCell(
                        text = "মোট (${sales.size}টি)",
                        width = colShop,
                        zoom = zoom,
                        borderColor = borderColor,
                        align = TextAlign.Start
                    )
                    FooterIntCell(sales.sumOf { it.ab10 }, colQty, zoom, borderColor)
                    FooterIntCell(sales.sumOf { it.ab12 }, colQty, zoom, borderColor)
                    FooterIntCell(sales.sumOf { it.ab25 }, colQty, zoom, borderColor)
                    FooterIntCell(sales.sumOf { it.akijKing }, colQty, zoom, borderColor)
                    FooterIntCell(sales.sumOf { it.polli25 }, colQty, zoom, borderColor)
                    FooterIntCell(sales.sumOf { it.prime10 }, colQty, zoom, borderColor)
                    FooterIntCell(sales.sumOf { it.prime20 }, colQty, zoom, borderColor)
                    FooterIntCell(sales.sumOf { it.rain10 }, colQty, zoom, borderColor)
                    FooterIntCell(sales.sumOf { it.ullash }, colQty, zoom, borderColor)
                    FooterTextCell(
                        text = PricingEngine.formatTaka(totalBillSum),
                        width = colMoney,
                        zoom = zoom,
                        borderColor = borderColor
                    )
                    FooterTextCell(
                        text = PricingEngine.formatTaka(totalCashSum),
                        width = colMoney,
                        zoom = zoom,
                        borderColor = borderColor,
                        color = StatusCashText
                    )
                    FooterTextCell("", colActions, zoom, borderColor)
                }
            }
        }
    }
}

@Composable
private fun KpiMiniCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HeaderCell(
    title: String,
    width: Dp,
    zoom: Float,
    textColor: Color,
    borderColor: Color,
    align: TextAlign = TextAlign.Center
) {
    Box(
        modifier = Modifier
            .width(width)
            .border(0.5.dp, borderColor.copy(alpha = 0.35f))
            .padding(horizontal = 6.dp * zoom, vertical = 10.dp * zoom),
        contentAlignment = if (align == TextAlign.Start) Alignment.CenterStart else Alignment.Center
    ) {
        Text(
            text = title,
            color = textColor,
            fontSize = (12f * zoom).coerceIn(10f, 17f).sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = align
        )
    }
}

@Composable
private fun QtyCell(
    qty: Int,
    width: Dp,
    zoom: Float,
    borderColor: Color,
    freeBonus: Int = 0
) {
    Column(
        modifier = Modifier
            .width(width)
            .border(0.5.dp, borderColor)
            .padding(horizontal = 4.dp * zoom, vertical = 10.dp * zoom),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (qty > 0) qty.toString() else "-",
            fontSize = (12.5f * zoom).coerceIn(10f, 17f).sp,
            fontWeight = if (qty > 0) FontWeight.SemiBold else FontWeight.Normal,
            color = if (qty > 0) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            maxLines = 1
        )
        if (freeBonus > 0) {
            Text(
                text = "+${freeBonus} ফ্রি",
                fontSize = (9.5f * zoom).coerceIn(8f, 13f).sp,
                color = StatusCashText,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MoneyCell(
    amount: Double,
    width: Dp,
    zoom: Float,
    borderColor: Color,
    color: Color
) {
    Box(
        modifier = Modifier
            .width(width)
            .border(0.5.dp, borderColor)
            .padding(horizontal = 6.dp * zoom, vertical = 10.dp * zoom),
        contentAlignment = Alignment.CenterEnd
    ) {
        Text(
            text = PricingEngine.formatAmount(amount),
            fontSize = (12.5f * zoom).coerceIn(10f, 17f).sp,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1
        )
    }
}

@Composable
private fun FooterIntCell(
    total: Int,
    width: Dp,
    zoom: Float,
    borderColor: Color
) {
    FooterTextCell(
        text = if (total > 0) total.toString() else "0",
        width = width,
        zoom = zoom,
        borderColor = borderColor
    )
}

@Composable
private fun FooterTextCell(
    text: String,
    width: Dp,
    zoom: Float,
    borderColor: Color,
    color: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    align: TextAlign = TextAlign.Center
) {
    Box(
        modifier = Modifier
            .width(width)
            .border(0.5.dp, borderColor)
            .padding(horizontal = 6.dp * zoom, vertical = 9.dp * zoom),
        contentAlignment = if (align == TextAlign.Start) Alignment.CenterStart else Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = (11.5f * zoom).coerceIn(9.5f, 16f).sp,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

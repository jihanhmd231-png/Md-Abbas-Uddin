package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SaleEntryEntity
import com.example.data.local.ShopEntity
import com.example.data.model.PaymentStatus
import com.example.data.model.PricingEngine
import com.example.data.model.ProductId
import com.example.ui.theme.StatusCashText
import com.example.ui.theme.StatusDueText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopProfileModalSheet(
    shop: ShopEntity?,
    shopNameFallback: String,
    shopPhoneFallback: String,
    locationFallback: String,
    salesHistory: List<SaleEntryEntity>,
    onDismiss: () -> Unit,
    onNewSaleForShop: (ShopEntity?) -> Unit,
    onCollectDue: (SaleEntryEntity) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val displayName = shop?.name ?: shopNameFallback
    val displayPhone = shop?.phone?.ifBlank { shopPhoneFallback } ?: shopPhoneFallback
    val locationPath = if (shop != null) {
        listOf(shop.division, shop.district, shop.areaName, shop.routeName, shop.clusterName)
            .filter { it.isNotBlank() }
            .joinToString(" > ")
    } else {
        locationFallback
    }

    val totalPurchased = salesHistory.sumOf { it.totalBill }
    val totalCashPaid = salesHistory.sumOf { it.cashPaid }
    val totalDue = salesHistory.sumOf { it.dueAmount }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Store,
                        contentDescription = displayName,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (locationPath.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = locationPath,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (displayPhone.isNotBlank()) {
                FilledTonalButton(
                    onClick = { dialPhoneNumber(context, displayPhone) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shop_profile_call_button")
                ) {
                    Icon(Icons.Default.Call, contentDescription = "কল করুন")
                    Spacer(Modifier.width(8.dp))
                    Text("কল করুন: $displayPhone")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileStatBox(
                    label = "মোট বিক্রি",
                    value = PricingEngine.formatTaka(totalPurchased),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                ProfileStatBox(
                    label = "মোট পরিশোধ",
                    value = PricingEngine.formatTaka(totalCashPaid),
                    color = StatusCashText,
                    modifier = Modifier.weight(1f)
                )
                ProfileStatBox(
                    label = "বর্তমান বাকি",
                    value = PricingEngine.formatTaka(totalDue),
                    color = StatusDueText,
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = { onNewSaleForShop(shop) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_profile_new_sale_button")
            ) {
                Icon(Icons.Default.AddShoppingCart, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("এই দোকানে নতুন বিক্রি যোগ করুন")
            }

            HorizontalDivider()

            Text(
                text = "লেনদেনের ইতিহাস (${salesHistory.size}টি)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            if (salesHistory.isEmpty()) {
                Text(
                    text = "এখনও কোনো লেনদেন পাওয়া যায়নি।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    items(salesHistory, key = { it.id }) { sale ->
                        val dateStr = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                            .format(Date(sale.timestamp))
                        val itemsLine = ProductId.entries.mapNotNull { p ->
                            val q = sale.toQuantities().get(p)
                            if (q > 0) "${p.shortName}: $q" else null
                        }.joinToString(" • ")

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = dateStr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    PaymentStatusBadge(
                                        statusKey = sale.paymentStatus,
                                        collectedByRole = sale.collectedByRole,
                                        dueAmount = sale.dueAmount,
                                        onClick = {
                                            if (sale.paymentStatus == PaymentStatus.DUE.key) {
                                                onCollectDue(sale)
                                            }
                                        }
                                    )
                                }
                                if (itemsLine.isNotBlank()) {
                                    Text(
                                        text = itemsLine,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "মোট: ${PricingEngine.formatTaka(sale.totalBill)} | নগদ: ${PricingEngine.formatTaka(sale.cashPaid)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (sale.paymentStatus == PaymentStatus.DUE.key && sale.dueAmount > 0) {
                                        TextButtonBadge(
                                            text = "বাকি আদায়",
                                            onClick = { onCollectDue(sale) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatBox(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = color.copy(alpha = 0.08f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun TextButtonBadge(text: String, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier.height(34.dp)
    ) {
        Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelSmall)
    }
}

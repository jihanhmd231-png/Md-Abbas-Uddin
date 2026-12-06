package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AreaEntity
import com.example.data.local.ClusterEntity
import com.example.data.local.RouteEntity
import com.example.data.local.SaleEntryEntity
import com.example.data.local.ShopEntity
import com.example.data.local.StaffProfileEntity
import com.example.data.model.BangladeshLocations
import com.example.data.model.PaymentStatus
import com.example.data.model.PricingEngine
import com.example.data.model.ProductId
import com.example.data.model.ProductPricingConfig
import com.example.data.model.SaleQuantities
import com.example.data.model.UllashOfferMode
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.StatusCashText
import com.example.ui.theme.StatusDueText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleEntryModalSheet(
    editingSale: SaleEntryEntity?,
    preselectedShop: ShopEntity?,
    shops: List<ShopEntity>,
    areas: List<AreaEntity>,
    routes: List<RouteEntity>,
    clusters: List<ClusterEntity>,
    activeProfile: StaffProfileEntity?,
    lastRouteName: String,
    lastClusterName: String,
    pricingConfig: ProductPricingConfig,
    onSaveShopAndSale: (newShop: ShopEntity?, sale: SaleEntryEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = editingSale != null

    var createNewShop by remember {
        mutableStateOf(editingSale == null && preselectedShop == null && shops.isEmpty())
    }

    var selectedShop by remember {
        mutableStateOf(
            preselectedShop
                ?: editingSale?.let { s -> shops.firstOrNull { it.id == s.shopId } }
                ?: shops.firstOrNull()
        )
    }

    // New shop fields with smart defaults (profile default Div/Dist/Area + last used Route/Cluster)
    var newShopName by remember { mutableStateOf("") }
    var newShopPhone by remember { mutableStateOf("") }
    var newShopDivision by remember {
        mutableStateOf(activeProfile?.defaultDivision?.ifBlank { "ঢাকা" } ?: "ঢাকা")
    }
    var newShopDistrict by remember {
        mutableStateOf(activeProfile?.defaultDistrict?.ifBlank { "ঢাকা" } ?: "ঢাকা")
    }
    var newShopArea by remember {
        mutableStateOf(
            activeProfile?.defaultArea?.ifBlank { areas.firstOrNull()?.name ?: "" }
                ?: areas.firstOrNull()?.name.orEmpty()
        )
    }
    var newShopRoute by remember {
        mutableStateOf(
            lastRouteName.ifBlank { routes.firstOrNull()?.name ?: "" }
        )
    }
    var newShopCluster by remember {
        mutableStateOf(
            lastClusterName.ifBlank { clusters.firstOrNull()?.name ?: "" }
        )
    }

    var quantities by remember {
        mutableStateOf(editingSale?.toQuantities() ?: SaleQuantities())
    }
    var rainEmptyPackets by remember { mutableStateOf(editingSale?.rainEmptyPackets ?: 0) }
    var ullashEmptyPackets by remember { mutableStateOf(editingSale?.ullashEmptyPackets ?: 0) }
    var ullashOfferMode by remember {
        mutableStateOf(
            editingSale?.let { UllashOfferMode.fromKey(it.ullashOfferMode) }
                ?: UllashOfferMode.FREE_STICKS
        )
    }
    var ullashPacketValueText by remember {
        mutableStateOf(
            PricingEngine.formatAmount(
                editingSale?.ullashPacketPrintedValue ?: pricingConfig.ullashDefaultPacketPrintedValue
            )
        )
    }
    var paymentStatus by remember {
        mutableStateOf(
            editingSale?.let { PaymentStatus.fromKey(it.paymentStatus) } ?: PaymentStatus.CASH
        )
    }
    var partialCashText by remember {
        mutableStateOf(
            if (editingSale != null && editingSale.paymentStatus == PaymentStatus.DUE.key && editingSale.cashPaid > 0) {
                PricingEngine.formatAmount(editingSale.cashPaid)
            } else {
                ""
            }
        )
    }
    var collectorRole by remember {
        mutableStateOf(editingSale?.collectedByRole ?: activeProfile?.role ?: "SR")
    }

    val packetPrintedValue = ullashPacketValueText.toDoubleOrNull()
        ?: pricingConfig.ullashDefaultPacketPrintedValue

    val calc = remember(
        quantities,
        rainEmptyPackets,
        ullashEmptyPackets,
        ullashOfferMode,
        packetPrintedValue,
        pricingConfig
    ) {
        PricingEngine.calculateSaleTotal(
            quantities = quantities,
            rainEmptyPackets = rainEmptyPackets,
            ullashEmptyPackets = ullashEmptyPackets,
            ullashOfferMode = ullashOfferMode,
            ullashPacketPrintedValue = packetPrintedValue,
            config = pricingConfig
        )
    }

    val partialPaidAmount = partialCashText.toDoubleOrNull()?.coerceIn(0.0, calc.netPayable) ?: 0.0
    val effectiveCashPaid = when (paymentStatus) {
        PaymentStatus.CASH, PaymentStatus.BILL_PAID -> calc.netPayable
        PaymentStatus.DUE -> PricingEngine.round2(partialPaidAmount)
    }
    val effectiveDueAmount = PricingEngine.round2((calc.netPayable - effectiveCashPaid).coerceAtLeast(0.0))

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditing) "বিক্রি এডিট করুন" else "নতুন বিক্রি যোগ করুন",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন")
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Shop Selection or New Shop
                if (!isEditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "দোকান নির্বাচন",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (shops.isNotEmpty()) {
                            TextButton(onClick = { createNewShop = !createNewShop }) {
                                Icon(Icons.Default.AddBusiness, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(if (createNewShop) "আগের দোকান বাছুন" else "+ নতুন দোকান")
                            }
                        }
                    }
                }

                if (createNewShop && !isEditing) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newShopName,
                                onValueChange = { newShopName = it },
                                label = { Text("দোকানের নাম *") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("new_shop_name_input")
                            )
                            OutlinedTextField(
                                value = newShopPhone,
                                onValueChange = { newShopPhone = it },
                                label = { Text("মোবাইল নম্বর") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LabeledDropdown(
                                    label = "বিভাগ",
                                    selectedValue = newShopDivision,
                                    options = BangladeshLocations.allDivisionNames,
                                    onSelected = {
                                        newShopDivision = it
                                        newShopDistrict = BangladeshLocations.districtsFor(it).first()
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                LabeledDropdown(
                                    label = "জেলা",
                                    selectedValue = newShopDistrict,
                                    options = BangladeshLocations.districtsFor(newShopDivision),
                                    onSelected = { newShopDistrict = it },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newShopArea,
                                    onValueChange = { newShopArea = it },
                                    label = { Text("এরিয়া") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = newShopRoute,
                                    onValueChange = { newShopRoute = it },
                                    label = { Text("রুট (অটো-সেভ)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = newShopCluster,
                                onValueChange = { newShopCluster = it },
                                label = { Text("ক্লাস্টার (অটো-সেভ)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else if (isEditing && editingSale != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = editingSale.shopName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${editingSale.areaName} • ${editingSale.routeName} • ${editingSale.clusterName}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                } else {
                    LabeledDropdown(
                        label = "দোকানের নাম",
                        selectedValue = selectedShop?.let { "${it.name} (${it.routeName})" } ?: "",
                        options = shops.map { "${it.name} (${it.routeName})" },
                        onSelected = { picked ->
                            selectedShop = shops.firstOrNull { "${it.name} (${it.routeName})" == picked }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                HorizontalDivider()

                Text(
                    text = "পণ্যের পরিমাণ (স্টিক)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                // All 9 products with quick +/- buttons
                ProductId.entries.forEach { product ->
                    val qty = quantities.get(product)
                    val linePrice = PricingEngine.calculateProductPrice(product, qty, pricingConfig)
                    ProductQuantityCard(
                        product = product,
                        quantity = qty,
                        linePrice = linePrice,
                        onQuantityChange = { newQty ->
                            quantities = quantities.withProduct(product, newQty)
                        }
                    )
                }

                // Rain 10 Empty Packet Offer
                Card(
                    colors = CardDefaults.cardColors(containerColor = AmberContainer.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "রেইন ১০ খালি প্যাকেট অফার (১ খালি প্যাকেট = ${pricingConfig.rain10FreePerEmptyPacket} স্টিক ফ্রি)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AmberOnContainer
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = if (rainEmptyPackets == 0) "" else rainEmptyPackets.toString(),
                                onValueChange = {
                                    rainEmptyPackets = it.toIntOrNull()?.coerceAtLeast(0) ?: 0
                                },
                                label = { Text("খালি প্যাকেট") },
                                placeholder = { Text("0") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.width(120.dp)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                listOf(-1, 1, 5, 10).forEach { delta ->
                                    QuickStepChip(delta = delta) {
                                        rainEmptyPackets = (rainEmptyPackets + delta).coerceAtLeast(0)
                                    }
                                }
                            }
                        }
                        if (calc.rainFreeSticks > 0) {
                            Text(
                                text = "ফ্রি পাবেন: ${calc.rainFreeSticks} স্টিক রেইন ১০",
                                style = MaterialTheme.typography.labelLarge,
                                color = StatusCashText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Ullash Empty Packet Offer
                Card(
                    colors = CardDefaults.cardColors(containerColor = AmberContainer.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "উল্লাস খালি প্যাকেট অফার (৫ প্যাকেট = ${pricingConfig.ullashFreeSticksPer5Packets} স্টিক ফ্রি অথবা টাকা বাদ)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AmberOnContainer
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = if (ullashEmptyPackets == 0) "" else ullashEmptyPackets.toString(),
                                onValueChange = {
                                    ullashEmptyPackets = it.toIntOrNull()?.coerceAtLeast(0) ?: 0
                                },
                                label = { Text("খালি প্যাকেট") },
                                placeholder = { Text("0") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.width(120.dp)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                listOf(-1, 1, 5, 10).forEach { delta ->
                                    QuickStepChip(delta = delta) {
                                        ullashEmptyPackets = (ullashEmptyPackets + delta).coerceAtLeast(0)
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = ullashOfferMode == UllashOfferMode.FREE_STICKS,
                                onClick = { ullashOfferMode = UllashOfferMode.FREE_STICKS },
                                label = { Text("ফ্রি স্টিক নিন") }
                            )
                            FilterChip(
                                selected = ullashOfferMode == UllashOfferMode.CASH_DEDUCTION,
                                onClick = { ullashOfferMode = UllashOfferMode.CASH_DEDUCTION },
                                label = { Text("নগদ টাকা বাদ দিন") }
                            )
                        }

                        if (ullashOfferMode == UllashOfferMode.CASH_DEDUCTION) {
                            OutlinedTextField(
                                value = ullashPacketValueText,
                                onValueChange = { ullashPacketValueText = it },
                                label = { Text("প্যাকেটে লেখা মূল্য (প্রতি প্যাকেট ৳)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        calc.ullashSuggestionText?.let { suggestion ->
                            Text(
                                text = suggestion,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Payment Status
                Text(
                    text = "পেমেন্ট স্ট্যাটাস",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PaymentStatus.entries.forEach { st ->
                        FilterChip(
                            selected = paymentStatus == st,
                            onClick = { paymentStatus = st },
                            label = { Text(st.banglaLabel) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sale_status_${st.key}")
                        )
                    }
                }

                if (paymentStatus == PaymentStatus.DUE) {
                    OutlinedTextField(
                        value = partialCashText,
                        onValueChange = { partialCashText = it },
                        label = { Text("আংশিক নগদ জমা (যদি থাকে, ৳)") },
                        placeholder = { Text("0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (paymentStatus == PaymentStatus.BILL_PAID) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("বিল আদায় করেছেন:", style = MaterialTheme.typography.labelLarge)
                        listOf("SR", "VP").forEach { role ->
                            FilterChip(
                                selected = collectorRole == role,
                                onClick = { collectorRole = role },
                                label = { Text(role) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }

            // Sticky Live Total Footer
            Surface(
                tonalElevation = 4.dp,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp, top = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "মোট টাকা: ${PricingEngine.formatTaka(calc.netPayable)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (calc.ullashCashDeduction > 0) {
                                Text(
                                    text = "খালি প্যাকেট বাবদ বাদ: -${PricingEngine.formatTaka(calc.ullashCashDeduction)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusCashText
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "নগদ: ${PricingEngine.formatTaka(effectiveCashPaid)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = StatusCashText,
                                fontWeight = FontWeight.Bold
                            )
                            if (effectiveDueAmount > 0) {
                                Text(
                                    text = "বাকি: ${PricingEngine.formatTaka(effectiveDueAmount)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = StatusDueText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    val canSave = quantities.totalSticks() > 0 &&
                        (isEditing || !createNewShop && selectedShop != null || createNewShop && newShopName.isNotBlank())

                    Button(
                        onClick = {
                            val newShopEntity = if (!isEditing && createNewShop) {
                                ShopEntity(
                                    name = newShopName.trim(),
                                    phone = newShopPhone.trim(),
                                    division = newShopDivision,
                                    district = newShopDistrict,
                                    areaName = newShopArea.trim(),
                                    routeName = newShopRoute.trim(),
                                    clusterName = newShopCluster.trim()
                                )
                            } else null

                            val targetShop = newShopEntity ?: selectedShop
                            val saleEntity = SaleEntryEntity(
                                id = editingSale?.id ?: 0L,
                                shopId = targetShop?.id ?: editingSale?.shopId ?: 0L,
                                shopName = targetShop?.name ?: editingSale?.shopName.orEmpty(),
                                shopPhone = targetShop?.phone ?: editingSale?.shopPhone.orEmpty(),
                                areaName = targetShop?.areaName ?: editingSale?.areaName.orEmpty(),
                                routeName = targetShop?.routeName ?: editingSale?.routeName.orEmpty(),
                                clusterName = targetShop?.clusterName ?: editingSale?.clusterName.orEmpty(),
                                ab10 = quantities.ab10,
                                ab12 = quantities.ab12,
                                ab25 = quantities.ab25,
                                akijKing = quantities.akijKing,
                                polli25 = quantities.polli25,
                                prime10 = quantities.prime10,
                                prime20 = quantities.prime20,
                                rain10 = quantities.rain10,
                                ullash = quantities.ullash,
                                rainEmptyPackets = rainEmptyPackets,
                                rainFreeSticks = calc.rainFreeSticks,
                                ullashEmptyPackets = ullashEmptyPackets,
                                ullashOfferMode = ullashOfferMode.key,
                                ullashPacketPrintedValue = packetPrintedValue,
                                ullashFreeSticks = calc.ullashFreeSticks,
                                ullashCashDeduction = calc.ullashCashDeduction,
                                totalBill = calc.netPayable,
                                cashPaid = effectiveCashPaid,
                                dueAmount = effectiveDueAmount,
                                paymentStatus = paymentStatus.key,
                                collectedByRole = if (paymentStatus == PaymentStatus.BILL_PAID) collectorRole else null,
                                collectedByName = if (paymentStatus == PaymentStatus.BILL_PAID) activeProfile?.name else null,
                                createdByRole = editingSale?.createdByRole ?: activeProfile?.role ?: "SR",
                                createdByName = editingSale?.createdByName ?: activeProfile?.name.orEmpty(),
                                dayClosingId = editingSale?.dayClosingId,
                                timestamp = editingSale?.timestamp ?: System.currentTimeMillis(),
                                isSample = editingSale?.isSample ?: false
                            )
                            onSaveShopAndSale(newShopEntity, saleEntity)
                        },
                        enabled = canSave,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_sale_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isEditing) "আপডেট সংরক্ষণ করুন" else "খাতায় সেভ করুন")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductQuantityCard(
    product: ProductId,
    quantity: Int,
    linePrice: Double,
    onQuantityChange: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (quantity > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        ),
        color = if (quantity > 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.18f)
        else MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.banglaName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = product.defaultPackHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (linePrice > 0) {
                        Text(
                            text = PricingEngine.formatTaka(linePrice),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    OutlinedTextField(
                        value = if (quantity == 0) "" else quantity.toString(),
                        onValueChange = { txt ->
                            onQuantityChange(txt.toIntOrNull()?.coerceAtLeast(0) ?: 0)
                        },
                        placeholder = { Text("0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .width(86.dp)
                            .testTag("qty_input_${product.key}")
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                product.quickDeltas.forEach { delta ->
                    QuickStepChip(delta = delta) {
                        onQuantityChange((quantity + delta).coerceAtLeast(0))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickStepChip(delta: Int, onClick: () -> Unit) {
    val isMinus = delta < 0
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(
            1.dp,
            if (isMinus) MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        modifier = Modifier.height(34.dp)
    ) {
        Text(
            text = if (delta > 0) "+$delta" else "$delta",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (isMinus) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ShopEntity
import com.example.data.model.BangladeshLocations
import com.example.data.model.PricingEngine
import com.example.ui.components.LabeledDropdown
import com.example.ui.components.dialPhoneNumber
import com.example.ui.state.LedgerUiState
import com.example.ui.theme.StatusCashText
import com.example.ui.theme.StatusDueText

@Composable
fun ShopsAndLocationsScreen(
    state: LedgerUiState,
    onOpenShopProfile: (ShopEntity) -> Unit,
    onSaveShop: (ShopEntity) -> Unit,
    onDeleteShop: (ShopEntity) -> Unit,
    onAddArea: (division: String, district: String, name: String) -> Unit,
    onAddRoute: (areaId: Long, name: String) -> Unit,
    onAddCluster: (routeId: Long, name: String) -> Unit,
    onDeleteArea: (Long) -> Unit,
    onDeleteRoute: (Long) -> Unit,
    onDeleteCluster: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var subTab by remember { mutableStateOf(0) } // 0 = Shops, 1 = Locations
    var showAddShopDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                label = { Text("দোকানের তালিকা (${state.filteredShops.size})") },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                label = { Text("এরিয়া > রুট > ক্লাস্টার") },
                modifier = Modifier.weight(1f)
            )
        }

        if (subTab == 0) {
            Button(
                onClick = { showAddShopDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_shop_button")
            ) {
                Icon(Icons.Default.AddBusiness, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("নতুন দোকান যোগ করুন")
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.filteredShops, key = { it.id }) { shop ->
                    val shopDue = state.allSales
                        .filter { it.shopId == shop.id || it.shopName == shop.name }
                        .sumOf { it.dueAmount }

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenShopProfile(shop) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    Icons.Default.Store,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = shop.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = listOf(shop.division, shop.district, shop.areaName, shop.routeName, shop.clusterName)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" > "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (shopDue > 0) {
                                    Text(
                                        text = "মোট বাকি: ${PricingEngine.formatTaka(shopDue)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StatusDueText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (shop.phone.isNotBlank()) {
                                IconButton(onClick = { dialPhoneNumber(context, shop.phone) }) {
                                    Icon(
                                        Icons.Default.Call,
                                        contentDescription = "কল করুন",
                                        tint = StatusCashText
                                    )
                                }
                            }

                            IconButton(onClick = { onDeleteShop(shop) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "মুছুন",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LocationHierarchyManager(
                state = state,
                onAddArea = onAddArea,
                onAddRoute = onAddRoute,
                onAddCluster = onAddCluster,
                onDeleteArea = onDeleteArea,
                onDeleteRoute = onDeleteRoute,
                onDeleteCluster = onDeleteCluster,
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showAddShopDialog) {
        AddShopDialog(
            state = state,
            onDismiss = { showAddShopDialog = false },
            onSave = { shop ->
                onSaveShop(shop)
                showAddShopDialog = false
            }
        )
    }
}

@Composable
private fun LocationHierarchyManager(
    state: LedgerUiState,
    onAddArea: (String, String, String) -> Unit,
    onAddRoute: (Long, String) -> Unit,
    onAddCluster: (Long, String) -> Unit,
    onDeleteArea: (Long) -> Unit,
    onDeleteRoute: (Long) -> Unit,
    onDeleteCluster: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDiv by remember {
        mutableStateOf(state.activeProfile?.defaultDivision ?: "ঢাকা")
    }
    var selectedDist by remember {
        mutableStateOf(state.activeProfile?.defaultDistrict ?: "ঢাকা")
    }
    var newAreaName by remember { mutableStateOf("") }
    var selectedAreaId by remember(state.areas) {
        mutableStateOf(state.areas.firstOrNull()?.id ?: 0L)
    }
    var newRouteName by remember { mutableStateOf("") }
    var selectedRouteId by remember(state.routes, selectedAreaId) {
        mutableStateOf(
            state.routes.firstOrNull { it.areaId == selectedAreaId }?.id
                ?: state.routes.firstOrNull()?.id ?: 0L
        )
    }
    var newClusterName by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Division & District Info + Add Area
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "১. বিভাগ (৮টি) ও জেলা (৬৪টি) অনুযায়ী এরিয়া তৈরি",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LabeledDropdown(
                            label = "বিভাগ",
                            selectedValue = selectedDiv,
                            options = BangladeshLocations.allDivisionNames,
                            onSelected = {
                                selectedDiv = it
                                selectedDist = BangladeshLocations.districtsFor(it).first()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        LabeledDropdown(
                            label = "জেলা",
                            selectedValue = selectedDist,
                            options = BangladeshLocations.districtsFor(selectedDiv),
                            onSelected = { selectedDist = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newAreaName,
                            onValueChange = { newAreaName = it },
                            label = { Text("নতুন এরিয়ার নাম") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (newAreaName.isNotBlank()) {
                                    onAddArea(selectedDiv, selectedDist, newAreaName)
                                    newAreaName = ""
                                }
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("যোগ")
                        }
                    }

                    state.areas.forEach { area ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedAreaId = area.id }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = if (area.id == selectedAreaId) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${area.name} (${area.division} > ${area.district})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (area.id == selectedAreaId) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                            IconButton(onClick = { onDeleteArea(area.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "মুছুন", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // Add Route under selected Area
        item {
            val selectedArea = state.areas.firstOrNull { it.id == selectedAreaId }
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "২. রুট তৈরি (${selectedArea?.name ?: "এরিয়া বাছুন"})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (state.areas.isNotEmpty()) {
                        LabeledDropdown(
                            label = "এরিয়া নির্বাচন",
                            selectedValue = selectedArea?.name ?: "",
                            options = state.areas.map { it.name },
                            onSelected = { name ->
                                selectedAreaId = state.areas.firstOrNull { it.name == name }?.id ?: 0L
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newRouteName,
                            onValueChange = { newRouteName = it },
                            label = { Text("নতুন রুটের নাম") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            enabled = selectedAreaId > 0L && newRouteName.isNotBlank(),
                            onClick = {
                                onAddRoute(selectedAreaId, newRouteName)
                                newRouteName = ""
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("যোগ")
                        }
                    }
                    state.routes.filter { it.areaId == selectedAreaId }.forEach { route ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedRouteId = route.id }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "• ${route.name}",
                                fontWeight = if (route.id == selectedRouteId) FontWeight.Bold else FontWeight.Normal
                            )
                            IconButton(onClick = { onDeleteRoute(route.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "মুছুন", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // Add Cluster under selected Route
        item {
            val areaRoutes = state.routes.filter { it.areaId == selectedAreaId }
            val selectedRoute = state.routes.firstOrNull { it.id == selectedRouteId }
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "৩. ক্লাস্টার তৈরি (${selectedRoute?.name ?: "রুট বাছুন"})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (areaRoutes.isNotEmpty()) {
                        LabeledDropdown(
                            label = "রুট নির্বাচন",
                            selectedValue = selectedRoute?.name ?: "",
                            options = areaRoutes.map { it.name },
                            onSelected = { name ->
                                selectedRouteId = areaRoutes.firstOrNull { it.name == name }?.id ?: 0L
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newClusterName,
                            onValueChange = { newClusterName = it },
                            label = { Text("নতুন ক্লাস্টারের নাম") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            enabled = selectedRouteId > 0L && newClusterName.isNotBlank(),
                            onClick = {
                                onAddCluster(selectedRouteId, newClusterName)
                                newClusterName = ""
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("যোগ")
                        }
                    }
                    state.clusters.filter { it.routeId == selectedRouteId }.forEach { cluster ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("• ${cluster.name}")
                            IconButton(onClick = { onDeleteCluster(cluster.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "মুছুন", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddShopDialog(
    state: LedgerUiState,
    onDismiss: () -> Unit,
    onSave: (ShopEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var division by remember {
        mutableStateOf(state.activeProfile?.defaultDivision?.ifBlank { "ঢাকা" } ?: "ঢাকা")
    }
    var district by remember {
        mutableStateOf(state.activeProfile?.defaultDistrict?.ifBlank { "ঢাকা" } ?: "ঢাকা")
    }
    var areaName by remember {
        mutableStateOf(
            state.activeProfile?.defaultArea?.ifBlank { state.areas.firstOrNull()?.name ?: "" }
                ?: state.areas.firstOrNull()?.name.orEmpty()
        )
    }
    var routeName by remember {
        mutableStateOf(state.prefs.lastRouteName.ifBlank { state.routes.firstOrNull()?.name ?: "" })
    }
    var clusterName by remember {
        mutableStateOf(state.prefs.lastClusterName.ifBlank { state.clusters.firstOrNull()?.name ?: "" })
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন দোকান যোগ করুন", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("দোকানের নাম *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("মোবাইল নম্বর") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabeledDropdown(
                        label = "বিভাগ",
                        selectedValue = division,
                        options = BangladeshLocations.allDivisionNames,
                        onSelected = {
                            division = it
                            district = BangladeshLocations.districtsFor(it).first()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    LabeledDropdown(
                        label = "জেলা",
                        selectedValue = district,
                        options = BangladeshLocations.districtsFor(division),
                        onSelected = { district = it },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = areaName,
                    onValueChange = { areaName = it },
                    label = { Text("এরিয়া") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = routeName,
                        onValueChange = { routeName = it },
                        label = { Text("রুট") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = clusterName,
                        onValueChange = { clusterName = it },
                        label = { Text("ক্লাস্টার") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        ShopEntity(
                            name = name.trim(),
                            phone = phone.trim(),
                            division = division,
                            district = district,
                            areaName = areaName.trim(),
                            routeName = routeName.trim(),
                            clusterName = clusterName.trim()
                        )
                    )
                },
                enabled = name.isNotBlank()
            ) {
                Text("সংরক্ষণ")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.StaffProfileEntity
import com.example.data.model.BangladeshLocations
import com.example.data.model.PricingEngine
import com.example.data.model.ProductPricingConfig
import com.example.ui.components.LabeledDropdown
import com.example.ui.state.LedgerUiState
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsAndProfileScreen(
    state: LedgerUiState,
    exportedBackupJson: String?,
    onSwitchProfile: (Long) -> Unit,
    onSaveProfile: (StaffProfileEntity) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onSavePricing: (ProductPricingConfig) -> Unit,
    onResetPricing: () -> Unit,
    onRequestClearSample: () -> Unit,
    onExportBackup: () -> Unit,
    onDismissBackupDialog: () -> Unit,
    onImportBackup: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var showProfileDialog by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<StaffProfileEntity?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }

    var editableConfig by remember(state.pricingConfig) { mutableStateOf(state.pricingConfig) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. SR & VP Profiles Section
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "SR এবং VP প্রোফাইল",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                editingProfile = null
                                showProfileDialog = true
                            },
                            modifier = Modifier.testTag("add_profile_button")
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("নতুন")
                        }
                    }

                    state.profiles.forEach { profile ->
                        val isActive = state.activeProfile?.id == profile.id
                        Surface(
                            color = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(12.dp),
                            border = if (isActive) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSwitchProfile(profile.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${profile.role}: ${profile.name}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "ডিফল্ট: ${profile.defaultDivision} > ${profile.defaultDistrict} > ${profile.defaultArea}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isActive) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = "সক্রিয়",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (state.profiles.size > 1) {
                                        IconButton(onClick = { onDeleteProfile(profile.id) }) {
                                            Icon(
                                                Icons.Default.DeleteForever,
                                                contentDescription = "মুছুন",
                                                tint = MaterialTheme.colorScheme.error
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

        // 2. Local Backup & Sample Data Clear
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "অফলাইন ব্যাকআপ ও নমুনা ডেটা",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    val lastBackupStr = if (state.prefs.lastBackupAt > 0L) {
                        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                            .format(Date(state.prefs.lastBackupAt))
                    } else {
                        "এখনও ব্যাকআপ নেওয়া হয়নি"
                    }
                    Text(
                        text = "সর্বশেষ ব্যাকআপ: $lastBackupStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onExportBackup,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ব্যাকআপ নিন")
                        }
                        OutlinedButton(
                            onClick = { showImportDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("রিস্টোর করুন")
                        }
                    }

                    if (state.hasSampleData) {
                        HorizontalDivider()
                        Surface(
                            color = AmberContainer,
                            contentColor = AmberOnContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "শুরুতে দেখার জন্য নমুনা ডেটা যুক্ত করা আছে। আসল কাজ শুরুর আগে এক ক্লিকে মুছে ফেলতে পারেন।",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Button(
                                    onClick = onRequestClearSample,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("clear_sample_settings_btn")
                                ) {
                                    Icon(Icons.Default.DeleteForever, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("সব নমুনা ডেটা মুছুন")
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Dynamic Product Pricing Settings
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.PriceChange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "পণ্যের মূল্য সেটিংস (BDT)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(onClick = onResetPricing) {
                            Icon(Icons.Default.RestartAlt, contentDescription = "ডিফল্ট রিসেট")
                        }
                    }

                    PriceFieldRow(
                        label = "এবি ১০ (${editableConfig.ab10PackSize} স্টিক)",
                        value = editableConfig.ab10Rate,
                        onValueChange = { editableConfig = editableConfig.copy(ab10Rate = it) }
                    )
                    PriceFieldRow(
                        label = "এবি ১২ (${editableConfig.ab12PackSize} স্টিক)",
                        value = editableConfig.ab12Rate,
                        onValueChange = { editableConfig = editableConfig.copy(ab12Rate = it) }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PriceFieldRow(
                            label = "এবি ২৫ (৫০০ স্টিক)",
                            value = editableConfig.ab25Rate500,
                            onValueChange = { editableConfig = editableConfig.copy(ab25Rate500 = it) },
                            modifier = Modifier.weight(1f)
                        )
                        PriceFieldRow(
                            label = "এবি ২৫ (২৫০ স্টিক)",
                            value = editableConfig.ab25Rate250,
                            onValueChange = { editableConfig = editableConfig.copy(ab25Rate250 = it) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    PriceFieldRow(
                        label = "আকিজ কিং (${editableConfig.akijKingPackSize} স্টিক)",
                        value = editableConfig.akijKingRate,
                        onValueChange = { editableConfig = editableConfig.copy(akijKingRate = it) }
                    )
                    PriceFieldRow(
                        label = "পল্লী ২৫ (${editableConfig.polli25PackSize} স্টিক)",
                        value = editableConfig.polli25Rate,
                        onValueChange = { editableConfig = editableConfig.copy(polli25Rate = it) }
                    )

                    Text("প্রাইম ১০ রেট", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PriceFieldRow("২১০ স্টিক", editableConfig.prime10Rate210, { editableConfig = editableConfig.copy(prime10Rate210 = it) }, Modifier.weight(1f))
                        PriceFieldRow("১১০ স্টিক", editableConfig.prime10Rate110, { editableConfig = editableConfig.copy(prime10Rate110 = it) }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PriceFieldRow("৫০ স্টিক", editableConfig.prime10Rate50, { editableConfig = editableConfig.copy(prime10Rate50 = it) }, Modifier.weight(1f))
                        PriceFieldRow("১০ স্টিক (<৫০)", editableConfig.prime10Rate10, { editableConfig = editableConfig.copy(prime10Rate10 = it) }, Modifier.weight(1f))
                    }

                    Text("প্রাইম ২০ রেট", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PriceFieldRow("২১০ স্টিক", editableConfig.prime20Rate210, { editableConfig = editableConfig.copy(prime20Rate210 = it) }, Modifier.weight(1f))
                        PriceFieldRow("১১০ স্টিক", editableConfig.prime20Rate110, { editableConfig = editableConfig.copy(prime20Rate110 = it) }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PriceFieldRow("৫০ স্টিক", editableConfig.prime20Rate50, { editableConfig = editableConfig.copy(prime20Rate50 = it) }, Modifier.weight(1f))
                        PriceFieldRow("১০ স্টিক (<৫০)", editableConfig.prime20Rate10, { editableConfig = editableConfig.copy(prime20Rate10 = it) }, Modifier.weight(1f))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PriceFieldRow(
                            label = "রেইন ১০ (১০ স্টিক)",
                            value = editableConfig.rain10Rate,
                            onValueChange = { editableConfig = editableConfig.copy(rain10Rate = it) },
                            modifier = Modifier.weight(1f)
                        )
                        IntFieldRow(
                            label = "রেইন ফ্রি/প্যাকেট",
                            value = editableConfig.rain10FreePerEmptyPacket,
                            onValueChange = { editableConfig = editableConfig.copy(rain10FreePerEmptyPacket = it) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PriceFieldRow(
                            label = "উল্লাস (৩০০ স্টিক)",
                            value = editableConfig.ullashRate,
                            onValueChange = { editableConfig = editableConfig.copy(ullashRate = it) },
                            modifier = Modifier.weight(1f)
                        )
                        PriceFieldRow(
                            label = "উল্লাস প্যাকেট মূল্য",
                            value = editableConfig.ullashDefaultPacketPrintedValue,
                            onValueChange = { editableConfig = editableConfig.copy(ullashDefaultPacketPrintedValue = it) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = { onSavePricing(editableConfig) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_pricing_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("দামের তালিকা সংরক্ষণ করুন")
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        ProfileEditorDialog(
            initial = editingProfile,
            onDismiss = { showProfileDialog = false },
            onSave = { p ->
                onSaveProfile(p)
                showProfileDialog = false
            }
        )
    }

    if (exportedBackupJson != null) {
        AlertDialog(
            onDismissRequest = onDismissBackupDialog,
            title = { Text("ব্যাকআপ JSON প্রস্তুত", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "নিচের ব্যাকআপ কোড কপি করে বা শেয়ার করে নিরাপদ জায়গায় রাখুন।",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = exportedBackupJson.take(500) + if (exportedBackupJson.length > 500) "\n..." else "",
                        onValueChange = {},
                        readOnly = true,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(exportedBackupJson))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("কপি")
                        }
                        Button(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, exportedBackupJson)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "আকিজ খাতা ব্যাকআপ শেয়ার"))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("শেয়ার")
                        }
                    }
                }
            },
            confirmButton = {
                OutlinedButton(onClick = onDismissBackupDialog) { Text("বন্ধ করুন") }
            }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("ব্যাকআপ রিস্টোর করুন", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    label = { Text("ব্যাকআপ JSON এখানে পেস্ট করুন") },
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportBackup(importText)
                        importText = ""
                        showImportDialog = false
                    },
                    enabled = importText.isNotBlank()
                ) {
                    Text("রিস্টোর")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showImportDialog = false }) { Text("বাতিল") }
            }
        )
    }
}

@Composable
private fun PriceFieldRow(
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember(value) { mutableStateOf(PricingEngine.formatAmount(value)) }
    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
            it.toDoubleOrNull()?.let(onValueChange)
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun IntFieldRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember(value) { mutableStateOf(value.toString()) }
    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
            it.toIntOrNull()?.let(onValueChange)
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun ProfileEditorDialog(
    initial: StaffProfileEntity?,
    onDismiss: () -> Unit,
    onSave: (StaffProfileEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var role by remember { mutableStateOf(initial?.role ?: "SR") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var division by remember { mutableStateOf(initial?.defaultDivision ?: "ঢাকা") }
    var district by remember { mutableStateOf(initial?.defaultDistrict ?: "ঢাকা") }
    var area by remember { mutableStateOf(initial?.defaultArea ?: "সাভার") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("SR / VP প্রোফাইল", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("SR", "VP").forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("নাম *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("ফোন নম্বর") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabeledDropdown(
                        label = "ডিফল্ট বিভাগ",
                        selectedValue = division,
                        options = BangladeshLocations.allDivisionNames,
                        onSelected = {
                            division = it
                            district = BangladeshLocations.districtsFor(it).first()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    LabeledDropdown(
                        label = "ডিফল্ট জেলা",
                        selectedValue = district,
                        options = BangladeshLocations.districtsFor(division),
                        onSelected = { district = it },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it },
                    label = { Text("ডিফল্ট এরিয়া") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        StaffProfileEntity(
                            id = initial?.id ?: 0L,
                            name = name.trim(),
                            role = role,
                            phone = phone.trim(),
                            defaultDivision = division,
                            defaultDistrict = district,
                            defaultArea = area.trim()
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

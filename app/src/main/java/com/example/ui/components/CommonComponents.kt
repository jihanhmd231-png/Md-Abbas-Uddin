package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.StaffProfileEntity
import com.example.data.model.PaymentStatus
import com.example.data.model.PricingEngine
import com.example.ui.state.DashboardMetrics
import com.example.ui.state.PendingConfirmation
import com.example.ui.theme.StatusBillPaidBg
import com.example.ui.theme.StatusBillPaidText
import com.example.ui.theme.StatusCashBg
import com.example.ui.theme.StatusCashText
import com.example.ui.theme.StatusDueBg
import com.example.ui.theme.StatusDueText

fun dialPhoneNumber(context: Context, phone: String) {
    val cleaned = phone.trim().replace(Regex("[^0-9+]"), "")
    if (cleaned.isNotEmpty()) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
        context.startActivity(intent)
    }
}

@Composable
fun PaymentStatusBadge(
    statusKey: String,
    collectedByRole: String?,
    dueAmount: Double,
    scale: Float = 1f,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = PaymentStatus.fromKey(statusKey)
    val (bg, fg, label) = when (status) {
        PaymentStatus.CASH -> Triple(StatusCashBg, StatusCashText, "নগদ")
        PaymentStatus.DUE -> Triple(
            StatusDueBg,
            StatusDueText,
            if (dueAmount > 0) "বাকি ${PricingEngine.formatAmount(dueAmount)}৳" else "বাকি"
        )
        PaymentStatus.BILL_PAID -> {
            val by = if (!collectedByRole.isNullOrBlank()) " ($collectedByRole)" else ""
            Triple(StatusBillPaidBg, StatusBillPaidText, "বিল পে$by")
        }
    }

    Surface(
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
        modifier = modifier
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = (11f * scale).coerceIn(9f, 15f).sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = (6.dp * scale), vertical = (4.dp * scale))
        )
    }
}

@Composable
fun ConfirmationModal(
    pending: PendingConfirmation,
    activeProfile: StaffProfileEntity?,
    metrics: DashboardMetrics,
    onConfirm: (collectorRole: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedCollectorRole by remember(pending, activeProfile) {
        mutableStateOf(activeProfile?.role ?: "SR")
    }

    val isDestructive = pending is PendingConfirmation.DeleteSale ||
        pending is PendingConfirmation.DeleteShop ||
        pending is PendingConfirmation.DeleteDeposit ||
        pending is PendingConfirmation.ClearSampleData

    val titleText = "আপনি কি নিশ্চিত?"

    val bodyContent: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (pending) {
                is PendingConfirmation.DeleteSale -> {
                    Text(
                        "‘${pending.sale.shopName}’ দোকানের ${PricingEngine.formatTaka(pending.sale.totalBill)} টাকার বিক্রয়ের হিসাবটি স্থায়ীভাবে মুছে ফেলা হবে।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                is PendingConfirmation.DeleteShop -> {
                    Text(
                        "‘${pending.shop.name}’ দোকানটি ডিরেক্টরি থেকে মুছে ফেলা হবে।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                is PendingConfirmation.DeleteDeposit -> {
                    Text(
                        "${PricingEngine.formatTaka(pending.deposit.amount)} টাকার অফিস জমা এন্ট্রিটি মুছে ফেলা হবে।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                is PendingConfirmation.ClearSampleData -> {
                    Text(
                        "শুরুতে দেওয়া সব নমুনা দোকান, নমুনা বিক্রি, স্টক ও অফিস জমা মুছে ফেলা হবে যাতে আপনি আপনার আসল হিসাব শুরু করতে পারেন।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                is PendingConfirmation.ChangePaymentStatus -> {
                    Text(
                        "‘${pending.sale.shopName}’ দোকানের বিল (${PricingEngine.formatTaka(pending.sale.totalBill)}) ‘${pending.targetStatus.banglaLabel}’ হিসেবে পরিবর্তন করা হবে।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (pending.targetStatus == PaymentStatus.BILL_PAID || pending.targetStatus == PaymentStatus.CASH) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "টাকা কে আদায় করেছেন?",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("SR", "VP").forEach { role ->
                                FilterChip(
                                    selected = selectedCollectorRole == role,
                                    onClick = { selectedCollectorRole = role },
                                    label = { Text(if (role == "SR") "SR আদায়" else "VP আদায়") },
                                    modifier = Modifier.testTag("confirm_collector_$role")
                                )
                            }
                        }
                    }
                }
                is PendingConfirmation.CloseDay -> {
                    Text(
                        "আজকের দিনের খাতা ক্লোজ করে সংরক্ষণ করা হবে এবং নতুন দিনের জন্য খাতা খালি করা হবে (সব দোকানের বাকি বকেয়া সংরক্ষিত থাকবে)।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SummaryLine("আজকের মোট বিক্রি", PricingEngine.formatTaka(metrics.totalSalesToday))
                            SummaryLine("নগদ আদায়", PricingEngine.formatTaka(metrics.cashCollectedToday))
                            SummaryLine("নতুন বাকি", PricingEngine.formatTaka(metrics.newDueToday))
                            SummaryLine("অফিসে জমা", PricingEngine.formatTaka(metrics.officeDepositedToday))
                            SummaryLine("হাতে অবশিষ্ট নগদ", PricingEngine.formatTaka(metrics.cashInHand), bold = true)
                        }
                    }
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (isDestructive) Icons.Default.Warning else Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = bodyContent,
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedCollectorRole) },
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    )
                } else {
                    ButtonDefaults.buttonColors()
                },
                modifier = Modifier.testTag("confirm_dialog_yes")
            ) {
                Text(if (isDestructive) "হ্যাঁ, মুছুন" else "হ্যাঁ, নিশ্চিত করুন")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("confirm_dialog_cancel")
            ) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
private fun SummaryLine(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = if (bold) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun LabeledDropdown(
    label: String,
    selectedValue: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "নির্বাচন করুন"
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = selectedValue.ifBlank { placeholder },
            onValueChange = {},
            readOnly = true,
            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            trailingIcon = {
                Icon(Icons.Default.ArrowDropDown, contentDescription = label)
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        )
        // Transparent overlay to catch clicks reliably on OutlinedTextField
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expanded = true }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

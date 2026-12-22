package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DefaultSalonOps
import com.example.data.FinanceCalculator
import com.example.model.CashClosing
import com.example.model.FinanceTransaction
import com.example.model.PaymentMethod
import com.example.model.PeakHourBucket
import com.example.model.TransactionType
import com.example.model.TrendPoint
import java.util.Locale

@Composable
fun TargetProgressCard(
    todayIncome: Long,
    monthIncome: Long,
    dailyTarget: Long,
    monthlyTarget: Long,
    onEditTarget: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Target Omzet Salon",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onEditTarget,
                    modifier = Modifier.testTag("edit_targets_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Atur target omzet",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (dailyTarget <= 0L && monthlyTarget <= 0L) {
                Text(
                    text = "Belum ada target. Ketuk ikon pensil untuk mengatur target pemasukan harian dan bulanan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                if (dailyTarget > 0L) {
                    TargetBarRow("Hari Ini", todayIncome, dailyTarget, MaterialTheme.colorScheme.secondary)
                }
                if (monthlyTarget > 0L) {
                    TargetBarRow("Bulan Ini", monthIncome, monthlyTarget, MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun TargetBarRow(label: String, actual: Long, target: Long, color: Color) {
    val pct = ((actual.toDouble() / target.coerceAtLeast(1L).toDouble()) * 100.0).coerceAtLeast(0.0)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "$label · ${String.format(Locale.US, "%.0f%%", pct)}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${FinanceCalculator.formatCompactRupiah(actual)} / ${FinanceCalculator.formatCompactRupiah(target)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { (actual.toFloat() / target.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f) },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50.dp))
        )
    }
}

@Composable
fun TargetEditorDialog(
    currentDaily: Long,
    currentMonthly: Long,
    isSaving: Boolean,
    onSave: (Long, Long) -> Unit,
    onDismiss: () -> Unit
) {
    var dailyText by remember { mutableStateOf(currentDaily.takeIf { it > 0L }?.toString().orEmpty()) }
    var monthlyText by remember { mutableStateOf(currentMonthly.takeIf { it > 0L }?.toString().orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atur Target Omzet") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = dailyText,
                    onValueChange = { dailyText = it.filter(Char::isDigit).take(9) },
                    label = { Text("Target Harian (Rp)") },
                    prefix = { Text("Rp ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = monthlyText,
                    onValueChange = { monthlyText = it.filter(Char::isDigit).take(10) },
                    label = { Text("Target Bulanan (Rp)") },
                    prefix = { Text("Rp ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        dailyText.toLongOrNull() ?: 0L,
                        monthlyText.toLongOrNull() ?: 0L
                    )
                },
                enabled = !isSaving
            ) {
                Text("Simpan Target")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun TrendBarChartCard(
    title: String,
    subtitle: String,
    points: List<TrendPoint>,
    modifier: Modifier = Modifier
) {
    val incomeColor = MaterialTheme.colorScheme.secondary
    val expenseColor = MaterialTheme.colorScheme.error.copy(alpha = 0.78f)
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val maxVal = remember(points) {
        points.maxOfOrNull { maxOf(it.income, it.expense) }?.coerceAtLeast(1L) ?: 1L
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(title, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    LegendDot("Masuk", incomeColor)
                    LegendDot("Biaya", expenseColor)
                }
            }

            if (points.all { it.income == 0L && it.expense == 0L }) {
                Text(
                    text = "Belum ada transaksi untuk membentuk grafik tren.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 18.dp)
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    val slotWidth = size.width / points.size.coerceAtLeast(1)
                    val barW = (slotWidth * 0.28f).coerceAtMost(24f)
                    val gap = barW * 0.25f

                    drawLine(
                        color = trackColor,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 2f
                    )

                    points.forEachIndexed { idx, pt ->
                        val centerX = idx * slotWidth + slotWidth / 2f
                        val incH = ((pt.income.toFloat() / maxVal.toFloat()) * (size.height - 10f)).coerceAtLeast(if (pt.income > 0) 6f else 0f)
                        val expH = ((pt.expense.toFloat() / maxVal.toFloat()) * (size.height - 10f)).coerceAtLeast(if (pt.expense > 0) 6f else 0f)

                        if (incH > 0f) {
                            drawRoundRect(
                                color = incomeColor,
                                topLeft = Offset(centerX - barW - gap / 2f, size.height - incH),
                                size = Size(barW, incH),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                        if (expH > 0f) {
                            drawRoundRect(
                                color = expenseColor,
                                topLeft = Offset(centerX + gap / 2f, size.height - expH),
                                size = Size(barW, expH),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    points.forEach { pt ->
                        Text(
                            text = pt.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun PeakHoursChartCard(
    buckets: List<PeakHourBucket>,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.primary
    val peakColor = MaterialTheme.colorScheme.secondary
    val maxCount = remember(buckets) { buckets.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1 }
    val busiest = remember(buckets) { buckets.maxByOrNull { it.count }?.takeIf { it.count > 0 } }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Jam Paling Ramai", style = MaterialTheme.typography.titleMedium)
            }
            if (busiest != null) {
                Text(
                    text = "Puncak kunjungan di jam ${busiest.label} WIB (${busiest.count} transaksi · ${FinanceCalculator.formatRupiah(busiest.revenue)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            } else {
                Text(
                    text = "Belum ada data transaksi masuk untuk analisis jam ramai.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (busiest != null) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                ) {
                    val slotW = size.width / buckets.size.coerceAtLeast(1)
                    val bw = (slotW * 0.56f).coerceAtMost(48f)
                    buckets.forEachIndexed { idx, b ->
                        val h = ((b.count.toFloat() / maxCount.toFloat()) * (size.height - 8f))
                            .coerceAtLeast(if (b.count > 0) 8f else 0f)
                        if (h > 0f) {
                            drawRoundRect(
                                color = if (b == busiest) peakColor else barColor,
                                topLeft = Offset(idx * slotW + (slotW - bw) / 2f, size.height - h),
                                size = Size(bw, h),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    buckets.forEach { b ->
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${b.count}x",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (b == busiest) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = b.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashClosingSheet(
    transactions: List<FinanceTransaction>,
    existingClosing: CashClosing?,
    isBusy: Boolean,
    onSave: (
        dateIso: String, opening: Long, sysCashIn: Long, sysCashOut: Long,
        counted: Long, sysQris: Long, sysTransfer: Long, notes: String,
        onSaved: (CashClosing) -> Unit
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val today = FinanceCalculator.todayIso()
    val todayTx = remember(transactions, today) { transactions.filter { it.dateIso == today } }
    val sysCashIn = remember(todayTx) {
        todayTx.filter {
            TransactionType.fromRaw(it.type) == TransactionType.MASUK &&
                PaymentMethod.fromRaw(it.paymentMethod) == PaymentMethod.TUNAI
        }.sumOf { it.amount }
    }
    val sysCashOut = remember(todayTx) {
        todayTx.filter {
            TransactionType.fromRaw(it.type) == TransactionType.KELUAR &&
                PaymentMethod.fromRaw(it.paymentMethod) == PaymentMethod.TUNAI
        }.sumOf { it.amount }
    }
    val sysQris = remember(todayTx) {
        todayTx.filter {
            TransactionType.fromRaw(it.type) == TransactionType.MASUK &&
                PaymentMethod.fromRaw(it.paymentMethod) == PaymentMethod.QRIS
        }.sumOf { it.amount }
    }
    val sysTransfer = remember(todayTx) {
        todayTx.filter {
            TransactionType.fromRaw(it.type) == TransactionType.MASUK &&
                PaymentMethod.fromRaw(it.paymentMethod) == PaymentMethod.TRANSFER
        }.sumOf { it.amount }
    }

    var openingText by remember { mutableStateOf(existingClosing?.openingCash?.toString() ?: "0") }
    var countedText by remember { mutableStateOf(existingClosing?.countedCash?.toString().orEmpty()) }
    var notes by remember { mutableStateOf(existingClosing?.notes.orEmpty()) }
    var err by remember { mutableStateOf<String?>(null) }

    val openingVal = openingText.toLongOrNull() ?: 0L
    val expectedVal = openingVal + sysCashIn - sysCashOut
    val countedVal = countedText.toLongOrNull() ?: 0L
    val diff = if (countedText.isNotBlank()) countedVal - expectedVal else 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.PointOfSale, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Tutup Kasir Harian", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = FinanceCalculator.formatIsoDateLabel(today),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = openingText,
                onValueChange = { openingText = it.filter(Char::isDigit).take(9) },
                label = { Text("Modal Awal Laci Tunai (Rp)") },
                prefix = { Text("Rp ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ClosingRow("Pemasukan Tunai Sistem", "+${FinanceCalculator.formatRupiah(sysCashIn)}", MaterialTheme.colorScheme.secondary)
                    ClosingRow("Pengeluaran Tunai Sistem", "-${FinanceCalculator.formatRupiah(sysCashOut)}", MaterialTheme.colorScheme.error)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ClosingRow("Ekspektasi Tunai di Laci", FinanceCalculator.formatRupiah(expectedVal), MaterialTheme.colorScheme.onSurface, bold = true)
                    ClosingRow("Non-Tunai QRIS", FinanceCalculator.formatRupiah(sysQris), MaterialTheme.colorScheme.onSurfaceVariant)
                    ClosingRow("Non-Tunai Transfer", FinanceCalculator.formatRupiah(sysTransfer), MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            OutlinedTextField(
                value = countedText,
                onValueChange = { countedText = it.filter(Char::isDigit).take(10) },
                label = { Text("Uang Tunai Fisik Dihitung (Rp)") },
                prefix = { Text("Rp ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("closing_counted_input")
            )

            if (countedText.isNotBlank()) {
                val (bg, fg, label) = when {
                    diff == 0L -> Triple(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.secondary, "KAS PAS (Rp0)")
                    diff > 0L -> Triple(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, "SELISIH LEBIH (+${FinanceCalculator.formatRupiah(diff)})")
                    else -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.error, "SELISIH KURANG (${FinanceCalculator.formatRupiah(diff)})")
                }
                Surface(color = bg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = fg,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(400) },
                label = { Text("Catatan tutup kasir (opsional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        val preview = CashClosing(
                            dateIso = today,
                            openingCash = openingVal,
                            systemCashIn = sysCashIn,
                            systemCashOut = sysCashOut,
                            expectedCash = expectedVal,
                            countedCash = countedVal,
                            discrepancy = countedVal - expectedVal,
                            systemQris = sysQris,
                            systemTransfer = sysTransfer,
                            notes = notes.trim()
                        )
                        shareReportText(context, DefaultSalonOps.buildClosingShareText(preview), "Tutup Kasir Hardi Salon")
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("WA")
                }
                Button(
                    onClick = {
                        if (countedText.isBlank()) {
                            err = "Masukkan hasil hitung uang tunai fisik di laci."
                        } else {
                            err = null
                            onSave(today, openingVal, sysCashIn, sysCashOut, countedVal, sysQris, sysTransfer, notes.trim()) { saved ->
                                shareReportText(context, DefaultSalonOps.buildClosingShareText(saved), "Tutup Kasir Hardi Salon")
                                onDismiss()
                            }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(2f).height(50.dp).testTag("save_closing_button")
                ) {
                    if (isBusy) CircularProgressIndicator(Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                    else Text("Simpan & Bagikan")
                }
            }
        }
    }
}

@Composable
private fun ClosingRow(label: String, value: String, valueColor: Color, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor
        )
    }
}

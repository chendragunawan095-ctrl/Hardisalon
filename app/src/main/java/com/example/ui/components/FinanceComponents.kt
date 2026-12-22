package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DefaultSalonServices
import com.example.data.FinanceCalculator
import com.example.model.FinanceTransaction
import com.example.model.IncomeReceiptReport
import com.example.model.PaymentMethod
import com.example.model.SalaryScheme
import com.example.model.SalonService
import com.example.model.ServiceSegment
import com.example.model.StaffMember
import com.example.model.TransactionCategory
import com.example.model.TransactionType
import java.util.Locale

fun shareReportText(context: Context, text: String, subject: String = "Laporan Hardi Salon") {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Bagikan Laporan"))
}

@Composable
fun ProportionBar(
    income: Long,
    expense: Long,
    incomeColor: Color,
    expenseColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    val total = (income + expense).coerceAtLeast(1L).toFloat()
    val incomeFrac = (income.toFloat() / total).coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(50.dp))
    ) {
        drawRoundRect(
            color = trackColor,
            size = size,
            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
        )
        if (income > 0L) {
            drawRoundRect(
                color = incomeColor,
                size = Size(size.width * incomeFrac, size.height),
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
            )
        }
        if (expense > 0L && incomeFrac < 1f) {
            val startX = size.width * incomeFrac
            val width = (size.width - startX).coerceAtLeast(0f)
            drawRoundRect(
                color = expenseColor,
                topLeft = androidx.compose.ui.geometry.Offset(startX, 0f),
                size = Size(width, size.height),
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
            )
        }
    }
}

@Composable
fun EmptyLedgerState(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onAction, shape = RoundedCornerShape(14.dp)) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun IncomeReceiptDialog(
    report: IncomeReceiptReport,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val tx = report.transaction
    val category = TransactionCategory.fromRaw(tx.category, TransactionType.MASUK)
    val method = PaymentMethod.fromRaw(tx.paymentMethod)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Laporan Uang Masuk",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = tx.receiptCode,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (tx.feeEnabled && tx.feeAmount > 0L) "Bersih Masuk Salon" else "Uang Masuk Tercatat",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "+${FinanceCalculator.formatRupiah(tx.netSalonAmount)}",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                ReceiptRow("Tanggal", "${FinanceCalculator.formatIsoDateLabel(tx.dateIso)} · ${tx.timeText}")
                ReceiptRow("Keterangan", tx.title)
                ReceiptRow("Kategori", category.label)
                if (tx.feeEnabled && tx.feeAmount > 0L) {
                    ReceiptRow("Total Bayar Pelanggan", FinanceCalculator.formatRupiah(tx.amount))
                    ReceiptRow("Fee Karyawan (${tx.feePercent}%)", "-${FinanceCalculator.formatRupiah(tx.feeAmount)}")
                }
                ReceiptRow("Metode Bayar", method.label)
                if (tx.personName.isNotBlank()) ReceiptRow("Pegawai/Stylist", tx.personName)
                if (tx.notes.isNotBlank()) ReceiptRow("Catatan", tx.notes)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ReceiptRow(
                    "Total Masuk Hari Ini (${report.todayIncomeCount}x)",
                    FinanceCalculator.formatRupiah(report.todayIncomeTotal),
                    highlight = true
                )
                ReceiptRow(
                    "Estimasi Saldo Kas",
                    FinanceCalculator.formatRupiah(report.currentCashBalance),
                    highlight = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val shareText = FinanceCalculator.buildIncomeReceiptText(
                        tx,
                        report.todayIncomeTotal,
                        report.todayIncomeCount,
                        report.currentCashBalance
                    )
                    shareReportText(context, shareText, "Laporan Uang Masuk ${tx.receiptCode}")
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("share_income_receipt_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Bagikan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Selesai") }
        }
    )
}

@Composable
private fun ReceiptRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = if (highlight) {
                MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
            } else {
                MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
            },
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End
        )
    }
}

data class TransactionFormSeed(
    val existing: FinanceTransaction? = null,
    val initialType: TransactionType = TransactionType.MASUK,
    val initialCategory: TransactionCategory? = null,
    val initialAmount: Long? = null,
    val initialTitle: String = "",
    val initialPerson: String = "",
    val initialNotes: String = "",
    val initialDurationMinutes: Long = 0L,
    val initialFeeEnabled: Boolean? = null,
    val initialFeePercent: Long? = null
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionFormSheet(
    seed: TransactionFormSeed,
    staffList: List<StaffMember>,
    servicesList: List<SalonService> = emptyList(),
    defaultFeeEnabled: Boolean = false,
    defaultFeePercent: Long = 15L,
    isSubmitting: Boolean,
    onSave: (
        existingId: String?,
        type: TransactionType,
        category: TransactionCategory,
        title: String,
        amount: Long,
        method: PaymentMethod,
        dateIso: String,
        timeText: String,
        personName: String,
        notes: String,
        feeEnabled: Boolean,
        feePercent: Long
    ) -> Unit,
    onDelete: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val existing = seed.existing
    var txType by remember {
        mutableStateOf(
            if (existing != null) TransactionType.fromRaw(existing.type) else seed.initialType
        )
    }
    var category by remember(txType) {
        val cats = TransactionCategory.forType(txType)
        mutableStateOf(
            when {
                existing != null && TransactionType.fromRaw(existing.type) == txType ->
                    TransactionCategory.fromRaw(existing.category, txType)
                seed.initialCategory != null && seed.initialCategory.type == txType -> seed.initialCategory
                else -> cats.first()
            }
        )
    }
    var title by remember { mutableStateOf(existing?.title ?: seed.initialTitle) }
    var amountText by remember {
        mutableStateOf(
            existing?.amount?.toString() ?: seed.initialAmount?.takeIf { it > 0L }?.toString().orEmpty()
        )
    }
    var method by remember {
        mutableStateOf(
            if (existing != null) PaymentMethod.fromRaw(existing.paymentMethod) else PaymentMethod.TUNAI
        )
    }
    var dateIso by remember {
        mutableStateOf(existing?.dateIso?.ifBlank { FinanceCalculator.todayIso() } ?: FinanceCalculator.todayIso())
    }
    var timeText by remember {
        mutableStateOf(existing?.timeText?.ifBlank { FinanceCalculator.nowTimeText() } ?: FinanceCalculator.nowTimeText())
    }
    var durationMinutes by remember { mutableStateOf(seed.initialDurationMinutes) }
    var personName by remember { mutableStateOf(existing?.personName ?: seed.initialPerson) }
    var feeEnabled by remember {
        mutableStateOf(existing?.feeEnabled ?: seed.initialFeeEnabled ?: defaultFeeEnabled)
    }
    var feePercentText by remember {
        mutableStateOf(
            when {
                existing != null && existing.feePercent > 0L -> existing.feePercent.toString()
                seed.initialFeePercent != null && seed.initialFeePercent > 0L -> seed.initialFeePercent.coerceIn(0L, 100L).toString()
                else -> defaultFeePercent.coerceIn(0L, 100L).toString()
            }
        )
    }
    var notes by remember { mutableStateOf(existing?.notes ?: seed.initialNotes) }
    var formError by remember { mutableStateOf<String?>(null) }
    var showTimePicker by remember { mutableStateOf(false) }

    val activeServices = remember(servicesList) { servicesList.filter { it.active } }
    val selectedStaff = remember(staffList, personName) {
        val trimmed = personName.trim()
        if (trimmed.isEmpty()) null
        else staffList.firstOrNull { it.name.trim().equals(trimmed, ignoreCase = true) }
    }
    val staffAllowsFee = selectedStaff == null || selectedStaff.receivesServiceFee
    val effectiveFeeEnabled = feeEnabled && staffAllowsFee

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existing == null) "Catat Transaksi" else "Edit Transaksi",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (existing != null && onDelete != null) {
                    IconButton(
                        onClick = {
                            onDelete(existing.id)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("delete_tx_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus transaksi",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Type Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val isMasuk = txType == TransactionType.MASUK
                Surface(
                    onClick = { txType = TransactionType.MASUK },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isMasuk) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .border(
                            if (isMasuk) 1.5.dp else 1.dp,
                            if (isMasuk) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(14.dp)
                        )
                        .testTag("tx_type_masuk")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = null,
                            tint = if (isMasuk) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Uang Masuk",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isMasuk) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                val isKeluar = txType == TransactionType.KELUAR
                Surface(
                    onClick = { txType = TransactionType.KELUAR },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isKeluar) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .border(
                            if (isKeluar) 1.5.dp else 1.dp,
                            if (isKeluar) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(14.dp)
                        )
                        .testTag("tx_type_keluar")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = null,
                            tint = if (isKeluar) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Uang Keluar",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isKeluar) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Quick Service Picker (when recording income from catalog)
            if (txType == TransactionType.MASUK && existing == null && activeServices.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCut,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Pilih Cepat dari Daftar Jasa",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(activeServices, key = { it.id.ifBlank { it.name } }) { svc ->
                            val isChosen = title == svc.name && amountText == svc.price.toString()
                            FilterChip(
                                selected = isChosen,
                                onClick = {
                                    category = TransactionCategory.fromRaw(svc.category, TransactionType.MASUK)
                                    title = svc.name
                                    amountText = svc.price.toString()
                                    durationMinutes = svc.durationMinutes
                                    val shouldEnableFee = svc.feeEligible && staffAllowsFee
                                    feeEnabled = shouldEnableFee
                                    if (shouldEnableFee) {
                                        val suggestedPct = svc.defaultFeePercent.takeIf { it > 0L }
                                            ?: selectedStaff?.commissionPercent?.takeIf { it > 0L }
                                            ?: defaultFeePercent.takeIf { it > 0L }
                                            ?: 15L
                                        feePercentText = suggestedPct.coerceIn(0L, 100L).toString()
                                    }
                                },
                                label = {
                                    val seg = ServiceSegment.fromRaw(svc.segment).label
                                    val feeTag = when {
                                        svc.feeEligible && svc.defaultFeePercent > 0L -> " · Fee ${svc.defaultFeePercent}%"
                                        svc.feeEligible -> " · Ada Fee"
                                        else -> ""
                                    }
                                    Text("${svc.name} ($seg) · ${FinanceCalculator.formatCompactRupiah(svc.price)}$feeTag")
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }
                }
            }

            // Nominal
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() }.take(9) },
                label = { Text("Nominal (Rp)") },
                placeholder = { Text("Contoh: 150000") },
                prefix = { Text("Rp ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_amount_input")
            )

            // Quick amount chips for speed
            val presets = if (txType == TransactionType.MASUK) {
                listOf(50_000L to "50rb", 100_000L to "100rb", 150_000L to "150rb", 250_000L to "250rb", 500_000L to "500rb")
            } else {
                listOf(25_000L to "25rb", 50_000L to "50rb", 100_000L to "100rb", 300_000L to "300rb", 1_000_000L to "1jt")
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { (valAmt, label) ->
                    FilterChip(
                        selected = amountText == valAmt.toString(),
                        onClick = { amountText = valAmt.toString() },
                        label = { Text(label) }
                    )
                }
            }

            // Category chips
            Text("Kategori", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TransactionCategory.forType(txType).forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (txType == TransactionType.MASUK) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(120) },
                label = {
                    Text(
                        if (txType == TransactionType.MASUK) "Keterangan Layanan / Produk" else "Keterangan Pengeluaran"
                    )
                },
                placeholder = {
                    Text(
                        if (txType == TransactionType.MASUK) {
                            "Misal: Potong & Blow Ibu Rina"
                        } else {
                            "Misal: Makan siang 3 karyawan / Beli cat rambut"
                        }
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_title_input")
            )

            // Payment Method
            Text("Metode Pembayaran", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PaymentMethod.entries.forEach { pm ->
                    FilterChip(
                        selected = method == pm,
                        onClick = { method = pm },
                        label = { Text(pm.label) }
                    )
                }
            }

            // Staff / Recipient
            OutlinedTextField(
                value = personName,
                onValueChange = { personName = it.take(80) },
                label = {
                    Text(
                        if (txType == TransactionType.MASUK) "Stylist / Pegawai (opsional)" else "Penerima / Nama Toko (opsional)"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (staffList.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    staffList.forEach { stf ->
                        val scheme = SalaryScheme.fromRaw(stf.salaryScheme)
                        val chipLabel = when {
                            !stf.receivesServiceFee -> "${stf.name} · Tanpa Fee"
                            stf.commissionPercent > 0L -> "${stf.name} · ${stf.commissionPercent}%"
                            else -> stf.name
                        }
                        FilterChip(
                            selected = personName.trim().equals(stf.name.trim(), ignoreCase = true),
                            onClick = {
                                personName = stf.name
                                if (txType == TransactionType.MASUK) {
                                    if (!stf.receivesServiceFee) {
                                        feeEnabled = false
                                    } else if (feeEnabled && existing == null && stf.commissionPercent > 0L) {
                                        feePercentText = stf.commissionPercent.toString()
                                    }
                                }
                                if (txType == TransactionType.KELUAR && amountText.isBlank()) {
                                    if (category == TransactionCategory.GAJI_KARYAWAN) {
                                        val suggested = when (scheme) {
                                            SalaryScheme.BULANAN -> stf.monthlySalary
                                            SalaryScheme.HARIAN -> stf.dailySalary
                                            SalaryScheme.PERSENAN -> 0L
                                        }
                                        if (suggested > 0L) {
                                            amountText = suggested.toString()
                                            if (title.isBlank()) {
                                                title = if (scheme == SalaryScheme.HARIAN) {
                                                    "Upah harian ${stf.name}"
                                                } else {
                                                    "Gaji ${stf.name}"
                                                }
                                            }
                                        }
                                    } else if (category == TransactionCategory.UANG_MAKAN && stf.dailyMealAllowance > 0L) {
                                        amountText = stf.dailyMealAllowance.toString()
                                        if (title.isBlank()) title = "Uang makan ${stf.name}"
                                    }
                                }
                            },
                            label = { Text(chipLabel) }
                        )
                    }
                }
            }

            // Mode Fee Karyawan (Available for ALL service / income transactions)
            if (txType == TransactionType.MASUK) {
                val parsedGross = amountText.toLongOrNull() ?: 0L
                val parsedFeePct = (feePercentText.toLongOrNull() ?: 0L).coerceIn(0L, 100L)
                val calculatedFee = if (effectiveFeeEnabled) (parsedGross * parsedFeePct) / 100L else 0L
                val netSalonAmt = (parsedGross - calculatedFee).coerceAtLeast(0L)

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (effectiveFeeEnabled) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (effectiveFeeEnabled) MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(16.dp)
                        )
                        .testTag("tx_fee_mode_card")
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Mode Fee Karyawan",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when {
                                        !staffAllowsFee && selectedStaff != null ->
                                            "${selectedStaff.name} hanya menerima gaji pokok (tanpa sistem fee)."
                                        effectiveFeeEnabled ->
                                            "Aktif · Fee dipisahkan dari gaji pokok"
                                        else ->
                                            "Mati · 100% masuk ke kas salon"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (!staffAllowsFee) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Switch(
                                checked = effectiveFeeEnabled,
                                enabled = staffAllowsFee,
                                onCheckedChange = { checked ->
                                    feeEnabled = checked
                                    if (checked && (feePercentText.toLongOrNull() ?: 0L) == 0L) {
                                        feePercentText = (
                                            selectedStaff?.commissionPercent?.takeIf { it > 0L }
                                                ?: defaultFeePercent.takeIf { it > 0L }
                                                ?: 15L
                                            ).toString()
                                    }
                                },
                                modifier = Modifier.testTag("tx_fee_mode_switch")
                            )
                        }

                        if (effectiveFeeEnabled) {
                            OutlinedTextField(
                                value = feePercentText,
                                onValueChange = { feePercentText = it.filter(Char::isDigit).take(3) },
                                label = { Text("Persen Fee Karyawan (%)") },
                                suffix = { Text("%") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tx_fee_percent_input")
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(10L, 15L, 20L, 25L, 30L).forEach { pct ->
                                    FilterChip(
                                        selected = parsedFeePct == pct,
                                        onClick = { feePercentText = pct.toString() },
                                        label = { Text("$pct%") }
                                    )
                                }
                            }
                            if (parsedGross > 0L) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        ReceiptRow("Total Bayar Pelanggan", FinanceCalculator.formatRupiah(parsedGross))
                                        ReceiptRow(
                                            "Fee Karyawan ($parsedFeePct%)",
                                            "-${FinanceCalculator.formatRupiah(calculatedFee)}"
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        ReceiptRow(
                                            "Bersih Masuk Salon",
                                            FinanceCalculator.formatRupiah(netSalonAmt),
                                            highlight = true
                                        )
                                    }
                                }
                            }
                            if (personName.trim().isEmpty()) {
                                Text(
                                    text = "Tips: Isi/pilih nama karyawan di atas agar fee otomatis masuk ke halaman Gaji & Fee karyawan tersebut.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // Date & Time
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it.take(10) },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f)
                )
                OutlinedTextField(
                    value = timeText,
                    onValueChange = { timeText = it.take(5) },
                    label = { Text("Jam Mulai") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { showTimePicker = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "Pilih jam layanan"
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.1f)
                )
            }

            if (txType == TransactionType.MASUK && durationMinutes > 0L) {
                val endEstimate = DefaultSalonServices.calculateEndTime(timeText, durationMinutes)
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (endEstimate != null) {
                                "Durasi ±${DefaultSalonServices.formatDuration(durationMinutes)} · Jam $timeText–$endEstimate WIB"
                            } else {
                                "Durasi ±${DefaultSalonServices.formatDuration(durationMinutes)}"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(400) },
                label = { Text("Catatan tambahan (opsional)") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            formError?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val parsedAmt = amountText.toLongOrNull() ?: 0L
                    val validDate = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(dateIso)
                    val validTime = Regex("^[0-9]{2}:[0-9]{2}$").matches(timeText)
                    val parsedFeePct = (feePercentText.toLongOrNull() ?: 0L).coerceIn(0L, 100L)
                    when {
                        parsedAmt <= 0L -> formError = "Masukkan nominal lebih dari Rp0."
                        title.trim().isEmpty() -> formError = "Isi keterangan transaksi."
                        !validDate -> formError = "Format tanggal harus YYYY-MM-DD."
                        !validTime -> formError = "Format jam harus HH:mm."
                        txType == TransactionType.MASUK && effectiveFeeEnabled && parsedFeePct <= 0L ->
                            formError = "Isi persen fee lebih dari 0% atau matikan Mode Fee."
                        else -> {
                            formError = null
                            val finalNotes = buildString {
                                append(notes.trim())
                                if (txType == TransactionType.MASUK && durationMinutes > 0L) {
                                    val endEst = DefaultSalonServices.calculateEndTime(timeText, durationMinutes)
                                    val timeRangeTag = if (endEst != null) {
                                        "Jam layanan: $timeText–$endEst WIB (±${DefaultSalonServices.formatDuration(durationMinutes)})"
                                    } else {
                                        "Durasi ±${DefaultSalonServices.formatDuration(durationMinutes)}"
                                    }
                                    if (!this.contains("Jam layanan:") && !this.contains("Durasi ±")) {
                                        if (isNotEmpty()) append(" | ")
                                        append(timeRangeTag)
                                    }
                                }
                            }.take(400)

                            onSave(
                                existing?.id,
                                txType,
                                category,
                                title.trim(),
                                parsedAmt,
                                method,
                                dateIso,
                                timeText,
                                personName.trim(),
                                finalNotes,
                                txType == TransactionType.MASUK && effectiveFeeEnabled,
                                if (txType == TransactionType.MASUK && effectiveFeeEnabled) parsedFeePct else 0L
                            )
                        }
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (txType == TransactionType.MASUK) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_tx_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (txType == TransactionType.MASUK) {
                            "Simpan & Buat Laporan Masuk"
                        } else {
                            "Simpan Pengeluaran"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }

    if (showTimePicker) {
        val parts = timeText.split(":")
        val initHour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 9
        val initMin = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        val pickerState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMin,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Pilih Jam Layanan") },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                Button(
                    onClick = {
                        timeText = String.format(Locale.US, "%02d:%02d", pickerState.hour, pickerState.minute)
                        showTimePicker = false
                    }
                ) {
                    Text("Pakai Jam")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Batal") }
            }
        )
    }
}

package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.FinanceCalculator
import com.example.data.PhotoVaultFolder
import com.example.model.AttendanceStatus
import com.example.model.BillCategory
import com.example.model.CustomerRecord
import com.example.model.RecurringBill
import com.example.model.SalonSupply
import com.example.model.StaffMember
import com.example.model.SupplyCategory
import com.example.model.UiState
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.PrivatePhotoPickerSection
import com.example.ui.components.PrivatePhotoThumbnail
import java.util.Calendar

// ============================================================
// 1. STOK BAHAN & TEMPLATE BELANJA SEKALI KETUK
// ============================================================

@Composable
fun SuppliesTabContent(
    suppliesState: UiState<List<SalonSupply>>,
    isBusy: Boolean,
    onEdit: (SalonSupply) -> Unit,
    onAddFirst: () -> Unit,
    onAdjustStock: (SalonSupply, Long) -> Unit,
    onBuySupplyExpense: (SalonSupply) -> Unit,
    onSeedDefaults: () -> Unit
) {
    when (suppliesState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        is UiState.Error -> EmptyLedgerState(Icons.Rounded.Science, "Gagal memuat stok bahan", suppliesState.message)
        is UiState.Success -> {
            val list = suppliesState.data
            val lowCount = list.count { it.currentStock <= it.minStock }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (lowCount > 0) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Text(
                                    text = "$lowCount bahan salon menipis atau habis! Ketuk tombol Beli untuk restok & catat pengeluaran.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                if (list.isEmpty()) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            EmptyLedgerState(
                                icon = Icons.Rounded.Science,
                                title = "Belum ada stok bahan salon",
                                description = "Muat 12 template belanja salon (cat rambut, shampo, creambath, oxidant, bleaching, foil, sarung tangan) atau tambah sendiri."
                            )
                            Button(
                                onClick = onSeedDefaults,
                                enabled = !isBusy,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("seed_supplies_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Muat 12 Template Bahan Salon")
                            }
                            OutlinedButton(
                                onClick = onAddFirst,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Tambah Bahan Manual")
                            }
                        }
                    }
                } else {
                    items(list, key = { it.id.ifBlank { it.name } }) { item ->
                        val cat = SupplyCategory.fromRaw(item.category)
                        val isLow = item.currentStock <= item.minStock
                        Card(
                            onClick = { onEdit(item) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    if (isLow) 1.5.dp else 1.dp,
                                    if (isLow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(18.dp)
                                )
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PrivatePhotoThumbnail(
                                        photoPath = item.photoPath,
                                        title = item.name,
                                        size = 56.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text(
                                            text = "${cat.label} · Est. ${FinanceCalculator.formatRupiah(item.unitCost)}/${item.unit}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isLow) {
                                        Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(50.dp)) {
                                            Text(
                                                text = if (item.currentStock == 0L) "HABIS" else "MENIPIS",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onAdjustStock(item, -1L) }) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "Kurangi stok ${item.name}")
                                        }
                                        Text(
                                            text = "${item.currentStock} ${item.unit}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isLow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                        )
                                        IconButton(onClick = { onAdjustStock(item, +1L) }) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Tambah stok ${item.name}")
                                        }
                                    }
                                    Button(
                                        onClick = { onBuySupplyExpense(item) },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Beli")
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

// ============================================================
// 2. PENGINGAT TAGIHAN RUTIN BULANAN
// ============================================================

@Composable
fun BillsTabContent(
    billsState: UiState<List<RecurringBill>>,
    isBusy: Boolean,
    onEdit: (RecurringBill) -> Unit,
    onAddFirst: () -> Unit,
    onPayBill: (RecurringBill) -> Unit,
    onSeedDefaults: () -> Unit
) {
    val thisMonth = FinanceCalculator.todayIso().take(7)
    val todayDay = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)

    when (billsState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        is UiState.Error -> EmptyLedgerState(Icons.Rounded.NotificationsActive, "Gagal memuat tagihan", billsState.message)
        is UiState.Success -> {
            val list = billsState.data
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (list.isEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            EmptyLedgerState(
                                icon = Icons.Rounded.NotificationsActive,
                                title = "Belum ada pengingat tagihan",
                                description = "Catat listrik PLN, air PDAM, WiFi, sewa ruko, dan iuran rutin agar tidak terlambat bayar."
                            )
                            Button(
                                onClick = onSeedDefaults,
                                enabled = !isBusy,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("seed_bills_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Muat 5 Tagihan Rutin Standar")
                            }
                            OutlinedButton(
                                onClick = onAddFirst,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Tambah Tagihan Manual")
                            }
                        }
                    }
                } else {
                    items(list, key = { it.id.ifBlank { it.name } }) { bill ->
                        val isPaid = bill.lastPaidMonthIso == thisMonth
                        val daysLeft = bill.dueDay.toInt() - todayDay
                        val isUrgent = !isPaid && daysLeft <= 3
                        Card(
                            onClick = { onEdit(bill) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    if (isUrgent) 1.5.dp else 1.dp,
                                    if (isUrgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(18.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(bill.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Jatuh tempo tgl ${bill.dueDay} · ${FinanceCalculator.formatRupiah(bill.amount)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = when {
                                            isPaid -> "Lunas bulan ini"
                                            daysLeft < 0 -> "Terlambat ${-daysLeft} hari"
                                            daysLeft == 0 -> "Jatuh tempo hari ini!"
                                            else -> "$daysLeft hari lagi"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = when {
                                            isPaid -> MaterialTheme.colorScheme.secondary
                                            isUrgent -> MaterialTheme.colorScheme.error
                                            else -> MaterialTheme.colorScheme.primary
                                        }
                                    )
                                }
                                if (isPaid) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Lunas", tint = MaterialTheme.colorScheme.secondary)
                                } else {
                                    Button(
                                        onClick = { onPayBill(bill) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Bayar")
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

// ============================================================
// 3. DATA PELANGGAN TETAP & FORMULA WARNA RAMBUT
// ============================================================

@Composable
fun CustomersTabContent(
    customersState: UiState<List<CustomerRecord>>,
    onEdit: (CustomerRecord) -> Unit,
    onAddFirst: () -> Unit,
    onIncrementVisit: (CustomerRecord) -> Unit
) {
    val context = LocalContext.current
    when (customersState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        is UiState.Error -> EmptyLedgerState(Icons.Rounded.People, "Gagal memuat pelanggan", customersState.message)
        is UiState.Success -> {
            val list = customersState.data
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (list.isEmpty()) {
                    item {
                        EmptyLedgerState(
                            icon = Icons.Rounded.People,
                            title = "Belum ada pelanggan tetap",
                            description = "Simpan nama, nomor WhatsApp, catatan alergi/preferensi, dan formula warna rambut terakhir pelanggan.",
                            actionLabel = "Tambah Pelanggan",
                            onAction = onAddFirst
                        )
                    }
                } else {
                    items(list, key = { it.id.ifBlank { it.name } }) { cust ->
                        Card(
                            onClick = { onEdit(cust) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PrivatePhotoThumbnail(
                                        photoPath = cust.photoPath,
                                        title = cust.name,
                                        size = 56.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cust.name, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${cust.visitCount}x kunjungan" +
                                                if (cust.lastVisitDateIso.isNotBlank()) " · Terakhir ${FinanceCalculator.formatIsoDateLabel(cust.lastVisitDateIso)}" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (cust.phone.isNotBlank()) {
                                        IconButton(onClick = {
                                            val digits = cust.phone.filter(Char::isDigit).let {
                                                if (it.startsWith("0")) "62" + it.drop(1) else it
                                            }
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits")))
                                            }
                                        }) {
                                            Icon(Icons.Rounded.Phone, contentDescription = "Hubungi WhatsApp ${cust.name}", tint = MaterialTheme.colorScheme.secondary)
                                        }
                                    }
                                }
                                if (cust.hairColorFormula.isNotBlank()) {
                                    Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f), shape = RoundedCornerShape(10.dp)) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Rounded.ColorLens, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                                            Text(
                                                text = "Formula: ${cust.hairColorFormula}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                                if (cust.preferences.isNotBlank()) {
                                    Text(
                                        text = cust.preferences,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onIncrementVisit(cust) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Catat Kunjungan Hari Ini (+1)")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// 4. MODAL SHEETS & DIALOGS
// ============================================================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SupplyFormSheet(
    existing: SalonSupply?,
    isBusy: Boolean,
    onSave: (String?, String, SupplyCategory, String, Long, Long, Long, String, String) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var category by remember { mutableStateOf(SupplyCategory.fromRaw(existing?.category)) }
    var unit by remember { mutableStateOf(existing?.unit ?: "pcs") }
    var currentText by remember { mutableStateOf((existing?.currentStock ?: 1L).toString()) }
    var minText by remember { mutableStateOf((existing?.minStock ?: 2L).toString()) }
    var costText by remember { mutableStateOf(existing?.unitCost?.takeIf { it > 0L }?.toString().orEmpty()) }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }
    var photoPath by remember { mutableStateOf(existing?.photoPath.orEmpty()) }
    var err by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (existing == null) "Tambah Bahan / Produk" else "Edit Bahan / Produk", style = MaterialTheme.typography.headlineSmall)
                if (existing != null) IconButton(onClick = { onDelete(existing.id) }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus bahan", tint = MaterialTheme.colorScheme.error)
                }
            }
            OutlinedTextField(value = name, onValueChange = { name = it.take(100) }, label = { Text("Nama Bahan / Produk (mis. Rebonding)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SupplyCategory.entries.forEach { c ->
                    FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.label) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = currentText, onValueChange = { currentText = it.filter(Char::isDigit).take(6) }, label = { Text("Stok Saat Ini") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = minText, onValueChange = { minText = it.filter(Char::isDigit).take(6) }, label = { Text("Batas Min.") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = unit, onValueChange = { unit = it.take(24) }, label = { Text("Satuan") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = costText, onValueChange = { costText = it.filter(Char::isDigit).take(9) }, label = { Text("Estimasi Harga Beli / Satuan (Rp)") }, prefix = { Text("Rp ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = notes, onValueChange = { notes = it.take(300) }, label = { Text("Catatan / Merk Supplier (opsional)") }, modifier = Modifier.fillMaxWidth())
            PrivatePhotoPickerSection(
                photoPath = photoPath,
                folder = PhotoVaultFolder.SUPPLIES,
                itemLabel = name,
                sectionTitle = "Foto Produk / Bahan (Rebonding, Cat, dll.)",
                onPhotoChanged = { photoPath = it }
            )
            err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Button(
                onClick = {
                    if (name.isBlank()) err = "Nama bahan wajib diisi."
                    else onSave(existing?.id, name.trim(), category, unit.trim().ifBlank { "pcs" }, currentText.toLongOrNull() ?: 0L, minText.toLongOrNull() ?: 0L, costText.toLongOrNull() ?: 0L, notes.trim(), photoPath)
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Simpan Bahan") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BillFormSheet(
    existing: RecurringBill?,
    isBusy: Boolean,
    onSave: (String?, String, BillCategory, Long, Long, String) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var category by remember { mutableStateOf(BillCategory.fromRaw(existing?.category)) }
    var amountText by remember { mutableStateOf(existing?.amount?.takeIf { it > 0L }?.toString().orEmpty()) }
    var dueText by remember { mutableStateOf((existing?.dueDay ?: 20L).toString()) }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }
    var err by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (existing == null) "Tambah Tagihan Rutin" else "Edit Tagihan Rutin", style = MaterialTheme.typography.headlineSmall)
                if (existing != null) IconButton(onClick = { onDelete(existing.id) }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus tagihan", tint = MaterialTheme.colorScheme.error)
                }
            }
            OutlinedTextField(value = name, onValueChange = { name = it.take(100) }, label = { Text("Nama Tagihan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BillCategory.entries.forEach { c ->
                    FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.label) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = amountText, onValueChange = { amountText = it.filter(Char::isDigit).take(9) }, label = { Text("Estimasi Nominal (Rp)") }, prefix = { Text("Rp ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1.6f))
                OutlinedTextField(value = dueText, onValueChange = { dueText = it.filter(Char::isDigit).take(2) }, label = { Text("Tgl Tempo") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.8f))
            }
            OutlinedTextField(value = notes, onValueChange = { notes = it.take(300) }, label = { Text("Catatan / No. ID Pelanggan") }, modifier = Modifier.fillMaxWidth())
            err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Button(
                onClick = {
                    val due = dueText.toLongOrNull() ?: 0L
                    when {
                        name.isBlank() -> err = "Nama tagihan wajib diisi."
                        due !in 1L..31L -> err = "Tanggal jatuh tempo 1–31."
                        else -> onSave(existing?.id, name.trim(), category, amountText.toLongOrNull() ?: 0L, due, notes.trim())
                    }
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Simpan Tagihan") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerFormSheet(
    existing: CustomerRecord?,
    isBusy: Boolean,
    onSave: (String?, String, String, String, String, String, Long, String) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var phone by remember { mutableStateOf(existing?.phone.orEmpty()) }
    var formula by remember { mutableStateOf(existing?.hairColorFormula.orEmpty()) }
    var prefs by remember { mutableStateOf(existing?.preferences.orEmpty()) }
    var visitsText by remember { mutableStateOf((existing?.visitCount ?: 1L).toString()) }
    var photoPath by remember { mutableStateOf(existing?.photoPath.orEmpty()) }
    var err by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (existing == null) "Tambah Pelanggan Tetap" else "Edit Data Pelanggan", style = MaterialTheme.typography.headlineSmall)
                if (existing != null) IconButton(onClick = { onDelete(existing.id) }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus pelanggan", tint = MaterialTheme.colorScheme.error)
                }
            }
            OutlinedTextField(value = name, onValueChange = { name = it.take(100) }, label = { Text("Nama Pelanggan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = phone, onValueChange = { phone = it.take(30) }, label = { Text("No. WhatsApp") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.weight(1.6f))
                OutlinedTextField(value = visitsText, onValueChange = { visitsText = it.filter(Char::isDigit).take(4) }, label = { Text("Kunjungan") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.8f))
            }
            OutlinedTextField(value = formula, onValueChange = { formula = it.take(300) }, label = { Text("Formula Warna Rambut Terakhir") }, placeholder = { Text("Misal: Ash Brown 7.1 + Oxidant 6% (1:1)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = prefs, onValueChange = { prefs = it.take(400) }, label = { Text("Catatan Alergi / Preferensi") }, placeholder = { Text("Misal: Kulit kepala sensitif, suka blow natural") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            PrivatePhotoPickerSection(
                photoPath = photoPath,
                folder = PhotoVaultFolder.CUSTOMERS,
                itemLabel = name,
                sectionTitle = "Foto Pelanggan / Hasil Rambut Privat",
                onPhotoChanged = { photoPath = it }
            )
            err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Button(
                onClick = {
                    if (name.isBlank()) err = "Nama pelanggan wajib diisi."
                    else onSave(existing?.id, name.trim(), phone.trim(), formula.trim(), prefs.trim(), existing?.lastVisitDateIso?.ifBlank { FinanceCalculator.todayIso() } ?: FinanceCalculator.todayIso(), visitsText.toLongOrNull() ?: 1L, photoPath)
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Simpan Pelanggan") }
        }
    }
}

@Composable
fun AdvanceFormDialog(
    staff: StaffMember,
    isBusy: Boolean,
    onSave: (amount: Long, dateIso: String, notes: String) -> Unit,
    onDismiss: () -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var dateIso by remember { mutableStateOf(FinanceCalculator.todayIso()) }
    var notes by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catat Kasbon · ${staff.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = amountText, onValueChange = { amountText = it.filter(Char::isDigit).take(9) }, label = { Text("Nominal Kasbon (Rp)") }, prefix = { Text("Rp ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dateIso, onValueChange = { dateIso = it.take(10) }, label = { Text("Tanggal (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it.take(300) }, label = { Text("Keperluan / Catatan") }, modifier = Modifier.fillMaxWidth())
                err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
                    if (amt <= 0L) err = "Masukkan nominal kasbon > Rp0."
                    else onSave(amt, dateIso, notes.trim())
                },
                enabled = !isBusy
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun AttendanceDialog(
    staff: StaffMember,
    todayStatus: AttendanceStatus?,
    onSelect: (AttendanceStatus) -> Unit,
    onDismiss: () -> Unit
) {
    val today = FinanceCalculator.formatIsoDateLabel(FinanceCalculator.todayIso())
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Absensi · ${staff.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tanggal: $today", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                AttendanceStatus.entries.forEach { st ->
                    val selected = todayStatus == st
                    Button(
                        onClick = {
                            onSelect(st)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(st.label + if (selected) " (Saat ini)" else "")
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Tutup") } }
    )
}

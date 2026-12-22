package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.FinanceCalculator
import com.example.data.PhotoVaultFolder
import com.example.model.AssetCategory
import com.example.model.AssetCondition
import com.example.model.BillCategory
import com.example.model.CapitalEntry
import com.example.model.CapitalPaymentMethod
import com.example.model.CapitalType
import com.example.model.CustomerRecord
import com.example.model.FinancialSummary
import com.example.model.FundingSource
import com.example.model.RecurringBill
import com.example.model.SalonAsset
import com.example.model.SalonSupply
import com.example.model.SupplyCategory
import com.example.model.UiState
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.PrivatePhotoPickerSection
import com.example.ui.components.PrivatePhotoThumbnail
import com.example.ui.theme.LocalSalonColors

@Composable
fun AssetsCapitalScreen(
    summary: FinancialSummary,
    assetsState: UiState<List<SalonAsset>>,
    capitalsState: UiState<List<CapitalEntry>>,
    suppliesState: UiState<List<SalonSupply>>,
    billsState: UiState<List<RecurringBill>>,
    customersState: UiState<List<CustomerRecord>>,
    initialTab: Int = 0,
    isSubmitting: Boolean,
    isOpsBusy: Boolean,
    onOpenPayroll: () -> Unit,
    onSaveAsset: (
        id: String?, name: String, cat: AssetCategory, dateIso: String,
        price: Long, qty: Long, lifeMonths: Long, cond: AssetCondition,
        funding: FundingSource, notes: String, photoPath: String, onDone: () -> Unit
    ) -> Unit,
    onDeleteAsset: (String) -> Unit,
    onSaveCapital: (
        id: String?, type: CapitalType, title: String, amount: Long,
        method: CapitalPaymentMethod, dateIso: String, notes: String, photoPath: String, onDone: () -> Unit
    ) -> Unit,
    onDeleteCapital: (String) -> Unit,
    onSaveSupply: (String?, String, SupplyCategory, String, Long, Long, Long, String, String, () -> Unit) -> Unit,
    onAdjustStock: (SalonSupply, Long) -> Unit,
    onDeleteSupply: (String) -> Unit,
    onBuySupplyExpense: (SalonSupply) -> Unit,
    onSeedSupplies: () -> Unit,
    onSaveBill: (String?, String, BillCategory, Long, Long, String, () -> Unit) -> Unit,
    onPayBill: (RecurringBill) -> Unit,
    onDeleteBill: (String) -> Unit,
    onSeedBills: () -> Unit,
    onSaveCustomer: (String?, String, String, String, String, String, Long, String, () -> Unit) -> Unit,
    onIncrementCustomerVisit: (CustomerRecord) -> Unit,
    onDeleteCustomer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // 0=Stok, 1=Tagihan, 2=Pelanggan, 3=Aset, 4=Modal
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
    var editingAsset by remember { mutableStateOf<SalonAsset?>(null) }
    var showAssetSheet by remember { mutableStateOf(false) }
    var editingCapital by remember { mutableStateOf<CapitalEntry?>(null) }
    var showCapitalSheet by remember { mutableStateOf(false) }
    var editingSupply by remember { mutableStateOf<SalonSupply?>(null) }
    var showSupplySheet by remember { mutableStateOf(false) }
    var editingBill by remember { mutableStateOf<RecurringBill?>(null) }
    var showBillSheet by remember { mutableStateOf(false) }
    var editingCustomer by remember { mutableStateOf<CustomerRecord?>(null) }
    var showCustomerSheet by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kelola Salon",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onOpenPayroll,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("assets_open_payroll_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Gaji",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Surface(
                    onClick = {
                        when (selectedTab) {
                            0 -> { editingSupply = null; showSupplySheet = true }
                            1 -> { editingBill = null; showBillSheet = true }
                            2 -> { editingCustomer = null; showCustomerSheet = true }
                            3 -> { editingAsset = null; showAssetSheet = true }
                            else -> { editingCapital = null; showCapitalSheet = true }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("assets_tab_add_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = when (selectedTab) {
                                0 -> "Bahan"
                                1 -> "Tagihan"
                                2 -> "Tamu"
                                3 -> "Aset"
                                else -> "Modal"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        SecondaryScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            edgePadding = 12.dp
        ) {
            listOf("Stok", "Tagihan", "Pelanggan", "Aset", "Modal").forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) }
                )
            }
        }

        when (selectedTab) {
            0 -> SuppliesTabContent(
                suppliesState = suppliesState,
                isBusy = isOpsBusy,
                onEdit = { editingSupply = it; showSupplySheet = true },
                onAddFirst = { editingSupply = null; showSupplySheet = true },
                onAdjustStock = onAdjustStock,
                onBuySupplyExpense = onBuySupplyExpense,
                onSeedDefaults = onSeedSupplies
            )
            1 -> BillsTabContent(
                billsState = billsState,
                isBusy = isOpsBusy,
                onEdit = { editingBill = it; showBillSheet = true },
                onAddFirst = { editingBill = null; showBillSheet = true },
                onPayBill = onPayBill,
                onSeedDefaults = onSeedBills
            )
            2 -> CustomersTabContent(
                customersState = customersState,
                onEdit = { editingCustomer = it; showCustomerSheet = true },
                onAddFirst = { editingCustomer = null; showCustomerSheet = true },
                onIncrementVisit = onIncrementCustomerVisit
            )
            3 -> AssetsTabContent(
                summary = summary,
                assetsState = assetsState,
                onEdit = { editingAsset = it; showAssetSheet = true },
                onAddFirst = { editingAsset = null; showAssetSheet = true }
            )
            else -> CapitalTabContent(
                summary = summary,
                capitalsState = capitalsState,
                onEdit = { editingCapital = it; showCapitalSheet = true },
                onDelete = onDeleteCapital,
                onAddFirst = { editingCapital = null; showCapitalSheet = true }
            )
        }
    }

    if (showSupplySheet) {
        SupplyFormSheet(
            existing = editingSupply,
            isBusy = isOpsBusy,
            onSave = { id, name, cat, unit, cur, min, cost, notes, photoPath ->
                onSaveSupply(id, name, cat, unit, cur, min, cost, notes, photoPath) { showSupplySheet = false }
            },
            onDelete = { onDeleteSupply(it); showSupplySheet = false },
            onDismiss = { showSupplySheet = false }
        )
    }

    if (showBillSheet) {
        BillFormSheet(
            existing = editingBill,
            isBusy = isOpsBusy,
            onSave = { id, name, cat, amt, due, notes ->
                onSaveBill(id, name, cat, amt, due, notes) { showBillSheet = false }
            },
            onDelete = { onDeleteBill(it); showBillSheet = false },
            onDismiss = { showBillSheet = false }
        )
    }

    if (showCustomerSheet) {
        CustomerFormSheet(
            existing = editingCustomer,
            isBusy = isOpsBusy,
            onSave = { id, name, phone, formula, prefs, lastVisit, count, photoPath ->
                onSaveCustomer(id, name, phone, formula, prefs, lastVisit, count, photoPath) { showCustomerSheet = false }
            },
            onDelete = { onDeleteCustomer(it); showCustomerSheet = false },
            onDismiss = { showCustomerSheet = false }
        )
    }

    if (showAssetSheet) {
        AssetFormSheet(
            existing = editingAsset,
            isSubmitting = isSubmitting,
            onSave = { id, name, cat, date, price, qty, life, cond, funding, notes, photoPath ->
                onSaveAsset(id, name, cat, date, price, qty, life, cond, funding, notes, photoPath) {
                    showAssetSheet = false
                }
            },
            onDelete = { id ->
                onDeleteAsset(id)
                showAssetSheet = false
            },
            onDismiss = { showAssetSheet = false }
        )
    }

    if (showCapitalSheet) {
        CapitalFormSheet(
            existing = editingCapital,
            isSubmitting = isSubmitting,
            onSave = { id, type, title, amount, method, date, notes, photoPath ->
                onSaveCapital(id, type, title, amount, method, date, notes, photoPath) {
                    showCapitalSheet = false
                }
            },
            onDelete = { id ->
                onDeleteCapital(id)
                showCapitalSheet = false
            },
            onDismiss = { showCapitalSheet = false }
        )
    }
}

@Composable
private fun AssetsTabContent(
    summary: FinancialSummary,
    assetsState: UiState<List<SalonAsset>>,
    onEdit: (SalonAsset) -> Unit,
    onAddFirst: () -> Unit
) {
    val salonColors = LocalSalonColors.current
    when (assetsState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        is UiState.Error -> EmptyLedgerState(Icons.Rounded.Inventory2, "Gagal memuat aset", assetsState.message)
        is UiState.Success -> {
            val list = assetsState.data
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    SummaryHeaderCard(
                        primaryLabel = "Total Nilai Buku Aset",
                        primaryValue = FinanceCalculator.formatRupiah(summary.totalAssetBookValue),
                        leftLabel = "Harga Perolehan",
                        leftValue = FinanceCalculator.formatCompactRupiah(summary.totalAssetCost),
                        rightLabel = "Penyusutan",
                        rightValue = "-${FinanceCalculator.formatCompactRupiah(summary.totalDepreciation)}"
                    )
                }
                if (list.isEmpty()) {
                    item {
                        EmptyLedgerState(
                            icon = Icons.Rounded.Inventory2,
                            title = "Belum ada aset tercatat",
                            description = "Catat kursi salon, hair dryer, AC, cermin, dan peralatan lainnya lengkap dengan umur pakai.",
                            actionLabel = "Tambah Aset",
                            onAction = onAddFirst
                        )
                    }
                } else {
                    items(list, key = { it.id.ifBlank { it.name } }) { asset ->
                        val cat = AssetCategory.fromRaw(asset.category)
                        val cond = AssetCondition.fromRaw(asset.condition)
                        val fund = FundingSource.fromRaw(asset.fundingSource)
                        val cost = FinanceCalculator.assetTotalCost(asset)
                        val book = FinanceCalculator.assetBookValue(asset)
                        val (condBg, condFg) = when (cond) {
                            AssetCondition.BAIK -> salonColors.confirmedBg to salonColors.confirmedText
                            AssetCondition.PERLU_SERVIS -> salonColors.pendingBg to salonColors.pendingText
                            AssetCondition.RUSAK -> salonColors.cancelledBg to salonColors.cancelledText
                        }

                        Card(
                            onClick = { onEdit(asset) },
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
                                        photoPath = asset.photoPath,
                                        title = asset.name,
                                        size = 56.dp
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${asset.name} (${asset.quantity} unit)",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Surface(color = condBg, shape = RoundedCornerShape(50.dp)) {
                                                Text(
                                                    text = cond.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = condFg,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${cat.label} · ${fund.label} · Beli ${FinanceCalculator.formatIsoDateLabel(asset.purchaseDateIso)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Harga Beli: ${FinanceCalculator.formatRupiah(cost)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Buku: ${FinanceCalculator.formatRupiah(book)}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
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

@Composable
private fun CapitalTabContent(
    summary: FinancialSummary,
    capitalsState: UiState<List<CapitalEntry>>,
    onEdit: (CapitalEntry) -> Unit,
    onDelete: (String) -> Unit,
    onAddFirst: () -> Unit
) {
    when (capitalsState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        is UiState.Error -> EmptyLedgerState(Icons.Rounded.AccountBalanceWallet, "Gagal memuat modal", capitalsState.message)
        is UiState.Success -> {
            val list = capitalsState.data
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    SummaryHeaderCard(
                        primaryLabel = "Modal Bersih Pemilik",
                        primaryValue = FinanceCalculator.formatRupiah(summary.netCapital),
                        leftLabel = "Total Disetor",
                        leftValue = FinanceCalculator.formatCompactRupiah(summary.totalCapitalCashIn + summary.totalCapitalAssetIn),
                        rightLabel = "Penarikan Prive",
                        rightValue = "-${FinanceCalculator.formatCompactRupiah(summary.totalPrive)}"
                    )
                }
                if (list.isEmpty()) {
                    item {
                        EmptyLedgerState(
                            icon = Icons.Rounded.AccountBalanceWallet,
                            title = "Belum ada catatan modal",
                            description = "Catat modal awal buka salon, suntikan modal produk (seperti rebonding/cat), maupun penarikan prive pemilik.",
                            actionLabel = "Catat Modal",
                            onAction = onAddFirst
                        )
                    }
                } else {
                    items(list, key = { it.id.ifBlank { it.title } }) { cap ->
                        val type = CapitalType.fromRaw(cap.type)
                        val method = CapitalPaymentMethod.fromRaw(cap.paymentMethod)
                        val isPrive = type == CapitalType.PRIVE

                        Card(
                            onClick = { onEdit(cap) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PrivatePhotoThumbnail(
                                    photoPath = cap.photoPath,
                                    title = cap.title,
                                    size = 52.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cap.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${type.label} · ${method.label} · ${FinanceCalculator.formatIsoDateLabel(cap.dateIso)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (cap.notes.isNotBlank()) {
                                        Text(
                                            text = cap.notes,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                                Text(
                                    text = "${if (isPrive) "-" else "+"}${FinanceCalculator.formatRupiah(cap.amount)}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isPrive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                                )
                                IconButton(onClick = { onDelete(cap.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.outline)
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
private fun SummaryHeaderCard(
    primaryLabel: String,
    primaryValue: String,
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(primaryLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                primaryValue,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(leftLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(leftValue, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(rightLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(rightValue, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AssetFormSheet(
    existing: SalonAsset?,
    isSubmitting: Boolean,
    onSave: (String?, String, AssetCategory, String, Long, Long, Long, AssetCondition, FundingSource, String, String) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var category by remember { mutableStateOf(AssetCategory.fromRaw(existing?.category)) }
    var dateIso by remember { mutableStateOf(existing?.purchaseDateIso?.ifBlank { FinanceCalculator.todayIso() } ?: FinanceCalculator.todayIso()) }
    var priceText by remember { mutableStateOf(existing?.purchasePrice?.toString().orEmpty()) }
    var qtyText by remember { mutableStateOf(existing?.quantity?.toString() ?: "1") }
    var lifeText by remember { mutableStateOf(existing?.usefulLifeMonths?.toString() ?: "36") }
    var condition by remember { mutableStateOf(AssetCondition.fromRaw(existing?.condition)) }
    var funding by remember { mutableStateOf(FundingSource.fromRaw(existing?.fundingSource)) }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }
    var photoPath by remember { mutableStateOf(existing?.photoPath.orEmpty()) }
    var err by remember { mutableStateOf<String?>(null) }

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
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (existing == null) "Tambah Aset Salon" else "Edit Aset Salon", style = MaterialTheme.typography.headlineSmall)
                if (existing != null) {
                    IconButton(onClick = { onDelete(existing.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus aset", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            OutlinedTextField(value = name, onValueChange = { name = it.take(120) }, label = { Text("Nama Aset") }, placeholder = { Text("Misal: Kursi Hidrolik Salon") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Text("Kategori", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssetCategory.entries.forEach { c ->
                    FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.label) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = priceText, onValueChange = { priceText = it.filter(Char::isDigit).take(10) }, label = { Text("Harga / Unit (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1.4f))
                OutlinedTextField(value = qtyText, onValueChange = { qtyText = it.filter(Char::isDigit).take(4) }, label = { Text("Unit") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.7f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = dateIso, onValueChange = { dateIso = it.take(10) }, label = { Text("Tgl Beli (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.weight(1.3f))
                OutlinedTextField(value = lifeText, onValueChange = { lifeText = it.filter(Char::isDigit).take(3) }, label = { Text("Umur (Bln)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.8f))
            }
            Text("Kondisi", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssetCondition.entries.forEach { c ->
                    FilterChip(selected = condition == c, onClick = { condition = c }, label = { Text(c.label) })
                }
            }
            Text("Sumber Dana (Kas Salon mengurangi saldo kas)", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FundingSource.entries.forEach { f ->
                    FilterChip(selected = funding == f, onClick = { funding = f }, label = { Text(f.label) })
                }
            }
            OutlinedTextField(value = notes, onValueChange = { notes = it.take(400) }, label = { Text("Catatan (opsional)") }, modifier = Modifier.fillMaxWidth())
            PrivatePhotoPickerSection(
                photoPath = photoPath,
                folder = PhotoVaultFolder.ASSETS,
                itemLabel = name,
                sectionTitle = "Foto Aset Salon Privat",
                onPhotoChanged = { photoPath = it }
            )
            err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Button(
                onClick = {
                    val price = priceText.toLongOrNull() ?: -1L
                    val qty = qtyText.toLongOrNull() ?: 0L
                    val life = lifeText.toLongOrNull() ?: 0L
                    when {
                        name.isBlank() -> err = "Nama aset wajib diisi."
                        price < 0L -> err = "Masukkan harga per unit yang valid."
                        qty < 1L -> err = "Jumlah unit minimal 1."
                        !Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(dateIso) -> err = "Format tanggal YYYY-MM-DD."
                        else -> {
                            err = null
                            onSave(existing?.id, name.trim(), category, dateIso, price, qty, life.coerceIn(0, 360), condition, funding, notes.trim(), photoPath)
                        }
                    }
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Simpan Aset")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CapitalFormSheet(
    existing: CapitalEntry?,
    isSubmitting: Boolean,
    onSave: (String?, CapitalType, String, Long, CapitalPaymentMethod, String, String, String) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var type by remember { mutableStateOf(CapitalType.fromRaw(existing?.type)) }
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var amountText by remember { mutableStateOf(existing?.amount?.takeIf { it > 0L }?.toString().orEmpty()) }
    var method by remember { mutableStateOf(CapitalPaymentMethod.fromRaw(existing?.paymentMethod)) }
    var dateIso by remember { mutableStateOf(existing?.dateIso?.ifBlank { FinanceCalculator.todayIso() } ?: FinanceCalculator.todayIso()) }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }
    var photoPath by remember { mutableStateOf(existing?.photoPath.orEmpty()) }
    var err by remember { mutableStateOf<String?>(null) }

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
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (existing == null) "Catat Modal / Prive" else "Edit Modal / Prive", style = MaterialTheme.typography.headlineSmall)
                if (existing != null) {
                    IconButton(onClick = { onDelete(existing.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus modal", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CapitalType.entries.forEach { t ->
                    FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.label) })
                }
            }
            OutlinedTextField(value = title, onValueChange = { title = it.take(120) }, label = { Text("Keterangan / Produk Modal") }, placeholder = { Text("Misal: Modal awal / Obat rebonding & cat") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = amountText, onValueChange = { amountText = it.filter(Char::isDigit).take(10) }, label = { Text("Nominal (Rp)") }, prefix = { Text("Rp ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            Text("Bentuk / Metode", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CapitalPaymentMethod.entries.forEach { m ->
                    FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m.label) })
                }
            }
            OutlinedTextField(value = dateIso, onValueChange = { dateIso = it.take(10) }, label = { Text("Tanggal (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = notes, onValueChange = { notes = it.take(400) }, label = { Text("Catatan (opsional)") }, modifier = Modifier.fillMaxWidth())
            PrivatePhotoPickerSection(
                photoPath = photoPath,
                folder = PhotoVaultFolder.CAPITALS,
                itemLabel = title,
                sectionTitle = "Foto Produk Modal / Bukti Privat",
                onPhotoChanged = { photoPath = it }
            )
            err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Button(
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
                    when {
                        title.isBlank() -> err = "Keterangan wajib diisi."
                        amt <= 0L -> err = "Nominal harus lebih dari Rp0."
                        !Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(dateIso) -> err = "Format tanggal YYYY-MM-DD."
                        else -> {
                            err = null
                            onSave(existing?.id, type, title.trim(), amt, method, dateIso, notes.trim(), photoPath)
                        }
                    }
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Simpan Catatan")
            }
        }
    }
}


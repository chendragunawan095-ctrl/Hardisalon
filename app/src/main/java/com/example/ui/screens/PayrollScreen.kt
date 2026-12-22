package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MoneyOff
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DefaultSalonOps
import com.example.data.FinanceCalculator
import com.example.data.PhotoVaultFolder
import com.example.data.SalonFeeDefaults
import com.example.model.AdvanceStatus
import com.example.model.AttendanceRecord
import com.example.model.AttendanceStatus
import com.example.model.FinanceTransaction
import com.example.model.SalaryScheme
import com.example.model.StaffAdvance
import com.example.model.StaffMember
import com.example.model.StaffPayrollSummary
import com.example.model.UiState
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.PrivatePhotoPickerSection
import com.example.ui.components.PrivatePhotoThumbnail
import com.example.ui.theme.LocalSalonColors
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PayrollScreen(
    staffState: UiState<List<StaffMember>>,
    transactions: List<FinanceTransaction>,
    advancesState: UiState<List<StaffAdvance>>,
    attendanceState: UiState<List<AttendanceRecord>>,
    feeDefaults: SalonFeeDefaults,
    isSubmitting: Boolean,
    isOpsBusy: Boolean,
    onUpdateFeeDefaults: (enabled: Boolean, percent: Long) -> Unit,
    onSaveStaff: (
        id: String?, name: String, role: String, salary: Long, meal: Long, commPct: Long,
        scheme: SalaryScheme, dailySalary: Long, age: Int, birthPlace: String,
        birthDateIso: String, photoPath: String, feeEligible: Boolean, onDone: () -> Unit
    ) -> Unit,
    onDeleteStaff: (String) -> Unit,
    onQuickPayBaseSalary: (StaffMember, Long, String) -> Unit,
    onQuickPayServiceFee: (StaffMember, Long, Int, Long) -> Unit,
    onQuickPayMeal: (StaffMember, Long, Int) -> Unit,
    onAddAdvance: (StaffMember, Long, String, String, () -> Unit) -> Unit,
    onToggleAdvancePaid: (StaffAdvance) -> Unit,
    onDeleteAdvance: (String) -> Unit,
    onRecordAttendance: (StaffMember, AttendanceStatus) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val salonColors = LocalSalonColors.current
    val todayIso = FinanceCalculator.todayIso()
    val advances = (advancesState as? UiState.Success)?.data.orEmpty()
    val attendance = (attendanceState as? UiState.Success)?.data.orEmpty()

    var editingStaff by remember { mutableStateOf<StaffMember?>(null) }
    var showStaffSheet by remember { mutableStateOf(false) }
    var advanceStaff by remember { mutableStateOf<StaffMember?>(null) }
    var attendanceStaff by remember { mutableStateOf<StaffMember?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    var defaultFeeEnabled by remember(feeDefaults) { mutableStateOf(feeDefaults.defaultFeeEnabled) }
    var defaultFeeText by remember(feeDefaults) { mutableStateOf(feeDefaults.defaultFeePercent.toString()) }
    var feeSavedNotice by remember { mutableStateOf(false) }

    val staffList = (staffState as? UiState.Success)?.data.orEmpty()
    val payrollList = remember(staffList, transactions, advances, attendance) {
        DefaultSalonOps.computeStaffPayroll(staffList, transactions, advances, attendance)
    }
    val filteredPayrollList = remember(payrollList, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) payrollList
        else payrollList.filter {
            it.staff.name.lowercase().contains(q) ||
                it.staff.role.lowercase().contains(q) ||
                it.staff.birthPlace.lowercase().contains(q)
        }
    }

    val totalBaseSalary = payrollList.sumOf { it.baseSalaryEarned }
    val totalServiceFee = payrollList.sumOf { it.serviceFeeTotal }
    val totalMealAllowance = payrollList.sumOf { it.calculatedMealAllowance }
    val totalUnpaidAdvance = payrollList.sumOf { it.unpaidAdvanceTotal }
    val totalPayable = payrollList.sumOf { it.netSalaryPayable }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Gaji & Fee Karyawan",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Pisah gaji pokok & fee perawatan",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("payroll_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    Surface(
                        onClick = { editingStaff = null; showStaffSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .height(48.dp)
                            .testTag("payroll_add_staff_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Staf",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 780.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Monthly Payroll Separation Summary
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payroll_hero_summary")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(salonColors.heroGradientStart, salonColors.heroGradientEnd)
                                    )
                                )
                        ) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                drawCircle(
                                    color = salonColors.heroOrb.copy(alpha = 0.22f),
                                    radius = size.minDimension * 0.58f,
                                    center = Offset(size.width * 0.92f, size.height * 0.1f)
                                )
                                drawCircle(
                                    color = salonColors.heroAccent.copy(alpha = 0.12f),
                                    radius = size.minDimension * 0.45f,
                                    center = Offset(size.width * 0.08f, size.height * 0.95f)
                                )
                            }
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "REKAP BULAN INI (${todayIso.take(7)})",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        ),
                                        color = salonColors.heroAccent
                                    )
                                    Surface(
                                        color = Color.White.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(50.dp)
                                    ) {
                                        Text(
                                            text = "${staffList.size} Karyawan",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        color = Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(0.75.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                "Total Gaji Pokok",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.8f)
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                FinanceCalculator.formatRupiah(totalBaseSalary),
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White
                                            )
                                        }
                                    }
                                    Surface(
                                        color = Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(0.75.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                "Total Fee Perawatan",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.8f)
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                FinanceCalculator.formatRupiah(totalServiceFee),
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = salonColors.heroAccent
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Uang Makan: ${FinanceCalculator.formatCompactRupiah(totalMealAllowance)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = "Kasbon: -${FinanceCalculator.formatCompactRupiah(totalUnpaidAdvance)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = salonColors.heroExpenseText
                                    )
                                }
                                HorizontalDivider(color = Color.White.copy(alpha = 0.18f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Total Kewajiban Bersih (Pokok + Fee - Kasbon)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = FinanceCalculator.formatRupiah(totalPayable),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // Default Fee Mode Settings Card (Editable by Admin Anytime)
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                            .testTag("payroll_fee_defaults_card")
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Rounded.Percent,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Default Mode Fee Transaksi",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Otomatis diterapkan saat catat jasa baru",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = defaultFeeEnabled,
                                    onCheckedChange = { checked ->
                                        defaultFeeEnabled = checked
                                        feeSavedNotice = false
                                        val pct = (defaultFeeText.toLongOrNull() ?: 15L).coerceIn(0L, 100L)
                                        onUpdateFeeDefaults(checked, pct)
                                        feeSavedNotice = true
                                    },
                                    modifier = Modifier.testTag("payroll_default_fee_switch")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = defaultFeeText,
                                    onValueChange = { raw ->
                                        defaultFeeText = raw.filter(Char::isDigit).take(3)
                                        feeSavedNotice = false
                                    },
                                    label = { Text("Persen Fee Default (%)") },
                                    suffix = { Text("%") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("payroll_default_fee_percent_input")
                                )
                                Button(
                                    onClick = {
                                        val pct = (defaultFeeText.toLongOrNull() ?: 0L).coerceIn(0L, 100L)
                                        defaultFeeText = pct.toString()
                                        onUpdateFeeDefaults(defaultFeeEnabled, pct)
                                        feeSavedNotice = true
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("payroll_save_fee_default_button")
                                ) {
                                    Text("Simpan")
                                }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(10L, 15L, 20L, 25L, 30L).forEach { pct ->
                                    val selected = defaultFeeText.toLongOrNull() == pct
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            defaultFeeText = pct.toString()
                                            onUpdateFeeDefaults(defaultFeeEnabled, pct)
                                            feeSavedNotice = true
                                        },
                                        label = { Text("$pct%") }
                                    )
                                }
                            }
                            if (feeSavedNotice) {
                                Text(
                                    text = if (defaultFeeEnabled) {
                                        "Tersimpan: Mode Fee otomatis AKTIF ($defaultFeeText%) di setiap transaksi jasa baru. Admin tetap bisa ON/OFF & ubah % per transaksi."
                                    } else {
                                        "Tersimpan: Mode Fee default MATI ($defaultFeeText% siap dipakai saat diaktifkan di transaksi)."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            } else {
                                Text(
                                    text = "Catatan: Fee dihitung terpisah dari gaji pokok (contoh: Rp35.000 - 15% = Rp29.750 masuk salon, Rp5.250 masuk Fee karyawan).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                when (staffState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            EmptyLedgerState(
                                Icons.Rounded.People,
                                "Gagal memuat data karyawan",
                                staffState.message
                            )
                        }
                    }
                    is UiState.Success -> {
                        if (payrollList.isEmpty()) {
                            item {
                                EmptyLedgerState(
                                    icon = Icons.Rounded.People,
                                    title = "Belum ada data karyawan",
                                    description = "Tambahkan profil lengkap karyawan (nama, usia, TTL, foto privat) serta pisahkan gaji pokok & fee perawatan.",
                                    actionLabel = "Tambah Karyawan",
                                    onAction = { editingStaff = null; showStaffSheet = true }
                                )
                            }
                        } else {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Daftar Karyawan (${payrollList.size})",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = "Ketuk edit untuk profil & foto",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (payrollList.size > 1 || searchQuery.isNotBlank()) {
                                        OutlinedTextField(
                                            value = searchQuery,
                                            onValueChange = { searchQuery = it },
                                            placeholder = { Text("Cari nama, posisi, atau kota lahir...") },
                                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                            trailingIcon = {
                                                if (searchQuery.isNotBlank()) {
                                                    IconButton(onClick = { searchQuery = "" }) {
                                                        Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
                                                    }
                                                }
                                            },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("payroll_search_input")
                                        )
                                    }
                                }
                            }
                            if (filteredPayrollList.isEmpty()) {
                                item {
                                    Text(
                                        text = "Tidak ada karyawan yang cocok dengan \"$searchQuery\".",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            } else {
                                items(filteredPayrollList, key = { it.staff.id.ifBlank { it.staff.name } }) { p ->
                                    StaffPayrollCard(
                                        summary = p,
                                        todayStatus = attendance
                                            .firstOrNull { it.staffId == p.staff.id && it.dateIso == todayIso }
                                            ?.let { AttendanceStatus.fromRaw(it.status) },
                                        onEditStaff = { editingStaff = p.staff; showStaffSheet = true },
                                        onOpenAttendance = { attendanceStaff = p.staff },
                                        onOpenAdvance = { advanceStaff = p.staff },
                                        onPayBaseSalary = {
                                            val scheme = SalaryScheme.fromRaw(p.staff.salaryScheme)
                                            val label = if (scheme == SalaryScheme.HARIAN) {
                                                "Upah Harian ${p.staff.name} (${p.presentDaysMonth} hr)"
                                            } else {
                                                "Gaji Pokok ${p.staff.name}"
                                            }
                                            onQuickPayBaseSalary(p.staff, p.netBaseSalaryPayable, label)
                                        },
                                        onPayFee = {
                                            val scheme = SalaryScheme.fromRaw(p.staff.salaryScheme)
                                            val payableFee = if (scheme == SalaryScheme.PERSENAN) {
                                                (p.serviceFeeTotal - p.unpaidAdvanceTotal).coerceAtLeast(0L)
                                            } else {
                                                p.serviceFeeTotal
                                            }
                                            onQuickPayServiceFee(
                                                p.staff,
                                                payableFee,
                                                p.feeTxCount,
                                                if (scheme == SalaryScheme.PERSENAN) p.unpaidAdvanceTotal else 0L
                                            )
                                        },
                                        onPayMeal = {
                                            val amt = if (p.calculatedMealAllowance > 0L) {
                                                p.calculatedMealAllowance
                                            } else {
                                                p.staff.dailyMealAllowance
                                            }
                                            onQuickPayMeal(p.staff, amt, p.presentDaysMonth)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (advances.isNotEmpty()) {
                    item {
                        Text(
                            text = "Riwayat Kasbon Karyawan",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(
                        advances,
                        key = { it.id.ifBlank { "${it.staffId}_${it.dateIso}_${it.amount}" } }
                    ) { adv ->
                        val isPaid = AdvanceStatus.fromRaw(adv.status) == AdvanceStatus.LUNAS
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${adv.staffName} · ${FinanceCalculator.formatRupiah(adv.amount)}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = FinanceCalculator.formatIsoDateLabel(adv.dateIso) +
                                            if (adv.notes.isNotBlank()) " · ${adv.notes}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FilterChip(
                                    selected = isPaid,
                                    onClick = { onToggleAdvancePaid(adv) },
                                    label = { Text(if (isPaid) "Lunas" else "Belum") }
                                )
                                IconButton(onClick = { onDeleteAdvance(adv.id) }) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Hapus kasbon",
                                        tint = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStaffSheet) {
        StaffFormSheet(
            existing = editingStaff,
            isSubmitting = isSubmitting,
            onSave = { id, name, role, salary, meal, commPct, scheme, dailySalary, age, birthPlace, birthDateIso, photoPath, feeEligible ->
                onSaveStaff(id, name, role, salary, meal, commPct, scheme, dailySalary, age, birthPlace, birthDateIso, photoPath, feeEligible) {
                    showStaffSheet = false
                }
            },
            onDelete = { id ->
                onDeleteStaff(id)
                showStaffSheet = false
            },
            onDismiss = { showStaffSheet = false }
        )
    }

    advanceStaff?.let { stf ->
        AdvanceFormDialog(
            staff = stf,
            isBusy = isOpsBusy,
            onSave = { amt, dateIso, notes ->
                onAddAdvance(stf, amt, dateIso, notes) { advanceStaff = null }
            },
            onDismiss = { advanceStaff = null }
        )
    }

    attendanceStaff?.let { stf ->
        val todayRec = attendance.firstOrNull { it.staffId == stf.id && it.dateIso == todayIso }
        AttendanceDialog(
            staff = stf,
            todayStatus = todayRec?.let { AttendanceStatus.fromRaw(it.status) },
            onSelect = { status -> onRecordAttendance(stf, status) },
            onDismiss = { attendanceStaff = null }
        )
    }
}

@Composable
private fun StaffPayrollCard(
    summary: StaffPayrollSummary,
    todayStatus: AttendanceStatus?,
    onEditStaff: () -> Unit,
    onOpenAttendance: () -> Unit,
    onOpenAdvance: () -> Unit,
    onPayBaseSalary: () -> Unit,
    onPayFee: () -> Unit,
    onPayMeal: () -> Unit
) {
    val salonColors = LocalSalonColors.current
    val stf = summary.staff
    val scheme = SalaryScheme.fromRaw(stf.salaryScheme)
    var showFeeDetails by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .testTag("payroll_staff_card_${stf.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val resolvedAge = FinanceCalculator.resolveStaffAge(stf.birthDateIso, stf.age)
            val birthLine = buildString {
                if (stf.birthPlace.isNotBlank()) append(stf.birthPlace)
                if (stf.birthDateIso.isNotBlank()) {
                    if (isNotEmpty()) append(", ")
                    append(FinanceCalculator.formatIsoDateLabel(stf.birthDateIso))
                }
            }
            val initials = stf.name.trim()
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }
                .ifBlank { "ST" }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (stf.photoPath.isNotBlank()) {
                    PrivatePhotoThumbnail(
                        photoPath = stf.photoPath,
                        title = stf.name,
                        size = 58.dp
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stf.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onEditStaff) {
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = "Edit profil ${stf.name}",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = buildString {
                            append(stf.role)
                            append(" · ")
                            append(scheme.label)
                            if (resolvedAge != null) {
                                append(" · $resolvedAge th")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (birthLine.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Cake,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = birthLine,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Text(
                            text = "TTL belum diisi · ketuk edit untuk melengkapi",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Surface(
                        color = if (todayStatus == AttendanceStatus.HADIR) {
                            salonColors.confirmedBg
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            text = todayStatus?.let { "Hari ini: ${it.label}" } ?: "Belum Absen",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (todayStatus == AttendanceStatus.HADIR) {
                                salonColors.confirmedText
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Box 1: Gaji Pokok (Separated!)
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "GAJI POKOK / UPAH",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    when (scheme) {
                        SalaryScheme.BULANAN -> PayrollBreakdownRow(
                            "Gaji Pokok Bulanan",
                            FinanceCalculator.formatRupiah(summary.baseSalaryEarned)
                        )
                        SalaryScheme.HARIAN -> PayrollBreakdownRow(
                            "Upah Harian (${summary.presentDaysMonth} hr × ${FinanceCalculator.formatCompactRupiah(stf.dailySalary)})",
                            FinanceCalculator.formatRupiah(summary.baseSalaryEarned)
                        )
                        SalaryScheme.PERSENAN -> PayrollBreakdownRow(
                            "Tanpa Gaji Pokok (Skema Persenan)",
                            "Rp0"
                        )
                    }
                    if (summary.unpaidAdvanceTotal > 0L) {
                        PayrollBreakdownRow(
                            "Potongan Kasbon Belum Lunas",
                            "-${FinanceCalculator.formatRupiah(summary.unpaidAdvanceTotal)}",
                            valueColor = MaterialTheme.colorScheme.error
                        )
                    }
                    if (scheme != SalaryScheme.PERSENAN) {
                        PayrollBreakdownRow(
                            "Gaji Pokok Bersih Dibayar",
                            FinanceCalculator.formatRupiah(summary.netBaseSalaryPayable),
                            bold = true,
                            valueColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Box 2: Fee Perawatan (Strictly Separated — only shown when employee receives fees!)
            if (stf.receivesServiceFee) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = summary.feeTransactions.isNotEmpty()) {
                                    showFeeDetails = !showFeeDetails
                                },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "FEE PERAWATAN (${summary.feeTxCount} transaksi aktif)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = if (summary.feeTxCount > 0) {
                                        "Ketuk untuk lihat rincian potongan transaksi"
                                    } else {
                                        "Belum ada transaksi dengan Mode Fee aktif bulan ini"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = FinanceCalculator.formatRupiah(summary.serviceFeeTotal),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                if (summary.feeTransactions.isNotEmpty()) {
                                    Icon(
                                        imageVector = if (showFeeDetails) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "Lihat rincian fee",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = showFeeDetails) {
                            Column(
                                modifier = Modifier.padding(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                                summary.feeTransactions.forEach { tx ->
                                    val feeVal = if (tx.feeAmount > 0L) tx.feeAmount else (tx.amount * tx.feePercent) / 100L
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${tx.title} (${FinanceCalculator.formatCompactRupiah(tx.amount)} · ${tx.feePercent}%)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "+${FinanceCalculator.formatRupiah(feeVal)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Gaji Pokok Saja · Tanpa Sistem Fee",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }

            // Meal allowance line
            PayrollBreakdownRow(
                "Uang Makan Otomatis (${summary.presentDaysMonth} hr hadir)",
                FinanceCalculator.formatRupiah(summary.calculatedMealAllowance)
            )

            // Separate Payment Action Buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (scheme != SalaryScheme.PERSENAN) {
                    Button(
                        onClick = onPayBaseSalary,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pay_base_salary_${stf.id}")
                    ) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Bayar Gaji Pokok", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (stf.receivesServiceFee) {
                    Button(
                        onClick = onPayFee,
                        enabled = summary.serviceFeeTotal > 0L,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pay_service_fee_${stf.id}")
                    ) {
                        Icon(Icons.Rounded.Savings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Bayar Fee", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onOpenAttendance,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.EventAvailable, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Absen", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenAdvance,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.MoneyOff, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Kasbon", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onPayMeal,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Restaurant, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Makan", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun PayrollBreakdownRow(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            label,
            style = if (bold) MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.labelSmall,
            color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            value,
            style = if (bold) MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.labelSmall,
            color = valueColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun StaffFormSheet(
    existing: StaffMember?,
    isSubmitting: Boolean,
    onSave: (
        id: String?, name: String, role: String, salary: Long, meal: Long, commPct: Long,
        scheme: SalaryScheme, dailySalary: Long, age: Int, birthPlace: String,
        birthDateIso: String, photoPath: String, feeEligible: Boolean
    ) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var role by remember { mutableStateOf(existing?.role.orEmpty()) }
    var birthPlace by remember { mutableStateOf(existing?.birthPlace.orEmpty()) }
    var birthDateIso by remember { mutableStateOf(existing?.birthDateIso.orEmpty()) }
    var ageText by remember {
        mutableStateOf(
            existing?.let {
                FinanceCalculator.resolveStaffAge(it.birthDateIso, it.age)?.toString()
            }.orEmpty()
        )
    }
    var photoPath by remember { mutableStateOf(existing?.photoPath.orEmpty()) }
    var showBirthDatePicker by remember { mutableStateOf(false) }

    var scheme by remember { mutableStateOf(SalaryScheme.fromRaw(existing?.salaryScheme)) }
    var feeEligible by remember { mutableStateOf(existing?.feeEligible ?: true) }
    var salaryText by remember { mutableStateOf(existing?.monthlySalary?.takeIf { it > 0L }?.toString().orEmpty()) }
    var dailySalaryText by remember { mutableStateOf(existing?.dailySalary?.takeIf { it > 0L }?.toString().orEmpty()) }
    var mealText by remember { mutableStateOf(existing?.dailyMealAllowance?.takeIf { it > 0L }?.toString().orEmpty()) }
    var commText by remember { mutableStateOf(existing?.commissionPercent?.takeIf { it > 0L }?.toString().orEmpty()) }
    var err by remember { mutableStateOf<String?>(null) }

    val autoAge = remember(birthDateIso) { FinanceCalculator.computeAgeYears(birthDateIso) }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (existing == null) "Tambah Karyawan" else "Edit Profil Karyawan",
                    style = MaterialTheme.typography.headlineSmall
                )
                if (existing != null) {
                    IconButton(onClick = { onDelete(existing.id) }) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus karyawan",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            PrivatePhotoPickerSection(
                photoPath = photoPath,
                folder = PhotoVaultFolder.STAFF,
                itemLabel = name.ifBlank { "Karyawan" },
                sectionTitle = "Foto Karyawan (Privat & Watermark)",
                onPhotoChanged = { photoPath = it },
                modifier = Modifier.testTag("staff_photo_picker")
            )

            Text("Data Pribadi", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(80) },
                label = { Text("Nama Lengkap Karyawan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("staff_name_input")
            )
            OutlinedTextField(
                value = role,
                onValueChange = { role = it.take(60) },
                label = { Text("Posisi / Jabatan") },
                placeholder = { Text("Misal: Stylist / Asisten / Kasir") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("staff_role_input")
            )
            OutlinedTextField(
                value = birthPlace,
                onValueChange = { birthPlace = it.take(60) },
                label = { Text("Tempat Lahir") },
                placeholder = { Text("Misal: Bandung / Jakarta") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("staff_birth_place_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                OutlinedTextField(
                    value = birthDateIso,
                    onValueChange = { raw ->
                        birthDateIso = raw.take(10)
                        FinanceCalculator.computeAgeYears(raw.take(10))?.let {
                            ageText = it.toString()
                        }
                    },
                    label = { Text("Tgl Lahir (YYYY-MM-DD)") },
                    placeholder = { Text("1999-05-14") },
                    trailingIcon = {
                        IconButton(onClick = { showBirthDatePicker = true }) {
                            Icon(Icons.Rounded.DateRange, contentDescription = "Pilih tanggal lahir")
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1.45f).testTag("staff_birth_date_input")
                )
                OutlinedTextField(
                    value = autoAge?.toString() ?: ageText,
                    onValueChange = { ageText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Usia") },
                    suffix = { Text("th") },
                    enabled = autoAge == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.75f).testTag("staff_age_input")
                )
            }
            if (autoAge != null && birthDateIso.length == 10) {
                Text(
                    text = "Terbaca: ${FinanceCalculator.formatIsoDateLabel(birthDateIso)} · Usia otomatis $autoAge tahun",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
            Text("Gaji Pokok & Fee Perawatan", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SalaryScheme.entries.forEach { option ->
                    FilterChip(
                        selected = scheme == option,
                        onClick = {
                            scheme = option
                            if (option == SalaryScheme.PERSENAN) feeEligible = true
                            err = null
                        },
                        label = { Text(option.label) },
                        modifier = Modifier.testTag("salary_scheme_${option.name.lowercase()}")
                    )
                }
            }

            when (scheme) {
                SalaryScheme.BULANAN -> {
                    OutlinedTextField(
                        value = salaryText,
                        onValueChange = { salaryText = it.filter(Char::isDigit).take(9) },
                        label = { Text("Gaji Pokok / Bulan (Rp)") },
                        prefix = { Text("Rp ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("staff_monthly_salary_input")
                    )
                }
                SalaryScheme.HARIAN -> {
                    OutlinedTextField(
                        value = dailySalaryText,
                        onValueChange = { dailySalaryText = it.filter(Char::isDigit).take(9) },
                        label = { Text("Upah Harian (Rp)") },
                        supportingText = { Text("Otomatis dikalikan jumlah hari Hadir bulan berjalan.") },
                        prefix = { Text("Rp ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("staff_daily_salary_input")
                    )
                }
                SalaryScheme.PERSENAN -> {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Tanpa gaji pokok. Penghasilan berasal dari transaksi jasa dengan Mode Fee AKTIF yang dikerjakan karyawan ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            val effectiveStaffFeeEligible = scheme == SalaryScheme.PERSENAN || feeEligible
            if (scheme != SalaryScheme.PERSENAN) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mendapat Sistem Fee?",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (feeEligible) {
                                    "Aktif: Gaji Pokok + Fee Perawatan"
                                } else {
                                    "Mati: Hanya Gaji Pokok (tanpa fee)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = feeEligible,
                            onCheckedChange = { feeEligible = it },
                            modifier = Modifier.testTag("staff_fee_eligible_switch")
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = mealText,
                    onValueChange = { mealText = it.filter(Char::isDigit).take(8) },
                    label = { Text("Uang Makan / Hari") },
                    prefix = { Text("Rp ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1.25f)
                )
                if (effectiveStaffFeeEligible) {
                    OutlinedTextField(
                        value = commText,
                        onValueChange = { commText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Fee Default (%)") },
                        suffix = { Text("%") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.95f)
                            .testTag("staff_commission_input")
                    )
                }
            }
            Text(
                text = if (effectiveStaffFeeEligible) {
                    "Besar fee tiap transaksi tetap bisa diatur ON/OFF dan diubah % nya saat mencatat transaksi jasa."
                } else {
                    "Saat karyawan ini dipilih di form transaksi, Mode Fee otomatis dimatikan agar hanya mendapat gaji pokok."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            err?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = {
                    val comm = if (effectiveStaffFeeEligible) {
                        (commText.toLongOrNull() ?: 0L).coerceIn(0L, 100L)
                    } else 0L
                    val monthlyAmt = salaryText.toLongOrNull() ?: 0L
                    val dailyAmt = dailySalaryText.toLongOrNull() ?: 0L
                    val resolvedAge = autoAge ?: (ageText.toIntOrNull() ?: 0).coerceIn(0, 120)
                    when {
                        name.isBlank() -> err = "Nama lengkap karyawan wajib diisi."
                        role.isBlank() -> err = "Posisi wajib diisi."
                        scheme == SalaryScheme.PERSENAN && comm <= 0L ->
                            err = "Isi persentase fee default lebih dari 0% untuk skema Persenan."
                        scheme == SalaryScheme.HARIAN && dailyAmt <= 0L ->
                            err = "Isi nominal upah harian lebih dari Rp0."
                        else -> {
                            err = null
                            onSave(
                                existing?.id,
                                name.trim(),
                                role.trim(),
                                if (scheme == SalaryScheme.BULANAN) monthlyAmt else 0L,
                                mealText.toLongOrNull() ?: 0L,
                                comm,
                                scheme,
                                if (scheme == SalaryScheme.HARIAN) dailyAmt else 0L,
                                resolvedAge,
                                birthPlace.trim(),
                                birthDateIso.trim(),
                                photoPath,
                                effectiveStaffFeeEligible
                            )
                        }
                    }
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_staff_button")
            ) {
                Text("Simpan Karyawan")
            }
        }
    }

    if (showBirthDatePicker) {
        val initialMillis = remember(birthDateIso) {
            val parts = birthDateIso.split("-")
            if (parts.size == 3) {
                val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                val y = parts[0].toIntOrNull()
                val m = parts[1].toIntOrNull()
                val d = parts[2].toIntOrNull()
                if (y != null && m != null && d != null) {
                    cal.set(y, (m - 1).coerceIn(0, 11), d.coerceIn(1, 31), 12, 0, 0)
                    cal.timeInMillis
                } else null
            } else null
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showBirthDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = millis
                            }
                            val iso = String.format(
                                Locale.US,
                                "%04d-%02d-%02d",
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH) + 1,
                                cal.get(Calendar.DAY_OF_MONTH)
                            )
                            birthDateIso = iso
                            FinanceCalculator.computeAgeYears(iso)?.let {
                                ageText = it.toString()
                            }
                        }
                        showBirthDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBirthDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

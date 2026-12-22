package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.DefaultSalonOps
import com.example.data.DefaultSalonServices
import com.example.data.FeePreferences
import com.example.data.FinanceCalculator
import com.example.data.FinanceRepository
import com.example.data.OpsRepository
import com.example.data.local.HardiSalonDatabase
import com.example.model.BillCategory
import com.example.model.ReportPeriod
import com.example.model.SalonSupply
import com.example.model.ServiceSegment
import com.example.model.TransactionCategory
import com.example.model.TransactionType
import com.example.model.UiState
import com.example.ui.FinanceViewModel
import com.example.ui.OpsViewModel
import com.example.ui.components.AboutAppDialog
import com.example.ui.components.CashClosingSheet
import com.example.ui.components.IncomeReceiptDialog
import com.example.ui.components.TargetEditorDialog
import com.example.ui.components.ThemePickerSheet
import com.example.ui.components.TransactionFormSeed
import com.example.ui.components.TransactionFormSheet
import com.example.ui.screens.AssetsCapitalScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PayrollScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.LarasSalonTheme
import com.example.ui.theme.SalonThemePreset
import com.example.ui.theme.ThemeAppearanceMode
import com.example.ui.theme.ThemePreferences
import java.util.Calendar

enum class FinanceTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME(R.string.nav_home, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_home"),
    SERVICES(R.string.nav_services, Icons.Rounded.ContentCut, Icons.Outlined.ContentCut, "nav_services"),
    TRANSACTIONS(R.string.nav_transactions, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_transactions"),
    REPORT(R.string.nav_report, Icons.Rounded.Assessment, Icons.Outlined.Assessment, "nav_report"),
    ASSETS(R.string.nav_assets, Icons.Rounded.Inventory2, Icons.Outlined.Inventory2, "nav_assets")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var activePreset by remember { mutableStateOf(ThemePreferences.loadPreset(this)) }
            var appearanceMode by remember { mutableStateOf(ThemePreferences.loadAppearance(this)) }
            var showThemePicker by remember { mutableStateOf(false) }

            LarasSalonTheme(
                preset = activePreset,
                appearanceMode = appearanceMode
            ) {
                HardiSalonLocalShell(
                    activeTheme = activePreset,
                    onOpenThemePicker = { showThemePicker = true }
                )
                if (showThemePicker) {
                    ThemePickerSheet(
                        currentPreset = activePreset,
                        currentAppearance = appearanceMode,
                        onSelectPreset = { chosen ->
                            activePreset = chosen
                            ThemePreferences.savePreset(this, chosen)
                        },
                        onSelectAppearance = { mode ->
                            appearanceMode = mode
                            ThemePreferences.saveAppearance(this, mode)
                        },
                        onDismiss = { showThemePicker = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun HardiSalonLocalShell(
    activeTheme: SalonThemePreset,
    onOpenThemePicker: () -> Unit
) {
    val viewModel: FinanceViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = HardiSalonDatabase.getInstance(app)
                FinanceViewModel(repository = FinanceRepository(app, db))
            }
        }
    )

    val opsViewModel: OpsViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = HardiSalonDatabase.getInstance(app)
                OpsViewModel(repository = OpsRepository(app, db))
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val transactionsState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val assetsState by viewModel.assetsState.collectAsStateWithLifecycle()
    val capitalsState by viewModel.capitalsState.collectAsStateWithLifecycle()
    val staffState by viewModel.staffState.collectAsStateWithLifecycle()
    val servicesState by viewModel.servicesState.collectAsStateWithLifecycle()
    val selectedPeriod by viewModel.selectedPeriod.collectAsStateWithLifecycle()
    val summary by viewModel.summaryState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val incomeReceipt by viewModel.incomeReceiptDialog.collectAsStateWithLifecycle()

    val suppliesState by opsViewModel.suppliesState.collectAsStateWithLifecycle()
    val billsState by opsViewModel.billsState.collectAsStateWithLifecycle()
    val advancesState by opsViewModel.advancesState.collectAsStateWithLifecycle()
    val attendanceState by opsViewModel.attendanceState.collectAsStateWithLifecycle()
    val closingsState by opsViewModel.closingsState.collectAsStateWithLifecycle()
    val customersState by opsViewModel.customersState.collectAsStateWithLifecycle()
    val isOpsBusy by opsViewModel.isBusy.collectAsStateWithLifecycle()

    val ownerProfile = (profileState as? UiState.Success)?.data
    val ownerName = ownerProfile?.ownerName ?: "Admin Hardi Salon"
    val dailyTarget = ownerProfile?.dailyTarget ?: 0L
    val monthlyTarget = ownerProfile?.monthlyTarget ?: 0L

    val allTransactions = (transactionsState as? UiState.Success)?.data.orEmpty()
    val staffList = (staffState as? UiState.Success)?.data.orEmpty()
    val servicesList = (servicesState as? UiState.Success)?.data.orEmpty()
    val suppliesList = (suppliesState as? UiState.Success)?.data.orEmpty()
    val billsList = (billsState as? UiState.Success)?.data.orEmpty()
    val advancesList = (advancesState as? UiState.Success)?.data.orEmpty()
    val attendanceList = (attendanceState as? UiState.Success)?.data.orEmpty()
    val closingsList = (closingsState as? UiState.Success)?.data.orEmpty()

    val recentIncomes = remember(allTransactions) {
        allTransactions.filter { TransactionType.fromRaw(it.type) == TransactionType.MASUK }
    }
    val todayIso = FinanceCalculator.todayIso()
    val thisMonthIso = todayIso.take(7)
    val todayDayOfMonth = remember { Calendar.getInstance().get(Calendar.DAY_OF_MONTH).toLong() }

    val todayIncome = remember(allTransactions, todayIso) {
        allTransactions.filter {
            TransactionType.fromRaw(it.type) == TransactionType.MASUK && it.dateIso == todayIso
        }.sumOf { it.netSalonAmount }
    }
    val monthIncome = remember(allTransactions, thisMonthIso) {
        allTransactions.filter {
            TransactionType.fromRaw(it.type) == TransactionType.MASUK && it.dateIso.startsWith(thisMonthIso)
        }.sumOf { it.netSalonAmount }
    }
    val lowStockCount = remember(suppliesList) {
        suppliesList.count { it.currentStock <= it.minStock }
    }
    val unpaidBillsDueCount = remember(billsList, thisMonthIso, todayDayOfMonth) {
        billsList.count { it.lastPaidMonthIso != thisMonthIso && todayDayOfMonth >= (it.dueDay - 3L) }
    }
    val trendPoints7d = remember(allTransactions) {
        DefaultSalonOps.computeTrendPoints(allTransactions, ReportPeriod.BULAN_INI)
    }

    val context = LocalContext.current
    var feeDefaults by remember { mutableStateOf(FeePreferences.load(context)) }
    var activeTab by remember { mutableStateOf(FinanceTab.HOME) }
    var assetsInitialTab by remember { mutableIntStateOf(0) }
    var showPayrollScreen by remember { mutableStateOf(false) }
    var txFormSeed by remember { mutableStateOf<TransactionFormSeed?>(null) }
    var showTargetDialog by remember { mutableStateOf(false) }
    var showClosingSheet by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var pendingBillIdToMarkPaid by remember { mutableStateOf<String?>(null) }
    var pendingRestockSupply by remember { mutableStateOf<SalonSupply?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(opsViewModel) {
        opsViewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (showPayrollScreen) {
        PayrollScreen(
            staffState = staffState,
            transactions = allTransactions,
            advancesState = advancesState,
            attendanceState = attendanceState,
            feeDefaults = feeDefaults,
            isSubmitting = isSubmitting,
            isOpsBusy = isOpsBusy,
            onUpdateFeeDefaults = { enabled, percent ->
                FeePreferences.save(context, enabled, percent)
                feeDefaults = FeePreferences.load(context)
            },
            onSaveStaff = { id, name, role, salary, meal, commPct, scheme, dailySalary, age, birthPlace, birthDateIso, photoPath, feeEligible, onDone ->
                viewModel.saveStaff(
                    staffId = id,
                    name = name,
                    role = role,
                    monthlySalary = salary,
                    dailyMealAllowance = meal,
                    commissionPercent = commPct,
                    salaryScheme = scheme,
                    dailySalary = dailySalary,
                    age = age,
                    birthPlace = birthPlace,
                    birthDateIso = birthDateIso,
                    photoPath = photoPath,
                    feeEligible = feeEligible,
                    onDone = onDone
                )
            },
            onDeleteStaff = { viewModel.deleteStaff(it) },
            onQuickPayBaseSalary = { stf, baseAmt, titleLabel ->
                txFormSeed = TransactionFormSeed(
                    initialType = TransactionType.KELUAR,
                    initialCategory = TransactionCategory.GAJI_KARYAWAN,
                    initialAmount = baseAmt,
                    initialTitle = titleLabel,
                    initialPerson = stf.name,
                    initialNotes = "Pembayaran gaji pokok terpisah dari fee perawatan"
                )
            },
            onQuickPayServiceFee = { stf, feeAmt, txCount, kasbonDeducted ->
                val noteText = buildString {
                    append("Fee dari $txCount transaksi perawatan (terpisah dari gaji pokok)")
                    if (kasbonDeducted > 0L) {
                        append(" · Potong kasbon ${FinanceCalculator.formatRupiah(kasbonDeducted)}")
                    }
                }
                txFormSeed = TransactionFormSeed(
                    initialType = TransactionType.KELUAR,
                    initialCategory = TransactionCategory.GAJI_KARYAWAN,
                    initialAmount = feeAmt,
                    initialTitle = "Fee Perawatan ${stf.name}",
                    initialPerson = stf.name,
                    initialNotes = noteText
                )
            },
            onQuickPayMeal = { stf, mealAmt, presentDays ->
                val noteText = if (presentDays > 0) "Otomatis dari $presentDays hari hadir bulan ini" else ""
                txFormSeed = TransactionFormSeed(
                    initialType = TransactionType.KELUAR,
                    initialCategory = TransactionCategory.UANG_MAKAN,
                    initialAmount = mealAmt,
                    initialTitle = "Uang makan ${stf.name}",
                    initialPerson = stf.name,
                    initialNotes = noteText
                )
            },
            onAddAdvance = { stf, amt, dateIso, notes, onDone ->
                opsViewModel.addAdvance(stf.id, stf.name, amt, dateIso, notes, onDone)
            },
            onToggleAdvancePaid = { opsViewModel.toggleAdvancePaid(it) },
            onDeleteAdvance = { opsViewModel.deleteAdvance(it) },
            onRecordAttendance = { stf, status ->
                opsViewModel.recordAttendance(stf.id, stf.name, todayIso, status)
            },
            onBack = { showPayrollScreen = false }
        )
    } else {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (activeTab != FinanceTab.SERVICES) {
                    ExtendedFloatingActionButton(
                        onClick = { txFormSeed = TransactionFormSeed(initialType = TransactionType.MASUK) },
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.action_record)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_record_transaction")
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        FinanceTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            FinanceTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 780.dp)

                        when (activeTab) {
                            FinanceTab.HOME -> DashboardScreen(
                                ownerName = ownerName,
                                summary = summary,
                                selectedPeriod = selectedPeriod,
                                recentIncomes = recentIncomes,
                                dailyTarget = dailyTarget,
                                monthlyTarget = monthlyTarget,
                                todayIncome = todayIncome,
                                monthIncome = monthIncome,
                                lowStockCount = lowStockCount,
                                unpaidBillsDueCount = unpaidBillsDueCount,
                                trendPoints = trendPoints7d,
                                onSelectPeriod = { viewModel.selectPeriod(it) },
                                onQuickAddIncome = {
                                    txFormSeed = TransactionFormSeed(initialType = TransactionType.MASUK)
                                },
                                onQuickAddExpense = {
                                    txFormSeed = TransactionFormSeed(
                                        initialType = TransactionType.KELUAR,
                                        initialCategory = TransactionCategory.BAHAN_SALON
                                    )
                                },
                                onQuickMealOrSalary = {
                                    txFormSeed = TransactionFormSeed(
                                        initialType = TransactionType.KELUAR,
                                        initialCategory = TransactionCategory.UANG_MAKAN
                                    )
                                },
                                onOpenCashClosing = { showClosingSheet = true },
                                onEditTargets = { showTargetDialog = true },
                                onOpenSuppliesAlert = {
                                    assetsInitialTab = 0
                                    activeTab = FinanceTab.ASSETS
                                },
                                onOpenBillsAlert = {
                                    assetsInitialTab = 1
                                    activeTab = FinanceTab.ASSETS
                                },
                                onOpenServices = { activeTab = FinanceTab.SERVICES },
                                onOpenTransactions = { activeTab = FinanceTab.TRANSACTIONS },
                                onOpenReport = { activeTab = FinanceTab.REPORT },
                                onOpenAssets = {
                                    assetsInitialTab = 3
                                    activeTab = FinanceTab.ASSETS
                                },
                                onOpenPayroll = { showPayrollScreen = true },
                                onOpenAbout = { showAboutDialog = true },
                                onViewIncomeReceipt = { viewModel.showReceiptForTransaction(it) },
                                activeTheme = activeTheme,
                                onOpenThemePicker = onOpenThemePicker,
                                modifier = contentModifier
                            )

                            FinanceTab.SERVICES -> ServicesScreen(
                                servicesState = servicesState,
                                isSubmitting = isSubmitting,
                                onRecordSingleService = { svc ->
                                    val seg = ServiceSegment.fromRaw(svc.segment).label
                                    txFormSeed = TransactionFormSeed(
                                        initialType = TransactionType.MASUK,
                                        initialCategory = TransactionCategory.fromRaw(svc.category, TransactionType.MASUK),
                                        initialAmount = svc.price,
                                        initialTitle = "${svc.name} ($seg)",
                                        initialDurationMinutes = svc.durationMinutes,
                                        initialFeeEnabled = svc.feeEligible,
                                        initialFeePercent = svc.defaultFeePercent.takeIf { it > 0L }
                                    )
                                },
                                onRecordPackageServices = { svcs ->
                                    val totalAmt = svcs.sumOf { it.price }
                                    val totalDur = svcs.sumOf { it.durationMinutes }
                                    val combinedTitle = svcs.joinToString(" + ") { it.name }.take(120)
                                    val dominantCat = svcs.groupBy {
                                        TransactionCategory.fromRaw(it.category, TransactionType.MASUK)
                                    }.maxByOrNull { it.value.sumOf { s -> s.price } }?.key
                                        ?: TransactionCategory.JASA_RAMBUT
                                    val breakdownNotes = svcs.joinToString(", ") {
                                        "${it.name} (${DefaultSalonServices.formatDuration(it.durationMinutes)})"
                                    }.take(260)
                                    val pkgFeeEnabled = svcs.any { it.feeEligible }
                                    val pkgFeePercent = svcs.firstOrNull {
                                        it.feeEligible && it.defaultFeePercent > 0L
                                    }?.defaultFeePercent
                                    txFormSeed = TransactionFormSeed(
                                        initialType = TransactionType.MASUK,
                                        initialCategory = dominantCat,
                                        initialAmount = totalAmt,
                                        initialTitle = combinedTitle,
                                        initialNotes = "Paket: $breakdownNotes",
                                        initialDurationMinutes = totalDur,
                                        initialFeeEnabled = pkgFeeEnabled,
                                        initialFeePercent = pkgFeePercent
                                    )
                                },
                                onSaveService = { id, name, seg, cat, price, dur, hours, notes, active, feeEligible, defaultFeePct, onDone ->
                                    viewModel.saveService(
                                        id, name, seg, cat, price, dur, hours, notes, active,
                                        feeEligible = feeEligible,
                                        defaultFeePercent = defaultFeePct,
                                        onDone = onDone
                                    )
                                },
                                onDeleteService = { viewModel.deleteService(it) },
                                onLoadDefaultServices = { viewModel.loadDefaultServices() },
                                modifier = contentModifier
                            )

                            FinanceTab.TRANSACTIONS -> TransactionsScreen(
                                transactionsState = transactionsState,
                                onEditTransaction = { tx ->
                                    txFormSeed = TransactionFormSeed(existing = tx)
                                },
                                onViewReceipt = { viewModel.showReceiptForTransaction(it) },
                                onAddFirstTransaction = {
                                    txFormSeed = TransactionFormSeed(initialType = TransactionType.MASUK)
                                },
                                modifier = contentModifier
                            )

                            FinanceTab.REPORT -> ReportScreen(
                                summary = summary,
                                selectedPeriod = selectedPeriod,
                                transactions = allTransactions,
                                staffList = staffList,
                                advances = advancesList,
                                attendance = attendanceList,
                                closings = closingsList,
                                onSelectPeriod = { viewModel.selectPeriod(it) },
                                onOpenCashClosing = { showClosingSheet = true },
                                onOpenPayroll = { showPayrollScreen = true },
                                onOpenAbout = { showAboutDialog = true },
                                modifier = contentModifier
                            )

                            FinanceTab.ASSETS -> AssetsCapitalScreen(
                                summary = summary,
                                assetsState = assetsState,
                                capitalsState = capitalsState,
                                suppliesState = suppliesState,
                                billsState = billsState,
                                customersState = customersState,
                                initialTab = assetsInitialTab,
                                isSubmitting = isSubmitting,
                                isOpsBusy = isOpsBusy,
                                onOpenPayroll = { showPayrollScreen = true },
                                onSaveAsset = { id, name, cat, date, price, qty, life, cond, fund, notes, photoPath, onDone ->
                                    viewModel.saveAsset(id, name, cat, date, price, qty, life, cond, fund, notes, photoPath, onDone)
                                },
                                onDeleteAsset = { viewModel.deleteAsset(it) },
                                onSaveCapital = { id, type, title, amt, method, date, notes, photoPath, onDone ->
                                    viewModel.saveCapital(id, type, title, amt, method, date, notes, photoPath, onDone)
                                },
                                onDeleteCapital = { viewModel.deleteCapital(it) },
                                onSaveSupply = { id, name, cat, unit, stock, minStock, unitCost, notes, photoPath, onDone ->
                                    opsViewModel.saveSupply(id, name, cat, unit, stock, minStock, unitCost, notes, photoPath, onDone)
                                },
                                onAdjustStock = { supply, delta -> opsViewModel.adjustStock(supply, delta) },
                                onDeleteSupply = { opsViewModel.deleteSupply(it) },
                                onBuySupplyExpense = { supply ->
                                    pendingRestockSupply = supply
                                    txFormSeed = TransactionFormSeed(
                                        initialType = TransactionType.KELUAR,
                                        initialCategory = TransactionCategory.BAHAN_SALON,
                                        initialAmount = supply.unitCost,
                                        initialTitle = "Belanja ${supply.name}",
                                        initialNotes = "Restok 1 ${supply.unit}"
                                    )
                                },
                                onSeedSupplies = { opsViewModel.seedDefaultSupplies() },
                                onSaveBill = { id, name, cat, amt, dueDay, notes, onDone ->
                                    opsViewModel.saveBill(id, name, cat, amt, dueDay, notes, onDone)
                                },
                                onPayBill = { bill ->
                                    pendingBillIdToMarkPaid = bill.id
                                    val txCat = BillCategory.fromRaw(bill.category).txCategory
                                    txFormSeed = TransactionFormSeed(
                                        initialType = TransactionType.KELUAR,
                                        initialCategory = txCat,
                                        initialAmount = bill.amount,
                                        initialTitle = "Bayar ${bill.name}",
                                        initialNotes = "Tagihan rutin tgl ${bill.dueDay}"
                                    )
                                },
                                onDeleteBill = { opsViewModel.deleteBill(it) },
                                onSeedBills = { opsViewModel.seedDefaultBills() },
                                onSaveCustomer = { id, name, phone, formula, prefs, lastVisit, count, photoPath, onDone ->
                                    opsViewModel.saveCustomer(id, name, phone, formula, prefs, lastVisit, count, photoPath, onDone)
                                },
                                onIncrementCustomerVisit = { opsViewModel.incrementCustomerVisit(it) },
                                onDeleteCustomer = { opsViewModel.deleteCustomer(it) },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }
    }

    txFormSeed?.let { seed ->
        TransactionFormSheet(
            seed = seed,
            staffList = staffList,
            servicesList = servicesList,
            defaultFeeEnabled = feeDefaults.defaultFeeEnabled,
            defaultFeePercent = feeDefaults.defaultFeePercent,
            isSubmitting = isSubmitting,
            onSave = { id, type, cat, title, amt, method, date, time, person, notes, feeEnabled, feePercent ->
                val billIdToMark = pendingBillIdToMarkPaid
                val supplyToRestock = pendingRestockSupply
                viewModel.saveTransaction(
                    existingId = id,
                    type = type,
                    category = cat,
                    title = title,
                    amount = amt,
                    paymentMethod = method,
                    dateIso = date,
                    timeText = time,
                    personName = person,
                    notes = notes,
                    feeEnabled = feeEnabled,
                    feePercent = feePercent
                ) {
                    if (billIdToMark != null) opsViewModel.markBillPaid(billIdToMark)
                    if (supplyToRestock != null) opsViewModel.adjustStock(supplyToRestock, 1L)
                    pendingBillIdToMarkPaid = null
                    pendingRestockSupply = null
                    txFormSeed = null
                }
            },
            onDelete = { id -> viewModel.deleteTransaction(id) },
            onDismiss = {
                pendingBillIdToMarkPaid = null
                pendingRestockSupply = null
                txFormSeed = null
            }
        )
    }

    if (showTargetDialog) {
        TargetEditorDialog(
            currentDaily = dailyTarget,
            currentMonthly = monthlyTarget,
            isSaving = isOpsBusy,
            onSave = { daily, monthly ->
                opsViewModel.updateTargets(daily, monthly) { showTargetDialog = false }
            },
            onDismiss = { showTargetDialog = false }
        )
    }

    if (showClosingSheet) {
        val todayClosing = remember(closingsList, todayIso) {
            closingsList.firstOrNull { it.dateIso == todayIso }
        }
        CashClosingSheet(
            transactions = allTransactions,
            existingClosing = todayClosing,
            isBusy = isOpsBusy,
            onSave = { dateIso, opening, sysIn, sysOut, counted, qris, transfer, notes, onSaved ->
                opsViewModel.saveCashClosing(dateIso, opening, sysIn, sysOut, counted, qris, transfer, notes, onSaved)
            },
            onDismiss = { showClosingSheet = false }
        )
    }

    incomeReceipt?.let { report ->
        IncomeReceiptDialog(
            report = report,
            onDismiss = { viewModel.dismissIncomeReceipt() }
        )
    }

    if (showAboutDialog) {
        AboutAppDialog(onDismiss = { showAboutDialog = false })
    }
}

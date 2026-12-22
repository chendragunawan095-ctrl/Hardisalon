package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FinanceCalculator
import com.example.data.FinanceRepository
import com.example.model.AssetCategory
import com.example.model.AssetCondition
import com.example.model.CapitalEntry
import com.example.model.CapitalPaymentMethod
import com.example.model.CapitalType
import com.example.model.FinanceTransaction
import com.example.model.FinancialSummary
import com.example.model.FundingSource
import com.example.model.IncomeReceiptReport
import com.example.model.OwnerProfile
import com.example.model.PaymentMethod
import com.example.model.ReportPeriod
import com.example.model.SalaryScheme
import com.example.model.SalonAsset
import com.example.model.SalonService
import com.example.model.ServiceSegment
import com.example.model.StaffMember
import com.example.model.TransactionCategory
import com.example.model.TransactionType
import com.example.model.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FinanceViewModel(
    private val repository: FinanceRepository
) : ViewModel() {

    private companion object {
        const val TAG = "FinanceVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    val profileState: StateFlow<UiState<OwnerProfile?>> = repository.observeOwnerProfile()
        .map<OwnerProfile?, UiState<OwnerProfile?>> { UiState.Success(it) }
        .catch { e ->
            Log.w(TAG, "Error observing local profile", e)
            emit(UiState.Error(e.message ?: "Gagal memuat profil lokal."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val transactionsState: StateFlow<UiState<List<FinanceTransaction>>> =
        repository.observeTransactions()
            .map<List<FinanceTransaction>, UiState<List<FinanceTransaction>>> { UiState.Success(it) }
            .catch { e ->
                Log.w(TAG, "Error observing local transactions", e)
                emit(UiState.Error(e.message ?: "Gagal memuat transaksi."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val assetsState: StateFlow<UiState<List<SalonAsset>>> =
        repository.observeAssets()
            .map<List<SalonAsset>, UiState<List<SalonAsset>>> { UiState.Success(it) }
            .catch { e ->
                Log.w(TAG, "Error observing local assets", e)
                emit(UiState.Error(e.message ?: "Gagal memuat aset."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val capitalsState: StateFlow<UiState<List<CapitalEntry>>> =
        repository.observeCapitals()
            .map<List<CapitalEntry>, UiState<List<CapitalEntry>>> { UiState.Success(it) }
            .catch { e ->
                Log.w(TAG, "Error observing local capitals", e)
                emit(UiState.Error(e.message ?: "Gagal memuat buku modal."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val staffState: StateFlow<UiState<List<StaffMember>>> =
        repository.observeStaff()
            .map<List<StaffMember>, UiState<List<StaffMember>>> { UiState.Success(it) }
            .catch { e ->
                Log.w(TAG, "Error observing local staff", e)
                emit(UiState.Error(e.message ?: "Gagal memuat karyawan."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val servicesState: StateFlow<UiState<List<SalonService>>> =
        repository.observeServices()
            .map<List<SalonService>, UiState<List<SalonService>>> { UiState.Success(it) }
            .catch { e ->
                Log.w(TAG, "Error observing local services", e)
                emit(UiState.Error(e.message ?: "Gagal memuat daftar jasa."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    private val _selectedPeriod = MutableStateFlow(ReportPeriod.BULAN_INI)
    val selectedPeriod: StateFlow<ReportPeriod> = _selectedPeriod.asStateFlow()

    val summaryState: StateFlow<FinancialSummary> = combine(
        transactionsState,
        assetsState,
        capitalsState,
        _selectedPeriod
    ) { txUi, assetUi, capUi, period ->
        val txs = (txUi as? UiState.Success)?.data.orEmpty()
        val assets = (assetUi as? UiState.Success)?.data.orEmpty()
        val caps = (capUi as? UiState.Success)?.data.orEmpty()
        FinanceCalculator.computeSummary(txs, assets, caps, period)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = FinanceCalculator.computeSummary(emptyList(), emptyList(), emptyList(), ReportPeriod.BULAN_INI)
    )

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _incomeReceiptDialog = MutableStateFlow<IncomeReceiptReport?>(null)
    val incomeReceiptDialog: StateFlow<IncomeReceiptReport?> = _incomeReceiptDialog.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureOwnerProfile("Admin Hardi Salon")
        }
    }

    fun selectPeriod(period: ReportPeriod) {
        _selectedPeriod.value = period
    }

    fun dismissIncomeReceipt() {
        _incomeReceiptDialog.value = null
    }

    fun showReceiptForTransaction(tx: FinanceTransaction) {
        val txs = (transactionsState.value as? UiState.Success)?.data.orEmpty()
        val assets = (assetsState.value as? UiState.Success)?.data.orEmpty()
        val caps = (capitalsState.value as? UiState.Success)?.data.orEmpty()
        val computed = FinanceCalculator.computeSummary(txs, assets, caps, ReportPeriod.HARI_INI)
        _incomeReceiptDialog.value = IncomeReceiptReport(
            transaction = tx,
            todayIncomeTotal = computed.todayIncome,
            todayIncomeCount = computed.todayIncomeCount,
            currentCashBalance = computed.cashBalance
        )
    }

    fun saveTransaction(
        existingId: String?,
        type: TransactionType,
        category: TransactionCategory,
        title: String,
        amount: Long,
        paymentMethod: PaymentMethod,
        dateIso: String,
        timeText: String,
        personName: String,
        notes: String,
        feeEnabled: Boolean = false,
        feePercent: Long = 0L,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            if (existingId.isNullOrBlank()) {
                val res = repository.addTransaction(
                    type, category, title, amount, paymentMethod, dateIso, timeText, personName, notes,
                    feeEnabled = feeEnabled, feePercent = feePercent
                )
                _isSubmitting.value = false
                res.onSuccess { created ->
                    onDone()
                    if (type == TransactionType.MASUK) {
                        val existingTxs = (transactionsState.value as? UiState.Success)?.data.orEmpty()
                        val merged = if (existingTxs.any { it.id == created.id }) existingTxs else listOf(created) + existingTxs
                        val assets = (assetsState.value as? UiState.Success)?.data.orEmpty()
                        val caps = (capitalsState.value as? UiState.Success)?.data.orEmpty()
                        val summary = FinanceCalculator.computeSummary(merged, assets, caps, ReportPeriod.HARI_INI)
                        _incomeReceiptDialog.value = IncomeReceiptReport(
                            transaction = created,
                            todayIncomeTotal = summary.todayIncome,
                            todayIncomeCount = summary.todayIncomeCount,
                            currentCashBalance = summary.cashBalance
                        )
                    } else {
                        _snackbarEvents.emit("Pengeluaran ${FinanceCalculator.formatRupiah(amount)} tersimpan di HP.")
                    }
                }.onFailure {
                    _snackbarEvents.emit(it.message ?: "Gagal menyimpan transaksi.")
                }
            } else {
                val res = repository.updateTransaction(
                    existingId, type, category, title, amount, paymentMethod, dateIso, timeText, personName, notes,
                    feeEnabled = feeEnabled, feePercent = feePercent
                )
                _isSubmitting.value = false
                res.onSuccess {
                    _snackbarEvents.emit("Transaksi berhasil diperbarui.")
                    onDone()
                }.onFailure {
                    _snackbarEvents.emit(it.message ?: "Gagal memperbarui transaksi.")
                }
            }
        }
    }

    fun deleteTransaction(txId: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.deleteTransaction(txId)
            _isSubmitting.value = false
            res.onSuccess {
                _snackbarEvents.emit("Transaksi telah dihapus.")
            }.onFailure {
                _snackbarEvents.emit(it.message ?: "Gagal menghapus transaksi.")
            }
        }
    }

    fun saveAsset(
        assetId: String?,
        name: String,
        category: AssetCategory,
        purchaseDateIso: String,
        purchasePrice: Long,
        quantity: Long,
        usefulLifeMonths: Long,
        condition: AssetCondition,
        fundingSource: FundingSource,
        notes: String,
        photoPath: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.saveAsset(
                assetId, name, category, purchaseDateIso,
                purchasePrice, quantity, usefulLifeMonths, condition, fundingSource, notes, photoPath
            )
            _isSubmitting.value = false
            res.onSuccess {
                _snackbarEvents.emit(if (assetId.isNullOrBlank()) "Aset berhasil ditambahkan." else "Data aset diperbarui.")
                onDone()
            }.onFailure {
                _snackbarEvents.emit(it.message ?: "Gagal menyimpan aset.")
            }
        }
    }

    fun deleteAsset(assetId: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.deleteAsset(assetId)
            _isSubmitting.value = false
            res.onSuccess {
                _snackbarEvents.emit("Aset & fotonya telah dihapus.")
            }.onFailure {
                _snackbarEvents.emit(it.message ?: "Gagal menghapus aset.")
            }
        }
    }

    fun saveCapital(
        capitalId: String?,
        type: CapitalType,
        title: String,
        amount: Long,
        paymentMethod: CapitalPaymentMethod,
        dateIso: String,
        notes: String,
        photoPath: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.addCapital(capitalId, type, title, amount, paymentMethod, dateIso, notes, photoPath)
            _isSubmitting.value = false
            res.onSuccess {
                _snackbarEvents.emit(
                    if (capitalId.isNullOrBlank()) "${type.label} ${FinanceCalculator.formatRupiah(amount)} berhasil dicatat."
                    else "Catatan modal diperbarui."
                )
                onDone()
            }.onFailure {
                _snackbarEvents.emit(it.message ?: "Gagal mencatat modal.")
            }
        }
    }

    fun deleteCapital(capitalId: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.deleteCapital(capitalId)
            _isSubmitting.value = false
            res.onSuccess {
                _snackbarEvents.emit("Catatan modal & fotonya dihapus.")
            }.onFailure {
                _snackbarEvents.emit(it.message ?: "Gagal menghapus catatan modal.")
            }
        }
    }

    fun saveStaff(
        staffId: String?,
        name: String,
        role: String,
        monthlySalary: Long,
        dailyMealAllowance: Long,
        commissionPercent: Long = 0L,
        salaryScheme: SalaryScheme = SalaryScheme.BULANAN,
        dailySalary: Long = 0L,
        age: Int = 0,
        birthPlace: String = "",
        birthDateIso: String = "",
        photoPath: String = "",
        feeEligible: Boolean = true,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.saveStaff(
                staffId = staffId,
                name = name,
                role = role,
                monthlySalary = monthlySalary,
                dailyMealAllowance = dailyMealAllowance,
                commissionPercent = commissionPercent,
                salaryScheme = salaryScheme,
                dailySalary = dailySalary,
                age = age,
                birthPlace = birthPlace,
                birthDateIso = birthDateIso,
                photoPath = photoPath,
                feeEligible = feeEligible
            )
            _isSubmitting.value = false
            res.onSuccess {
                _snackbarEvents.emit(if (staffId.isNullOrBlank()) "Karyawan berhasil ditambahkan." else "Data karyawan diperbarui.")
                onDone()
            }.onFailure {
                _snackbarEvents.emit(it.message ?: "Gagal menyimpan karyawan.")
            }
        }
    }

    fun deleteStaff(staffId: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.deleteStaff(staffId)
            _isSubmitting.value = false
            res.onSuccess {
                _snackbarEvents.emit("Karyawan dihapus.")
            }.onFailure {
                _snackbarEvents.emit(it.message ?: "Gagal menghapus karyawan.")
            }
        }
    }

    fun saveService(
        serviceId: String?,
        name: String,
        segment: ServiceSegment,
        category: TransactionCategory,
        price: Long,
        durationMinutes: Long,
        availableHours: String,
        notes: String,
        active: Boolean,
        feeEligible: Boolean = false,
        defaultFeePercent: Long = 0L,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.saveService(
                serviceId, name, segment, category, price, durationMinutes, availableHours, notes, active,
                feeEligible = feeEligible,
                defaultFeePercent = defaultFeePercent
            )
            _isSubmitting.value = false
            res.onSuccess {
                _snackbarEvents.emit(
                    if (serviceId.isNullOrBlank()) "Jasa baru berhasil ditambahkan." else "Data jasa diperbarui."
                )
                onDone()
            }.onFailure {
                _snackbarEvents.emit(it.message ?: "Gagal menyimpan jasa.")
            }
        }
    }

    fun toggleServiceActive(serviceId: String, active: Boolean) {
        viewModelScope.launch {
            repository.setServiceActive(serviceId, active)
                .onSuccess {
                    _snackbarEvents.emit(if (active) "Jasa diaktifkan kembali." else "Jasa dinonaktifkan sementara.")
                }
                .onFailure {
                    _snackbarEvents.emit(it.message ?: "Gagal mengubah status jasa.")
                }
        }
    }

    fun deleteService(serviceId: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.deleteService(serviceId)
            _isSubmitting.value = false
            res.onSuccess {
                _snackbarEvents.emit("Jasa telah dihapus.")
            }.onFailure {
                _snackbarEvents.emit(it.message ?: "Gagal menghapus jasa.")
            }
        }
    }

    fun loadDefaultServices() {
        viewModelScope.launch {
            _isSubmitting.value = true
            val existingNames = (servicesState.value as? UiState.Success)?.data
                ?.map { it.name }
                ?.toSet()
                .orEmpty()
            val res = repository.seedDefaultServices(existingNames)
            _isSubmitting.value = false
            res.onSuccess { added ->
                if (added > 0) {
                    _snackbarEvents.emit("$added daftar jasa standar Hardi Salon berhasil dimuat.")
                } else {
                    _snackbarEvents.emit("Semua jasa standar sudah ada di daftar Anda.")
                }
            }.onFailure {
                _snackbarEvents.emit(it.message ?: "Gagal memuat daftar jasa standar.")
            }
        }
    }
}

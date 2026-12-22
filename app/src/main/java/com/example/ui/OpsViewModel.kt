package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FinanceCalculator
import com.example.data.OpsRepository
import com.example.model.AdvanceStatus
import com.example.model.AttendanceRecord
import com.example.model.AttendanceStatus
import com.example.model.BillCategory
import com.example.model.CashClosing
import com.example.model.CustomerRecord
import com.example.model.RecurringBill
import com.example.model.SalonSupply
import com.example.model.StaffAdvance
import com.example.model.SupplyCategory
import com.example.model.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OpsViewModel(
    private val repository: OpsRepository
) : ViewModel() {

    private companion object {
        const val TAG = "OpsVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    val suppliesState: StateFlow<UiState<List<SalonSupply>>> =
        repository.observeSupplies()
            .map<List<SalonSupply>, UiState<List<SalonSupply>>> { UiState.Success(it) }
            .catch { e ->
                Log.w(TAG, "Error observing supplies", e)
                emit(UiState.Error(e.message ?: "Gagal memuat stok bahan."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val billsState: StateFlow<UiState<List<RecurringBill>>> =
        repository.observeBills()
            .map<List<RecurringBill>, UiState<List<RecurringBill>>> { list ->
                val thisMonth = FinanceCalculator.todayIso().take(7)
                val sorted = list.sortedWith(
                    compareBy<RecurringBill> { it.lastPaidMonthIso == thisMonth }
                        .thenBy { it.dueDay }
                )
                UiState.Success(sorted)
            }
            .catch { e ->
                Log.w(TAG, "Error observing bills", e)
                emit(UiState.Error(e.message ?: "Gagal memuat tagihan rutin."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val advancesState: StateFlow<UiState<List<StaffAdvance>>> =
        repository.observeAdvances()
            .map<List<StaffAdvance>, UiState<List<StaffAdvance>>> { UiState.Success(it) }
            .catch { e ->
                Log.w(TAG, "Error observing advances", e)
                emit(UiState.Error(e.message ?: "Gagal memuat kasbon."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val attendanceState: StateFlow<UiState<List<AttendanceRecord>>> =
        repository.observeAttendance()
            .map<List<AttendanceRecord>, UiState<List<AttendanceRecord>>> { UiState.Success(it) }
            .catch { e ->
                Log.w(TAG, "Error observing attendance", e)
                emit(UiState.Error(e.message ?: "Gagal memuat absensi."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val closingsState: StateFlow<UiState<List<CashClosing>>> =
        repository.observeClosings()
            .map<List<CashClosing>, UiState<List<CashClosing>>> { UiState.Success(it) }
            .catch { e ->
                Log.w(TAG, "Error observing closings", e)
                emit(UiState.Error(e.message ?: "Gagal memuat tutup kasir."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val customersState: StateFlow<UiState<List<CustomerRecord>>> =
        repository.observeCustomers()
            .map<List<CustomerRecord>, UiState<List<CustomerRecord>>> { UiState.Success(it) }
            .catch { e ->
                Log.w(TAG, "Error observing customers", e)
                emit(UiState.Error(e.message ?: "Gagal memuat pelanggan."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    fun updateTargets(dailyTarget: Long, monthlyTarget: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateTargets(dailyTarget, monthlyTarget)
            _isBusy.value = false
            res.onSuccess {
                _toastEvents.emit("Target omzet berhasil diperbarui.")
                onDone()
            }.onFailure {
                _toastEvents.emit(it.message ?: "Gagal menyimpan target.")
            }
        }
    }

    fun saveSupply(
        id: String?,
        name: String,
        category: SupplyCategory,
        unit: String,
        currentStock: Long,
        minStock: Long,
        unitCost: Long,
        notes: String,
        photoPath: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveSupply(id, name, category, unit, currentStock, minStock, unitCost, notes, photoPath)
            _isBusy.value = false
            res.onSuccess {
                _toastEvents.emit(if (id.isNullOrBlank()) "Bahan salon ditambahkan." else "Stok bahan diperbarui.")
                onDone()
            }.onFailure {
                _toastEvents.emit(it.message ?: "Gagal menyimpan bahan.")
            }
        }
    }

    fun adjustStock(supply: SalonSupply, delta: Long) {
        val next = (supply.currentStock + delta).coerceAtLeast(0L)
        viewModelScope.launch {
            repository.adjustSupplyStock(supply.id, next)
                .onSuccess {
                    if (next <= supply.minStock && delta < 0L) {
                        _toastEvents.emit("Peringatan: Stok ${supply.name} menipis ($next ${supply.unit}).")
                    }
                }
                .onFailure { _toastEvents.emit(it.message ?: "Gagal mengubah stok.") }
        }
    }

    fun deleteSupply(supplyId: String) {
        viewModelScope.launch {
            repository.deleteSupply(supplyId)
                .onSuccess { _toastEvents.emit("Item bahan & fotonya dihapus.") }
                .onFailure { _toastEvents.emit(it.message ?: "Gagal menghapus bahan.") }
        }
    }

    fun seedDefaultSupplies() {
        viewModelScope.launch {
            _isBusy.value = true
            val existing = (suppliesState.value as? UiState.Success)?.data?.map { it.name }?.toSet().orEmpty()
            val res = repository.seedDefaultSupplies(existing)
            _isBusy.value = false
            res.onSuccess { added ->
                _toastEvents.emit(if (added > 0) "$added template bahan salon dimuat." else "Template bahan sudah lengkap.")
            }.onFailure { _toastEvents.emit(it.message ?: "Gagal memuat template bahan.") }
        }
    }

    fun saveBill(
        id: String?,
        name: String,
        category: BillCategory,
        amount: Long,
        dueDay: Long,
        notes: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveBill(id, name, category, amount, dueDay, notes)
            _isBusy.value = false
            res.onSuccess {
                _toastEvents.emit(if (id.isNullOrBlank()) "Pengingat tagihan ditambahkan." else "Tagihan diperbarui.")
                onDone()
            }.onFailure { _toastEvents.emit(it.message ?: "Gagal menyimpan tagihan.") }
        }
    }

    fun markBillPaid(billId: String, monthIso: String = FinanceCalculator.todayIso().take(7)) {
        viewModelScope.launch {
            repository.markBillPaidMonth(billId, monthIso)
                .onSuccess { _toastEvents.emit("Status tagihan bulan ini ditandai lunas.") }
                .onFailure { _toastEvents.emit(it.message ?: "Gagal memperbarui status tagihan.") }
        }
    }

    fun deleteBill(billId: String) {
        viewModelScope.launch {
            repository.deleteBill(billId)
                .onSuccess { _toastEvents.emit("Tagihan dihapus.") }
                .onFailure { _toastEvents.emit(it.message ?: "Gagal menghapus tagihan.") }
        }
    }

    fun seedDefaultBills() {
        viewModelScope.launch {
            _isBusy.value = true
            val existing = (billsState.value as? UiState.Success)?.data?.map { it.name }?.toSet().orEmpty()
            val res = repository.seedDefaultBills(existing)
            _isBusy.value = false
            res.onSuccess { added ->
                _toastEvents.emit(if (added > 0) "$added pengingat tagihan rutin dimuat." else "Tagihan rutin sudah ada.")
            }.onFailure { _toastEvents.emit(it.message ?: "Gagal memuat template tagihan.") }
        }
    }

    fun addAdvance(staffId: String, staffName: String, amount: Long, dateIso: String, notes: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addAdvance(staffId, staffName, amount, dateIso, notes)
            _isBusy.value = false
            res.onSuccess {
                _toastEvents.emit("Kasbon $staffName dicatat.")
                onDone()
            }.onFailure { _toastEvents.emit(it.message ?: "Gagal mencatat kasbon.") }
        }
    }

    fun toggleAdvancePaid(advance: StaffAdvance) {
        val next = if (AdvanceStatus.fromRaw(advance.status) == AdvanceStatus.LUNAS) {
            AdvanceStatus.BELUM_LUNAS
        } else AdvanceStatus.LUNAS
        viewModelScope.launch {
            repository.setAdvanceStatus(advance.id, next)
                .onSuccess { _toastEvents.emit("Status kasbon diubah menjadi ${next.label}.") }
                .onFailure { _toastEvents.emit(it.message ?: "Gagal mengubah status kasbon.") }
        }
    }

    fun deleteAdvance(advanceId: String) {
        viewModelScope.launch {
            repository.deleteAdvance(advanceId)
                .onSuccess { _toastEvents.emit("Kasbon dihapus.") }
                .onFailure { _toastEvents.emit(it.message ?: "Gagal menghapus kasbon.") }
        }
    }

    fun recordAttendance(staffId: String, staffName: String, dateIso: String, status: AttendanceStatus) {
        viewModelScope.launch {
            repository.setAttendance(staffId, staffName, dateIso, status)
                .onSuccess { _toastEvents.emit("Absensi $staffName: ${status.label}") }
                .onFailure { _toastEvents.emit(it.message ?: "Gagal menyimpan absensi.") }
        }
    }

    fun saveCashClosing(
        dateIso: String,
        openingCash: Long,
        systemCashIn: Long,
        systemCashOut: Long,
        countedCash: Long,
        systemQris: Long,
        systemTransfer: Long,
        notes: String,
        onSaved: (CashClosing) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveCashClosing(
                dateIso, openingCash, systemCashIn, systemCashOut,
                countedCash, systemQris, systemTransfer, notes
            )
            _isBusy.value = false
            res.onSuccess { saved ->
                _toastEvents.emit("Tutup kasir tanggal ${FinanceCalculator.formatIsoDateLabel(dateIso)} tersimpan.")
                onSaved(saved)
            }.onFailure { _toastEvents.emit(it.message ?: "Gagal menyimpan tutup kasir.") }
        }
    }

    fun saveCustomer(
        id: String?,
        name: String,
        phone: String,
        formula: String,
        preferences: String,
        lastVisit: String,
        visitCount: Long,
        photoPath: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveCustomer(id, name, phone, formula, preferences, lastVisit, visitCount, photoPath)
            _isBusy.value = false
            res.onSuccess {
                _toastEvents.emit(if (id.isNullOrBlank()) "Pelanggan tetap disimpan." else "Data pelanggan diperbarui.")
                onDone()
            }.onFailure { _toastEvents.emit(it.message ?: "Gagal menyimpan pelanggan.") }
        }
    }

    fun incrementCustomerVisit(customer: CustomerRecord) {
        viewModelScope.launch {
            repository.saveCustomer(
                customer.id,
                customer.name,
                customer.phone,
                customer.hairColorFormula,
                customer.preferences,
                FinanceCalculator.todayIso(),
                customer.visitCount + 1L,
                customer.photoPath
            ).onSuccess {
                _toastEvents.emit("Kunjungan ${customer.name} dicatat (+1).")
            }.onFailure { _toastEvents.emit(it.message ?: "Gagal mencatat kunjungan.") }
        }
    }

    fun deleteCustomer(customerId: String) {
        viewModelScope.launch {
            repository.deleteCustomer(customerId)
                .onSuccess { _toastEvents.emit("Data pelanggan & fotonya dihapus.") }
                .onFailure { _toastEvents.emit(it.message ?: "Gagal menghapus pelanggan.") }
        }
    }
}

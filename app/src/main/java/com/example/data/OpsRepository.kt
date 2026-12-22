package com.example.data

import android.content.Context
import com.example.data.local.AdvanceEntity
import com.example.data.local.AttendanceEntity
import com.example.data.local.BillEntity
import com.example.data.local.ClosingEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.HardiSalonDatabase
import com.example.data.local.SupplyEntity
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class OpsRepository(
    private val context: Context,
    private val db: HardiSalonDatabase
) {
    fun observeSupplies(): Flow<List<SalonSupply>> =
        db.supplyDao().observeAll().map { list -> list.map { it.toModel() } }

    fun observeBills(): Flow<List<RecurringBill>> =
        db.billDao().observeAll().map { list -> list.map { it.toModel() } }

    fun observeAdvances(): Flow<List<StaffAdvance>> =
        db.advanceDao().observeAll().map { list -> list.map { it.toModel() } }

    fun observeAttendance(): Flow<List<AttendanceRecord>> =
        db.attendanceDao().observeAll().map { list -> list.map { it.toModel() } }

    fun observeClosings(): Flow<List<CashClosing>> =
        db.closingDao().observeAll().map { list -> list.map { it.toModel() } }

    fun observeCustomers(): Flow<List<CustomerRecord>> =
        db.customerDao().observeAll().map { list -> list.map { it.toModel() } }

    suspend fun updateTargets(dailyTarget: Long, monthlyTarget: Long): Result<Unit> = runCatching {
        db.ownerProfileDao().updateTargets(dailyTarget.coerceAtLeast(0L), monthlyTarget.coerceAtLeast(0L))
    }

    suspend fun saveSupply(
        id: String?,
        name: String,
        category: SupplyCategory,
        unit: String,
        currentStock: Long,
        minStock: Long,
        unitCost: Long,
        notes: String,
        photoPath: String
    ): Result<Unit> = runCatching {
        val docId = id?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        val prevPhoto = db.supplyDao().getById(docId)?.photoPath.orEmpty()
        if (prevPhoto.isNotBlank() && prevPhoto != photoPath) {
            PrivatePhotoStorage.deletePhotoSafe(context, prevPhoto)
        }
        db.supplyDao().upsert(
            SupplyEntity(
                id = docId,
                name = name.trim().take(100),
                category = category.name,
                unit = unit.trim().ifBlank { "pcs" }.take(24),
                currentStock = currentStock.coerceAtLeast(0L),
                minStock = minStock.coerceAtLeast(0L),
                unitCost = unitCost.coerceAtLeast(0L),
                notes = notes.trim().take(300),
                photoPath = photoPath
            )
        )
    }

    suspend fun adjustSupplyStock(supplyId: String, nextStock: Long): Result<Unit> = runCatching {
        db.supplyDao().updateStock(supplyId, nextStock.coerceAtLeast(0L))
    }

    suspend fun deleteSupply(supplyId: String): Result<Unit> = runCatching {
        val prev = db.supplyDao().getById(supplyId)
        if (prev != null && prev.photoPath.isNotBlank()) {
            PrivatePhotoStorage.deletePhotoSafe(context, prev.photoPath)
        }
        db.supplyDao().deleteById(supplyId)
    }

    suspend fun seedDefaultSupplies(existingNames: Set<String>): Result<Int> = runCatching {
        val norm = existingNames.map { it.trim().lowercase() }.toSet()
        val missing = DefaultSalonOps.supplyTemplates.filter { it.name.trim().lowercase() !in norm }
        if (missing.isEmpty()) return@runCatching 0
        db.supplyDao().upsertAll(
            missing.map { tpl ->
                SupplyEntity(
                    id = UUID.randomUUID().toString(),
                    name = tpl.name,
                    category = tpl.category.name,
                    unit = tpl.unit,
                    currentStock = 1L,
                    minStock = tpl.minStock,
                    unitCost = tpl.unitCost,
                    notes = tpl.notes,
                    photoPath = ""
                )
            }
        )
        missing.size
    }

    suspend fun saveBill(
        id: String?,
        name: String,
        category: BillCategory,
        amount: Long,
        dueDay: Long,
        notes: String
    ): Result<Unit> = runCatching {
        val docId = id?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        val prevPaid = db.billDao().getById(docId)?.lastPaidMonthIso.orEmpty()
        db.billDao().upsert(
            BillEntity(
                id = docId,
                name = name.trim().take(100),
                category = category.name,
                amount = amount.coerceAtLeast(0L),
                dueDay = dueDay.coerceIn(1L, 31L),
                lastPaidMonthIso = prevPaid,
                notes = notes.trim().take(300)
            )
        )
    }

    suspend fun markBillPaidMonth(billId: String, monthIso: String): Result<Unit> = runCatching {
        db.billDao().markPaidMonth(billId, monthIso)
    }

    suspend fun deleteBill(billId: String): Result<Unit> = runCatching {
        db.billDao().deleteById(billId)
    }

    suspend fun seedDefaultBills(existingNames: Set<String>): Result<Int> = runCatching {
        val norm = existingNames.map { it.trim().lowercase() }.toSet()
        val missing = DefaultSalonOps.billTemplates.filter { it.name.trim().lowercase() !in norm }
        if (missing.isEmpty()) return@runCatching 0
        db.billDao().upsertAll(
            missing.map { tpl ->
                BillEntity(
                    id = UUID.randomUUID().toString(),
                    name = tpl.name,
                    category = tpl.category.name,
                    amount = tpl.amount,
                    dueDay = tpl.dueDay,
                    lastPaidMonthIso = "",
                    notes = tpl.notes
                )
            }
        )
        missing.size
    }

    suspend fun addAdvance(
        staffId: String,
        staffName: String,
        amount: Long,
        dateIso: String,
        notes: String
    ): Result<Unit> = runCatching {
        db.advanceDao().upsert(
            AdvanceEntity(
                id = UUID.randomUUID().toString(),
                staffId = staffId,
                staffName = staffName.trim().take(80),
                amount = amount,
                dateIso = dateIso,
                status = AdvanceStatus.BELUM_LUNAS.name,
                notes = notes.trim().take(300)
            )
        )
    }

    suspend fun setAdvanceStatus(advanceId: String, status: AdvanceStatus): Result<Unit> = runCatching {
        db.advanceDao().updateStatus(advanceId, status.name)
    }

    suspend fun deleteAdvance(advanceId: String): Result<Unit> = runCatching {
        db.advanceDao().deleteById(advanceId)
    }

    suspend fun setAttendance(
        staffId: String,
        staffName: String,
        dateIso: String,
        status: AttendanceStatus
    ): Result<Unit> = runCatching {
        db.attendanceDao().upsert(
            AttendanceEntity(
                id = "${staffId}_$dateIso",
                staffId = staffId,
                staffName = staffName.trim().take(80),
                dateIso = dateIso,
                status = status.name
            )
        )
    }

    suspend fun saveCashClosing(
        dateIso: String,
        openingCash: Long,
        systemCashIn: Long,
        systemCashOut: Long,
        countedCash: Long,
        systemQris: Long,
        systemTransfer: Long,
        notes: String
    ): Result<CashClosing> = runCatching {
        val expected = openingCash + systemCashIn - systemCashOut
        val diff = countedCash - expected
        val entity = ClosingEntity(
            id = dateIso,
            dateIso = dateIso,
            openingCash = openingCash,
            systemCashIn = systemCashIn,
            systemCashOut = systemCashOut,
            expectedCash = expected,
            countedCash = countedCash,
            discrepancy = diff,
            systemQris = systemQris,
            systemTransfer = systemTransfer,
            notes = notes.trim().take(400)
        )
        db.closingDao().upsert(entity)
        entity.toModel()
    }

    suspend fun saveCustomer(
        id: String?,
        name: String,
        phone: String,
        formula: String,
        preferences: String,
        lastVisit: String,
        visitCount: Long,
        photoPath: String
    ): Result<Unit> = runCatching {
        val docId = id?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        val prevPhoto = db.customerDao().getById(docId)?.photoPath.orEmpty()
        if (prevPhoto.isNotBlank() && prevPhoto != photoPath) {
            PrivatePhotoStorage.deletePhotoSafe(context, prevPhoto)
        }
        db.customerDao().upsert(
            CustomerEntity(
                id = docId,
                name = name.trim().take(100),
                phone = phone.trim().take(30),
                hairColorFormula = formula.trim().take(300),
                preferences = preferences.trim().take(400),
                lastVisitDateIso = lastVisit,
                visitCount = visitCount.coerceAtLeast(0L),
                photoPath = photoPath
            )
        )
    }

    suspend fun deleteCustomer(customerId: String): Result<Unit> = runCatching {
        val prev = db.customerDao().getById(customerId)
        if (prev != null && prev.photoPath.isNotBlank()) {
            PrivatePhotoStorage.deletePhotoSafe(context, prev.photoPath)
        }
        db.customerDao().deleteById(customerId)
    }
}

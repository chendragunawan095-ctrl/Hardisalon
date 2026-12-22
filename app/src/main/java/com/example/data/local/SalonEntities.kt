package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.AttendanceRecord
import com.example.model.CapitalEntry
import com.example.model.CashClosing
import com.example.model.CustomerRecord
import com.example.model.FinanceTransaction
import com.example.model.OwnerProfile
import com.example.model.RecurringBill
import com.example.model.SalonAsset
import com.example.model.SalonService
import com.example.model.SalonSupply
import com.example.model.StaffAdvance
import com.example.model.StaffMember

@Entity(tableName = "owner_profile")
data class OwnerProfileEntity(
    @PrimaryKey val id: String = "local_owner",
    val salonName: String,
    val ownerName: String,
    val initialNote: String,
    val dailyTarget: Long,
    val monthlyTarget: Long
) {
    fun toModel() = OwnerProfile(id, salonName, ownerName, initialNote, dailyTarget, monthlyTarget)
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val type: String,
    val category: String,
    val title: String,
    val amount: Long,
    val paymentMethod: String,
    val dateIso: String,
    val timeText: String,
    val personName: String,
    val notes: String,
    val receiptCode: String,
    val createdAtMs: Long,
    val feeEnabled: Boolean = false,
    val feePercent: Long = 0L,
    val feeAmount: Long = 0L
) {
    fun toModel() = FinanceTransaction(
        id = id,
        type = type,
        category = category,
        title = title,
        amount = amount,
        paymentMethod = paymentMethod,
        dateIso = dateIso,
        timeText = timeText,
        personName = personName,
        notes = notes,
        receiptCode = receiptCode,
        createdAtMs = createdAtMs,
        feeEnabled = feeEnabled,
        feePercent = feePercent,
        feeAmount = feeAmount
    )
}

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val purchaseDateIso: String,
    val purchasePrice: Long,
    val quantity: Long,
    val usefulLifeMonths: Long,
    val condition: String,
    val fundingSource: String,
    val notes: String,
    val photoPath: String
) {
    fun toModel() = SalonAsset(
        id, name, category, purchaseDateIso, purchasePrice, quantity,
        usefulLifeMonths, condition, fundingSource, notes, photoPath
    )
}

@Entity(tableName = "capitals")
data class CapitalEntity(
    @PrimaryKey val id: String,
    val type: String,
    val title: String,
    val amount: Long,
    val paymentMethod: String,
    val dateIso: String,
    val notes: String,
    val photoPath: String
) {
    fun toModel() = CapitalEntry(id, type, title, amount, paymentMethod, dateIso, notes, photoPath)
}

@Entity(tableName = "staff")
data class StaffEntity(
    @PrimaryKey val id: String,
    val name: String,
    val role: String,
    val monthlySalary: Long,
    val dailyMealAllowance: Long,
    val commissionPercent: Long,
    val salaryScheme: String = "BULANAN",
    val dailySalary: Long = 0L,
    val age: Int = 0,
    val birthPlace: String = "",
    val birthDateIso: String = "",
    val photoPath: String = "",
    val feeEligible: Boolean = true
) {
    fun toModel() = StaffMember(
        id = id,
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
}

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val segment: String,
    val category: String,
    val price: Long,
    val durationMinutes: Long,
    val availableHours: String,
    val notes: String,
    val active: Boolean,
    val feeEligible: Boolean = false,
    val defaultFeePercent: Long = 0L
) {
    fun toModel() = SalonService(
        id = id,
        name = name,
        segment = segment,
        category = category,
        price = price,
        durationMinutes = durationMinutes,
        availableHours = availableHours,
        notes = notes,
        active = active,
        feeEligible = feeEligible,
        defaultFeePercent = defaultFeePercent
    )
}

@Entity(tableName = "supplies")
data class SupplyEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val unit: String,
    val currentStock: Long,
    val minStock: Long,
    val unitCost: Long,
    val notes: String,
    val photoPath: String
) {
    fun toModel() = SalonSupply(id, name, category, unit, currentStock, minStock, unitCost, notes, photoPath)
}

@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val amount: Long,
    val dueDay: Long,
    val lastPaidMonthIso: String,
    val notes: String
) {
    fun toModel() = RecurringBill(id, name, category, amount, dueDay, lastPaidMonthIso, notes)
}

@Entity(tableName = "advances")
data class AdvanceEntity(
    @PrimaryKey val id: String,
    val staffId: String,
    val staffName: String,
    val amount: Long,
    val dateIso: String,
    val status: String,
    val notes: String
) {
    fun toModel() = StaffAdvance(id, staffId, staffName, amount, dateIso, status, notes)
}

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey val id: String,
    val staffId: String,
    val staffName: String,
    val dateIso: String,
    val status: String
) {
    fun toModel() = AttendanceRecord(id, staffId, staffName, dateIso, status)
}

@Entity(tableName = "closings")
data class ClosingEntity(
    @PrimaryKey val id: String,
    val dateIso: String,
    val openingCash: Long,
    val systemCashIn: Long,
    val systemCashOut: Long,
    val expectedCash: Long,
    val countedCash: Long,
    val discrepancy: Long,
    val systemQris: Long,
    val systemTransfer: Long,
    val notes: String
) {
    fun toModel() = CashClosing(
        id, dateIso, openingCash, systemCashIn, systemCashOut,
        expectedCash, countedCash, discrepancy, systemQris, systemTransfer, notes
    )
}

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val hairColorFormula: String,
    val preferences: String,
    val lastVisitDateIso: String,
    val visitCount: Long,
    val photoPath: String
) {
    fun toModel() = CustomerRecord(id, name, phone, hairColorFormula, preferences, lastVisitDateIso, visitCount, photoPath)
}

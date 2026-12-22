package com.example.model

// --- Enums ---

enum class SupplyCategory(val label: String) {
    PEWARNA("Cat & Pewarna"),
    PERAWATAN("Perawatan & Spa"),
    STYLING("Styling & Vitamin"),
    KEBERSIHAN("Kebersihan"),
    ALAT_HABIS_PAKAI("Alat Habis Pakai"),
    LAINNYA("Kebutuhan Lain");

    companion object {
        fun fromRaw(raw: String?): SupplyCategory =
            entries.firstOrNull { it.name == raw } ?: LAINNYA
    }
}

enum class BillCategory(val label: String, val txCategory: TransactionCategory) {
    UTILITAS_SEWA("Listrik, Air & Sewa", TransactionCategory.UTILITAS_SEWA),
    OPERASIONAL_LAIN("Internet & Rutin", TransactionCategory.OPERASIONAL_LAIN),
    GAJI_KARYAWAN("Gaji Rutin", TransactionCategory.GAJI_KARYAWAN),
    BAHAN_SALON("Belanja Rutin", TransactionCategory.BAHAN_SALON);

    companion object {
        fun fromRaw(raw: String?): BillCategory =
            entries.firstOrNull { it.name == raw } ?: UTILITAS_SEWA
    }
}

enum class AdvanceStatus(val label: String) {
    BELUM_LUNAS("Belum Lunas"),
    LUNAS("Lunas");

    companion object {
        fun fromRaw(raw: String?): AdvanceStatus =
            entries.firstOrNull { it.name == raw } ?: BELUM_LUNAS
    }
}

enum class AttendanceStatus(val label: String) {
    HADIR("Hadir"),
    IZIN("Izin"),
    LIBUR("Libur");

    companion object {
        fun fromRaw(raw: String?): AttendanceStatus =
            entries.firstOrNull { it.name == raw } ?: HADIR
    }
}

// --- Local Domain Models ---

data class SalonSupply(
    val id: String = "",
    val name: String = "",
    val category: String = SupplyCategory.PERAWATAN.name,
    val unit: String = "pcs",
    val currentStock: Long = 0L,
    val minStock: Long = 2L,
    val unitCost: Long = 0L,
    val notes: String = "",
    val photoPath: String = ""
)

data class RecurringBill(
    val id: String = "",
    val name: String = "",
    val category: String = BillCategory.UTILITAS_SEWA.name,
    val amount: Long = 0L,
    val dueDay: Long = 1L,
    val lastPaidMonthIso: String = "",
    val notes: String = ""
)

data class StaffAdvance(
    val id: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val amount: Long = 0L,
    val dateIso: String = "",
    val status: String = AdvanceStatus.BELUM_LUNAS.name,
    val notes: String = ""
)

data class AttendanceRecord(
    val id: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val dateIso: String = "",
    val status: String = AttendanceStatus.HADIR.name
)

data class CashClosing(
    val id: String = "",
    val dateIso: String = "",
    val openingCash: Long = 0L,
    val systemCashIn: Long = 0L,
    val systemCashOut: Long = 0L,
    val expectedCash: Long = 0L,
    val countedCash: Long = 0L,
    val discrepancy: Long = 0L,
    val systemQris: Long = 0L,
    val systemTransfer: Long = 0L,
    val notes: String = ""
)

data class CustomerRecord(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val hairColorFormula: String = "",
    val preferences: String = "",
    val lastVisitDateIso: String = "",
    val visitCount: Long = 0L,
    val photoPath: String = ""
)

// --- Analytics & Payroll Computed Models ---

data class TrendPoint(
    val label: String,
    val income: Long,
    val expense: Long
) {
    val profit: Long get() = income - expense
}

data class TopServiceStat(
    val name: String,
    val count: Int,
    val totalRevenue: Long
)

data class PeakHourBucket(
    val label: String,
    val count: Int,
    val revenue: Long
)

data class StaffPayrollSummary(
    val staff: StaffMember,
    val presentDaysMonth: Int,
    val calculatedMealAllowance: Long,
    val monthRevenueByStaff: Long,
    val commissionAmount: Long,
    val unpaidAdvanceTotal: Long,
    val netSalaryPayable: Long,
    val baseSalaryEarned: Long = 0L,
    val serviceFeeTotal: Long = commissionAmount,
    val feeTxCount: Int = 0,
    val feeTransactions: List<FinanceTransaction> = emptyList(),
    val netBaseSalaryPayable: Long = (baseSalaryEarned - unpaidAdvanceTotal).coerceAtLeast(0L)
)

package com.example.model

// --- Enums ---

enum class TransactionType(val label: String) {
    MASUK("Uang Masuk"),
    KELUAR("Uang Keluar");

    companion object {
        fun fromRaw(raw: String?): TransactionType =
            entries.firstOrNull { it.name == raw } ?: MASUK
    }
}

enum class TransactionCategory(val label: String, val type: TransactionType) {
    // Pemasukan
    JASA_RAMBUT("Jasa Rambut", TransactionType.MASUK),
    PEWARNAAN("Pewarnaan", TransactionType.MASUK),
    PERAWATAN_SPA("Perawatan & Spa", TransactionType.MASUK),
    KUKU_KECANTIKAN("Kuku & Kecantikan", TransactionType.MASUK),
    PENJUALAN_PRODUK("Penjualan Produk", TransactionType.MASUK),
    PEMASUKAN_LAIN("Pemasukan Lain", TransactionType.MASUK),

    // Pengeluaran Operasional
    GAJI_KARYAWAN("Gaji Karyawan", TransactionType.KELUAR),
    UANG_MAKAN("Uang Makan", TransactionType.KELUAR),
    BAHAN_SALON("Bahan & Produk Salon", TransactionType.KELUAR),
    UTILITAS_SEWA("Listrik, Air & Sewa", TransactionType.KELUAR),
    PERAWATAN_ALAT("Perawatan Alat", TransactionType.KELUAR),
    OPERASIONAL_LAIN("Operasional Lain", TransactionType.KELUAR);

    companion object {
        fun forType(type: TransactionType): List<TransactionCategory> =
            entries.filter { it.type == type }

        fun fromRaw(raw: String?, fallbackType: TransactionType = TransactionType.MASUK): TransactionCategory =
            entries.firstOrNull { it.name == raw }
                ?: if (fallbackType == TransactionType.MASUK) JASA_RAMBUT else OPERASIONAL_LAIN
    }
}

enum class PaymentMethod(val label: String) {
    TUNAI("Tunai"),
    QRIS("QRIS"),
    TRANSFER("Transfer");

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: TUNAI
    }
}

enum class CapitalPaymentMethod(val label: String) {
    TUNAI("Tunai"),
    QRIS("QRIS"),
    TRANSFER("Transfer"),
    ASET("Aset Barang");

    companion object {
        fun fromRaw(raw: String?): CapitalPaymentMethod =
            entries.firstOrNull { it.name == raw } ?: TRANSFER
    }
}

enum class AssetCategory(val label: String) {
    PERALATAN_RAMBUT("Peralatan Rambut"),
    FURNITUR("Furnitur"),
    ELEKTRONIK("Elektronik"),
    RENOVASI_INTERIOR("Renovasi & Interior"),
    PERLENGKAPAN_LAIN("Perlengkapan Lain");

    companion object {
        fun fromRaw(raw: String?): AssetCategory =
            entries.firstOrNull { it.name == raw } ?: PERALATAN_RAMBUT
    }
}

enum class AssetCondition(val label: String) {
    BAIK("Baik"),
    PERLU_SERVIS("Perlu Servis"),
    RUSAK("Rusak");

    companion object {
        fun fromRaw(raw: String?): AssetCondition =
            entries.firstOrNull { it.name == raw } ?: BAIK
    }
}

enum class FundingSource(val label: String) {
    MODAL_AWAL("Modal Awal"),
    KAS_SALON("Kas Salon"),
    PRIBADI("Dana Pribadi");

    companion object {
        fun fromRaw(raw: String?): FundingSource =
            entries.firstOrNull { it.name == raw } ?: MODAL_AWAL
    }
}

enum class CapitalType(val label: String) {
    MODAL_AWAL("Modal Awal"),
    TAMBAHAN_MODAL("Tambahan Modal"),
    PRIVE("Penarikan Prive");

    companion object {
        fun fromRaw(raw: String?): CapitalType =
            entries.firstOrNull { it.name == raw } ?: TAMBAHAN_MODAL
    }
}

enum class ReportPeriod(val label: String) {
    HARI_INI("Hari Ini"),
    BULAN_INI("Bulan Ini"),
    TAHUN_INI("Tahun Ini"),
    SEMUA("Semua")
}

enum class ServiceSegment(val label: String) {
    PRIA("Pria"),
    WANITA("Wanita"),
    ANAK("Anak"),
    UMUM("Umum");

    companion object {
        fun fromRaw(raw: String?): ServiceSegment =
            entries.firstOrNull { it.name == raw } ?: UMUM
    }
}

enum class SalaryScheme(val label: String) {
    BULANAN("Bulanan"),
    HARIAN("Harian"),
    PERSENAN("Persenan");

    companion object {
        fun fromRaw(raw: String?): SalaryScheme =
            entries.firstOrNull { it.name == raw } ?: BULANAN
    }
}

// --- Local Domain Models ---

data class OwnerProfile(
    val id: String = "local_owner",
    val salonName: String = "Hardi Salon",
    val ownerName: String = "Admin Hardi Salon",
    val initialNote: String = "",
    val dailyTarget: Long = 0L,
    val monthlyTarget: Long = 0L
)

data class FinanceTransaction(
    val id: String = "",
    val type: String = TransactionType.MASUK.name,
    val category: String = TransactionCategory.JASA_RAMBUT.name,
    val title: String = "",
    val amount: Long = 0L,
    val paymentMethod: String = PaymentMethod.TUNAI.name,
    val dateIso: String = "",
    val timeText: String = "",
    val personName: String = "",
    val notes: String = "",
    val receiptCode: String = "",
    val createdAtMs: Long = 0L,
    val feeEnabled: Boolean = false,
    val feePercent: Long = 0L,
    val feeAmount: Long = 0L
) {
    val netSalonAmount: Long
        get() = if (feeEnabled) (amount - feeAmount.coerceAtLeast(0L)).coerceAtLeast(0L) else amount
}

data class SalonAsset(
    val id: String = "",
    val name: String = "",
    val category: String = AssetCategory.PERALATAN_RAMBUT.name,
    val purchaseDateIso: String = "",
    val purchasePrice: Long = 0L,
    val quantity: Long = 1L,
    val usefulLifeMonths: Long = 36L,
    val condition: String = AssetCondition.BAIK.name,
    val fundingSource: String = FundingSource.MODAL_AWAL.name,
    val notes: String = "",
    val photoPath: String = ""
)

data class CapitalEntry(
    val id: String = "",
    val type: String = CapitalType.MODAL_AWAL.name,
    val title: String = "",
    val amount: Long = 0L,
    val paymentMethod: String = CapitalPaymentMethod.TRANSFER.name,
    val dateIso: String = "",
    val notes: String = "",
    val photoPath: String = ""
)

data class StaffMember(
    val id: String = "",
    val name: String = "",
    val role: String = "",
    val monthlySalary: Long = 0L,
    val dailyMealAllowance: Long = 0L,
    val commissionPercent: Long = 0L,
    val salaryScheme: String = SalaryScheme.BULANAN.name,
    val dailySalary: Long = 0L,
    val age: Int = 0,
    val birthPlace: String = "",
    val birthDateIso: String = "",
    val photoPath: String = "",
    val feeEligible: Boolean = true
) {
    val receivesServiceFee: Boolean
        get() = feeEligible || SalaryScheme.fromRaw(salaryScheme) == SalaryScheme.PERSENAN
}

data class SalonService(
    val id: String = "",
    val name: String = "",
    val segment: String = ServiceSegment.UMUM.name,
    val category: String = TransactionCategory.JASA_RAMBUT.name,
    val price: Long = 0L,
    val durationMinutes: Long = 30L,
    val availableHours: String = "09:00-21:00",
    val notes: String = "",
    val active: Boolean = true,
    val feeEligible: Boolean = false,
    val defaultFeePercent: Long = 0L
)

// --- Computed Reporting Models ---

data class StaffContribution(
    val name: String,
    val totalAmount: Long,
    val txCount: Int
)

data class FinancialSummary(
    val period: ReportPeriod,
    val periodIncome: Long,
    val periodExpense: Long,
    val netProfit: Long,
    val marginPercent: Double,
    val periodTxCount: Int,
    val todayIncome: Long,
    val todayExpense: Long,
    val todayIncomeCount: Int,
    val incomeByCategory: Map<TransactionCategory, Long>,
    val expenseByCategory: Map<TransactionCategory, Long>,
    val incomeByStaff: List<StaffContribution>,
    val allTimeIncome: Long,
    val allTimeExpense: Long,
    val totalCapitalCashIn: Long,
    val totalCapitalAssetIn: Long,
    val totalPrive: Long,
    val netCapital: Long,
    val cashUsedForAssets: Long,
    val cashBalance: Long,
    val cashTunai: Long,
    val cashQris: Long,
    val cashTransfer: Long,
    val totalAssetCost: Long,
    val totalAssetBookValue: Long,
    val totalDepreciation: Long,
    val periodGrossIncome: Long = periodIncome,
    val periodStaffFeeTotal: Long = 0L
)

data class IncomeReceiptReport(
    val transaction: FinanceTransaction,
    val todayIncomeTotal: Long,
    val todayIncomeCount: Int,
    val currentCashBalance: Long
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

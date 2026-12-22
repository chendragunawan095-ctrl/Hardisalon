package com.example.data

import com.example.model.CapitalEntry
import com.example.model.CapitalPaymentMethod
import com.example.model.CapitalType
import com.example.model.FinanceTransaction
import com.example.model.FinancialSummary
import com.example.model.FundingSource
import com.example.model.PaymentMethod
import com.example.model.ReportPeriod
import com.example.model.SalonAsset
import com.example.model.StaffContribution
import com.example.model.TransactionCategory
import com.example.model.TransactionType
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.max

object FinanceCalculator {

    private val idLocale = Locale.forLanguageTag("id-ID")
    private val monthNames = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    fun formatRupiah(amount: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(idLocale)
        formatter.maximumFractionDigits = 0
        return formatter.format(amount)
    }

    fun formatCompactRupiah(amount: Long): String {
        val abs = kotlin.math.abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            abs >= 1_000_000_000L -> String.format(idLocale, "%sRp%.1fM", sign, abs / 1_000_000_000.0)
            abs >= 1_000_000L -> String.format(idLocale, "%sRp%.1fjt", sign, abs / 1_000_000.0)
            abs >= 1_000L -> String.format(idLocale, "%sRp%drb", sign, abs / 1_000L)
            else -> formatRupiah(amount)
        }
    }

    fun todayIso(): String {
        val c = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH) + 1,
            c.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun nowTimeText(): String {
        val c = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%02d:%02d",
            c.get(Calendar.HOUR_OF_DAY),
            c.get(Calendar.MINUTE)
        )
    }

    fun generateReceiptCode(type: TransactionType): String {
        val c = Calendar.getInstance()
        val yy = c.get(Calendar.YEAR) % 100
        val mm = c.get(Calendar.MONTH) + 1
        val dd = c.get(Calendar.DAY_OF_MONTH)
        val rnd = (100..999).random()
        val prefix = if (type == TransactionType.MASUK) "IN" else "OUT"
        return String.format(Locale.US, "HS-%s-%02d%02d%02d-%d", prefix, yy, mm, dd, rnd)
    }

    fun formatIsoDateLabel(iso: String): String {
        val parts = iso.split("-")
        if (parts.size != 3) return iso
        val monthIdx = (parts[1].toIntOrNull() ?: 1) - 1
        val day = parts[2].toIntOrNull() ?: 1
        val month = monthNames.getOrElse(monthIdx) { parts[1] }
        return "$day $month ${parts[0]}"
    }

    fun computeAgeYears(birthDateIso: String, today: String = todayIso()): Int? {
        val bParts = birthDateIso.trim().split("-")
        val tParts = today.trim().split("-")
        if (bParts.size != 3 || tParts.size != 3) return null
        val bYear = bParts[0].toIntOrNull() ?: return null
        val bMonth = bParts[1].toIntOrNull() ?: return null
        val bDay = bParts[2].toIntOrNull() ?: return null
        val tYear = tParts[0].toIntOrNull() ?: return null
        val tMonth = tParts[1].toIntOrNull() ?: return null
        val tDay = tParts[2].toIntOrNull() ?: return null
        if (bYear < 1920 || bMonth !in 1..12 || bDay !in 1..31) return null
        var age = tYear - bYear
        if (tMonth < bMonth || (tMonth == bMonth && tDay < bDay)) {
            age -= 1
        }
        return age.takeIf { it in 0..120 }
    }

    fun resolveStaffAge(birthDateIso: String, manualAge: Int, today: String = todayIso()): Int? {
        return computeAgeYears(birthDateIso, today) ?: manualAge.takeIf { it in 1..120 }
    }

    fun assetTotalCost(asset: SalonAsset): Long =
        asset.purchasePrice.coerceAtLeast(0L) * asset.quantity.coerceAtLeast(1L)

    fun monthsElapsedSince(dateIso: String): Int {
        val parts = dateIso.split("-")
        if (parts.size != 3) return 0
        val pYear = parts[0].toIntOrNull() ?: return 0
        val pMonth = (parts[1].toIntOrNull() ?: 1) - 1
        val now = Calendar.getInstance()
        val diff = (now.get(Calendar.YEAR) - pYear) * 12 + (now.get(Calendar.MONTH) - pMonth)
        return max(0, diff)
    }

    fun assetBookValue(asset: SalonAsset): Long {
        val totalCost = assetTotalCost(asset)
        val life = asset.usefulLifeMonths.toInt()
        if (life <= 0) return totalCost
        val elapsed = monthsElapsedSince(asset.purchaseDateIso).coerceAtMost(life)
        val depreciated = (totalCost.toDouble() * elapsed.toDouble()) / life.toDouble()
        return (totalCost - depreciated.toLong()).coerceAtLeast(0L)
    }

    fun isInPeriod(dateIso: String, period: ReportPeriod, today: String = todayIso()): Boolean {
        return when (period) {
            ReportPeriod.HARI_INI -> dateIso == today
            ReportPeriod.BULAN_INI -> dateIso.take(7) == today.take(7)
            ReportPeriod.TAHUN_INI -> dateIso.take(4) == today.take(4)
            ReportPeriod.SEMUA -> true
        }
    }

    fun computeSummary(
        transactions: List<FinanceTransaction>,
        assets: List<SalonAsset>,
        capitals: List<CapitalEntry>,
        period: ReportPeriod,
        today: String = todayIso()
    ): FinancialSummary {
        val periodTx = transactions.filter { isInPeriod(it.dateIso, period, today) }

        var periodGrossIncome = 0L
        var periodStaffFeeTotal = 0L
        var periodIncome = 0L
        var periodExpense = 0L
        val incomeByCat = mutableMapOf<TransactionCategory, Long>()
        val expenseByCat = mutableMapOf<TransactionCategory, Long>()
        val staffMap = mutableMapOf<String, Pair<Long, Int>>()

        periodTx.forEach { tx ->
            val type = TransactionType.fromRaw(tx.type)
            val cat = TransactionCategory.fromRaw(tx.category, type)
            if (type == TransactionType.MASUK) {
                val feeAmt = if (tx.feeEnabled) tx.feeAmount.coerceAtLeast(0L) else 0L
                val netAmt = (tx.amount - feeAmt).coerceAtLeast(0L)
                periodGrossIncome += tx.amount
                periodStaffFeeTotal += feeAmt
                periodIncome += netAmt
                incomeByCat[cat] = (incomeByCat[cat] ?: 0L) + netAmt
                val staffKey = tx.personName.trim().ifBlank { "Tanpa nama" }
                val prev = staffMap[staffKey] ?: (0L to 0)
                staffMap[staffKey] = (prev.first + tx.amount) to (prev.second + 1)
            } else {
                periodExpense += tx.amount
                expenseByCat[cat] = (expenseByCat[cat] ?: 0L) + tx.amount
            }
        }

        val todayTx = transactions.filter { it.dateIso == today }
        val todayIncome = todayTx.filter { TransactionType.fromRaw(it.type) == TransactionType.MASUK }.sumOf { it.netSalonAmount }
        val todayExpense = todayTx.filter { TransactionType.fromRaw(it.type) == TransactionType.KELUAR }.sumOf { it.amount }
        val todayIncomeCount = todayTx.count { TransactionType.fromRaw(it.type) == TransactionType.MASUK }

        var allTimeIncome = 0L
        var allTimeExpense = 0L
        var cashTunai = 0L
        var cashQris = 0L
        var cashTransfer = 0L

        transactions.forEach { tx ->
            val type = TransactionType.fromRaw(tx.type)
            val delta = if (type == TransactionType.MASUK) tx.amount else -tx.amount
            if (type == TransactionType.MASUK) allTimeIncome += tx.amount else allTimeExpense += tx.amount
            when (PaymentMethod.fromRaw(tx.paymentMethod)) {
                PaymentMethod.TUNAI -> cashTunai += delta
                PaymentMethod.QRIS -> cashQris += delta
                PaymentMethod.TRANSFER -> cashTransfer += delta
            }
        }

        var totalCapitalCashIn = 0L
        var totalCapitalAssetIn = 0L
        var totalPrive = 0L

        capitals.forEach { cap ->
            val type = CapitalType.fromRaw(cap.type)
            val method = CapitalPaymentMethod.fromRaw(cap.paymentMethod)
            when (type) {
                CapitalType.PRIVE -> {
                    totalPrive += cap.amount
                    when (method) {
                        CapitalPaymentMethod.TUNAI -> cashTunai -= cap.amount
                        CapitalPaymentMethod.QRIS -> cashQris -= cap.amount
                        CapitalPaymentMethod.TRANSFER -> cashTransfer -= cap.amount
                        CapitalPaymentMethod.ASET -> Unit
                    }
                }
                CapitalType.MODAL_AWAL, CapitalType.TAMBAHAN_MODAL -> {
                    if (method == CapitalPaymentMethod.ASET) {
                        totalCapitalAssetIn += cap.amount
                    } else {
                        totalCapitalCashIn += cap.amount
                        when (method) {
                            CapitalPaymentMethod.TUNAI -> cashTunai += cap.amount
                            CapitalPaymentMethod.QRIS -> cashQris += cap.amount
                            CapitalPaymentMethod.TRANSFER -> cashTransfer += cap.amount
                            CapitalPaymentMethod.ASET -> Unit
                        }
                    }
                }
            }
        }

        val totalAssetCost = assets.sumOf { assetTotalCost(it) }
        val totalAssetBookValue = assets.sumOf { assetBookValue(it) }
        val cashUsedForAssets = assets
            .filter { FundingSource.fromRaw(it.fundingSource) == FundingSource.KAS_SALON }
            .sumOf { assetTotalCost(it) }

        val cashBalance = totalCapitalCashIn - totalPrive + allTimeIncome - allTimeExpense - cashUsedForAssets
        val netCapital = totalCapitalCashIn + totalCapitalAssetIn - totalPrive
        val netProfit = periodIncome - periodExpense
        val marginPercent = if (periodIncome > 0L) (netProfit.toDouble() * 100.0) / periodIncome.toDouble() else 0.0

        val staffList = staffMap.entries
            .map { (name, pair) -> StaffContribution(name, pair.first, pair.second) }
            .sortedByDescending { it.totalAmount }

        return FinancialSummary(
            period = period,
            periodIncome = periodIncome,
            periodExpense = periodExpense,
            netProfit = netProfit,
            marginPercent = marginPercent,
            periodTxCount = periodTx.size,
            todayIncome = todayIncome,
            todayExpense = todayExpense,
            todayIncomeCount = todayIncomeCount,
            incomeByCategory = incomeByCat,
            expenseByCategory = expenseByCat,
            incomeByStaff = staffList,
            allTimeIncome = allTimeIncome,
            allTimeExpense = allTimeExpense,
            totalCapitalCashIn = totalCapitalCashIn,
            totalCapitalAssetIn = totalCapitalAssetIn,
            totalPrive = totalPrive,
            netCapital = netCapital,
            cashUsedForAssets = cashUsedForAssets,
            cashBalance = cashBalance,
            cashTunai = cashTunai,
            cashQris = cashQris,
            cashTransfer = cashTransfer,
            totalAssetCost = totalAssetCost,
            totalAssetBookValue = totalAssetBookValue,
            totalDepreciation = (totalAssetCost - totalAssetBookValue).coerceAtLeast(0L),
            periodGrossIncome = periodGrossIncome,
            periodStaffFeeTotal = periodStaffFeeTotal
        )
    }

    fun buildIncomeReceiptText(
        tx: FinanceTransaction,
        todayIncomeTotal: Long,
        todayIncomeCount: Int,
        cashBalance: Long
    ): String {
        val cat = TransactionCategory.fromRaw(tx.category, TransactionType.MASUK)
        val method = PaymentMethod.fromRaw(tx.paymentMethod)
        return buildString {
            appendLine("*LAPORAN UANG MASUK — HARDI SALON*")
            appendLine("Kode Nota: ${tx.receiptCode}")
            appendLine("Tanggal: ${formatIsoDateLabel(tx.dateIso)} · ${tx.timeText} WIB")
            appendLine("────────────────────────")
            appendLine("Keterangan: ${tx.title}")
            appendLine("Kategori: ${cat.label}")
            if (tx.feeEnabled && tx.feeAmount > 0L) {
                appendLine("Total Bayar Pelanggan: ${formatRupiah(tx.amount)}")
                appendLine("Fee Karyawan (${tx.feePercent}%): -${formatRupiah(tx.feeAmount)}")
                appendLine("Bersih Masuk Salon: *${formatRupiah(tx.netSalonAmount)}*")
            } else {
                appendLine("Nominal: *${formatRupiah(tx.amount)}*")
            }
            appendLine("Metode: ${method.label}")
            if (tx.personName.isNotBlank()) appendLine("Stylist/Pegawai: ${tx.personName}")
            if (tx.notes.isNotBlank()) appendLine("Catatan: ${tx.notes}")
            appendLine("────────────────────────")
            appendLine("Total Bersih Hari Ini (${todayIncomeCount}x): ${formatRupiah(todayIncomeTotal)}")
            append("Estimasi Saldo Kas Total: ${formatRupiah(cashBalance)}")
        }
    }

    fun buildProfitLossReportText(summary: FinancialSummary): String {
        val sb = StringBuilder()
        sb.appendLine("*LAPORAN LABA RUGI — HARDI SALON*")
        sb.appendLine("Periode: ${summary.period.label}")
        sb.appendLine("Dicetak: ${formatIsoDateLabel(todayIso())} · ${nowTimeText()} WIB")
        sb.appendLine("════════════════════════")
        sb.appendLine("*A. PENDAPATAN USAHA*")
        if (summary.incomeByCategory.isEmpty()) {
            sb.appendLine("  (Belum ada pemasukan)")
        } else {
            summary.incomeByCategory.entries
                .sortedByDescending { it.value }
                .forEach { (cat, amt) -> sb.appendLine("  • ${cat.label}: ${formatRupiah(amt)}") }
        }
        sb.appendLine("  Total Pemasukan: *${formatRupiah(summary.periodIncome)}*")
        sb.appendLine()
        sb.appendLine("*B. BEBAN OPERASIONAL*")
        if (summary.expenseByCategory.isEmpty()) {
            sb.appendLine("  (Belum ada pengeluaran)")
        } else {
            summary.expenseByCategory.entries
                .sortedByDescending { it.value }
                .forEach { (cat, amt) -> sb.appendLine("  • ${cat.label}: ${formatRupiah(amt)}") }
        }
        sb.appendLine("  Total Pengeluaran: *${formatRupiah(summary.periodExpense)}*")
        sb.appendLine("────────────────────────")
        val statusLabel = if (summary.netProfit >= 0) "LABA BERSIH" else "RUGI BERSIH"
        sb.appendLine("*$statusLabel: ${formatRupiah(summary.netProfit)}*")
        sb.appendLine("Margin: ${String.format(idLocale, "%.1f%%", summary.marginPercent)}")
        sb.appendLine()
        sb.appendLine("*C. POSISI KEUANGAN (KUMULATIF)*")
        sb.appendLine("  Saldo Kas Total: ${formatRupiah(summary.cashBalance)}")
        sb.appendLine("  Nilai Aset (Beli): ${formatRupiah(summary.totalAssetCost)}")
        sb.appendLine("  Nilai Aset (Buku): ${formatRupiah(summary.totalAssetBookValue)}")
        sb.appendLine("  Modal Bersih: ${formatRupiah(summary.netCapital)}")
        return sb.toString().trim()
    }
}

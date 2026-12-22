package com.example.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.model.AdvanceStatus
import com.example.model.AttendanceRecord
import com.example.model.AttendanceStatus
import com.example.model.BillCategory
import com.example.model.CashClosing
import com.example.model.FinanceTransaction
import com.example.model.FinancialSummary
import com.example.model.PaymentMethod
import com.example.model.PeakHourBucket
import com.example.model.ReportPeriod
import com.example.model.SalaryScheme
import com.example.model.StaffAdvance
import com.example.model.StaffMember
import com.example.model.StaffPayrollSummary
import com.example.model.SupplyCategory
import com.example.model.TopServiceStat
import com.example.model.TransactionCategory
import com.example.model.TransactionType
import com.example.model.TrendPoint
import java.io.File
import java.util.Calendar
import java.util.Locale

data class SupplyTemplate(
    val name: String,
    val category: SupplyCategory,
    val unit: String,
    val minStock: Long,
    val unitCost: Long,
    val notes: String = ""
)

data class BillTemplate(
    val name: String,
    val category: BillCategory,
    val amount: Long,
    val dueDay: Long,
    val notes: String = ""
)

object DefaultSalonOps {

    val supplyTemplates: List<SupplyTemplate> = listOf(
        SupplyTemplate("Cat Rambut (Tube)", SupplyCategory.PEWARNA, "tube", 4L, 65_000L, "Warna favorit salon"),
        SupplyTemplate("Oxidant / Developer 6%", SupplyCategory.PEWARNA, "botol", 2L, 85_000L, "1000 ml"),
        SupplyTemplate("Bubuk Bleaching", SupplyCategory.PEWARNA, "jar", 1L, 110_000L, "500 gr"),
        SupplyTemplate("Shampo Salon 1 Liter", SupplyCategory.PERAWATAN, "botol", 2L, 95_000L, "Backwash harian"),
        SupplyTemplate("Conditioner 1 Liter", SupplyCategory.PERAWATAN, "botol", 2L, 95_000L, "Melembutkan rambut"),
        SupplyTemplate("Cream Creambath", SupplyCategory.PERAWATAN, "jar", 2L, 85_000L, "Varian lidah buaya/ginseng"),
        SupplyTemplate("Obat Smoothing / Rebonding", SupplyCategory.PERAWATAN, "set", 2L, 160_000L, "Step 1 & 2"),
        SupplyTemplate("Serum / Vitamin Rambut", SupplyCategory.STYLING, "botol", 2L, 75_000L, "Finish styling & panas"),
        SupplyTemplate("Pomade / Hair Spray", SupplyCategory.STYLING, "pcs", 2L, 65_000L, "Styling pria & blow"),
        SupplyTemplate("Aluminium Foil", SupplyCategory.ALAT_HABIS_PAKAI, "roll", 2L, 40_000L, "Highlight & balayage"),
        SupplyTemplate("Sarung Tangan Nitrile", SupplyCategory.ALAT_HABIS_PAKAI, "box", 1L, 55_000L, "Isi 100 pcs"),
        SupplyTemplate("Kapas, Tisu & Sabun Cuci", SupplyCategory.KEBERSIHAN, "paket", 2L, 45_000L, "Kebutuhan harian salon")
    )

    val billTemplates: List<BillTemplate> = listOf(
        BillTemplate("Listrik PLN Salon", BillCategory.UTILITAS_SEWA, 850_000L, 20L, "Tagihan listrik bulanan"),
        BillTemplate("Air PDAM / Galon", BillCategory.UTILITAS_SEWA, 180_000L, 15L, "Air keramas & minum"),
        BillTemplate("Internet / WiFi Salon", BillCategory.OPERASIONAL_LAIN, 350_000L, 10L, "Koneksi kasir & tamu"),
        BillTemplate("Sewa Ruko / Tempat", BillCategory.UTILITAS_SEWA, 2_500_000L, 5L, "Cicilan atau sewa bulanan"),
        BillTemplate("Iuran Kebersihan & Keamanan", BillCategory.OPERASIONAL_LAIN, 100_000L, 25L, "Lingkungan ruko")
    )

    // --- Analytics Computation ---

    fun computeTrendPoints(
        transactions: List<FinanceTransaction>,
        period: ReportPeriod
    ): List<TrendPoint> {
        val monthShort = arrayOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
        return if (period == ReportPeriod.TAHUN_INI || period == ReportPeriod.SEMUA) {
            val year = Calendar.getInstance().get(Calendar.YEAR).toString()
            val buckets = (1..12).map { m ->
                val prefix = String.format(Locale.US, "%s-%02d", year, m)
                val items = transactions.filter { it.dateIso.startsWith(prefix) }
                val inc = items.filter { TransactionType.fromRaw(it.type) == TransactionType.MASUK }.sumOf { it.amount }
                val exp = items.filter { TransactionType.fromRaw(it.type) == TransactionType.KELUAR }.sumOf { it.amount }
                TrendPoint(monthShort[m - 1], inc, exp)
            }
            if (period == ReportPeriod.TAHUN_INI) buckets else buckets.takeLast(6)
        } else {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_MONTH, -6)
            (0..6).map {
                val iso = String.format(
                    Locale.US,
                    "%04d-%02d-%02d",
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH)
                )
                val label = String.format(Locale.US, "%02d/%02d", cal.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.MONTH) + 1)
                val items = transactions.filter { it.dateIso == iso }
                val inc = items.filter { TransactionType.fromRaw(it.type) == TransactionType.MASUK }.sumOf { it.amount }
                val exp = items.filter { TransactionType.fromRaw(it.type) == TransactionType.KELUAR }.sumOf { it.amount }
                cal.add(Calendar.DAY_OF_MONTH, 1)
                TrendPoint(label, inc, exp)
            }
        }
    }

    fun computeTopServices(
        transactions: List<FinanceTransaction>,
        period: ReportPeriod
    ): List<TopServiceStat> {
        val periodIncome = transactions.filter {
            TransactionType.fromRaw(it.type) == TransactionType.MASUK &&
                FinanceCalculator.isInPeriod(it.dateIso, period)
        }
        return periodIncome
            .groupBy { it.title.trim().ifBlank { "Layanan Umum" } }
            .map { (name, items) ->
                TopServiceStat(
                    name = name,
                    count = items.size,
                    totalRevenue = items.sumOf { it.amount }
                )
            }
            .sortedWith(compareByDescending<TopServiceStat> { it.count }.thenByDescending { it.totalRevenue })
            .take(5)
    }

    fun computePeakHours(
        transactions: List<FinanceTransaction>,
        period: ReportPeriod
    ): List<PeakHourBucket> {
        val slots = listOf(
            "09-11" to (9..10),
            "11-13" to (11..12),
            "13-15" to (13..14),
            "15-17" to (15..16),
            "17-19" to (17..18),
            "19-21" to (19..23)
        )
        val periodIncome = transactions.filter {
            TransactionType.fromRaw(it.type) == TransactionType.MASUK &&
                FinanceCalculator.isInPeriod(it.dateIso, period)
        }
        return slots.map { (label, range) ->
            val matched = periodIncome.filter { tx ->
                val hr = tx.timeText.substringBefore(":").toIntOrNull() ?: -1
                if (label == "09-11") hr in 0..10 else hr in range
            }
            PeakHourBucket(
                label = label,
                count = matched.size,
                revenue = matched.sumOf { it.amount }
            )
        }
    }

    fun computeStaffPayroll(
        staffList: List<StaffMember>,
        transactions: List<FinanceTransaction>,
        advances: List<StaffAdvance>,
        attendance: List<AttendanceRecord>,
        monthIso: String = FinanceCalculator.todayIso().take(7)
    ): List<StaffPayrollSummary> {
        val monthIncomeTx = transactions.filter {
            TransactionType.fromRaw(it.type) == TransactionType.MASUK &&
                it.dateIso.startsWith(monthIso)
        }
        return staffList.map { stf ->
            val presentDays = attendance.count {
                it.staffId == stf.id &&
                    it.dateIso.startsWith(monthIso) &&
                    AttendanceStatus.fromRaw(it.status) == AttendanceStatus.HADIR
            }
            val mealTotal = presentDays * stf.dailyMealAllowance
            val staffMonthTxs = monthIncomeTx
                .filter { it.personName.trim().equals(stf.name.trim(), ignoreCase = true) }
            val revenue = staffMonthTxs.sumOf { it.amount }
            val scheme = SalaryScheme.fromRaw(stf.salaryScheme)
            val feeTxs = if (stf.receivesServiceFee) {
                staffMonthTxs.filter { it.feeEnabled && it.feePercent > 0L }
            } else {
                emptyList()
            }
            val serviceFeeTotal = feeTxs.sumOf { tx ->
                if (tx.feeAmount > 0L) tx.feeAmount else (tx.amount * tx.feePercent.coerceIn(0L, 100L)) / 100L
            }
            val baseSalaryEarned = when (scheme) {
                SalaryScheme.BULANAN -> stf.monthlySalary.coerceAtLeast(0L)
                SalaryScheme.HARIAN -> presentDays * stf.dailySalary.coerceAtLeast(0L)
                SalaryScheme.PERSENAN -> 0L
            }
            val unpaidAdvance = advances
                .filter {
                    it.staffId == stf.id &&
                        AdvanceStatus.fromRaw(it.status) == AdvanceStatus.BELUM_LUNAS
                }
                .sumOf { it.amount }
            val netBasePayable = (baseSalaryEarned - unpaidAdvance).coerceAtLeast(0L)
            val netPayable = (baseSalaryEarned + serviceFeeTotal - unpaidAdvance).coerceAtLeast(0L)
            StaffPayrollSummary(
                staff = stf,
                presentDaysMonth = presentDays,
                calculatedMealAllowance = mealTotal,
                monthRevenueByStaff = revenue,
                commissionAmount = serviceFeeTotal,
                unpaidAdvanceTotal = unpaidAdvance,
                netSalaryPayable = netPayable,
                baseSalaryEarned = baseSalaryEarned,
                serviceFeeTotal = serviceFeeTotal,
                feeTxCount = feeTxs.size,
                feeTransactions = feeTxs,
                netBaseSalaryPayable = netBasePayable
            )
        }
    }

    fun buildClosingShareText(closing: CashClosing): String {
        val diffLabel = when {
            closing.discrepancy == 0L -> "PAS (Tidak ada selisih)"
            closing.discrepancy > 0L -> "LEBIH +${FinanceCalculator.formatRupiah(closing.discrepancy)}"
            else -> "KURANG ${FinanceCalculator.formatRupiah(closing.discrepancy)}"
        }
        return buildString {
            appendLine("*LAPORAN TUTUP KASIR — HARDI SALON*")
            appendLine("Tanggal: ${FinanceCalculator.formatIsoDateLabel(closing.dateIso)}")
            appendLine("════════════════════════")
            appendLine("Modal Awal Laci: ${FinanceCalculator.formatRupiah(closing.openingCash)}")
            appendLine("Pemasukan Tunai: +${FinanceCalculator.formatRupiah(closing.systemCashIn)}")
            appendLine("Pengeluaran Tunai: -${FinanceCalculator.formatRupiah(closing.systemCashOut)}")
            appendLine("────────────────────────")
            appendLine("Ekspektasi Tunai: ${FinanceCalculator.formatRupiah(closing.expectedCash)}")
            appendLine("Tunai Fisik Dihitung: *${FinanceCalculator.formatRupiah(closing.countedCash)}*")
            appendLine("Selisih Laci: *$diffLabel*")
            appendLine("────────────────────────")
            appendLine("Pemasukan QRIS: ${FinanceCalculator.formatRupiah(closing.systemQris)}")
            appendLine("Pemasukan Transfer: ${FinanceCalculator.formatRupiah(closing.systemTransfer)}")
            if (closing.notes.isNotBlank()) append("Catatan: ${closing.notes}")
        }.trim()
    }

    // --- Real Excel-Compatible UTF-8 BOM CSV Exporter (via FileProvider) ---

    private fun csvEscape(raw: String): String {
        val cleaned = raw.replace("\"", "\"\"").replace("\n", " ").replace("\r", " ")
        return "\"$cleaned\""
    }

    fun shareTransactionsCsv(
        context: Context,
        transactions: List<FinanceTransaction>,
        fileLabel: String = "Transaksi"
    ): Result<Unit> {
        return try {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val dateStamp = FinanceCalculator.todayIso()
            val file = File(dir, "HardiSalon_${fileLabel}_$dateStamp.csv")
            val csv = buildString {
                append('\uFEFF') // UTF-8 BOM for clean Excel opening
                appendLine("Kode Nota,Tanggal,Jam,Jenis,Kategori,Keterangan,Nominal Kotor (Rp),Mode Fee,Fee (%),Potongan Fee (Rp),Bersih Salon (Rp),Metode,Stylist/Penerima,Catatan")
                transactions.forEach { tx ->
                    val type = TransactionType.fromRaw(tx.type)
                    val cat = TransactionCategory.fromRaw(tx.category, type)
                    val method = PaymentMethod.fromRaw(tx.paymentMethod)
                    val isMasuk = type == TransactionType.MASUK
                    val feePct = if (isMasuk && tx.feeEnabled) tx.feePercent else 0L
                    val feeAmt = if (isMasuk && tx.feeEnabled) tx.feeAmount else 0L
                    val netSalon = if (isMasuk) tx.netSalonAmount else tx.amount
                    appendLine(
                        listOf(
                            csvEscape(tx.receiptCode),
                            csvEscape(tx.dateIso),
                            csvEscape(tx.timeText),
                            csvEscape(type.label),
                            csvEscape(cat.label),
                            csvEscape(tx.title),
                            tx.amount.toString(),
                            csvEscape(if (isMasuk && tx.feeEnabled) "Aktif" else "Mati"),
                            feePct.toString(),
                            feeAmt.toString(),
                            netSalon.toString(),
                            csvEscape(method.label),
                            csvEscape(tx.personName),
                            csvEscape(tx.notes)
                        ).joinToString(",")
                    )
                }
            }
            file.writeText(csv, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, "Ekspor $fileLabel Hardi Salon ($dateStamp)")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Ekspor CSV / Excel"))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun shareSummaryCsv(
        context: Context,
        summary: FinancialSummary
    ): Result<Unit> {
        return try {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val dateStamp = FinanceCalculator.todayIso()
            val file = File(dir, "HardiSalon_LabaRugi_$dateStamp.csv")
            val csv = buildString {
                append('\uFEFF')
                appendLine("Bagian,Item,Nominal (Rp)")
                summary.incomeByCategory.entries.sortedByDescending { it.value }.forEach { (cat, amt) ->
                    appendLine("${csvEscape("Pendapatan")},${csvEscape(cat.label)},$amt")
                }
                appendLine("${csvEscape("Pendapatan")},${csvEscape("TOTAL PEMASUKAN")},${summary.periodIncome}")
                summary.expenseByCategory.entries.sortedByDescending { it.value }.forEach { (cat, amt) ->
                    appendLine("${csvEscape("Beban Operasional")},${csvEscape(cat.label)},$amt")
                }
                appendLine("${csvEscape("Beban Operasional")},${csvEscape("TOTAL PENGELUARAN")},${summary.periodExpense}")
                appendLine("${csvEscape("Hasil")},${csvEscape("LABA/RUGI BERSIH (${summary.period.label})")},${summary.netProfit}")
                appendLine("${csvEscape("Posisi Kas")},${csvEscape("Saldo Kas Tunai")},${summary.cashTunai}")
                appendLine("${csvEscape("Posisi Kas")},${csvEscape("Saldo QRIS")},${summary.cashQris}")
                appendLine("${csvEscape("Posisi Kas")},${csvEscape("Saldo Transfer")},${summary.cashTransfer}")
                appendLine("${csvEscape("Posisi Kas")},${csvEscape("Saldo Kas Bersih Total")},${summary.cashBalance}")
                appendLine("${csvEscape("Aset & Modal")},${csvEscape("Nilai Aset (Buku)")},${summary.totalAssetBookValue}")
                appendLine("${csvEscape("Aset & Modal")},${csvEscape("Modal Bersih Pemilik")},${summary.netCapital}")
            }
            file.writeText(csv, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, "Laporan Laba Rugi Hardi Salon ($dateStamp)")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Ekspor Laba Rugi CSV"))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

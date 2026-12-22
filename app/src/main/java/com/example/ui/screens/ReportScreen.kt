package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DefaultSalonOps
import com.example.data.FinanceCalculator
import com.example.model.AttendanceRecord
import com.example.model.CashClosing
import com.example.model.FinanceTransaction
import com.example.model.FinancialSummary
import com.example.model.ReportPeriod
import com.example.model.SalaryScheme
import com.example.model.StaffAdvance
import com.example.model.StaffMember
import com.example.ui.components.PeakHoursChartCard
import com.example.ui.components.ProportionBar
import com.example.ui.components.TrendBarChartCard
import com.example.ui.components.shareReportText
import com.example.ui.theme.LocalSalonColors
import java.util.Locale

@Composable
fun ReportScreen(
    summary: FinancialSummary,
    selectedPeriod: ReportPeriod,
    transactions: List<FinanceTransaction>,
    staffList: List<StaffMember>,
    advances: List<StaffAdvance>,
    attendance: List<AttendanceRecord>,
    closings: List<CashClosing>,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onOpenCashClosing: () -> Unit,
    onOpenPayroll: () -> Unit = {},
    onOpenAbout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val trendPoints = remember(transactions, selectedPeriod) {
        DefaultSalonOps.computeTrendPoints(transactions, selectedPeriod)
    }
    val topServices = remember(transactions, selectedPeriod) {
        DefaultSalonOps.computeTopServices(transactions, selectedPeriod)
    }
    val peakHours = remember(transactions, selectedPeriod) {
        DefaultSalonOps.computePeakHours(transactions, selectedPeriod)
    }
    val payrollList = remember(staffList, transactions, advances, attendance) {
        DefaultSalonOps.computeStaffPayroll(staffList, transactions, advances, attendance)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Laporan Keuangan",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Laba Rugi, Tren, Layanan Terlaris & Tutup Kasir",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenAbout,
                        modifier = Modifier.testTag("report_about_app_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Tentang Aplikasi",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            shareReportText(
                                context,
                                FinanceCalculator.buildProfitLossReportText(summary),
                                "Laporan Laba Rugi Hardi Salon - ${summary.period.label}"
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("report_share_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bagikan WA")
                    }
                    OutlinedButton(
                        onClick = {
                            val result = DefaultSalonOps.shareSummaryCsv(context, summary)
                            result.onFailure {
                                Toast.makeText(context, "Gagal mengekspor file CSV.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("report_export_csv_button")
                    ) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ekspor CSV")
                    }
                }
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ReportPeriod.entries, key = { it.name }) { period ->
                    FilterChip(
                        selected = period == selectedPeriod,
                        onClick = { onSelectPeriod(period) },
                        label = { Text(period.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        // A. Profit & Loss Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Laporan Laba Rugi (${summary.period.label})",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    ProportionBar(
                        income = summary.periodIncome,
                        expense = summary.periodExpense,
                        incomeColor = MaterialTheme.colorScheme.secondary,
                        expenseColor = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )

                    Text(
                        text = "A. PENDAPATAN USAHA",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    if (summary.incomeByCategory.isEmpty()) {
                        Text(
                            text = "Belum ada pemasukan pada periode ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        summary.incomeByCategory.entries
                            .sortedByDescending { it.value }
                            .forEach { (cat, amt) ->
                                ReportLineRow(cat.label, FinanceCalculator.formatRupiah(amt))
                            }
                    }
                    if (summary.periodStaffFeeTotal > 0L) {
                        ReportLineRow(
                            "Total Bayar Pelanggan (Kotor)",
                            FinanceCalculator.formatRupiah(summary.periodGrossIncome)
                        )
                        ReportLineRow(
                            "Potongan Fee Karyawan",
                            "-${FinanceCalculator.formatRupiah(summary.periodStaffFeeTotal)}",
                            valueColor = MaterialTheme.colorScheme.error
                        )
                    }
                    ReportLineRow(
                        if (summary.periodStaffFeeTotal > 0L) "Total Pemasukan Bersih Salon" else "Total Pemasukan",
                        FinanceCalculator.formatRupiah(summary.periodIncome),
                        bold = true,
                        valueColor = MaterialTheme.colorScheme.secondary
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = "B. BEBAN OPERASIONAL",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (summary.expenseByCategory.isEmpty()) {
                        Text(
                            text = "Belum ada pengeluaran operasional pada periode ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        summary.expenseByCategory.entries
                            .sortedByDescending { it.value }
                            .forEach { (cat, amt) ->
                                ReportLineRow(cat.label, FinanceCalculator.formatRupiah(amt))
                            }
                    }
                    ReportLineRow(
                        "Total Beban Operasional",
                        FinanceCalculator.formatRupiah(summary.periodExpense),
                        bold = true,
                        valueColor = MaterialTheme.colorScheme.error
                    )

                    Surface(
                        color = if (summary.netProfit >= 0) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (summary.netProfit >= 0) "LABA BERSIH" else "RUGI BERSIH",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (summary.netProfit >= 0) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    }
                                )
                                Text(
                                    text = "Margin ${String.format(Locale.US, "%.1f%%", summary.marginPercent)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (summary.netProfit >= 0) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    }
                                )
                            }
                            Text(
                                text = FinanceCalculator.formatRupiah(summary.netProfit),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (summary.netProfit >= 0) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                        }
                    }
                    Text(
                        text = "Catatan: Setoran modal, penarikan prive, dan pembelian aset dicatat terpisah pada posisi keuangan agar perhitungan laba rugi tetap akurat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // B. Cash Drawer & Balance Snapshot
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Posisi Keuangan Kumulatif",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    ReportLineRow("Saldo Kas Tunai", FinanceCalculator.formatRupiah(summary.cashTunai))
                    ReportLineRow("Saldo QRIS", FinanceCalculator.formatRupiah(summary.cashQris))
                    ReportLineRow("Saldo Transfer / Rekening", FinanceCalculator.formatRupiah(summary.cashTransfer))
                    ReportLineRow(
                        "Total Kas (sebelum beli aset kas)",
                        FinanceCalculator.formatRupiah(summary.cashTunai + summary.cashQris + summary.cashTransfer)
                    )
                    if (summary.cashUsedForAssets > 0L) {
                        ReportLineRow(
                            "Aset dibeli dari Kas Salon",
                            "-${FinanceCalculator.formatRupiah(summary.cashUsedForAssets)}",
                            valueColor = MaterialTheme.colorScheme.error
                        )
                    }
                    ReportLineRow(
                        "Saldo Kas Bersih Saat Ini",
                        FinanceCalculator.formatRupiah(summary.cashBalance),
                        bold = true,
                        valueColor = MaterialTheme.colorScheme.primary
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    ReportLineRow("Total Harga Beli Aset", FinanceCalculator.formatRupiah(summary.totalAssetCost))
                    ReportLineRow("Akumulasi Penyusutan", "-${FinanceCalculator.formatRupiah(summary.totalDepreciation)}")
                    ReportLineRow(
                        "Nilai Buku Aset Sekarang",
                        FinanceCalculator.formatRupiah(summary.totalAssetBookValue),
                        bold = true
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    ReportLineRow("Modal Tunai Disetor", FinanceCalculator.formatRupiah(summary.totalCapitalCashIn))
                    ReportLineRow("Modal Berupa Aset", FinanceCalculator.formatRupiah(summary.totalCapitalAssetIn))
                    ReportLineRow(
                        "Total Penarikan Prive",
                        "-${FinanceCalculator.formatRupiah(summary.totalPrive)}",
                        valueColor = MaterialTheme.colorScheme.error
                    )
                    ReportLineRow(
                        "Modal Bersih Pemilik",
                        FinanceCalculator.formatRupiah(summary.netCapital),
                        bold = true
                    )
                }
            }
        }

        // C. Trend Chart (Income vs Expense)
        item {
            TrendBarChartCard(
                title = "Grafik Tren (${selectedPeriod.label})",
                subtitle = "Pemasukan vs Pengeluaran Operasional",
                points = trendPoints,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // D. Top Selling Services
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Layanan Terlaris (${selectedPeriod.label})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (topServices.isEmpty()) {
                        Text(
                            text = "Belum ada transaksi jasa pada periode ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        topServices.forEachIndexed { idx, stat ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surfaceContainerLow,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = if (idx == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${idx + 1}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (idx == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stat.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${stat.count}x dikerjakan",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = FinanceCalculator.formatRupiah(stat.totalRevenue),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // E. Peak Hours Chart
        item {
            PeakHoursChartCard(
                buckets = peakHours,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // F. Daily Cash Closing History
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Rounded.PointOfSale,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Tutup Kasir Harian",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Button(
                            onClick = onOpenCashClosing,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("report_open_closing_button")
                        ) {
                            Text("Tutup Kasir")
                        }
                    }
                    if (closings.isEmpty()) {
                        Text(
                            text = "Belum ada riwayat tutup kasir. Cocokkan uang fisik laci setiap selesai operasional.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val salonColors = LocalSalonColors.current
                        closings.take(5).forEach { cl ->
                            val isBalanced = cl.discrepancy == 0L
                            val badgeBg = if (isBalanced) salonColors.confirmedBg else salonColors.pendingBg
                            val badgeFg = if (isBalanced) salonColors.confirmedText else salonColors.pendingText
                            val badgeLabel = when {
                                cl.discrepancy == 0L -> "PAS"
                                cl.discrepancy > 0L -> "+${FinanceCalculator.formatCompactRupiah(cl.discrepancy)}"
                                else -> FinanceCalculator.formatCompactRupiah(cl.discrepancy)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surfaceContainerLow,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        shareReportText(
                                            context,
                                            DefaultSalonOps.buildClosingShareText(cl),
                                            "Tutup Kasir ${cl.dateIso}"
                                        )
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = FinanceCalculator.formatIsoDateLabel(cl.dateIso),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Fisik ${FinanceCalculator.formatRupiah(cl.countedCash)} · Ketuk bagikan WA",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(color = badgeBg, shape = RoundedCornerShape(50.dp)) {
                                    Text(
                                        text = badgeLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = badgeFg,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // G. Staff Commission, Attendance & Advance Payroll Recap
        if (payrollList.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Rounded.Badge,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Rekap Gaji Pokok & Fee Karyawan",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenPayroll,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("report_open_payroll_button")
                            ) {
                                Text("Kelola")
                            }
                        }
                        Text(
                            text = "Gaji pokok dan fee perawatan dipisahkan berdasarkan transaksi yang mengaktifkan Mode Fee bulan ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        payrollList.forEach { p ->
                            val scheme = SalaryScheme.fromRaw(p.staff.salaryScheme)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surfaceContainerLow,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${p.staff.name} (${p.staff.role} · ${scheme.label})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${p.presentDaysMonth} hari hadir",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                when (scheme) {
                                    SalaryScheme.BULANAN -> ReportLineRow(
                                        "Gaji Pokok Bulanan",
                                        FinanceCalculator.formatRupiah(p.baseSalaryEarned)
                                    )
                                    SalaryScheme.HARIAN -> ReportLineRow(
                                        "Upah Harian (${p.presentDaysMonth} hr × ${FinanceCalculator.formatCompactRupiah(p.staff.dailySalary)})",
                                        FinanceCalculator.formatRupiah(p.baseSalaryEarned)
                                    )
                                    SalaryScheme.PERSENAN -> ReportLineRow(
                                        "Gaji Pokok (Skema Persenan)",
                                        "Rp0"
                                    )
                                }
                                if (p.staff.receivesServiceFee) {
                                    ReportLineRow(
                                        "Fee Perawatan (${p.feeTxCount} transaksi)",
                                        FinanceCalculator.formatRupiah(p.serviceFeeTotal),
                                        valueColor = MaterialTheme.colorScheme.secondary
                                    )
                                } else {
                                    ReportLineRow(
                                        "Fee Perawatan",
                                        "Tanpa Fee (Gaji Pokok Saja)",
                                        valueColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                ReportLineRow(
                                    "Uang Makan Otomatis",
                                    FinanceCalculator.formatRupiah(p.calculatedMealAllowance)
                                )
                                if (p.unpaidAdvanceTotal > 0L) {
                                    ReportLineRow(
                                        "Potongan Kasbon",
                                        "-${FinanceCalculator.formatRupiah(p.unpaidAdvanceTotal)}",
                                        valueColor = MaterialTheme.colorScheme.error
                                    )
                                }
                                ReportLineRow(
                                    "Total Bersih (Pokok + Fee - Kasbon)",
                                    FinanceCalculator.formatRupiah(p.netSalaryPayable),
                                    bold = true,
                                    valueColor = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // H. Staff Contribution Breakdown
        if (summary.incomeByStaff.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Badge,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Kontribusi Pemasukan per Pegawai",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        summary.incomeByStaff.forEach { stf ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surfaceContainerLow,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = stf.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${stf.txCount} transaksi",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = FinanceCalculator.formatRupiah(stf.totalAmount),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportLineRow(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            else MaterialTheme.typography.bodyMedium,
            color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            else MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = valueColor
        )
    }
}

package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FinanceCalculator
import com.example.model.FinanceTransaction
import com.example.model.FinancialSummary
import com.example.model.PaymentMethod
import com.example.model.ReportPeriod
import com.example.model.TransactionCategory
import com.example.model.TransactionType
import com.example.model.TrendPoint
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.ProportionBar
import com.example.ui.components.TargetProgressCard
import com.example.ui.components.TrendBarChartCard
import com.example.ui.theme.DancingScriptFamily
import com.example.ui.theme.HeaderGoldDeep
import com.example.ui.theme.HeaderGoldLight
import com.example.ui.theme.HeaderGoldLine
import com.example.ui.theme.HeaderGoldMid
import com.example.ui.theme.HeaderNavyPillBg
import com.example.ui.theme.HeaderTextShadow
import com.example.ui.theme.KaushanScriptFamily
import com.example.ui.theme.LocalSalonColors
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SalonThemePreset
import java.util.Locale

@Composable
fun DashboardScreen(
    ownerName: String,
    summary: FinancialSummary,
    selectedPeriod: ReportPeriod,
    recentIncomes: List<FinanceTransaction>,
    dailyTarget: Long,
    monthlyTarget: Long,
    todayIncome: Long,
    monthIncome: Long,
    lowStockCount: Int,
    unpaidBillsDueCount: Int,
    trendPoints: List<TrendPoint>,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onQuickAddIncome: () -> Unit,
    onQuickAddExpense: () -> Unit,
    onQuickMealOrSalary: () -> Unit,
    onOpenCashClosing: () -> Unit,
    onEditTargets: () -> Unit,
    onOpenSuppliesAlert: () -> Unit,
    onOpenBillsAlert: () -> Unit,
    onOpenServices: () -> Unit,
    onOpenTransactions: () -> Unit,
    onOpenReport: () -> Unit,
    onOpenAssets: () -> Unit,
    onOpenPayroll: () -> Unit = {},
    onOpenAbout: () -> Unit = {},
    onViewIncomeReceipt: (FinanceTransaction) -> Unit,
    activeTheme: SalonThemePreset = SalonThemePreset.MAKARIZO,
    onOpenThemePicker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val firstName = ownerName.trim().substringBefore(" ").ifBlank { "Admin" }
    val salonColors = LocalSalonColors.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Signature Hardi Salon Hero Banner with Golden Silhouette, Script Typography & Theme Switcher
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(194.dp)
                        .clip(RoundedCornerShape(26.dp))
                ) {
                    val isNarrow = maxWidth < 360.dp
                    val contentStartPadding = (maxWidth * 0.24f).coerceIn(72.dp, 148.dp)
                    val titleSize = when {
                        maxWidth < 320.dp -> 29.sp
                        isNarrow -> 33.sp
                        else -> 38.sp
                    }
                    val taglineSize = if (isNarrow) 15.5.sp else 18.5.sp

                    Image(
                        painter = painterResource(id = R.drawable.img_hardi_header_bg_1797875700690),
                        contentDescription = "Header Hardi Salon",
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.CenterStart,
                        modifier = Modifier.matchParentSize()
                    )

                    // Subtle center-bottom scrim so script lettering stays razor-sharp
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        HeaderTextShadow.copy(alpha = 0.42f),
                                        Color.Transparent
                                    ),
                                    center = Offset(constraints.maxWidth * 0.56f, constraints.maxHeight * 0.56f),
                                    radius = constraints.maxWidth * 0.50f
                                )
                            )
                    )

                    // Top floating pills: Offline badge + Dynamic Theme Switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = HeaderNavyPillBg,
                            modifier = Modifier
                                .border(
                                    0.75.dp,
                                    Color.White.copy(alpha = 0.35f),
                                    RoundedCornerShape(50.dp)
                                )
                                .testTag("offline_private_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Data tersimpan offline privat di HP",
                                    tint = HeaderGoldLight,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Lokal Privat",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.2.sp
                                    ),
                                    color = Color.White
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenThemePicker,
                            shape = RoundedCornerShape(50.dp),
                            color = Color.White.copy(alpha = 0.96f),
                            shadowElevation = 5.dp,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dashboard_theme_picker_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(activeTheme.previewPrimary)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = "Ganti tema aplikasi",
                                    tint = activeTheme.previewDark,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = activeTheme.shortLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = activeTheme.previewDark
                                )
                            }
                        }
                    }

                    // Center-right Brand Wordmark, Golden Swoosh & Tagline
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(start = contentStartPadding, end = 14.dp, top = 34.dp, bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Top eyebrow: — BUKU KAS INTERNAL —
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(1.2.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color.Transparent, HeaderGoldLight)
                                        )
                                    )
                            )
                            Text(
                                text = "BUKU KAS INTERNAL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.6.sp,
                                    fontSize = 10.sp,
                                    shadow = Shadow(
                                        color = HeaderTextShadow,
                                        offset = Offset(0f, 2f),
                                        blurRadius = 6f
                                    )
                                ),
                                color = Color.White,
                                maxLines = 1
                            )
                            Box(
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(1.2.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(HeaderGoldLight, Color.Transparent)
                                        )
                                    )
                            )
                        }

                        // Script wordmark: "Hardi" (white) + "Salon" (golden-amber gradient)
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        color = Color.White,
                                        shadow = Shadow(
                                            color = HeaderTextShadow,
                                            offset = Offset(1f, 4f),
                                            blurRadius = 10f
                                        )
                                    )
                                ) {
                                    append("Hardi ")
                                }
                                withStyle(
                                    SpanStyle(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                HeaderGoldLight,
                                                HeaderGoldMid,
                                                HeaderGoldDeep
                                            )
                                        ),
                                        shadow = Shadow(
                                            color = HeaderTextShadow,
                                            offset = Offset(1f, 4f),
                                            blurRadius = 10f
                                        )
                                    )
                                ) {
                                    append("Salon")
                                }
                            },
                            style = TextStyle(
                                fontFamily = KaushanScriptFamily,
                                fontSize = titleSize,
                                lineHeight = titleSize * 1.12f,
                                letterSpacing = 0.2.sp
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip,
                            textAlign = TextAlign.Center
                        )

                        // Golden curved swoosh underline
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .height(10.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val swoosh = Path().apply {
                                moveTo(0f, h * 0.85f)
                                quadraticTo(w * 0.48f, -h * 0.15f, w, h * 0.35f)
                                quadraticTo(w * 0.48f, h * 0.25f, 0f, h * 0.85f)
                                close()
                            }
                            drawPath(
                                path = swoosh,
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        HeaderGoldDeep.copy(alpha = 0.2f),
                                        HeaderGoldLight,
                                        HeaderGoldMid,
                                        HeaderGoldDeep.copy(alpha = 0.15f)
                                    )
                                )
                            )
                        }

                        Spacer(Modifier.height(2.dp))

                        // Tagline: Cantik • Stylish • Profesional
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White)) { append("Cantik ") }
                                withStyle(SpanStyle(color = HeaderGoldMid, fontWeight = FontWeight.Bold)) { append("• ") }
                                withStyle(SpanStyle(color = Color.White)) { append("Stylish ") }
                                withStyle(SpanStyle(color = HeaderGoldMid, fontWeight = FontWeight.Bold)) { append("• ") }
                                withStyle(SpanStyle(color = Color.White)) { append("Profesional") }
                            },
                            style = TextStyle(
                                fontFamily = DancingScriptFamily,
                                fontStyle = FontStyle.Normal,
                                fontSize = taglineSize,
                                letterSpacing = 0.4.sp,
                                shadow = Shadow(
                                    color = HeaderTextShadow,
                                    offset = Offset(0f, 2f),
                                    blurRadius = 6f
                                )
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(4.dp))

                        // Subtle horizontal golden flare line
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth(0.72f)
                                .height(4.dp)
                        ) {
                            val cy = size.height / 2f
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        HeaderGoldLine,
                                        HeaderGoldLight,
                                        HeaderGoldLine,
                                        Color.Transparent
                                    )
                                ),
                                start = Offset(0f, cy),
                                end = Offset(size.width, cy),
                                strokeWidth = 2.4f,
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color.White.copy(alpha = 0.9f), HeaderGoldMid.copy(alpha = 0.2f), Color.Transparent),
                                    center = Offset(size.width / 2f, cy),
                                    radius = size.height * 2.2f
                                ),
                                radius = size.height * 2.2f,
                                center = Offset(size.width / 2f, cy)
                            )
                        }
                    }
                }
            }
        }

        // Period Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ReportPeriod.entries, key = { it.name }) { period ->
                    val selected = period == selectedPeriod
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectPeriod(period) },
                        label = { Text(period.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("period_chip_${period.name.lowercase()}")
                    )
                }
            }
        }

        // Low-Stock & Upcoming Bill Alert Banners
        if (lowStockCount > 0 || unpaidBillsDueCount > 0) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (lowStockCount > 0) {
                        Surface(
                            onClick = onOpenSuppliesAlert,
                            shape = RoundedCornerShape(14.dp),
                            color = salonColors.pendingBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("alert_low_stock_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = salonColors.pendingText,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "$lowStockCount bahan salon stok menipis / habis. Ketuk untuk cek stok.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = salonColors.pendingText,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = salonColors.pendingText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    if (unpaidBillsDueCount > 0) {
                        Surface(
                            onClick = onOpenBillsAlert,
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("alert_due_bills_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EventBusy,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "$unpaidBillsDueCount tagihan rutin mendekati/lewat jatuh tempo bulan ini.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Hero Laba Rugi & Saldo Kas Card (Luxury Theme Gradient + Decorative Canvas Orbs)
        item {
            Card(
                onClick = onOpenReport,
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("hero_pnl_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(salonColors.heroGradientStart, salonColors.heroGradientEnd)
                            )
                        )
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = salonColors.heroOrb.copy(alpha = 0.22f),
                            radius = size.minDimension * 0.62f,
                            center = Offset(size.width * 0.92f, size.height * 0.08f)
                        )
                        drawCircle(
                            color = salonColors.heroAccent.copy(alpha = 0.12f),
                            radius = size.minDimension * 0.48f,
                            center = Offset(size.width * 0.05f, size.height * 0.98f)
                        )
                    }

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (summary.netProfit >= 0) {
                                    "Laba Bersih · ${summary.period.label}"
                                } else {
                                    "Rugi Bersih · ${summary.period.label}"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = salonColors.heroAccent
                            )
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier.border(0.75.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50.dp))
                            ) {
                                Text(
                                    text = "Margin ${String.format(Locale.US, "%.1f%%", summary.marginPercent)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = salonColors.heroAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = FinanceCalculator.formatRupiah(summary.netProfit),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 31.sp,
                                letterSpacing = (-0.5).sp
                            ),
                            color = if (summary.netProfit >= 0) Color.White else salonColors.heroExpenseText
                        )

                        ProportionBar(
                            income = summary.periodIncome,
                            expense = summary.periodExpense,
                            incomeColor = salonColors.heroIncomeBar,
                            expenseColor = salonColors.heroExpenseBar,
                            trackColor = Color.White.copy(alpha = 0.16f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Pemasukan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = FinanceCalculator.formatRupiah(summary.periodIncome),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = salonColors.heroIncomeText
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Operasional",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = FinanceCalculator.formatRupiah(summary.periodExpense),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = salonColors.heroExpenseText
                                )
                            }
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.75.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = salonColors.heroAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Saldo Kas Real-Time",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                                Text(
                                    text = FinanceCalculator.formatRupiah(summary.cashBalance),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = salonColors.heroAccent
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily & Monthly Revenue Target Progress Card
        item {
            TargetProgressCard(
                todayIncome = todayIncome,
                monthIncome = monthIncome,
                dailyTarget = dailyTarget,
                monthlyTarget = monthlyTarget,
                onEditTarget = onEditTargets,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Quick Actions Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Rounded.ArrowDownward,
                    label = "Uang\nMasuk",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    tint = MaterialTheme.colorScheme.secondary,
                    onClick = onQuickAddIncome,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_add_income_button")
                )
                QuickActionTile(
                    icon = Icons.Rounded.ArrowUpward,
                    label = "Biaya\nSalon",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = onQuickAddExpense,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_add_expense_button")
                )
                QuickActionTile(
                    icon = Icons.Rounded.Restaurant,
                    label = "Makan/\nGaji",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    tint = MaterialTheme.colorScheme.tertiary,
                    onClick = onQuickMealOrSalary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_meal_salary_button")
                )
                QuickActionTile(
                    icon = Icons.Rounded.PointOfSale,
                    label = "Tutup\nKasir",
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = onOpenCashClosing,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_cash_closing_button")
                )
            }
        }

        // Services & Pricing Shortcut with Editorial Salon Hair Photo
        item {
            Surface(
                onClick = onOpenServices,
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                    .testTag("dashboard_open_services_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_service_hair),
                        contentDescription = "Layanan & perawatan rambut Hardi Salon",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Daftar Jasa, Tarif & Jam",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Potong pria/wanita/anak, warna, perawatan & tambah jasa baru",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Dedicated Employee Salary & Fee Shortcut
        item {
            Surface(
                onClick = onOpenPayroll,
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                    .testTag("dashboard_open_payroll_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = "Gaji dan Fee Karyawan",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Gaji & Fee Karyawan",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Pisah gaji pokok & fee perawatan · atur % fee default",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Assets & Capital Snapshot
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatCard(
                    icon = Icons.Rounded.Inventory2,
                    label = "Nilai Aset (Buku)",
                    value = FinanceCalculator.formatCompactRupiah(summary.totalAssetBookValue),
                    sub = "Harga beli ${FinanceCalculator.formatCompactRupiah(summary.totalAssetCost)}",
                    onClick = onOpenAssets,
                    modifier = Modifier.weight(1f)
                )
                MiniStatCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    label = "Modal Bersih",
                    value = FinanceCalculator.formatCompactRupiah(summary.netCapital),
                    sub = "Prive ${FinanceCalculator.formatCompactRupiah(summary.totalPrive)}",
                    onClick = onOpenAssets,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // About App & Developer Contact Button Card
        item {
            Surface(
                onClick = onOpenAbout,
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                    .testTag("dashboard_about_app_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Tentang Aplikasi",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tentang Aplikasi",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Dibuat oleh Cendra Gunawan · Info & Kontak",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Top Operating Expenses Breakdown
        if (summary.expenseByCategory.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Rincian Biaya (${summary.period.label})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val maxExp = summary.expenseByCategory.values.maxOrNull()?.coerceAtLeast(1L) ?: 1L
                        summary.expenseByCategory.entries
                            .sortedByDescending { it.value }
                            .take(4)
                            .forEach { (cat, amt) ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = cat.label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = FinanceCalculator.formatRupiah(amt),
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (amt.toFloat() / maxExp.toFloat()).coerceIn(0f, 1f) },
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50.dp))
                                    )
                                }
                            }
                    }
                }
            }
        }

        // 7-Day Income vs Expense Trend Chart
        item {
            TrendBarChartCard(
                title = "Tren 7 Hari Terakhir",
                subtitle = "Perbandingan pemasukan & biaya harian",
                points = trendPoints,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Recent Incoming Cash Feed (Instant Activity Report)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Aktivitas Uang Masuk Terbaru",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    onClick = onOpenTransactions,
                    color = Color.Transparent,
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = "Semua",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (recentIncomes.isEmpty()) {
            item {
                EmptyLedgerState(
                    icon = Icons.Rounded.ReceiptLong,
                    title = "Belum ada uang masuk",
                    description = "Setiap pemasukan yang dicatat langsung menghasilkan laporan nota yang siap dibagikan.",
                    actionLabel = "Catat Uang Masuk",
                    onAction = onQuickAddIncome
                )
            }
        } else {
            items(recentIncomes.take(5), key = { it.id.ifBlank { it.receiptCode } }) { tx ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onViewIncomeReceipt(tx) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tx.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${TransactionCategory.fromRaw(tx.category, TransactionType.MASUK).label} · ${PaymentMethod.fromRaw(tx.paymentMethod).label} · ${tx.timeText}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "+${FinanceCalculator.formatRupiah(tx.netSalonAmount)}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = if (tx.feeEnabled && tx.feeAmount > 0L) {
                                    "Fee ${tx.feePercent}% · Nota"
                                } else {
                                    "Lihat Nota"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        modifier = modifier.height(92.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label.replace("\n", " "),
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = MaterialTheme.typography.labelSmall.lineHeight
            )
        }
    }
}

@Composable
private fun MiniStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    sub: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

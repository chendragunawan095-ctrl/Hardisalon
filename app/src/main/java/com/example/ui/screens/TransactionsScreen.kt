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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DefaultSalonOps
import com.example.data.FinanceCalculator
import com.example.model.FinanceTransaction
import com.example.model.PaymentMethod
import com.example.model.TransactionCategory
import com.example.model.TransactionType
import com.example.model.UiState
import com.example.ui.components.EmptyLedgerState

@Composable
fun TransactionsScreen(
    transactionsState: UiState<List<FinanceTransaction>>,
    onEditTransaction: (FinanceTransaction) -> Unit,
    onViewReceipt: (FinanceTransaction) -> Unit,
    onAddFirstTransaction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var filterMode by remember { mutableIntStateOf(0) } // 0=Semua, 1=Masuk, 2=Keluar
    var query by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Buku Kas & Transaksi",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                if (transactionsState is UiState.Success && transactionsState.data.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            DefaultSalonOps.shareTransactionsCsv(context, transactionsState.data)
                        },
                        modifier = Modifier.testTag("export_tx_csv_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileDownload,
                            contentDescription = "Ekspor CSV / Excel",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cari potong, gaji, makan, listrik…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_search_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val options = listOf(0 to "Semua", 1 to "Uang Masuk", 2 to "Uang Keluar")
                options.forEach { (idx, label) ->
                    FilterChip(
                        selected = filterMode == idx,
                        onClick = { filterMode = idx },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = when (idx) {
                                1 -> MaterialTheme.colorScheme.secondary
                                2 -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onBackground
                            },
                            selectedLabelColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.testTag("tx_filter_$idx")
                    )
                }
            }
        }

        when (transactionsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is UiState.Error -> EmptyLedgerState(
                icon = Icons.Rounded.ReceiptLong,
                title = "Gagal memuat transaksi",
                description = transactionsState.message
            )
            is UiState.Success -> {
                val filtered = remember(transactionsState.data, filterMode, query) {
                    val q = query.trim().lowercase()
                    transactionsState.data.filter { tx ->
                        val type = TransactionType.fromRaw(tx.type)
                        val matchType = when (filterMode) {
                            1 -> type == TransactionType.MASUK
                            2 -> type == TransactionType.KELUAR
                            else -> true
                        }
                        val matchQuery = q.isEmpty() ||
                            tx.title.lowercase().contains(q) ||
                            tx.personName.lowercase().contains(q) ||
                            tx.notes.lowercase().contains(q) ||
                            TransactionCategory.fromRaw(tx.category, type).label.lowercase().contains(q)
                        matchType && matchQuery
                    }
                }

                if (filtered.isEmpty()) {
                    EmptyLedgerState(
                        icon = Icons.Rounded.ReceiptLong,
                        title = "Belum ada transaksi",
                        description = "Catat pemasukan atau pengeluaran operasional salon dengan tombol + Catat.",
                        actionLabel = "Catat Sekarang",
                        onAction = onAddFirstTransaction
                    )
                } else {
                    val grouped = remember(filtered) {
                        filtered.groupBy { it.dateIso }
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        grouped.forEach { (dateIso, dayItems) ->
                            val dayIn = dayItems.filter { TransactionType.fromRaw(it.type) == TransactionType.MASUK }.sumOf { it.netSalonAmount }
                            val dayOut = dayItems.filter { TransactionType.fromRaw(it.type) == TransactionType.KELUAR }.sumOf { it.amount }

                            item(key = "hdr_$dateIso") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp, bottom = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = FinanceCalculator.formatIsoDateLabel(dateIso),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "+${FinanceCalculator.formatCompactRupiah(dayIn)} · -${FinanceCalculator.formatCompactRupiah(dayOut)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            items(dayItems, key = { it.id.ifBlank { it.receiptCode } }) { tx ->
                                TransactionRowCard(
                                    tx = tx,
                                    onClick = { onEditTransaction(tx) },
                                    onReceiptClick = { onViewReceipt(tx) }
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
private fun TransactionRowCard(
    tx: FinanceTransaction,
    onClick: () -> Unit,
    onReceiptClick: () -> Unit
) {
    val type = TransactionType.fromRaw(tx.type)
    val isMasuk = type == TransactionType.MASUK
    val cat = TransactionCategory.fromRaw(tx.category, type)
    val method = PaymentMethod.fromRaw(tx.paymentMethod)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isMasuk) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isMasuk) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                    contentDescription = type.label,
                    tint = if (isMasuk) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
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
                val personSuffix = if (tx.personName.isNotBlank()) " · ${tx.personName}" else ""
                Text(
                    text = "${cat.label} · ${method.label}$personSuffix",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isMasuk && tx.feeEnabled && tx.feeAmount > 0L) {
                    Text(
                        text = "Kotor ${FinanceCalculator.formatRupiah(tx.amount)} · Fee ${tx.feePercent}% (-${FinanceCalculator.formatRupiah(tx.feeAmount)})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "${tx.timeText} · ${tx.receiptCode}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isMasuk) "+" else "-"}${FinanceCalculator.formatRupiah(if (isMasuk) tx.netSalonAmount else tx.amount)}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isMasuk) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                )
                if (isMasuk) {
                    Surface(
                        onClick = onReceiptClick,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = "Nota",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

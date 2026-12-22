package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DefaultSalonServices
import com.example.data.FinanceCalculator
import com.example.model.SalonService
import com.example.model.ServiceSegment
import com.example.model.TransactionCategory
import com.example.model.TransactionType
import com.example.model.UiState
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.shareReportText
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.theme.LocalSalonColors

@Composable
fun ServicesScreen(
    servicesState: UiState<List<SalonService>>,
    isSubmitting: Boolean,
    onRecordSingleService: (SalonService) -> Unit,
    onRecordPackageServices: (List<SalonService>) -> Unit,
    onSaveService: (
        serviceId: String?,
        name: String,
        segment: ServiceSegment,
        category: TransactionCategory,
        price: Long,
        durationMinutes: Long,
        availableHours: String,
        notes: String,
        active: Boolean,
        feeEligible: Boolean,
        defaultFeePercent: Long,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteService: (String) -> Unit,
    onLoadDefaultServices: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedSegment by remember { mutableStateOf<ServiceSegment?>(null) }
    var selectedCategory by remember { mutableStateOf<TransactionCategory?>(null) }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var editingService by remember { mutableStateOf<SalonService?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }

    val allServices = (servicesState as? UiState.Success)?.data.orEmpty()
    val activeServices = remember(allServices) { allServices.filter { it.active } }
    val selectedServices = remember(allServices, selectedIds) {
        allServices.filter { it.id in selectedIds && it.id.isNotBlank() }
    }

    val filtered = remember(allServices, searchQuery, selectedSegment, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        allServices.filter { svc ->
            val matchSeg = selectedSegment == null || ServiceSegment.fromRaw(svc.segment) == selectedSegment
            val matchCat = selectedCategory == null || TransactionCategory.fromRaw(svc.category) == selectedCategory
            val matchQ = q.isEmpty() ||
                svc.name.lowercase().contains(q) ||
                svc.notes.lowercase().contains(q) ||
                ServiceSegment.fromRaw(svc.segment).label.lowercase().contains(q)
            matchSeg && matchCat && matchQ
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 12.dp,
                bottom = if (selectedServices.isNotEmpty()) 176.dp else 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Katalog & Kasir Layanan",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Daftar Jasa",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                val text = DefaultSalonServices.buildPriceListShareText(allServices)
                                shareReportText(context, text, "Daftar Harga Hardi Salon")
                            },
                            modifier = Modifier.testTag("share_pricelist_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Bagikan daftar harga",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Button(
                            onClick = { showCreateSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("add_service_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Jasa Baru")
                        }
                    }
                }
            }

            // Summary Banner
            item {
                val menCount = activeServices.count { ServiceSegment.fromRaw(it.segment) == ServiceSegment.PRIA }
                val womenCount = activeServices.count { ServiceSegment.fromRaw(it.segment) == ServiceSegment.WANITA }
                val kidsCount = activeServices.count { ServiceSegment.fromRaw(it.segment) == ServiceSegment.ANAK }
                val generalCount = activeServices.count { ServiceSegment.fromRaw(it.segment) == ServiceSegment.UMUM }

                val salonColors = LocalSalonColors.current
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_service_spa),
                            contentDescription = "Perawatan salon",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            salonColors.heroGradientStart.copy(alpha = 0.90f),
                                            salonColors.heroGradientEnd.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${activeServices.size} Layanan Aktif",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Pilih 1 jasa untuk catat cepat atau centang beberapa untuk paket",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.84f)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCut,
                                        contentDescription = null,
                                        tint = salonColors.heroAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SegmentPillStat("Pria", menCount, Modifier.weight(1f))
                                SegmentPillStat("Wanita", womenCount, Modifier.weight(1f))
                                SegmentPillStat("Anak", kidsCount, Modifier.weight(1f))
                                SegmentPillStat("Umum", generalCount, Modifier.weight(1f))
                            }

                            if (allServices.isNotEmpty() && allServices.size < DefaultSalonServices.templates.size) {
                                Surface(
                                    onClick = onLoadDefaultServices,
                                    color = Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = salonColors.heroAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Lengkapi Jasa Standar Salon",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = salonColors.heroAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Search
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari potong pria, balayage, smoothing…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("services_search_input")
                )
            }

            // Segment filter chips
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedSegment == null,
                            onClick = { selectedSegment = null },
                            label = { Text("Semua Segmen") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                    items(ServiceSegment.entries, key = { it.name }) { seg ->
                        FilterChip(
                            selected = selectedSegment == seg,
                            onClick = { selectedSegment = if (selectedSegment == seg) null else seg },
                            label = { Text(seg.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("segment_chip_${seg.name.lowercase()}")
                        )
                    }
                }
            }

            // Category filter chips
            item {
                val incomeCats = TransactionCategory.forType(TransactionType.MASUK)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("Semua Kategori") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                            )
                        )
                    }
                    items(incomeCats, key = { it.name }) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                            )
                        )
                    }
                }
            }

            // Content State
            when (servicesState) {
                UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        EmptyLedgerState(
                            icon = Icons.Rounded.ContentCut,
                            title = "Gagal memuat katalog jasa",
                            description = servicesState.message
                        )
                    }
                }

                is UiState.Success -> {
                    if (allServices.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                EmptyLedgerState(
                                    icon = Icons.Rounded.ContentCut,
                                    title = "Belum ada daftar jasa",
                                    description = "Muat 20 template layanan salon (potong pria/wanita/anak, pewarnaan, smoothing, creambath, facial, kuku) lalu sesuaikan harga & jam sesuai Hardi Salon."
                                )
                                Button(
                                    onClick = onLoadDefaultServices,
                                    enabled = !isSubmitting,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("load_default_services_button")
                                ) {
                                    if (isSubmitting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Muat 20 Jasa Standar Hardi Salon")
                                    }
                                }
                                OutlinedButton(
                                    onClick = { showCreateSheet = true },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Tambah Jasa Secara Manual")
                                }
                            }
                        }
                    } else if (filtered.isEmpty()) {
                        item {
                            EmptyLedgerState(
                                icon = Icons.Rounded.Search,
                                title = "Jasa tidak ditemukan",
                                description = "Ubah kata kunci pencarian atau filter segmen/kategori.",
                                actionLabel = "Tambah Jasa Baru",
                                onAction = { showCreateSheet = true }
                            )
                        }
                    } else {
                        items(filtered, key = { it.id.ifBlank { it.name } }) { svc ->
                            val isChecked = svc.id in selectedIds
                            ServiceCatalogCard(
                                service = svc,
                                isSelected = isChecked,
                                onToggleSelect = {
                                    if (svc.id.isNotBlank() && svc.active) {
                                        selectedIds = if (isChecked) {
                                            selectedIds - svc.id
                                        } else {
                                            selectedIds + svc.id
                                        }
                                    }
                                },
                                onRecord = { onRecordSingleService(svc) },
                                onEdit = { editingService = svc },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Sticky Multi-Service Cashier Bar
        AnimatedVisibility(
            visible = selectedServices.isNotEmpty(),
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
        ) {
            val totalPrice = selectedServices.sumOf { it.price }
            val totalMinutes = selectedServices.sumOf { it.durationMinutes }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.inverseSurface,
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("package_cashier_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { selectedIds = emptySet() },
                        modifier = Modifier.testTag("clear_package_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Batalkan pilihan paket",
                            tint = MaterialTheme.colorScheme.inverseOnSurface
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedServices.size} Jasa · ±${DefaultSalonServices.formatDuration(totalMinutes)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.8f)
                        )
                        Text(
                            text = FinanceCalculator.formatRupiah(totalPrice),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.inverseOnSurface
                        )
                    }
                    Button(
                        onClick = {
                            onRecordPackageServices(selectedServices)
                            selectedIds = emptySet()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("record_package_button")
                    ) {
                        Icon(Icons.Rounded.PointOfSale, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Catat Paket")
                    }
                }
            }
        }
    }

    if (showCreateSheet || editingService != null) {
        ServiceFormSheet(
            existing = editingService,
            isSubmitting = isSubmitting,
            onSave = { id, name, seg, cat, price, dur, hours, notes, active, feeEligible, defaultFeePct ->
                onSaveService(id, name, seg, cat, price, dur, hours, notes, active, feeEligible, defaultFeePct) {
                    showCreateSheet = false
                    editingService = null
                }
            },
            onDelete = { id ->
                onDeleteService(id)
                editingService = null
                selectedIds = selectedIds - id
            },
            onDismiss = {
                showCreateSheet = false
                editingService = null
            }
        )
    }
}

@Composable
private fun SegmentPillStat(label: String, count: Int, modifier: Modifier = Modifier) {
    val salonColors = LocalSalonColors.current
    Surface(
        color = Color.White.copy(alpha = 0.14f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = salonColors.heroAccent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.86f)
            )
        }
    }
}

@Composable
private fun ServiceCatalogCard(
    service: SalonService,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    onRecord: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val seg = ServiceSegment.fromRaw(service.segment)
    val cat = TransactionCategory.fromRaw(service.category, TransactionType.MASUK)
    val durationLabel = DefaultSalonServices.formatDuration(service.durationMinutes)
    val hoursLabel = service.availableHours.ifBlank { "09:00-21:00" }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = service.active, onClick = onToggleSelect)
    ) {
        Column(
            modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { if (service.active) onToggleSelect() },
                    enabled = service.active,
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.size(48.dp)
                )
                Column(modifier = Modifier.weight(1f).padding(top = 6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = seg.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            color = if (service.feeEligible) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = when {
                                    service.feeEligible && service.defaultFeePercent > 0L ->
                                        "Fee ${service.defaultFeePercent}%"
                                    service.feeEligible -> "Ada Fee"
                                    else -> "Tanpa Fee"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (service.feeEligible) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        if (!service.active) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(50.dp)
                            ) {
                                Text(
                                    text = "Nonaktif",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = service.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (service.active) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    if (service.notes.isNotBlank()) {
                        Text(
                            text = service.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "±$durationLabel · $hoursLabel WIB",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = FinanceCalculator.formatRupiah(service.price),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit ${service.name}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Button(
                        onClick = onRecord,
                        enabled = service.active,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Catat Masuk")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ServiceFormSheet(
    existing: SalonService?,
    isSubmitting: Boolean,
    onSave: (
        serviceId: String?,
        name: String,
        segment: ServiceSegment,
        category: TransactionCategory,
        price: Long,
        durationMinutes: Long,
        availableHours: String,
        notes: String,
        active: Boolean,
        feeEligible: Boolean,
        defaultFeePercent: Long
    ) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var segment by remember {
        mutableStateOf(if (existing != null) ServiceSegment.fromRaw(existing.segment) else ServiceSegment.UMUM)
    }
    var category by remember {
        mutableStateOf(
            if (existing != null) {
                TransactionCategory.fromRaw(existing.category, TransactionType.MASUK)
            } else {
                TransactionCategory.JASA_RAMBUT
            }
        )
    }
    var priceText by remember { mutableStateOf(existing?.price?.toString().orEmpty()) }
    var durationText by remember { mutableStateOf((existing?.durationMinutes ?: 45L).toString()) }
    var availableHours by remember { mutableStateOf(existing?.availableHours?.ifBlank { "09:00-21:00" } ?: "09:00-21:00") }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }
    var active by remember { mutableStateOf(existing?.active ?: true) }
    var feeEligible by remember { mutableStateOf(existing?.feeEligible ?: false) }
    var feePercentText by remember {
        mutableStateOf(existing?.defaultFeePercent?.takeIf { it > 0L }?.toString().orEmpty())
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existing == null) "Tambah Jasa Baru" else "Edit Jasa & Tarif",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (existing != null) {
                    IconButton(
                        onClick = { onDelete(existing.id) },
                        modifier = Modifier.testTag("delete_service_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus jasa",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(100) },
                label = { Text("Nama Jasa") },
                placeholder = { Text("Misal: Potong Rambut Anak / Hair Spa") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("service_name_input")
            )

            Text("Segmen Pelanggan", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ServiceSegment.entries.forEach { seg ->
                    FilterChip(
                        selected = segment == seg,
                        onClick = { segment = seg },
                        label = { Text(seg.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Text("Kategori Pemasukan", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TransactionCategory.forType(TransactionType.MASUK).forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                        )
                    )
                }
            }

            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it.filter { ch -> ch.isDigit() }.take(9) },
                label = { Text("Harga Standar (Rp)") },
                prefix = { Text("Rp ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("service_price_input")
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(35_000L to "35rb", 50_000L to "50rb", 75_000L to "75rb", 120_000L to "120rb", 250_000L to "250rb", 400_000L to "400rb")
                    .forEach { (amt, lbl) ->
                        FilterChip(
                            selected = priceText == amt.toString(),
                            onClick = { priceText = amt.toString() },
                            label = { Text(lbl) }
                        )
                    }
            }

            Text("Durasi Pengerjaan (Menit)", style = MaterialTheme.typography.labelLarge)
            OutlinedTextField(
                value = durationText,
                onValueChange = { durationText = it.filter { ch -> ch.isDigit() }.take(3) },
                label = { Text("Estimasi durasi (5–600 menit)") },
                suffix = { Text("menit") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("service_duration_input")
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(20L, 30L, 45L, 60L, 90L, 120L, 150L, 180L).forEach { mins ->
                    FilterChip(
                        selected = durationText == mins.toString(),
                        onClick = { durationText = mins.toString() },
                        label = { Text(DefaultSalonServices.formatDuration(mins)) }
                    )
                }
            }

            OutlinedTextField(
                value = availableHours,
                onValueChange = { availableHours = it.take(60) },
                label = { Text("Jam Layanan Tersedia") },
                placeholder = { Text("09:00-21:00") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("09:00-21:00", "09:00-18:00", "10:00-20:00", "Khusus Janji Temu").forEach { hr ->
                    FilterChip(
                        selected = availableHours == hr,
                        onClick = { availableHours = hr },
                        label = { Text(hr) }
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(300) },
                label = { Text("Deskripsi / Catatan (opsional)") },
                placeholder = { Text("Misal: Termasuk cuci, vitamin, atau blow kering") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (feeEligible) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (feeEligible) MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Jasa Ini Ada Fee Karyawan?",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (feeEligible) {
                                    "Aktif: Otomatis menyalakan Mode Fee saat dipilih"
                                } else {
                                    "Mati: Tidak otomatis kena fee (100% masuk kas salon)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = feeEligible,
                            onCheckedChange = { feeEligible = it },
                            modifier = Modifier.testTag("service_fee_eligible_switch")
                        )
                    }
                    if (feeEligible) {
                        OutlinedTextField(
                            value = feePercentText,
                            onValueChange = { feePercentText = it.filter(Char::isDigit).take(3) },
                            label = { Text("Fee Khusus Jasa (%) · opsional") },
                            placeholder = { Text("Kosongkan untuk ikut fee karyawan/default") },
                            suffix = { Text("%") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("service_fee_percent_input")
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(10L, 15L, 20L, 25L, 30L).forEach { pct ->
                                FilterChip(
                                    selected = feePercentText.toLongOrNull() == pct,
                                    onClick = { feePercentText = pct.toString() },
                                    label = { Text("$pct%") }
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Status Layanan Aktif",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Matikan jika layanan sedang kosong/sementara tutup",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = active, onCheckedChange = { active = it })
            }

            errorMsg?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text("Batal")
                }
                Button(
                    onClick = {
                        val parsedPrice = priceText.toLongOrNull() ?: 0L
                        val parsedDur = durationText.toLongOrNull() ?: 0L
                        when {
                            name.trim().isEmpty() -> errorMsg = "Nama jasa wajib diisi."
                            priceText.isBlank() || parsedPrice < 0L -> errorMsg = "Masukkan harga standar."
                            parsedDur !in 5L..600L -> errorMsg = "Durasi harus antara 5 sampai 600 menit."
                            else -> {
                                errorMsg = null
                                val parsedFeePct = if (feeEligible) {
                                    (feePercentText.toLongOrNull() ?: 0L).coerceIn(0L, 100L)
                                } else 0L
                                onSave(
                                    existing?.id,
                                    name.trim(),
                                    segment,
                                    category,
                                    parsedPrice,
                                    parsedDur,
                                    availableHours.trim(),
                                    notes.trim(),
                                    active,
                                    feeEligible,
                                    parsedFeePct
                                )
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(2f)
                        .height(52.dp)
                        .testTag("save_service_button")
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(if (existing == null) "Simpan Jasa" else "Perbarui Jasa")
                    }
                }
            }
        }
    }
}

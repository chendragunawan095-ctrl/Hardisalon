package com.example.data

import com.example.model.SalonService
import com.example.model.ServiceSegment
import com.example.model.TransactionCategory

data class ServiceTemplate(
    val name: String,
    val segment: ServiceSegment,
    val category: TransactionCategory,
    val price: Long,
    val durationMinutes: Long,
    val availableHours: String = "09:00-21:00",
    val notes: String = ""
)

object DefaultSalonServices {

    val templates: List<ServiceTemplate> = listOf(
        // --- Potong Rambut (Pria, Wanita, Anak) ---
        ServiceTemplate(
            name = "Potong Rambut Pria",
            segment = ServiceSegment.PRIA,
            category = TransactionCategory.JASA_RAMBUT,
            price = 45_000L,
            durationMinutes = 30L,
            notes = "Potong rapi sesuai request & rapikan sisi"
        ),
        ServiceTemplate(
            name = "Potong, Cuci & Styling Pria",
            segment = ServiceSegment.PRIA,
            category = TransactionCategory.JASA_RAMBUT,
            price = 65_000L,
            durationMinutes = 45L,
            notes = "Termasuk cuci, pijat kepala ringan & pomade"
        ),
        ServiceTemplate(
            name = "Cukur Jenggot & Kumis",
            segment = ServiceSegment.PRIA,
            category = TransactionCategory.JASA_RAMBUT,
            price = 25_000L,
            durationMinutes = 20L,
            notes = "Handuk hangat & perapihan garis jenggot"
        ),
        ServiceTemplate(
            name = "Potong Rambut Wanita",
            segment = ServiceSegment.WANITA,
            category = TransactionCategory.JASA_RAMBUT,
            price = 75_000L,
            durationMinutes = 45L,
            notes = "Potong layer, bob, atau rapikan ujung"
        ),
        ServiceTemplate(
            name = "Potong, Cuci & Blow Wanita",
            segment = ServiceSegment.WANITA,
            category = TransactionCategory.JASA_RAMBUT,
            price = 110_000L,
            durationMinutes = 60L,
            notes = "Lengkap dengan cuci & blow kering rapi"
        ),
        ServiceTemplate(
            name = "Potong Rambut Anak",
            segment = ServiceSegment.ANAK,
            category = TransactionCategory.JASA_RAMBUT,
            price = 35_000L,
            durationMinutes = 25L,
            notes = "Ramah anak laki-laki & perempuan"
        ),
        ServiceTemplate(
            name = "Blow & Catok Styling",
            segment = ServiceSegment.WANITA,
            category = TransactionCategory.JASA_RAMBUT,
            price = 80_000L,
            durationMinutes = 45L,
            notes = "Blow natural, curly, atau catok lurus"
        ),

        // --- Pewarnaan Rambut (Pria & Wanita) ---
        ServiceTemplate(
            name = "Pewarnaan Rambut Pria",
            segment = ServiceSegment.PRIA,
            category = TransactionCategory.PEWARNAAN,
            price = 150_000L,
            durationMinutes = 60L,
            notes = "Warna solid pria, sudah termasuk cuci"
        ),
        ServiceTemplate(
            name = "Tutup Uban / Root Touch-Up",
            segment = ServiceSegment.UMUM,
            category = TransactionCategory.PEWARNAAN,
            price = 135_000L,
            durationMinutes = 75L,
            notes = "Fokus pangkal rambut & uban natural"
        ),
        ServiceTemplate(
            name = "Full Color Wanita",
            segment = ServiceSegment.WANITA,
            category = TransactionCategory.PEWARNAAN,
            price = 280_000L,
            durationMinutes = 120L,
            availableHours = "09:00-19:00",
            notes = "Harga menyesuaikan panjang & tebal rambut"
        ),
        ServiceTemplate(
            name = "Highlight / Balayage",
            segment = ServiceSegment.WANITA,
            category = TransactionCategory.PEWARNAAN,
            price = 450_000L,
            durationMinutes = 180L,
            availableHours = "09:00-18:00",
            notes = "Termasuk toning warna & vitamin rambut"
        ),
        ServiceTemplate(
            name = "Bleaching & Toning",
            segment = ServiceSegment.UMUM,
            category = TransactionCategory.PEWARNAAN,
            price = 320_000L,
            durationMinutes = 150L,
            availableHours = "09:00-18:00",
            notes = "Perataan warna terang sebelum pewarnaan"
        ),

        // --- Perawatan Rambut & Spa ---
        ServiceTemplate(
            name = "Creambath Tradisional",
            segment = ServiceSegment.UMUM,
            category = TransactionCategory.PERAWATAN_SPA,
            price = 90_000L,
            durationMinutes = 60L,
            notes = "Cuci, steam, dan pijat bahu/kepala"
        ),
        ServiceTemplate(
            name = "Hair Spa / Hair Mask",
            segment = ServiceSegment.UMUM,
            category = TransactionCategory.PERAWATAN_SPA,
            price = 120_000L,
            durationMinutes = 75L,
            notes = "Nutrisi intensif rambut kering & diwarnai"
        ),
        ServiceTemplate(
            name = "Detox Kulit Kepala",
            segment = ServiceSegment.UMUM,
            category = TransactionCategory.PERAWATAN_SPA,
            price = 135_000L,
            durationMinutes = 60L,
            notes = "Perawatan ketombe, minyak & rontok"
        ),
        ServiceTemplate(
            name = "Smoothing / Rebonding",
            segment = ServiceSegment.WANITA,
            category = TransactionCategory.PERAWATAN_SPA,
            price = 380_000L,
            durationMinutes = 180L,
            availableHours = "09:00-18:00",
            notes = "Hasil lurus halus & lembut tahan lama"
        ),
        ServiceTemplate(
            name = "Keratin Treatment",
            segment = ServiceSegment.WANITA,
            category = TransactionCategory.PERAWATAN_SPA,
            price = 420_000L,
            durationMinutes = 150L,
            availableHours = "09:00-18:00",
            notes = "Mengurangi rambut mengembang & rusak"
        ),
        ServiceTemplate(
            name = "Cuci & Pijat Relaksasi",
            segment = ServiceSegment.UMUM,
            category = TransactionCategory.PERAWATAN_SPA,
            price = 45_000L,
            durationMinutes = 30L,
            notes = "Cuci bersih segar & pijat kepala singkat"
        ),

        // --- Kecantikan, Wajah & Kuku ---
        ServiceTemplate(
            name = "Facial Wajah Dasar",
            segment = ServiceSegment.UMUM,
            category = TransactionCategory.KUKU_KECANTIKAN,
            price = 115_000L,
            durationMinutes = 60L,
            availableHours = "09:00-20:00",
            notes = "Cleansing, eksfoliasi ringan, masker"
        ),
        ServiceTemplate(
            name = "Manicure & Pedicure",
            segment = ServiceSegment.WANITA,
            category = TransactionCategory.KUKU_KECANTIKAN,
            price = 110_000L,
            durationMinutes = 60L,
            availableHours = "09:00-20:00",
            notes = "Perapihan kutikula, scrubbing & vitamin kuku"
        )
    )

    fun formatDuration(minutes: Long): String {
        val m = minutes.coerceAtLeast(0L)
        val hrs = m / 60L
        val rem = m % 60L
        return when {
            hrs > 0L && rem > 0L -> "${hrs} jam ${rem} mnt"
            hrs > 0L -> "${hrs} jam"
            else -> "${rem} mnt"
        }
    }

    fun calculateEndTime(startTime: String, durationMinutes: Long): String? {
        val parts = startTime.split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        val total = (h * 60 + m + durationMinutes.toInt().coerceAtLeast(0)) % (24 * 60)
        return String.format(java.util.Locale.US, "%02d:%02d", total / 60, total % 60)
    }

    fun buildPriceListShareText(services: List<SalonService>): String {
        val active = services.filter { it.active }
        if (active.isEmpty()) return "*DAFTAR HARGA — HARDI SALON*\n(Belum ada layanan aktif)"
        val sb = StringBuilder()
        sb.appendLine("*DAFTAR JASA & HARGA — HARDI SALON*")
        sb.appendLine("Jam Operasional: 09:00–21:00 WIB")
        sb.appendLine("════════════════════════")
        val grouped = active.groupBy { TransactionCategory.fromRaw(it.category) }
        TransactionCategory.forType(com.example.model.TransactionType.MASUK).forEach { cat ->
            val items = grouped[cat].orEmpty()
            if (items.isNotEmpty()) {
                sb.appendLine()
                sb.appendLine("*${cat.label.uppercase(java.util.Locale.ROOT)}*")
                items.sortedBy { it.price }.forEach { svc ->
                    val seg = ServiceSegment.fromRaw(svc.segment).label
                    val dur = formatDuration(svc.durationMinutes)
                    sb.appendLine("• ${svc.name} ($seg)")
                    sb.appendLine("  ${FinanceCalculator.formatRupiah(svc.price)} · ±$dur · ${svc.availableHours.ifBlank { "09:00-21:00" }}")
                }
            }
        }
        sb.appendLine()
        sb.append("_Harga dapat menyesuaikan panjang & kondisi rambut._")
        return sb.toString().trim()
    }
}

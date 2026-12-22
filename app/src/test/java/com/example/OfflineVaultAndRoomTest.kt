package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.DefaultSalonOps
import com.example.data.FeePreferences
import com.example.data.FinanceCalculator
import com.example.data.PhotoVaultFolder
import com.example.data.PrivatePhotoStorage
import com.example.data.local.AssetEntity
import com.example.data.local.CapitalEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.HardiSalonDatabase
import com.example.data.local.ServiceEntity
import com.example.data.local.StaffEntity
import com.example.data.local.SupplyEntity
import com.example.model.AdvanceStatus
import com.example.model.AttendanceRecord
import com.example.model.AttendanceStatus
import com.example.model.FinanceTransaction
import com.example.model.PaymentMethod
import com.example.model.ReportPeriod
import com.example.model.SalaryScheme
import com.example.model.StaffAdvance
import com.example.model.StaffMember
import com.example.model.TransactionCategory
import com.example.model.TransactionType
import com.example.ui.components.AppDeveloperInfo
import com.example.ui.theme.SalonThemePreset
import com.example.ui.theme.ThemeAppearanceMode
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.buildColorScheme
import com.example.ui.theme.buildExtendedColors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OfflineVaultAndRoomTest {

    private lateinit var context: Context
    private lateinit var db: HardiSalonDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, HardiSalonDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun watermarkSavesPrivatelyAndDeletesTempFile() = runBlocking {
        val tempFile = File(context.cacheDir, "tmp_test_cam.jpg")
        val sample = Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888)
        sample.eraseColor(Color.rgb(120, 90, 70))
        FileOutputStream(tempFile).use { sample.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        sample.recycle()

        val result = PrivatePhotoStorage.saveWatermarkedFromTempFile(
            context = context,
            tempFile = tempFile,
            folder = PhotoVaultFolder.SUPPLIES,
            itemLabel = "Obat Rebonding Step 1"
        )

        assertTrue("Expected save success: ${result.exceptionOrNull()}", result.isSuccess)
        val savedPath = result.getOrThrow()
        val savedFile = File(savedPath)

        // Saved inside app-internal filesDir/private_vault, NOT external storage
        assertTrue(savedFile.exists())
        assertTrue(savedFile.absolutePath.startsWith(File(context.filesDir, "private_vault").absolutePath))
        assertTrue(File(context.filesDir, "private_vault/.nomedia").exists())
        // Temporary raw camera capture removed
        assertFalse(tempFile.exists())

        // Loaded bitmap keeps valid dimensions
        val loaded = PrivatePhotoStorage.loadBitmap(savedPath, maxEdgePx = 800)
        assertNotNull(loaded)
        assertEquals(640, loaded!!.width)
        assertEquals(480, loaded.height)
        loaded.recycle()

        // Safe delete removes vault photo
        PrivatePhotoStorage.deletePhotoSafe(context, savedPath)
        assertFalse(savedFile.exists())
    }

    @Test
    fun roomPersistsCustomersAssetsCapitalsAndSuppliesWithPhotoPaths() = runBlocking {
        db.customerDao().upsert(
            CustomerEntity("c1", "Bu Rina", "08123", "Ash Brown 7.1", "Sensitif", "2026-12-21", 3L, "/vault/c1.jpg")
        )
        db.assetDao().upsert(
            AssetEntity("a1", "Kursi Hidrolik", "FURNITUR", "2026-01-10", 2_500_000L, 2L, 36L, "BAIK", "MODAL_AWAL", "", "/vault/a1.jpg")
        )
        db.capitalDao().upsert(
            CapitalEntity("cap1", "MODAL_AWAL", "Modal Produk Rebonding", 1_500_000L, "ASET", "2026-01-05", "", "/vault/cap1.jpg")
        )
        db.supplyDao().upsert(
            SupplyEntity("s1", "Obat Rebonding", "PERAWATAN", "set", 4L, 2L, 160_000L, "", "/vault/s1.jpg")
        )

        assertEquals("/vault/c1.jpg", db.customerDao().observeAll().first().single().photoPath)
        assertEquals("/vault/a1.jpg", db.assetDao().observeAll().first().single().photoPath)
        assertEquals("/vault/cap1.jpg", db.capitalDao().observeAll().first().single().photoPath)
        assertEquals("/vault/s1.jpg", db.supplyDao().observeAll().first().single().photoPath)
    }

    @Test
    fun computeStaffPayrollSupportsBulananHarianAndPersenan() = runBlocking {
        val month = "2026-12"
        val bulanan = StaffMember(
            id = "s_bulanan",
            name = "Budi",
            role = "Kasir",
            monthlySalary = 2_000_000L,
            dailyMealAllowance = 20_000L,
            commissionPercent = 10L,
            salaryScheme = SalaryScheme.BULANAN.name,
            dailySalary = 0L
        )
        val harian = StaffMember(
            id = "s_harian",
            name = "Andi",
            role = "Asisten",
            monthlySalary = 0L,
            dailyMealAllowance = 15_000L,
            commissionPercent = 5L,
            salaryScheme = SalaryScheme.HARIAN.name,
            dailySalary = 100_000L
        )
        val persenan = StaffMember(
            id = "s_persen",
            name = "Sari",
            role = "Stylist",
            monthlySalary = 0L,
            dailyMealAllowance = 25_000L,
            commissionPercent = 30L,
            salaryScheme = SalaryScheme.PERSENAN.name,
            dailySalary = 0L
        )

        val txs = listOf(
            FinanceTransaction(
                id = "t1",
                type = TransactionType.MASUK.name,
                amount = 500_000L,
                dateIso = "2026-12-05",
                personName = "Budi",
                feeEnabled = true,
                feePercent = 10L,
                feeAmount = 50_000L
            ),
            FinanceTransaction(
                id = "t1_off",
                type = TransactionType.MASUK.name,
                amount = 100_000L,
                dateIso = "2026-12-05",
                personName = "Budi",
                feeEnabled = false,
                feePercent = 0L,
                feeAmount = 0L
            ),
            FinanceTransaction(
                id = "t2",
                type = TransactionType.MASUK.name,
                amount = 400_000L,
                dateIso = "2026-12-06",
                personName = "Andi",
                feeEnabled = true,
                feePercent = 5L,
                feeAmount = 20_000L
            ),
            FinanceTransaction(
                id = "t3",
                type = TransactionType.MASUK.name,
                amount = 1_000_000L,
                dateIso = "2026-12-07",
                personName = "Sari",
                feeEnabled = true,
                feePercent = 30L,
                feeAmount = 300_000L
            )
        )
        val attendance = listOf(
            AttendanceRecord(id = "a1", staffId = "s_harian", staffName = "Andi", dateIso = "2026-12-01", status = AttendanceStatus.HADIR.name),
            AttendanceRecord(id = "a2", staffId = "s_harian", staffName = "Andi", dateIso = "2026-12-02", status = AttendanceStatus.HADIR.name),
            AttendanceRecord(id = "a3", staffId = "s_harian", staffName = "Andi", dateIso = "2026-12-03", status = AttendanceStatus.IZIN.name),
            AttendanceRecord(id = "a4", staffId = "s_persen", staffName = "Sari", dateIso = "2026-12-01", status = AttendanceStatus.HADIR.name)
        )
        val advances = listOf(
            StaffAdvance(id = "adv1", staffId = "s_persen", staffName = "Sari", amount = 50_000L, dateIso = "2026-12-10", status = AdvanceStatus.BELUM_LUNAS.name)
        )

        val summaries = DefaultSalonOps.computeStaffPayroll(
            staffList = listOf(bulanan, harian, persenan),
            transactions = txs,
            advances = advances,
            attendance = attendance,
            monthIso = month
        ).associateBy { it.staff.id }

        // Bulanan: 2.000.000 base + ONLY feeEnabled tx (50.000); t1_off contributes Rp0
        assertEquals(2_000_000L, summaries["s_bulanan"]!!.baseSalaryEarned)
        assertEquals(50_000L, summaries["s_bulanan"]!!.serviceFeeTotal)
        assertEquals(1, summaries["s_bulanan"]!!.feeTxCount)
        assertEquals(2_000_000L, summaries["s_bulanan"]!!.netBaseSalaryPayable)
        assertEquals(2_050_000L, summaries["s_bulanan"]!!.netSalaryPayable)

        // Harian: 2 HADIR * 100.000 (200.000) base + 5% fee (20.000) = 220.000
        assertEquals(2, summaries["s_harian"]!!.presentDaysMonth)
        assertEquals(200_000L, summaries["s_harian"]!!.baseSalaryEarned)
        assertEquals(20_000L, summaries["s_harian"]!!.serviceFeeTotal)
        assertEquals(200_000L, summaries["s_harian"]!!.netBaseSalaryPayable)
        assertEquals(220_000L, summaries["s_harian"]!!.netSalaryPayable)
        assertEquals(30_000L, summaries["s_harian"]!!.calculatedMealAllowance)

        // Persenan: 0 base + 30% fee (300.000) - 50.000 kasbon = 250.000
        assertEquals(0L, summaries["s_persen"]!!.baseSalaryEarned)
        assertEquals(300_000L, summaries["s_persen"]!!.serviceFeeTotal)
        assertEquals(50_000L, summaries["s_persen"]!!.unpaidAdvanceTotal)
        assertEquals(250_000L, summaries["s_persen"]!!.netSalaryPayable)

        // Verify Room persistence of new StaffEntity fields
        db.staffDao().upsert(
            StaffEntity("s_persen", "Sari", "Stylist", 0L, 25_000L, 30L, SalaryScheme.PERSENAN.name, 0L)
        )
        db.staffDao().upsert(
            StaffEntity("s_harian", "Andi", "Asisten", 0L, 15_000L, 5L, SalaryScheme.HARIAN.name, 100_000L)
        )
        val persisted = db.staffDao().observeAll().first().associateBy { it.id }
        assertEquals(SalaryScheme.PERSENAN.name, persisted["s_persen"]!!.salaryScheme)
        assertEquals(30L, persisted["s_persen"]!!.commissionPercent)
        assertEquals(SalaryScheme.HARIAN.name, persisted["s_harian"]!!.salaryScheme)
        assertEquals(100_000L, persisted["s_harian"]!!.dailySalary)
    }

    @Test
    fun staffProfileWithBirthInfoAgeAndPhotoPersists() = runBlocking {
        assertEquals(27, FinanceCalculator.computeAgeYears("1999-05-14", today = "2026-12-21"))
        assertEquals(26, FinanceCalculator.computeAgeYears("1999-12-25", today = "2026-12-21"))
        assertEquals(24, FinanceCalculator.resolveStaffAge("", manualAge = 24, today = "2026-12-21"))
        assertEquals("karyawan", PhotoVaultFolder.STAFF.dirName)

        db.staffDao().upsert(
            StaffEntity(
                id = "st_full_1",
                name = "Rina Lestari",
                role = "Senior Stylist",
                monthlySalary = 2_500_000L,
                dailyMealAllowance = 25_000L,
                commissionPercent = 15L,
                salaryScheme = SalaryScheme.BULANAN.name,
                dailySalary = 0L,
                age = 27,
                birthPlace = "Bandung",
                birthDateIso = "1999-05-14",
                photoPath = "/vault/karyawan/rina.jpg"
            )
        )
        db.staffDao().upsert(
            StaffEntity(
                id = "st_full_2",
                name = "Dewi Anggraini",
                role = "Asisten",
                monthlySalary = 0L,
                dailyMealAllowance = 20_000L,
                commissionPercent = 20L,
                salaryScheme = SalaryScheme.HARIAN.name,
                dailySalary = 90_000L,
                age = 22,
                birthPlace = "Jakarta",
                birthDateIso = "2004-08-01",
                photoPath = "/vault/karyawan/dewi.jpg"
            )
        )

        val fetched = db.staffDao().observeAll().first()
        assertEquals(2, fetched.size)
        val rina = db.staffDao().getById("st_full_1")!!.toModel()
        assertEquals("Rina Lestari", rina.name)
        assertEquals(27, rina.age)
        assertEquals("Bandung", rina.birthPlace)
        assertEquals("1999-05-14", rina.birthDateIso)
        assertEquals("/vault/karyawan/rina.jpg", rina.photoPath)
    }

    @Test
    fun serviceFeeModeSplitsGrossFeeAndNetProperly() {
        val tx = FinanceTransaction(
            id = "tx_kid_cut",
            type = TransactionType.MASUK.name,
            category = TransactionCategory.JASA_RAMBUT.name,
            title = "Potong Rambut Anak (Anak)",
            amount = 35_000L,
            paymentMethod = PaymentMethod.TUNAI.name,
            dateIso = FinanceCalculator.todayIso(),
            personName = "Sari",
            feeEnabled = true,
            feePercent = 15L,
            feeAmount = 5_250L
        )
        assertEquals(29_750L, tx.netSalonAmount)

        val summary = FinanceCalculator.computeSummary(
            transactions = listOf(tx),
            assets = emptyList(),
            capitals = emptyList(),
            period = ReportPeriod.SEMUA
        )
        assertEquals(35_000L, summary.periodGrossIncome)
        assertEquals(5_250L, summary.periodStaffFeeTotal)
        assertEquals(29_750L, summary.periodIncome)
        assertEquals(35_000L, summary.cashTunai)

        val receipt = FinanceCalculator.buildIncomeReceiptText(
            tx = tx,
            todayIncomeTotal = summary.todayIncome,
            todayIncomeCount = 1,
            cashBalance = summary.cashBalance
        )
        assertTrue(receipt.contains("29.750"))
        assertTrue(receipt.contains("5.250"))
        assertTrue(receipt.contains("15%"))

        FeePreferences.save(context, enabled = true, percent = 15L)
        val loaded = FeePreferences.load(context)
        assertTrue(loaded.defaultFeeEnabled)
        assertEquals(15L, loaded.defaultFeePercent)
    }

    @Test
    fun themePresetsAndPreferencesPersistProperly() {
        assertEquals(6, SalonThemePreset.entries.size)
        SalonThemePreset.entries.forEach { preset ->
            val lightScheme = buildColorScheme(preset, darkTheme = false)
            val darkScheme = buildColorScheme(preset, darkTheme = true)
            assertTrue(lightScheme.primary != darkScheme.primary)
            val extLight = buildExtendedColors(preset, darkTheme = false)
            val extDark = buildExtendedColors(preset, darkTheme = true)
            assertFalse(extLight.isDark)
            assertTrue(extDark.isDark)
        }

        ThemePreferences.savePreset(context, SalonThemePreset.LOREAL)
        ThemePreferences.saveAppearance(context, ThemeAppearanceMode.DARK)
        assertEquals(SalonThemePreset.LOREAL, ThemePreferences.loadPreset(context))
        assertEquals(ThemeAppearanceMode.DARK, ThemePreferences.loadAppearance(context))
    }

    @Test
    fun aboutAppDeveloperLinksAreValid() {
        assertEquals("Cendra Gunawan", AppDeveloperInfo.CREATOR_NAME)
        assertEquals("085373185264", AppDeveloperInfo.WHATSAPP_DISPLAY)
        assertEquals("chendragunawan095@gmail.com", AppDeveloperInfo.EMAIL_ADDRESS)
        assertTrue(AppDeveloperInfo.buildWhatsAppUrl().startsWith("https://wa.me/6285373185264"))
    }

    @Test
    fun salaryOnlyStaffReceivesZeroFeeAndFlagsPersistInRoom() = runBlocking {
        val salaryOnlyStaff = StaffMember(
            id = "s_gaji_pokok",
            name = "Dina",
            role = "Kasir",
            monthlySalary = 2_200_000L,
            dailyMealAllowance = 20_000L,
            commissionPercent = 15L,
            salaryScheme = SalaryScheme.BULANAN.name,
            dailySalary = 0L,
            feeEligible = false
        )
        assertFalse(salaryOnlyStaff.receivesServiceFee)

        val feeStaff = StaffMember(
            id = "s_persen_only",
            name = "Laras",
            role = "Stylist",
            monthlySalary = 0L,
            dailyMealAllowance = 0L,
            commissionPercent = 25L,
            salaryScheme = SalaryScheme.PERSENAN.name,
            dailySalary = 0L,
            feeEligible = false // PERSENAN always receives fees
        )
        assertTrue(feeStaff.receivesServiceFee)

        val txs = listOf(
            FinanceTransaction(
                id = "tx_dina_fee",
                type = TransactionType.MASUK.name,
                amount = 100_000L,
                dateIso = "2026-12-10",
                personName = "Dina",
                feeEnabled = true,
                feePercent = 15L,
                feeAmount = 15_000L
            ),
            FinanceTransaction(
                id = "tx_laras_fee",
                type = TransactionType.MASUK.name,
                amount = 100_000L,
                dateIso = "2026-12-10",
                personName = "Laras",
                feeEnabled = true,
                feePercent = 25L,
                feeAmount = 25_000L
            )
        )

        val payroll = DefaultSalonOps.computeStaffPayroll(
            staffList = listOf(salaryOnlyStaff, feeStaff),
            transactions = txs,
            advances = emptyList(),
            attendance = emptyList(),
            monthIso = "2026-12"
        ).associateBy { it.staff.id }

        // Salary-only staff gets ZERO fee even if transaction had feeEnabled=true
        assertEquals(2_200_000L, payroll["s_gaji_pokok"]!!.baseSalaryEarned)
        assertEquals(0L, payroll["s_gaji_pokok"]!!.serviceFeeTotal)
        assertEquals(0, payroll["s_gaji_pokok"]!!.feeTxCount)
        assertEquals(2_200_000L, payroll["s_gaji_pokok"]!!.netSalaryPayable)

        // PERSENAN staff still receives fee
        assertEquals(25_000L, payroll["s_persen_only"]!!.serviceFeeTotal)
        assertEquals(1, payroll["s_persen_only"]!!.feeTxCount)

        // Persist StaffEntity.feeEligible and ServiceEntity.feeEligible/defaultFeePercent
        db.staffDao().upsert(
            StaffEntity(
                id = "s_gaji_pokok",
                name = "Dina",
                role = "Kasir",
                monthlySalary = 2_200_000L,
                dailyMealAllowance = 20_000L,
                commissionPercent = 0L,
                salaryScheme = SalaryScheme.BULANAN.name,
                dailySalary = 0L,
                feeEligible = false
            )
        )
        db.serviceDao().upsert(
            ServiceEntity(
                id = "svc_no_fee",
                name = "Cuci Blow Biasa",
                segment = "WANITA",
                category = "PERAWATAN",
                price = 35_000L,
                durationMinutes = 30L,
                availableHours = "09:00-21:00",
                notes = "",
                active = true,
                feeEligible = false,
                defaultFeePercent = 0L
            )
        )
        db.serviceDao().upsert(
            ServiceEntity(
                id = "svc_with_fee",
                name = "Smoothing Keratin",
                segment = "WANITA",
                category = "PERAWATAN",
                price = 350_000L,
                durationMinutes = 150L,
                availableHours = "09:00-21:00",
                notes = "",
                active = true,
                feeEligible = true,
                defaultFeePercent = 20L
            )
        )

        val savedStaff = db.staffDao().getById("s_gaji_pokok")!!.toModel()
        assertFalse(savedStaff.feeEligible)
        assertFalse(savedStaff.receivesServiceFee)

        val services = db.serviceDao().observeAll().first().associateBy { it.id }
        assertFalse(services["svc_no_fee"]!!.feeEligible)
        assertEquals(0L, services["svc_no_fee"]!!.defaultFeePercent)
        assertTrue(services["svc_with_fee"]!!.feeEligible)
        assertEquals(20L, services["svc_with_fee"]!!.defaultFeePercent)
    }
}

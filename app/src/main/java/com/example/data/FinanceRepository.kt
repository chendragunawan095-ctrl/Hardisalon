package com.example.data

import android.content.Context
import com.example.data.local.AssetEntity
import com.example.data.local.CapitalEntity
import com.example.data.local.HardiSalonDatabase
import com.example.data.local.OwnerProfileEntity
import com.example.data.local.ServiceEntity
import com.example.data.local.StaffEntity
import com.example.data.local.TransactionEntity
import com.example.model.AssetCategory
import com.example.model.AssetCondition
import com.example.model.CapitalEntry
import com.example.model.CapitalPaymentMethod
import com.example.model.CapitalType
import com.example.model.FinanceTransaction
import com.example.model.FundingSource
import com.example.model.OwnerProfile
import com.example.model.PaymentMethod
import com.example.model.SalaryScheme
import com.example.model.SalonAsset
import com.example.model.SalonService
import com.example.model.ServiceSegment
import com.example.model.StaffMember
import com.example.model.TransactionCategory
import com.example.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class FinanceRepository(
    private val context: Context,
    private val db: HardiSalonDatabase
) {
    fun observeOwnerProfile(): Flow<OwnerProfile?> =
        db.ownerProfileDao().observeProfile().map { it?.toModel() }

    fun observeTransactions(): Flow<List<FinanceTransaction>> =
        db.transactionDao().observeAll().map { list -> list.map { it.toModel() } }

    fun observeAssets(): Flow<List<SalonAsset>> =
        db.assetDao().observeAll().map { list -> list.map { it.toModel() } }

    fun observeCapitals(): Flow<List<CapitalEntry>> =
        db.capitalDao().observeAll().map { list -> list.map { it.toModel() } }

    fun observeStaff(): Flow<List<StaffMember>> =
        db.staffDao().observeAll().map { list -> list.map { it.toModel() } }

    fun observeServices(): Flow<List<SalonService>> =
        db.serviceDao().observeAll().map { list -> list.map { it.toModel() } }

    suspend fun ensureOwnerProfile(defaultOwnerName: String = "Admin Hardi Salon"): Result<Unit> = runCatching {
        if (db.ownerProfileDao().getProfileOnce() == null) {
            db.ownerProfileDao().upsert(
                OwnerProfileEntity(
                    id = "local_owner",
                    salonName = "Hardi Salon",
                    ownerName = defaultOwnerName,
                    initialNote = "Penyimpanan lokal privat di HP ini",
                    dailyTarget = 0L,
                    monthlyTarget = 0L
                )
            )
        }
    }

    suspend fun addTransaction(
        type: TransactionType,
        category: TransactionCategory,
        title: String,
        amount: Long,
        paymentMethod: PaymentMethod,
        dateIso: String,
        timeText: String,
        personName: String,
        notes: String,
        feeEnabled: Boolean = false,
        feePercent: Long = 0L
    ): Result<FinanceTransaction> = runCatching {
        val safeCat = if (category.type == type) category else TransactionCategory.forType(type).first()
        val id = UUID.randomUUID().toString()
        val receipt = FinanceCalculator.generateReceiptCode(type)
        val nowMs = System.currentTimeMillis()
        val isFeeActive = type == TransactionType.MASUK && feeEnabled
        val safeFeePercent = if (isFeeActive) feePercent.coerceIn(0L, 100L) else 0L
        val safeFeeAmount = if (isFeeActive) (amount.coerceAtLeast(0L) * safeFeePercent) / 100L else 0L
        val entity = TransactionEntity(
            id = id,
            type = type.name,
            category = safeCat.name,
            title = title.trim().take(120),
            amount = amount,
            paymentMethod = paymentMethod.name,
            dateIso = dateIso,
            timeText = timeText,
            personName = personName.trim().take(80),
            notes = notes.trim().take(400),
            receiptCode = receipt,
            createdAtMs = nowMs,
            feeEnabled = isFeeActive,
            feePercent = safeFeePercent,
            feeAmount = safeFeeAmount
        )
        db.transactionDao().upsert(entity)
        entity.toModel()
    }

    suspend fun updateTransaction(
        existingId: String,
        type: TransactionType,
        category: TransactionCategory,
        title: String,
        amount: Long,
        paymentMethod: PaymentMethod,
        dateIso: String,
        timeText: String,
        personName: String,
        notes: String,
        feeEnabled: Boolean = false,
        feePercent: Long = 0L
    ): Result<Unit> = runCatching {
        val prev = db.transactionDao().getById(existingId)
        val safeCat = if (category.type == type) category else TransactionCategory.forType(type).first()
        val isFeeActive = type == TransactionType.MASUK && feeEnabled
        val safeFeePercent = if (isFeeActive) feePercent.coerceIn(0L, 100L) else 0L
        val safeFeeAmount = if (isFeeActive) (amount.coerceAtLeast(0L) * safeFeePercent) / 100L else 0L
        db.transactionDao().upsert(
            TransactionEntity(
                id = existingId,
                type = type.name,
                category = safeCat.name,
                title = title.trim().take(120),
                amount = amount,
                paymentMethod = paymentMethod.name,
                dateIso = dateIso,
                timeText = timeText,
                personName = personName.trim().take(80),
                notes = notes.trim().take(400),
                receiptCode = prev?.receiptCode ?: FinanceCalculator.generateReceiptCode(type),
                createdAtMs = prev?.createdAtMs ?: System.currentTimeMillis(),
                feeEnabled = isFeeActive,
                feePercent = safeFeePercent,
                feeAmount = safeFeeAmount
            )
        )
    }

    suspend fun deleteTransaction(txId: String): Result<Unit> = runCatching {
        db.transactionDao().deleteById(txId)
    }

    suspend fun saveAsset(
        assetId: String?,
        name: String,
        category: AssetCategory,
        purchaseDateIso: String,
        purchasePrice: Long,
        quantity: Long,
        usefulLifeMonths: Long,
        condition: AssetCondition,
        fundingSource: FundingSource,
        notes: String,
        photoPath: String
    ): Result<Unit> = runCatching {
        val id = assetId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        val prevPhoto = db.assetDao().getById(id)?.photoPath.orEmpty()
        if (prevPhoto.isNotBlank() && prevPhoto != photoPath) {
            PrivatePhotoStorage.deletePhotoSafe(context, prevPhoto)
        }
        db.assetDao().upsert(
            AssetEntity(
                id = id,
                name = name.trim().take(120),
                category = category.name,
                purchaseDateIso = purchaseDateIso,
                purchasePrice = purchasePrice,
                quantity = quantity.coerceAtLeast(1L),
                usefulLifeMonths = usefulLifeMonths.coerceIn(0L, 360L),
                condition = condition.name,
                fundingSource = fundingSource.name,
                notes = notes.trim().take(400),
                photoPath = photoPath
            )
        )
    }

    suspend fun deleteAsset(assetId: String): Result<Unit> = runCatching {
        val prev = db.assetDao().getById(assetId)
        if (prev != null && prev.photoPath.isNotBlank()) {
            PrivatePhotoStorage.deletePhotoSafe(context, prev.photoPath)
        }
        db.assetDao().deleteById(assetId)
    }

    suspend fun addCapital(
        capitalId: String? = null,
        type: CapitalType,
        title: String,
        amount: Long,
        paymentMethod: CapitalPaymentMethod,
        dateIso: String,
        notes: String,
        photoPath: String = ""
    ): Result<Unit> = runCatching {
        val id = capitalId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        val prevPhoto = db.capitalDao().getById(id)?.photoPath.orEmpty()
        if (prevPhoto.isNotBlank() && prevPhoto != photoPath) {
            PrivatePhotoStorage.deletePhotoSafe(context, prevPhoto)
        }
        db.capitalDao().upsert(
            CapitalEntity(
                id = id,
                type = type.name,
                title = title.trim().take(120),
                amount = amount,
                paymentMethod = paymentMethod.name,
                dateIso = dateIso,
                notes = notes.trim().take(400),
                photoPath = photoPath
            )
        )
    }

    suspend fun deleteCapital(capitalId: String): Result<Unit> = runCatching {
        val prev = db.capitalDao().getById(capitalId)
        if (prev != null && prev.photoPath.isNotBlank()) {
            PrivatePhotoStorage.deletePhotoSafe(context, prev.photoPath)
        }
        db.capitalDao().deleteById(capitalId)
    }

    suspend fun saveStaff(
        staffId: String?,
        name: String,
        role: String,
        monthlySalary: Long,
        dailyMealAllowance: Long,
        commissionPercent: Long = 0L,
        salaryScheme: SalaryScheme = SalaryScheme.BULANAN,
        dailySalary: Long = 0L,
        age: Int = 0,
        birthPlace: String = "",
        birthDateIso: String = "",
        photoPath: String = "",
        feeEligible: Boolean = true
    ): Result<Unit> = runCatching {
        val id = staffId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        val prevPhoto = db.staffDao().getById(id)?.photoPath.orEmpty()
        if (prevPhoto.isNotBlank() && prevPhoto != photoPath) {
            PrivatePhotoStorage.deletePhotoSafe(context, prevPhoto)
        }
        val safeBirthDate = birthDateIso.trim().take(10)
        val computedAge = FinanceCalculator.computeAgeYears(safeBirthDate)
        val safeAge = computedAge ?: age.coerceIn(0, 120)
        val safeFeeEligible = if (salaryScheme == SalaryScheme.PERSENAN) true else feeEligible
        db.staffDao().upsert(
            StaffEntity(
                id = id,
                name = name.trim().take(80),
                role = role.trim().take(60),
                monthlySalary = if (salaryScheme == SalaryScheme.BULANAN) monthlySalary.coerceAtLeast(0L) else 0L,
                dailyMealAllowance = dailyMealAllowance.coerceAtLeast(0L),
                commissionPercent = if (safeFeeEligible) commissionPercent.coerceIn(0L, 100L) else 0L,
                salaryScheme = salaryScheme.name,
                dailySalary = if (salaryScheme == SalaryScheme.HARIAN) dailySalary.coerceAtLeast(0L) else 0L,
                age = safeAge,
                birthPlace = birthPlace.trim().take(60),
                birthDateIso = safeBirthDate,
                photoPath = photoPath,
                feeEligible = safeFeeEligible
            )
        )
    }

    suspend fun deleteStaff(staffId: String): Result<Unit> = runCatching {
        val prev = db.staffDao().getById(staffId)
        if (prev != null && prev.photoPath.isNotBlank()) {
            PrivatePhotoStorage.deletePhotoSafe(context, prev.photoPath)
        }
        db.staffDao().deleteById(staffId)
    }

    suspend fun saveService(
        serviceId: String?,
        name: String,
        segment: ServiceSegment,
        category: TransactionCategory,
        price: Long,
        durationMinutes: Long,
        availableHours: String,
        notes: String,
        active: Boolean,
        feeEligible: Boolean = false,
        defaultFeePercent: Long = 0L
    ): Result<Unit> = runCatching {
        val id = serviceId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        val safeCat = if (category.type == TransactionType.MASUK) category else TransactionCategory.JASA_RAMBUT
        db.serviceDao().upsert(
            ServiceEntity(
                id = id,
                name = name.trim().take(120),
                segment = segment.name,
                category = safeCat.name,
                price = price.coerceAtLeast(0L),
                durationMinutes = durationMinutes.coerceIn(5L, 480L),
                availableHours = availableHours.trim().ifBlank { "09:00-21:00" }.take(32),
                notes = notes.trim().take(300),
                active = active,
                feeEligible = feeEligible,
                defaultFeePercent = if (feeEligible) defaultFeePercent.coerceIn(0L, 100L) else 0L
            )
        )
    }

    suspend fun setServiceActive(serviceId: String, active: Boolean): Result<Unit> = runCatching {
        db.serviceDao().setActive(serviceId, active)
    }

    suspend fun deleteService(serviceId: String): Result<Unit> = runCatching {
        db.serviceDao().deleteById(serviceId)
    }

    suspend fun seedDefaultServices(existingNames: Set<String>): Result<Int> = runCatching {
        val normalized = existingNames.map { it.trim().lowercase() }.toSet()
        val missing = DefaultSalonServices.templates.filter {
            it.name.trim().lowercase() !in normalized
        }
        if (missing.isEmpty()) return@runCatching 0
        db.serviceDao().upsertAll(
            missing.map { tpl ->
                ServiceEntity(
                    id = UUID.randomUUID().toString(),
                    name = tpl.name,
                    segment = tpl.segment.name,
                    category = tpl.category.name,
                    price = tpl.price,
                    durationMinutes = tpl.durationMinutes,
                    availableHours = tpl.availableHours,
                    notes = tpl.notes,
                    active = true
                )
            }
        )
        missing.size
    }
}

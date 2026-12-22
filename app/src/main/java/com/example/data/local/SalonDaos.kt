package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OwnerProfileDao {
    @Query("SELECT * FROM owner_profile WHERE id = 'local_owner' LIMIT 1")
    fun observeProfile(): Flow<OwnerProfileEntity?>

    @Query("SELECT * FROM owner_profile WHERE id = 'local_owner' LIMIT 1")
    suspend fun getProfileOnce(): OwnerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: OwnerProfileEntity)

    @Query("UPDATE owner_profile SET dailyTarget = :daily, monthlyTarget = :monthly WHERE id = 'local_owner'")
    suspend fun updateTargets(daily: Long, monthly: Long)

    @Query("UPDATE owner_profile SET ownerName = :name WHERE id = 'local_owner'")
    suspend fun updateOwnerName(name: String)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY dateIso DESC, timeText DESC, createdAtMs DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TransactionEntity?

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface AssetDao {
    @Query("SELECT * FROM assets ORDER BY purchaseDateIso DESC")
    fun observeAll(): Flow<List<AssetEntity>>

    @Query("SELECT * FROM assets WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): AssetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AssetEntity)

    @Query("DELETE FROM assets WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface CapitalDao {
    @Query("SELECT * FROM capitals ORDER BY dateIso DESC")
    fun observeAll(): Flow<List<CapitalEntity>>

    @Query("SELECT * FROM capitals WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CapitalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CapitalEntity)

    @Query("DELETE FROM capitals WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface StaffDao {
    @Query("SELECT * FROM staff ORDER BY LOWER(name) ASC")
    fun observeAll(): Flow<List<StaffEntity>>

    @Query("SELECT * FROM staff WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): StaffEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: StaffEntity)

    @Query("DELETE FROM staff WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface ServiceDao {
    @Query("SELECT * FROM services ORDER BY active DESC, category ASC, segment ASC, LOWER(name) ASC")
    fun observeAll(): Flow<List<ServiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ServiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<ServiceEntity>)

    @Query("UPDATE services SET active = :active WHERE id = :id")
    suspend fun setActive(id: String, active: Boolean)

    @Query("DELETE FROM services WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface SupplyDao {
    @Query("SELECT * FROM supplies ORDER BY (currentStock > minStock) ASC, LOWER(name) ASC")
    fun observeAll(): Flow<List<SupplyEntity>>

    @Query("SELECT * FROM supplies WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SupplyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SupplyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<SupplyEntity>)

    @Query("UPDATE supplies SET currentStock = :nextStock WHERE id = :id")
    suspend fun updateStock(id: String, nextStock: Long)

    @Query("DELETE FROM supplies WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface BillDao {
    @Query("SELECT * FROM bills ORDER BY dueDay ASC")
    fun observeAll(): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): BillEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BillEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<BillEntity>)

    @Query("UPDATE bills SET lastPaidMonthIso = :monthIso WHERE id = :id")
    suspend fun markPaidMonth(id: String, monthIso: String)

    @Query("DELETE FROM bills WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface AdvanceDao {
    @Query("SELECT * FROM advances ORDER BY (status = 'LUNAS') ASC, dateIso DESC")
    fun observeAll(): Flow<List<AdvanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AdvanceEntity)

    @Query("UPDATE advances SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("DELETE FROM advances WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance ORDER BY dateIso DESC")
    fun observeAll(): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AttendanceEntity)
}

@Dao
interface ClosingDao {
    @Query("SELECT * FROM closings ORDER BY dateIso DESC")
    fun observeAll(): Flow<List<ClosingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ClosingEntity)
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY LOWER(name) ASC")
    fun observeAll(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CustomerEntity)

    @Query("DELETE FROM customers WHERE id = :id")
    suspend fun deleteById(id: String)
}

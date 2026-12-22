package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        OwnerProfileEntity::class,
        TransactionEntity::class,
        AssetEntity::class,
        CapitalEntity::class,
        StaffEntity::class,
        ServiceEntity::class,
        SupplyEntity::class,
        BillEntity::class,
        AdvanceEntity::class,
        AttendanceEntity::class,
        ClosingEntity::class,
        CustomerEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class HardiSalonDatabase : RoomDatabase() {
    abstract fun ownerProfileDao(): OwnerProfileDao
    abstract fun transactionDao(): TransactionDao
    abstract fun assetDao(): AssetDao
    abstract fun capitalDao(): CapitalDao
    abstract fun staffDao(): StaffDao
    abstract fun serviceDao(): ServiceDao
    abstract fun supplyDao(): SupplyDao
    abstract fun billDao(): BillDao
    abstract fun advanceDao(): AdvanceDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun closingDao(): ClosingDao
    abstract fun customerDao(): CustomerDao

    companion object {
        private const val DB_NAME = "hardi_salon_local.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE staff ADD COLUMN salaryScheme TEXT NOT NULL DEFAULT 'BULANAN'")
                db.execSQL("ALTER TABLE staff ADD COLUMN dailySalary INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN feeEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE transactions ADD COLUMN feePercent INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE transactions ADD COLUMN feeAmount INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE staff ADD COLUMN age INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE staff ADD COLUMN birthPlace TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE staff ADD COLUMN birthDateIso TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE staff ADD COLUMN photoPath TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE staff ADD COLUMN feeEligible INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE services ADD COLUMN feeEligible INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE services ADD COLUMN defaultFeePercent INTEGER NOT NULL DEFAULT 0")
            }
        }

        @Volatile
        private var INSTANCE: HardiSalonDatabase? = null

        fun getInstance(context: Context): HardiSalonDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HardiSalonDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

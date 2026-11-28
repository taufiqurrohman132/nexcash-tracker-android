package com.monic.app.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.monic.app.core.datasource.local.dao.AccountDao
import com.monic.app.core.datasource.local.dao.BudgetDao
import com.monic.app.core.datasource.local.dao.CategoryDao
import com.monic.app.core.datasource.local.dao.NotificationDao
import com.monic.app.core.datasource.local.dao.NotificationPreferenceDao
import com.monic.app.core.datasource.local.dao.RecurringTransactionDao
import com.monic.app.core.datasource.local.dao.TransactionDao
import com.monic.app.core.datasource.local.database.DatabasePrepopulator
import com.monic.app.core.datasource.local.database.NexCashDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    // v1 → v2: rebuild tabel budgets.
    // Perubahan v1 → v2 yang tidak bisa di-ALTER in-place:
    //   1. recurring_group_id: INTEGER (Long?) → TEXT (String?)
    //   2. FK self-referencing: ON DELETE CASCADE → ON DELETE RESTRICT
    // Ditambah backfill semua root lama (recurring_group_id NULL) menjadi self-reference,
    // supaya unique index (recurring_group_id, start_date) melindungi root dari duplikat.
    // Karena tipe kolom & aksi FK tak bisa diubah via ALTER, tabel dibangun ulang:
    // salin data ke staging (tanpa FK) → drop lama → buat ulang sesuai entity → pindahkan data →
    // buat ulang indeks. SELECT-nya adaptif terhadap bentuk skema v1 lama di perangkat user.
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // 1. Deteksi kolom yang benar-benar ada pada skema v1 perangkat.
            val existing = mutableSetOf<String>()
            db.query("PRAGMA table_info(budgets)").use { cursor ->
                val nameIndex = cursor.getColumnIndexOrThrow("name")
                while (cursor.moveToNext()) existing += cursor.getString(nameIndex)
            }

            // Ekspresi SELECT adaptif: skema sangat lama mungkin berbeda nama/tipe kolom.
            val groupIdExpr =
                if ("recurring_group_id" in existing) "COALESCE(CAST(recurring_group_id AS TEXT), id)"
                else "id" // kolom belum ada → semua root langsung jadi self-reference
            val isRecurringExpr = if ("is_recurring" in existing) "is_recurring" else "1"
            val periodTypeExpr = when {
                "period_type" in existing -> "period_type"
                "recurrence_type" in existing -> "recurrence_type" // nama kolom sebelum refactor
                else -> "'MONTHLY'"
            }
            val createdAtExpr = if ("created_at" in existing) "created_at" else "0"
            // end_date lama boleh NULL = berlaku terus → beri sentinel jauh (2100-01-01).
            val endDateExpr =
                if ("end_date" in existing) "COALESCE(end_date, 4102444800000)" else "4102444800000"
            val amountExpr = if ("amount" in existing) "COALESCE(amount, 0)" else "0"

            // 2. Salin data ke staging TANPA foreign key (self-referencing aman di segala keadaan).
            db.execSQL("DROP TABLE IF EXISTS budgets_stage_v2")
            db.execSQL(
                """
                CREATE TABLE budgets_stage_v2 (
                    id TEXT NOT NULL PRIMARY KEY,
                    category_id TEXT NOT NULL,
                    start_date INTEGER NOT NULL,
                    end_date INTEGER NOT NULL,
                    amount INTEGER NOT NULL,
                    recurring_group_id TEXT,
                    is_recurring INTEGER NOT NULL,
                    period_type TEXT NOT NULL,
                    created_at INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO budgets_stage_v2 (
                    id, category_id, start_date, end_date, amount,
                    recurring_group_id, is_recurring, period_type, created_at
                )
                SELECT
                    id, category_id, start_date, $endDateExpr, $amountExpr,
                    $groupIdExpr, $isRecurringExpr, $periodTypeExpr, $createdAtExpr
                FROM budgets
                """.trimIndent()
            )

            // 3. Ganti tabel dengan skema persis entity v2.
            //    Tabel lama tidak direferensikan tabel lain; self-FK lama CASCADE membersihkan
            //    barisnya sendiri saat implicit DELETE dari DROP (atau FK memang sedang OFF).
            db.execSQL("DROP TABLE budgets")
            db.execSQL(
                """
                CREATE TABLE budgets (
                    id TEXT NOT NULL,
                    category_id TEXT NOT NULL,
                    start_date INTEGER NOT NULL,
                    end_date INTEGER NOT NULL,
                    amount INTEGER NOT NULL,
                    recurring_group_id TEXT,
                    is_recurring INTEGER NOT NULL,
                    period_type TEXT NOT NULL,
                    created_at INTEGER NOT NULL,
                    PRIMARY KEY(id),
                    FOREIGN KEY(category_id) REFERENCES categories(id) ON DELETE RESTRICT,
                    FOREIGN KEY(recurring_group_id) REFERENCES budgets(id) ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO budgets (
                    id, category_id, start_date, end_date, amount,
                    recurring_group_id, is_recurring, period_type, created_at
                )
                SELECT
                    id, category_id, start_date, end_date, amount,
                    recurring_group_id, is_recurring, period_type, created_at
                FROM budgets_stage_v2
                """.trimIndent()
            )
            db.execSQL("DROP TABLE budgets_stage_v2")

            // 4. Indeks sesuai deklarasi entity (nama mengikuti konvensi Room:
            //    index_<tabel>_<kolom1>_<kolom2>...).
            db.execSQL("CREATE INDEX IF NOT EXISTS index_budgets_category_id ON budgets(category_id)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_budgets_recurring_group_id ON budgets(recurring_group_id)")
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS index_budgets_recurring_group_id_start_date " +
                    "ON budgets(recurring_group_id, start_date)"
            )
        }
    }

    /**
     * v2 → v3: indeks yang dipakai filter bulanan supaya memakai index,
     * bukan full table scan.
     * - `transactions.transaction_date`: daftar transaksi, ringkasan bulanan,
     *   ringkasan bulan-berjalan di layar Asset.
     * - `budgets.start_date` / `budgets.end_date`: budget per bulan (statistik,
     *   budget) — query `start_date <= :x AND end_date >= :y`.
     * Nama index harus persis konvensi Room (index_<tabel>_<kolom>) supaya cocok
     * dengan TableInfo yang divalidasi Room saat membuka database.
     * Migrasi ini belum pernah dieksekusi di build mana pun, jadi semua indeks
     * digabung dalam satu versi.
     */
    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS index_transactions_transaction_date " +
                        "ON transactions(transaction_date)",
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_budgets_start_date ON budgets(start_date)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_budgets_end_date ON budgets(end_date)")
        }
    }

    /**
     * v3 → v4: preferensi notifikasi per budget.
     *
     * Murni ADD COLUMN (SQLite tidak bisa drop kolom tanpa bangun ulang tabel, jadi kolom lama
     * `type`/`push_enabled`/`in_app_enabled` tetap ada). `id` diisi budgetId oleh repository,
     * `budget_id` diisi sama — dipisah supaya query berintent jelas. DEFAULT diperlukan karena
     * ADD COLUMN NOT NULL wajib punya nilai untuk baris lama (tabelnya sendiri masih kosong,
     * belum pernah ada yang menulis).
     */
    private val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE notification_preferences ADD COLUMN budget_id TEXT NOT NULL DEFAULT ''",
            )
            db.execSQL(
                "ALTER TABLE notification_preferences ADD COLUMN thresholds TEXT NOT NULL DEFAULT '80,100'",
            )
            db.execSQL(
                "ALTER TABLE notification_preferences ADD COLUMN enabled INTEGER NOT NULL DEFAULT 1",
            )
        }
    }

    /**
     * v4 -> v5: tabel transaksi berulang (recurring_transactions) dan penambahan
     * kolom recurring_id di tabel transactions.
     */
    private val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS recurring_transactions (
                    id TEXT NOT NULL PRIMARY KEY,
                    account_id TEXT NOT NULL,
                    category_id TEXT NOT NULL,
                    type TEXT NOT NULL,
                    title TEXT NOT NULL,
                    amount INTEGER NOT NULL,
                    description TEXT,
                    frequency TEXT NOT NULL,
                    start_date INTEGER NOT NULL,
                    end_date INTEGER,
                    next_due_date INTEGER NOT NULL,
                    last_generated_at INTEGER,
                    is_active INTEGER NOT NULL,
                    created_at INTEGER NOT NULL,
                    FOREIGN KEY(account_id) REFERENCES accounts(id) ON DELETE RESTRICT,
                    FOREIGN KEY(category_id) REFERENCES categories(id) ON DELETE RESTRICT
                )
                """.trimIndent(),
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_recurring_transactions_account_id ON recurring_transactions(account_id)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_recurring_transactions_category_id ON recurring_transactions(category_id)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_recurring_transactions_next_due_date ON recurring_transactions(next_due_date)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_recurring_transactions_is_active ON recurring_transactions(is_active)")

            db.execSQL("ALTER TABLE transactions ADD COLUMN recurring_id TEXT DEFAULT NULL")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_transactions_recurring_id ON transactions(recurring_id)")
        }
    }

    @Provides
    @Singleton
    fun provideNexCashDatabase(@ApplicationContext context: Context): NexCashDatabase {
        val databaseCallback = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                DatabasePrepopulator.populateInitialData(db)
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                DatabasePrepopulator.populateIfEmpty(db)
            }
        }

        return Room.databaseBuilder(
            context,
            NexCashDatabase::class.java,
            "nex_cash_db",
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
            .addCallback(databaseCallback)
            .build()
    }

    @Provides
    @Singleton
    fun provideCategoryDao(database: NexCashDatabase): CategoryDao =
        database.categoryDao()

    @Provides
    @Singleton
    fun provideAccountDao(database: NexCashDatabase): AccountDao =
        database.accountDao()

    @Provides
    @Singleton
    fun provideTransactionDao(database: NexCashDatabase): TransactionDao =
        database.transactionDao()

    @Provides
    @Singleton
    fun provideRecurringTransactionDao(database: NexCashDatabase): RecurringTransactionDao =
        database.recurringTransactionDao()

    @Provides
    @Singleton
    fun provideBudgetDao(database: NexCashDatabase): BudgetDao =
        database.budgetDao()

    @Provides
    @Singleton
    fun provideNotificationPreferenceDao(database: NexCashDatabase): NotificationPreferenceDao =
        database.notificationPreferenceDao()

    @Provides
    @Singleton
    fun provideNotificationDao(database: NexCashDatabase): NotificationDao =
        database.notificationDao()


}
package com.monic.app.core.datasource.local.database

import androidx.sqlite.db.SupportSQLiteDatabase
import java.util.UUID

object DatabasePrepopulator {

    fun populateInitialData(db: SupportSQLiteDatabase) {
        db.beginTransaction()
        try {
            // 1. Akun Default: Tunai
            val now = System.currentTimeMillis()
            val cashAccountId = UUID.randomUUID().toString()
            db.execSQL(
                """
                INSERT INTO accounts (id, account_type, name, provider_id, current_balance, is_active, deleted_at, last_update_at)
                VALUES ('$cashAccountId', 'cash', 'Tunai', NULL, 0, 1, NULL, $now)
                """.trimIndent(),
            )

            // 2. Kategori Pengeluaran Default (is_system = 1)
            val expenseCategories = listOf(
                Triple("Makanan & Minuman", "restaurant", "#FFE53935"),
                Triple("Transportasi", "car", "#FF1E88E5"),
                Triple("Belanja", "groceries", "#FF8E24AA"),
                Triple("Tagihan & Utilitas", "electricity", "#FFF57C00"),
                Triple("Hiburan", "movie", "#FF43A047"),
                Triple("Kesehatan", "hospital", "#FFE91E63"),
                Triple("Lainnya", "location", "#FF546E7A"),
            )
            for ((name, icon, color) in expenseCategories) {
                val id = UUID.randomUUID().toString()
                db.execSQL(
                    """
                    INSERT INTO categories (id, parent_id, name, type, icon, color, note, is_system, deleted_at)
                    VALUES ('$id', NULL, '$name', 'expense', '$icon', '$color', '', 1, NULL)
                    """.trimIndent(),
                )
            }

            // 3. Kategori Pemasukan Default (is_system = 1)
            val incomeCategories = listOf(
                Triple("Gaji", "gift", "#FF2E7D32"),
                Triple("Bonus", "party", "#FF7CB342"),
                Triple("Investasi", "flight", "#FF00897B"),
                Triple("Pendapatan Lain", "location", "#FF00ACC1"),
            )
            for ((name, icon, color) in incomeCategories) {
                val id = UUID.randomUUID().toString()
                db.execSQL(
                    """
                    INSERT INTO categories (id, parent_id, name, type, icon, color, note, is_system, deleted_at)
                    VALUES ('$id', NULL, '$name', 'income', '$icon', '$color', '', 1, NULL)
                    """.trimIndent(),
                )
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun populateIfEmpty(db: SupportSQLiteDatabase) {
        val accountCount = db.query("SELECT COUNT(*) FROM accounts").use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
        val catCount = db.query("SELECT COUNT(*) FROM categories").use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }

        if (accountCount == 0 && catCount == 0) {
            populateInitialData(db)
        }
    }
}

package com.example.fooddeliveryandroid.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_2_3 = object: Migration (2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            ALTER TABLE products
            ADD COLUMN stocks INTEGER
            """.trimIndent()
        )
    }
}
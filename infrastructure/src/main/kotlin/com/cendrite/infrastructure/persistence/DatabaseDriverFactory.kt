package com.cendrite.infrastructure.persistence

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

class DatabaseDriverFactory(
    private val context: Context,
    private val databaseKeyStore: DatabaseKeyStore,
) {
    fun create(name: String): SqlDriver {
        System.loadLibrary("sqlcipher")

        return AndroidSqliteDriver(
            schema = CendriteDatabase.Schema,
            context = context,
            name = name,
            factory = SupportOpenHelperFactory(rawKey(databaseKeyStore.getOrCreateKey())),
            callback = object : AndroidSqliteDriver.Callback(CendriteDatabase.Schema) {
                override fun onConfigure(db: SupportSQLiteDatabase) {
                    super.onConfigure(db)
                    db.setForeignKeyConstraintsEnabled(true)
                }
            },
        )
    }

    private fun rawKey(key: ByteArray): ByteArray =
        key.joinToString(separator = "", prefix = "x'", postfix = "'") { "%02x".format(it) }.toByteArray(Charsets.US_ASCII)
}

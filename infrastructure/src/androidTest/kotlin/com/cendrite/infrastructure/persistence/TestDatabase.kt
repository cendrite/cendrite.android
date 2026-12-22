package com.cendrite.infrastructure.persistence

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import app.cash.sqldelight.db.SqlDriver
import org.junit.rules.ExternalResource
import java.io.File
import java.security.KeyStore
import java.util.UUID

class TestDatabase : ExternalResource() {
    private val name = "test-${UUID.randomUUID()}"
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val openDrivers = mutableListOf<SqlDriver>()

    val databaseFile: File = context.getDatabasePath("$name.db")
    val keyFile = File(context.noBackupFilesDir, "$name.key")
    val keyAlias = name

    val database: CendriteDatabase by lazy { CendriteDatabase(openDriver()) }

    fun openDriver(keyStore: DatabaseKeyStore = DatabaseKeyStore(keyFile, keyAlias)): SqlDriver =
        DatabaseDriverFactory(context, keyStore).create(databaseFile.name).also { openDrivers.add(it) }

    fun deleteWrappingKey(alias: String = keyAlias) {
        KeyStore.getInstance("AndroidKeyStore").apply { load(null) }.deleteEntry(alias)
    }

    override fun after() {
        openDrivers.forEach { it.close() }
        context.deleteDatabase(databaseFile.name)
        keyFile.delete()
        deleteWrappingKey()
    }
}

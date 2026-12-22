package com.cendrite.infrastructure.persistence

import android.database.SQLException
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import java.io.File

class DatabaseDriverFactoryTest {
    @get:Rule
    val testDatabase = TestDatabase()

    @Test
    fun keepsDataAfterReopening() {
        testDatabase.openDriver().use { insertDevice(it) }

        testDatabase.openDriver().use { assertEquals(1L, countDevices(it)) }
    }

    @Test
    fun encryptsTheFile() {
        testDatabase.openDriver().use { insertDevice(it) }

        val content = testDatabase.databaseFile.readBytes().toString(Charsets.ISO_8859_1)

        assertFalse(content.contains("SQLite format 3"))
        assertFalse(content.contains(PRIVATE_KEY))
    }

    @Test
    fun failsToOpenWithAnotherKey() {
        testDatabase.openDriver().use { insertDevice(it) }
        val otherKeyFile = File(testDatabase.keyFile.path + ".other")
        val otherAlias = testDatabase.keyAlias + "-other"

        try {
            val driver = testDatabase.openDriver(DatabaseKeyStore(otherKeyFile, otherAlias))

            assertThrows(SQLException::class.java) { countDevices(driver) }
        } finally {
            otherKeyFile.delete()
            testDatabase.deleteWrappingKey(otherAlias)
        }
    }

    @Test
    fun enforcesForeignKeys() {
        val driver = testDatabase.openDriver()

        assertThrows(SQLException::class.java) {
            driver.execute(null, "INSERT INTO user_connection_id (connection_id, user_id) VALUES ('connection', 'missing')", 0)
        }
    }

    private fun insertDevice(driver: SqlDriver) {
        driver.execute(
            null,
            "INSERT INTO device (id, connection_id, private_key, public_key) VALUES ('device', 'connection', '$PRIVATE_KEY', 'public')",
            0,
        )
    }

    private fun countDevices(driver: SqlDriver): Long =
        driver.executeQuery(null, "SELECT COUNT(*) FROM device", { cursor ->
            cursor.next()
            QueryResult.Value(cursor.getLong(0)!!)
        }, 0).value

    private companion object {
        const val PRIVATE_KEY = "a-private-key-to-search-for"
    }
}

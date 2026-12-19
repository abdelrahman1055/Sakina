package com.example

import com.example.data.DatabaseSecurity
import com.example.data.DatabaseSecurityState
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The app must never run on an unencrypted store. These tests pin the decision that the
 * database layer makes when the encrypted migration cannot finish.
 */
class DatabaseSecurityTests {

    @Test
    fun freshInstallIsSecure() {
        assertEquals(
            DatabaseSecurityState.SECURE,
            DatabaseSecurity.resolve(
                plainDatabaseExists = false,
                secureDatabaseExists = false,
                migrationSucceeded = false
            )
        )
    }

    @Test
    fun successfulMigrationIsSecure() {
        assertEquals(
            DatabaseSecurityState.SECURE,
            DatabaseSecurity.resolve(
                plainDatabaseExists = true,
                secureDatabaseExists = false,
                migrationSucceeded = true
            )
        )
    }

    @Test
    fun failedMigrationBlocksTheAppInsteadOfUsingPlaintext() {
        assertEquals(
            DatabaseSecurityState.MIGRATION_FAILED,
            DatabaseSecurity.resolve(
                plainDatabaseExists = true,
                secureDatabaseExists = false,
                migrationSucceeded = false
            )
        )
    }

    @Test
    fun alreadyMigratedInstallStaysSecure() {
        assertEquals(
            DatabaseSecurityState.SECURE,
            DatabaseSecurity.resolve(
                plainDatabaseExists = true,
                secureDatabaseExists = true,
                migrationSucceeded = false
            )
        )
    }

    @Test
    fun halfWrittenPlainFileWithNoPlainDatabaseIsNotABlocker() {
        assertEquals(
            DatabaseSecurityState.SECURE,
            DatabaseSecurity.resolve(
                plainDatabaseExists = false,
                secureDatabaseExists = false,
                migrationSucceeded = true
            )
        )
    }
}

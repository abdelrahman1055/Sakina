package com.example.data

/**
 * Whether the app is allowed to run on the database at all.
 *
 * The rule: Sakina never runs on an unencrypted store. If the old plaintext database cannot be
 * converted, the app must refuse to write anything rather than quietly keep working in the clear.
 */
enum class DatabaseSecurityState {
    SECURE,
    MIGRATION_FAILED
}

object DatabaseSecurity {

    /**
     * @param plainDatabaseExists an unencrypted database from an older install is on disk
     * @param secureDatabaseExists the encrypted database already exists
     * @param migrationSucceeded the conversion ran without errors this time
     */
    fun resolve(
        plainDatabaseExists: Boolean,
        secureDatabaseExists: Boolean,
        migrationSucceeded: Boolean
    ): DatabaseSecurityState = when {
        secureDatabaseExists -> DatabaseSecurityState.SECURE
        !plainDatabaseExists -> DatabaseSecurityState.SECURE
        migrationSucceeded -> DatabaseSecurityState.SECURE
        else -> DatabaseSecurityState.MIGRATION_FAILED
    }
}

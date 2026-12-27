package org.fmm.librosparroquiales.compose

import org.fmm.librosparroquiales.db.h2.EncryptedKeyStore
import org.fmm.librosparroquiales.db.h2.H2EncryptedDatabaseInitializer
import org.fmm.librosparroquiales.db.h2.bootstrap.H2PrepareProperties
import java.nio.file.Files
import java.util.Arrays

object ComposeH2DatabaseSetup {
    private const val DATABASE_BASE_NAME = "db"
    private const val KEY_FILE_NAME = "db-keys.enc"
    private const val DATABASE_USER = "sa"

    fun isFirstSetup(): Boolean {
        val dataDir = H2PrepareProperties.resolveAppDataDir()
        return !Files.exists(dataDir.resolve("$DATABASE_BASE_NAME.mv.db")) ||
            !Files.exists(dataDir.resolve(KEY_FILE_NAME))
    }

    fun prepareDatasourceProperties(masterPassword: CharArray): Map<String, Any> {
        try {
            val dataDir = H2PrepareProperties.resolveAppDataDir()
            val keyFile = dataDir.resolve(KEY_FILE_NAME)
            if (isFirstSetup()) {
                val credentials = EncryptedKeyStore.generateRandomCredentials()
                EncryptedKeyStore.saveEncrypted(keyFile, masterPassword, credentials)
                val jdbcUrl = H2EncryptedDatabaseInitializer.ensureDatabaseExistsAndInitialized(
                    dataDir,
                    DATABASE_BASE_NAME,
                    DATABASE_USER,
                    credentials.fileCipherKey(),
                    credentials.userPassword(),
                )
                return springProperties(jdbcUrl, credentials.combinedH2Password())
            }

            val credentials = try {
                EncryptedKeyStore.loadAndDecrypt(keyFile, masterPassword)
            } catch (exception: Exception) {
                throw IllegalArgumentException(
                    "Contraseña maestra incorrecta o fichero de claves dañado.",
                    exception,
                )
            }
            val jdbcUrl = H2EncryptedDatabaseInitializer.buildEncryptedJdbcUrl(dataDir, DATABASE_BASE_NAME)
            return springProperties(jdbcUrl, credentials.combinedH2Password())
        } finally {
            Arrays.fill(masterPassword, '\u0000')
        }
    }

    private fun springProperties(jdbcUrl: String, password: String): Map<String, Any> = mapOf(
        "spring.datasource.url" to jdbcUrl,
        "spring.datasource.username" to DATABASE_USER,
        "spring.datasource.password" to password,
        "spring.datasource.driver-class-name" to "org.h2.Driver",
    )
}

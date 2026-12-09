package org.fmm.librosparroquiales.db.h2;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;

import org.h2.tools.RunScript;

public class H2EncryptedDatabaseInitializer {

    private static final String SCHEMA_SCRIPT_CLASSPATH = "/db/schema-h2.sql";

    private H2EncryptedDatabaseInitializer() {
    }

    /**
     * Comprueba si existe el fichero de base de datos H2 (db.mv.db).
     * Si no existe, crea el directorio, abre la conexión con CIPHER=AES para crear
     * la base de datos cifrada y ejecuta el script SQL inicial.
     *
     * @param baseDir       directorio donde residirá la BD (p. ej. ~/.local/share/librosparroquiales)
     * @param dbBaseName    nombre base sin extensión (p. ej. "db" -> genera "db.mv.db")
     * @param dbUser        usuario SQL de H2 (p. ej. "sa")
     * @param fileCipherKey clave de cifrado de archivo para CIPHER=AES (debe incluir letras)
     * @param userPassword  contraseña del usuario SQL de H2
     * @return URL JDBC lista para usar con H2 cifrado
     */
    public static String ensureDatabaseExistsAndInitialized(
            Path baseDir,
            String dbBaseName,
            String dbUser,
            String fileCipherKey,
            String userPassword
    ) throws Exception {
        validateCredentials(fileCipherKey, userPassword);

        Path dbFile = baseDir.resolve(dbBaseName + ".mv.db");
        String jdbcUrl = buildEncryptedJdbcUrl(baseDir, dbBaseName);
        String combinedH2Password = fileCipherKey + " " + userPassword;

        boolean dbAlreadyExists = Files.exists(dbFile);
        if (dbAlreadyExists) {
            return jdbcUrl;
        }

        Files.createDirectories(baseDir);

        try (Connection conn = DriverManager.getConnection(jdbcUrl, dbUser, combinedH2Password)) {
            runSchemaScript(conn);
        } catch (Exception ex) {
            // Si falla la inicialización, evita dejar un archivo a medias sin esquema completo
            Files.deleteIfExists(dbFile);
            throw ex;
        }

        return jdbcUrl;
    }

    public static String buildEncryptedJdbcUrl(Path baseDir, String dbBaseName) {
        String normalizedPath = baseDir.resolve(dbBaseName).toAbsolutePath().normalize().toString();
        return "jdbc:h2:file:" + normalizedPath
                + ";CIPHER=AES"
                + ";MODE=PostgreSQL"
                + ";DEFAULT_NULL_ORDERING=HIGH"
                + ";INIT=CREATE SCHEMA IF NOT EXISTS librosparroquiales\\;SET SCHEMA librosparroquiales";
    }

    private static void runSchemaScript(Connection conn) throws Exception {
        InputStream scriptStream = H2EncryptedDatabaseInitializer.class
                .getResourceAsStream(SCHEMA_SCRIPT_CLASSPATH);
        if (scriptStream == null) {
            throw new IllegalStateException("No se encontró el script en classpath: " + SCHEMA_SCRIPT_CLASSPATH);
        }

        try (InputStreamReader reader = new InputStreamReader(scriptStream, StandardCharsets.UTF_8)) {
            RunScript.execute(conn, reader);
        }
    }

    private static void validateCredentials(String fileCipherKey, String userPassword) {
        if (fileCipherKey == null || fileCipherKey.isBlank() || fileCipherKey.contains(" ")) {
            throw new IllegalArgumentException("fileCipherKey no puede estar vacía ni contener espacios");
        }
        if (userPassword == null || userPassword.isBlank() || userPassword.contains(" ")) {
            throw new IllegalArgumentException("userPassword no puede estar vacía ni contener espacios");
        }
        boolean hasLetter = fileCipherKey.chars().anyMatch(Character::isLetter);
        if (!hasLetter) {
            throw new IllegalArgumentException("H2 CIPHER requiere que la clave de cifrado contenga al menos una letra");
        }
    }

    public static String formatCombinedPassword(String fileCipherKey, String userPassword) {
        validateCredentials(fileCipherKey, userPassword);
        return fileCipherKey + " " + userPassword;
    }
}
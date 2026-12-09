package org.fmm.librosparroquiales.db.h2.bootstrap;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.fmm.librosparroquiales.db.h2.EncryptedKeyStore;
import org.fmm.librosparroquiales.db.h2.EncryptedKeyStore.DatabaseCredentials;
import org.fmm.librosparroquiales.db.h2.H2EncryptedDatabaseInitializer;
import org.fmm.librosparroquiales.ui.MasterPasswordDialog;

import javafx.stage.Stage;

public final class H2PrepareProperties {

    private static final String DB_BASE_NAME = "db";
    private static final String KEY_FILE_NAME = "db-keys.enc";
    private static final String DB_USER = "sa";

    private H2PrepareProperties() {
    }

    public static Path resolveAppDataDir() {
        String os = System.getProperty("os.name", "").toLowerCase();
        String userHome = System.getProperty("user.home");
        if (os.contains("win")) {
            String localAppData = System.getenv("LOCALAPPDATA");
            Path base = (localAppData != null && !localAppData.isBlank())
                    ? Paths.get(localAppData)
                    : Paths.get(userHome, "AppData", "Local");
            return base.resolve("librosparroquiales");
        }
        return Paths.get(userHome, ".local", "share", "librosparroquiales");
    }

    /**
     * Ejecuta el flujo completo antes de crear el contexto de Spring Boot.
     * Devuelve un mapa con las propiedades de datasource H2 o Optional.empty() si el usuario cancela.
     */
    public static Optional<Map<String, Object>> prepareDatasourceProperties(Stage primaryStage) {
        Path dataDir = resolveAppDataDir();
        Path dbFile = dataDir.resolve(DB_BASE_NAME + ".mv.db");
        Path keyFile = dataDir.resolve(KEY_FILE_NAME);

        boolean firstSetup = !Files.exists(dbFile) || !Files.exists(keyFile);

        if (firstSetup) {
            Optional<char[]> masterPassOpt = MasterPasswordDialog.promptForNewPassword(primaryStage);
            if (masterPassOpt.isEmpty()) {
                return Optional.empty();
            }

            char[] masterPass = masterPassOpt.get();
            try {
                DatabaseCredentials creds = EncryptedKeyStore.generateRandomCredentials();
                EncryptedKeyStore.saveEncrypted(keyFile, masterPass, creds);

                String jdbcUrl = H2EncryptedDatabaseInitializer.ensureDatabaseExistsAndInitialized(
                        dataDir,
                        DB_BASE_NAME,
                        DB_USER,
                        creds.fileCipherKey(),
                        creds.userPassword()
                );

                return Optional.of(toSpringProperties(jdbcUrl, DB_USER, creds.combinedH2Password()));
            } catch (Exception ex) {
                MasterPasswordDialog.showError(
                        "Error al inicializar la base de datos",
                        "No se pudo crear o cifrar la base de datos: " + ex.getMessage()
                );
                return Optional.empty();
            } finally {
                Arrays.fill(masterPass, '\0');
            }
        }

        // Base de datos ya existente: permitir reintentos si falla la contraseña maestra
        while (true) {
            Optional<char[]> masterPassOpt = MasterPasswordDialog.promptForExistingPassword();
            if (masterPassOpt.isEmpty()) {
                return Optional.empty();
            }

            char[] masterPass = masterPassOpt.get();
            try {
                DatabaseCredentials creds = EncryptedKeyStore.loadAndDecrypt(keyFile, masterPass);
                String jdbcUrl = H2EncryptedDatabaseInitializer.buildEncryptedJdbcUrl(dataDir, DB_BASE_NAME);
                return Optional.of(toSpringProperties(jdbcUrl, DB_USER, creds.combinedH2Password()));
            } catch (Exception ex) {
                MasterPasswordDialog.showError(
                        "Acceso denegado",
                        "Contraseña maestra incorrecta o fichero de claves dañado."
                );
            } finally {
                Arrays.fill(masterPass, '\0');
            }
        }
    }

    private static Map<String, Object> toSpringProperties(String jdbcUrl, String username, String combinedPassword) {
        Map<String, Object> props = new HashMap<>();
        props.put("spring.datasource.url", jdbcUrl);
        props.put("spring.datasource.username", username);
        props.put("spring.datasource.password", combinedPassword);
        props.put("spring.datasource.driver-class-name", "org.h2.Driver");
        return props;
    }
}
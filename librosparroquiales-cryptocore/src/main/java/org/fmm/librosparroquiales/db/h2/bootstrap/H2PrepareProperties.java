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

    private static Map<String, Object> toSpringProperties(String jdbcUrl, String username, String combinedPassword) {
        Map<String, Object> props = new HashMap<>();
        props.put("spring.datasource.url", jdbcUrl);
        props.put("spring.datasource.username", username);
        props.put("spring.datasource.password", combinedPassword);
        props.put("spring.datasource.driver-class-name", "org.h2.Driver");
        return props;
    }
}
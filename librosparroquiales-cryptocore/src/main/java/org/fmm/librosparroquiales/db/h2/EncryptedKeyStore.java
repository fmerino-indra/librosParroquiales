package org.fmm.librosparroquiales.db.h2;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public class EncryptedKeyStore {

    private static final int SALT_LENGTH = 16;
    private static final int IV_LENGTH = 12;
    private static final int GCM_TAG_BITS = 128;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int PBKDF2_ITERATIONS = 210_000;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public record DatabaseCredentials(String fileCipherKey, String userPassword) {
        public String combinedH2Password() {
            return H2EncryptedDatabaseInitializer.formatCombinedPassword(fileCipherKey, userPassword);
        }
    }

    public static DatabaseCredentials generateRandomCredentials() {
        String cipherKey = randomToken("K", 24); // Empieza con letra -> cumple requisito de H2 CIPHER
        String userPass = randomToken("U", 24);
        return new DatabaseCredentials(cipherKey, userPass);
    }

    public static void saveEncrypted(Path keyFile, char[] masterPassword, DatabaseCredentials creds)
            throws Exception {
        byte[] plainBytes = (creds.fileCipherKey() + "\n" + creds.userPassword())
                .getBytes(StandardCharsets.UTF_8);

        byte[] salt = new byte[SALT_LENGTH];
        byte[] iv = new byte[IV_LENGTH];
        SECURE_RANDOM.nextBytes(salt);
        SECURE_RANDOM.nextBytes(iv);

        SecretKey aesKey = deriveKey(masterPassword, salt);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, aesKey, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] cipherText = cipher.doFinal(plainBytes);

            ByteBuffer buffer = ByteBuffer.allocate(SALT_LENGTH + IV_LENGTH + cipherText.length);
            buffer.put(salt);
            buffer.put(iv);
            buffer.put(cipherText);

            Files.createDirectories(keyFile.getParent());
            Files.write(keyFile, buffer.array());
        } finally {
            Arrays.fill(plainBytes, (byte) 0);
        }
    }

    public static DatabaseCredentials loadAndDecrypt(Path keyFile, char[] masterPassword)
            throws Exception {
        byte[] fileBytes = Files.readAllBytes(keyFile);
        if (fileBytes.length <= SALT_LENGTH + IV_LENGTH) {
            throw new IllegalArgumentException("Fichero de claves corrupto o incompleto");
        }

        byte[] salt = Arrays.copyOfRange(fileBytes, 0, SALT_LENGTH);
        byte[] iv = Arrays.copyOfRange(fileBytes, SALT_LENGTH, SALT_LENGTH + IV_LENGTH);
        byte[] cipherText = Arrays.copyOfRange(fileBytes, SALT_LENGTH + IV_LENGTH, fileBytes.length);

        SecretKey aesKey = deriveKey(masterPassword, salt);
        byte[] plainBytes = null;
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, aesKey, new GCMParameterSpec(GCM_TAG_BITS, iv));
            plainBytes = cipher.doFinal(cipherText);

            String decoded = new String(plainBytes, StandardCharsets.UTF_8);
            String[] parts = decoded.split("\n", 2);
            if (parts.length != 2) {
                throw new IllegalStateException("Formato de credenciales descifradas inválido");
            }
            return new DatabaseCredentials(parts[0], parts[1]);
        } finally {
            Arrays.fill(salt, (byte) 0);
            Arrays.fill(iv, (byte) 0);
            Arrays.fill(cipherText, (byte) 0);
            if (plainBytes != null) {
                Arrays.fill(plainBytes, (byte) 0);
            }
        }
    }

    private static SecretKey deriveKey(char[] masterPassword, byte[] salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(masterPassword, salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS);
        byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        try {
            return new SecretKeySpec(keyBytes, "AES");
        } finally {
            Arrays.fill(keyBytes, (byte) 0);
        }
    }

    private static String randomToken(String prefix, int randomLength) {
        final String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
        StringBuilder sb = new StringBuilder(prefix.length() + randomLength);
        sb.append(prefix);
        for (int i = 0; i < randomLength; i++) {
            sb.append(chars.charAt(SECURE_RANDOM.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
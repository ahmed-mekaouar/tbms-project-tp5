package tbms.crypto;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.nio.file.*;
import java.security.*;
import java.util.Base64;

public class AesEncryption {

    private static final String ALGORITHM    = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int    GCM_TAG_LENGTH = 128;
    private static final int    IV_LENGTH_BYTE = 12;
    private static final String KEY_FILE       = "resources/aes.key";

    public static SecretKey loadOrGenerateKey() throws Exception {
        Path keyPath = Path.of(KEY_FILE);
        if (Files.exists(keyPath)) {
            String encoded = Files.readString(keyPath).trim();
            if (!encoded.isEmpty()) {
                try {
                    byte[] keyBytes = Base64.getDecoder().decode(encoded);
                    // Accept only standard AES key sizes.
                    if (keyBytes.length == 16 || keyBytes.length == 24 || keyBytes.length == 32) {
                        return new SecretKeySpec(keyBytes, ALGORITHM);
                    }
                } catch (IllegalArgumentException ignored) {
                    // Invalid Base64 key file; regenerate below.
                }
            }
        }

        Path parent = keyPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        KeyGenerator kg = KeyGenerator.getInstance(ALGORITHM);
        kg.init(256);
        SecretKey key = kg.generateKey();
        Files.writeString(keyPath,
            Base64.getEncoder().encodeToString(key.getEncoded()));
        return key;
    }

    public static String encrypt(String plaintext, SecretKey key) throws Exception {
        byte[] iv = new byte[IV_LENGTH_BYTE];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
        byte[] ciphertext = cipher.doFinal(plaintext.getBytes("UTF-8"));

        byte[] combined = new byte[IV_LENGTH_BYTE + ciphertext.length];
        System.arraycopy(iv, 0, combined, 0, IV_LENGTH_BYTE);
        System.arraycopy(ciphertext, 0, combined, IV_LENGTH_BYTE, ciphertext.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    public static String decrypt(String base64Ciphertext, SecretKey key) throws Exception {
        byte[] combined = Base64.getDecoder().decode(base64Ciphertext);
        byte[] iv = new byte[IV_LENGTH_BYTE];
        System.arraycopy(combined, 0, iv, 0, IV_LENGTH_BYTE);
        byte[] ciphertext = new byte[combined.length - IV_LENGTH_BYTE];
        System.arraycopy(combined, IV_LENGTH_BYTE, ciphertext, 0, ciphertext.length);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
        return new String(cipher.doFinal(ciphertext), "UTF-8");
    }
}
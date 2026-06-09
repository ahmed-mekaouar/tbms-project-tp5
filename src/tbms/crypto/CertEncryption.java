package tbms.crypto;

import java.io.*;
import java.security.*;
import java.security.cert.*;
import java.util.Base64;
import javax.crypto.*;

public class CertEncryption {

    private static final String KEY_ALIAS    = "tbms-client";
    private static final String KEYSTORE_PWD = "changeit";
    private static final String KEYSTORE_PATH = "resources/client.keystore.p12";
    private static final String CERT_PATH     = "resources/client.cer";

    public static PrivateKey loadPrivateKey() throws Exception {
        KeyStore ks = KeyStore.getInstance("PKCS12");
        try (FileInputStream fis = new FileInputStream(KEYSTORE_PATH)) {
            ks.load(fis, KEYSTORE_PWD.toCharArray());
        }
        return (PrivateKey) ks.getKey(KEY_ALIAS, KEYSTORE_PWD.toCharArray());
    }

    public static PublicKey loadPublicKey() throws Exception {
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        try (FileInputStream fis = new FileInputStream(CERT_PATH)) {
            return cf.generateCertificate(fis).getPublicKey();
        }
    }

    public static String encryptWithPrivateKey(String plaintext, PrivateKey privateKey)
            throws Exception {
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, privateKey);
        byte[] encrypted = cipher.doFinal(plaintext.getBytes("UTF-8"));
        return Base64.getEncoder().encodeToString(encrypted);
    }

    public static String decryptWithPublicKey(String base64Ciphertext, PublicKey publicKey)
            throws Exception {
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.DECRYPT_MODE, publicKey);
        byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(base64Ciphertext));
        return new String(decrypted, "UTF-8");
    }
}
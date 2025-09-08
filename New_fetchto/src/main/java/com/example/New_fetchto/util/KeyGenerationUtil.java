package com.example.New_fetchto.util;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;

public class KeyGenerationUtil {
    private static final int AES_KEY_SIZE = 256;
    private static final int HMAC_KEY_SIZE = 256;

    public static SecretKey generateAESKey() throws NoSuchAlgorithmException {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(AES_KEY_SIZE);
        return keyGen.generateKey();
    }

    public static SecretKey generateHMACKey() throws NoSuchAlgorithmException {
        KeyGenerator keyGen = KeyGenerator.getInstance("HmacSHA256");
        keyGen.init(HMAC_KEY_SIZE);
        return keyGen.generateKey();
    }
}
package com.example.New_fetchto.util;

import com.example.New_fetchto.dto.EncryptionResult;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class AESUtil {
    private static final int AES_KEY_SIZE = 256;
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128; // In bits, so 16 bytes


    public static EncryptionResult encrypt(String plaintext, SecretKey secretKey) throws NoSuchAlgorithmException, InvalidKeyException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException, Exception {
        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmSpec);

        byte[] ciphertextWithTag = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

        int tagLengthBytes = GCM_TAG_LENGTH / 8;
        int ciphertextLength = ciphertextWithTag.length - tagLengthBytes;

        byte[] ciphertext = new byte[ciphertextLength];
        byte[] tag = new byte[tagLengthBytes];

        System.arraycopy(ciphertextWithTag, 0, ciphertext, 0, ciphertextLength);
        System.arraycopy(ciphertextWithTag, ciphertextLength, tag, 0, tagLengthBytes);

        return new EncryptionResult(iv, tag, ciphertext);
    }


    public static String decryptCombined(String ivBase64, String ciphertextWithTagBase64, SecretKey secretKey) throws Exception {
        byte[] iv = Base64.getDecoder().decode(ivBase64);
        byte[] ciphertextWithTag = Base64.getDecoder().decode(ciphertextWithTagBase64);

        if (iv.length != GCM_IV_LENGTH) {
            throw new IllegalArgumentException("Invalid IV length. Expected " + GCM_IV_LENGTH + " bytes, got " + iv.length);
        }

        int tagLengthBytes = GCM_TAG_LENGTH / 8; // 128 bits / 8 = 16 bytes
        if (ciphertextWithTag.length < tagLengthBytes) {
            throw new IllegalArgumentException("Ciphertext is too short to contain the GCM tag. Minimum expected length: " + tagLengthBytes);
        }


        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv); // GCM_TAG_LENGTH is in bits
        cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec);

        byte[] decrypted = cipher.doFinal(ciphertextWithTag); // Pass the combined bytes directly
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    // --- HMAC Calculation method for the PHP sender's format ---
    /**
     * Calculates HMAC-SHA256 signature, matching the PHP sender's data for signing.
     * PHP signs: base64_encode($iv) . base64_encode($combined_ciphertext_and_tag)
     *
     * @param hmacKeyBytes The raw HMAC key bytes (decoded from Base64).
     * @param ivBase64 The Base64 encoded Initialization Vector.
     * @param combinedCiphertextAndTagBase64 The Base64 encoded combined ciphertext and tag.
     * @return The Base64 encoded HMAC signature.
     * @throws Exception if HMAC calculation fails.
     */
    public static String calculateHmac(byte[] hmacKeyBytes, String ivBase64, String combinedCiphertextAndTagBase64) throws Exception {
        if (hmacKeyBytes == null || hmacKeyBytes.length == 0) {
            throw new IllegalArgumentException("HMAC key cannot be null or empty.");
        }
        Mac sha256Hmac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(hmacKeyBytes, "HmacSHA256");
        sha256Hmac.init(secretKeySpec);

        String dataToSign = ivBase64 + combinedCiphertextAndTagBase64;
        System.out.println("Received IV (Base64): " + ivBase64);
        System.out.println("Received Ciphertext (Base64): " + combinedCiphertextAndTagBase64);
        System.out.println("dataToSign: " + dataToSign);
        byte[] signatureBytes = sha256Hmac.doFinal(dataToSign.getBytes(StandardCharsets.UTF_8));
        String calculatedHmac = Base64.getEncoder().encodeToString(signatureBytes);
        System.out.println("Calculated HMAC (Java): " + calculatedHmac);
        return calculatedHmac;
    }


    public static boolean secureCompare(String a, String b) {
        if (a == null || b == null) {
            return false;
        }

        return MessageDigest.isEqual(
                Base64.getDecoder().decode(a.trim()),
                Base64.getDecoder().decode(b.trim())
        );

    }
}
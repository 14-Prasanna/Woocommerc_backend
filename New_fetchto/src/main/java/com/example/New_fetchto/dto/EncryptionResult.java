package com.example.New_fetchto.dto;

import lombok.Data;

@Data
public class EncryptionResult {
    private byte[] iv;
    private byte[] tag;
    private byte[] ciphertext;

    public EncryptionResult(byte[] iv, byte[] tag, byte[] ciphertext) {
        this.iv = iv;
        this.tag = tag;
        this.ciphertext = ciphertext;
    }
}
<?php
/**
 * Encryption utilities for AES-GCM-256 with HMAC.
 */

class Fetchto_Encryption {
    public function encrypt($data, $secret_key_b64, $hmac_key_b64) {
        $secret_key = base64_decode($secret_key_b64);
        $hmac_key = base64_decode($hmac_key_b64);

        if (strlen($secret_key) !== 32) {
            throw new Exception('Invalid secret key length');
        }

        $iv = openssl_random_pseudo_bytes(12);
        $tag = ''; // Will be filled by openssl_encrypt
        $ciphertext = openssl_encrypt(
            $data,
            'aes-256-gcm',
            $secret_key,
            OPENSSL_RAW_DATA, // Return raw binary data
            $iv,
            $tag // Output parameter for the authentication tag
        );

        if ($ciphertext === false) {
            throw new Exception('Encryption failed: ' . openssl_error_string());
        }

        // Combine ciphertext and tag (tag is 16 bytes for AES-256-GCM)
        $combined = $ciphertext . $tag;
        $iv_b64 = base64_encode($iv);
        $combined_b64 = base64_encode($combined);

        // HMAC on iv + combined (as string concat, Base64-encoded)
        $hmac_input = $iv_b64 . $combined_b64;
        $hmac = hash_hmac('sha256', $hmac_input, $hmac_key, true);
        $hmac_b64 = base64_encode($hmac);

        return [
            'ciphertext' => $combined_b64, // Send combined (ciphertext + tag) as ciphertext
            'iv' => $iv_b64,
            'hmac_signature' => $hmac_b64,
        ];
    }

    public function decrypt($iv_b64, $combined_b64, $hmac_b64, $secret_key_b64, $hmac_key_b64) {
        $secret_key = base64_decode($secret_key_b64);
        $hmac_key = base64_decode($hmac_key_b64);
        $iv = base64_decode($iv_b64);
        $combined = base64_decode($combined_b64);

        if (strlen($secret_key) !== 32 || strlen($iv) !== 12) {
            throw new Exception('Invalid key or IV');
        }

        // Validate HMAC
        $hmac_input = $iv_b64 . $combined_b64;
        $calculated_hmac = hash_hmac('sha256', $hmac_input, $hmac_key, true);
        $received_hmac = base64_decode($hmac_b64);

        if (!$this->secure_compare($calculated_hmac, $received_hmac)) {
            throw new Exception('HMAC verification failed');
        }

        // Split combined into ciphertext and tag (tag is 16 bytes)
        $tag_length = 16;
        $ciphertext = substr($combined, 0, -$tag_length);
        $tag = substr($combined, -$tag_length);

        $decrypted = openssl_decrypt(
            $ciphertext,
            'aes-256-gcm',
            $secret_key,
            OPENSSL_RAW_DATA,
            $iv,
            $tag // Provide the tag for validation
        );

        if ($decrypted === false) {
            throw new Exception('Decryption failed: ' . openssl_error_string());
        }

        return $decrypted;
    }

    private function secure_compare($a, $b) {
        if (strlen($a) !== strlen($b)) {
            return false;
        }
        $result = 0;
        for ($i = 0; $i < strlen($a); $i++) {
            $result |= ord($a[$i]) ^ ord($b[$i]);
        }
        return $result === 0;
    }
}
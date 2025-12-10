package com.swift.encrypt.crypto;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

public class LAUGenerator {

    /**
     * Generate LAU using HMAC-SHA256 (Hash-Based Message Authentication Code)
     * This is the standard LAU method for SWIFT XML files
     * 
     * @param xml The XML content to sign
     * @param lauKey The LAU key (integrity key) - must be 32 bytes (256 bits) for AES-256
     * @return LAU value as hexadecimal string
     * @throws Exception
     */
    public static String generateLAU(String xml, String lauKey) throws Exception {
        // Create HMAC-SHA256 instance
        Mac mac = Mac.getInstance("HmacSHA256");
        
        // Convert key to bytes (ensure it's exactly 32 bytes for AES-256)
        byte[] keyBytes = lauKey.getBytes(StandardCharsets.UTF_8);
        
        // If key is not 32 bytes, pad or truncate to 32 bytes
        if (keyBytes.length != 32) {
            byte[] adjustedKey = new byte[32];
            if (keyBytes.length < 32) {
                // Pad with zeros if shorter
                System.arraycopy(keyBytes, 0, adjustedKey, 0, keyBytes.length);
            } else {
                // Truncate if longer
                System.arraycopy(keyBytes, 0, adjustedKey, 0, 32);
            }
            keyBytes = adjustedKey;
        }
        
        SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, "HmacSHA256");
        mac.init(secretKeySpec);
        
        // Compute HMAC of the XML content
        byte[] hmacBytes = mac.doFinal(xml.getBytes(StandardCharsets.UTF_8));
        
        // Convert to HEX string
        StringBuilder hexString = new StringBuilder();
        for (byte b : hmacBytes) {
            hexString.append(String.format("%02X", b));
        }
        
        return hexString.toString();
    }
}


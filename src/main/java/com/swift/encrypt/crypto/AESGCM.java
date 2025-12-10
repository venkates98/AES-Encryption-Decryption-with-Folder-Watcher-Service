package com.swift.encrypt.crypto;

import java.io.InputStream;
import java.io.OutputStream;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class AESGCM {

    public static final int AES_KEY_SIZE = 256;
    public static final int IV_LENGTH = 12;
    public static final int GCM_TAG_LENGTH = 16;

    public void encrypt(String keyString, InputStream input, OutputStream out) throws Exception {
        SecureRandom random = SecureRandom.getInstanceStrong();
        final byte[] iv = new byte[IV_LENGTH];
        random.nextBytes(iv);

        SecretKey key = new SecretKeySpec(keyString.getBytes(), 0, keyString.length(), "AES");

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding", "SunJCE");
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH * 8, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        out.write(iv);

        CipherOutputStream cos = new CipherOutputStream(out, cipher);
        byte[] buffer = new byte[1024 * 1024];
        int len;
        while ((len = input.read(buffer)) != -1) {
            cos.write(buffer, 0, len);
        }
        cos.flush();
        cos.close();
    }

    public void decrypt(String keyString, InputStream input, OutputStream out) throws Exception {
        // Read the IV at the beginning of the file (first 12 Bytes)
        final byte[] iv = new byte[IV_LENGTH];
        int bytesRead = 0;
        while (bytesRead < IV_LENGTH) {
            int n = input.read(iv, bytesRead, IV_LENGTH - bytesRead);
            if (n == -1) {
                throw new Exception("Unexpected end of stream while reading IV");
            }
            bytesRead += n;
        }

        SecretKey key = new SecretKeySpec(keyString.getBytes(), 0, keyString.length(), "AES");

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding", "SunJCE");
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH * 8, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        CipherInputStream cis = new CipherInputStream(input, cipher);
        byte[] buffer = new byte[1024 * 1024];
        int len;
        while ((len = cis.read(buffer)) != -1) {
            out.write(buffer, 0, len);
        }
        out.flush();
        out.close();
        cis.close();
    }
}


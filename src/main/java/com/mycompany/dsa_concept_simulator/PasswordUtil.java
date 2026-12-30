/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;


public final class PasswordUtil {
    private static final int ITERATIONS = 210_000;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_LENGTH_BYTES = 16;

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
       
    }

    public static String hashPassword(char[] password)
            throws GeneralSecurityException {
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        byte[] salt = new byte[SALT_LENGTH_BYTES];
        RANDOM.nextBytes(salt);

        byte[] hash = deriveKey(
            password,
            salt,
            ITERATIONS,
            KEY_LENGTH_BITS
        );

        try {
            return ITERATIONS + ":"
                + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);
        } finally {
            java.util.Arrays.fill(hash, (byte) 0);
        }
    }

    public static boolean verifyPassword(
            char[] password,
            String storedHash) throws GeneralSecurityException {

        if (password == null || storedHash == null) {
            return false;
        }

        String[] parts = storedHash.split(":", -1);
        if (parts.length != 3) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parts[0]);

           
            if (iterations < 10_000 || iterations > 1_000_000) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[2]);

            if (salt.length < SALT_LENGTH_BYTES || expectedHash.length == 0) {
                return false;
            }

            byte[] actualHash = deriveKey(
                password,
                salt,
                iterations,
                expectedHash.length * 8
            );

            try {
                return MessageDigest.isEqual(expectedHash, actualHash);
            } finally {
                java.util.Arrays.fill(actualHash, (byte) 0);
                java.util.Arrays.fill(expectedHash, (byte) 0);
            }

        }catch (IllegalArgumentException ex) 
        {
            return false;
        }
    }

    private static byte[] deriveKey(
            char[] password,
            byte[] salt,
            int iterations,
            int keyLengthBits) throws GeneralSecurityException {

        PBEKeySpec spec = new PBEKeySpec(
            password,
            salt,
            iterations,
            keyLengthBits
        );

        try {
            SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
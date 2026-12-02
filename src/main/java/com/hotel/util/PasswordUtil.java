package com.hotel.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hachage des mots de passe avec PBKDF2 (fourni par le JDK, aucune librairie externe).
 * Format stocké : iterations:sel(base64):hash(base64)
 */
public final class PasswordUtil {
    private static final int ITERATIONS = 65_536;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() { }

    public static String hash(String motDePasse) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(motDePasse.toCharArray(), salt, ITERATIONS);
        return ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt)
                + ":" + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verify(String motDePasse, String stocke) {
        if (motDePasse == null || stocke == null) return false;
        String[] parts = stocke.split(":");
        if (parts.length != 3) return false;
        int iterations = Integer.parseInt(parts[0]);
        byte[] salt = Base64.getDecoder().decode(parts[1]);
        byte[] attendu = Base64.getDecoder().decode(parts[2]);
        byte[] calcule = pbkdf2(motDePasse.toCharArray(), salt, iterations);
        return MessageDigest.isEqual(attendu, calcule); // comparaison à temps constant
    }

    private static byte[] pbkdf2(char[] mdp, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(mdp, salt, iterations, KEY_LENGTH);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Hachage impossible", e);
        }
    }

    /** Génère un hash à coller dans le script SQL (étape 3) : java PasswordUtil motdepasse */
    public static void main(String[] args) {
        for (String a : args) System.out.println(a + " -> " + hash(a));
    }
}

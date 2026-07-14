package com.emp.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class GenerateHash {
    public static void main(String[] args) {
        String password = "admin123";
        String hash = BCrypt.withDefaults().hashToString(12, password.toCharArray());
        System.out.println("Password: " + password);
        System.out.println("Hash: " + hash);

        // Verify
        boolean verified = BCrypt.verifyer().verify(password.toCharArray(), hash).verified;
        System.out.println("Verified: " + verified);
    }
}

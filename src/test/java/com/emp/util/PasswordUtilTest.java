package com.emp.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashProducesSaltedPbkdf2AndVerifies() {
        String h1 = PasswordUtil.hash("SecurePass!2026");
        String h2 = PasswordUtil.hash("SecurePass!2026");

        assertNotEquals(h1, h2, "Each hash should use a fresh random salt");
        assertTrue(PasswordUtil.isHashed(h1));
        assertFalse(PasswordUtil.needsRehash(h1));
        assertTrue(PasswordUtil.verify("SecurePass!2026", h1));
        assertFalse(PasswordUtil.verify("WrongPass", h1));
    }

    @Test
    void legacyPlaintextVerifiesAndFlagsRehash() {
        assertTrue(PasswordUtil.verify("admin123", "admin123"));
        assertFalse(PasswordUtil.verify("wrong", "admin123"));
        assertTrue(PasswordUtil.needsRehash("admin123"));
        assertFalse(PasswordUtil.verify(null, "admin123"));
        assertFalse(PasswordUtil.verify("admin123", ""));
    }
}

package com.aor.pocketgit.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CredentialCryptoTest {

    @Test
    public void isEncryptedDetectsPrefix() {
        assertTrue(CredentialCrypto.isEncrypted("ENC1:abc123"));
        assertFalse(CredentialCrypto.isEncrypted("plaintext"));
        assertFalse(CredentialCrypto.isEncrypted(null));
        assertFalse(CredentialCrypto.isEncrypted(""));
    }

    @Test
    public void legacyPlaintextPassesThroughDecrypt() {
        assertEquals("hunter2", CredentialCrypto.decrypt("hunter2"));
        assertNull(CredentialCrypto.decrypt(null));
        assertEquals("", CredentialCrypto.decrypt(""));
    }

    @Test
    public void encryptNeverDoubleEncryptsOrTouchesEmpty() {
        assertEquals("ENC1:abc123", CredentialCrypto.encrypt("ENC1:abc123"));
        assertNull(CredentialCrypto.encrypt(null));
        assertEquals("", CredentialCrypto.encrypt(""));
    }
}

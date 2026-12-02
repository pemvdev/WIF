package com.example.wif.domain

import com.example.wif.data.Pbkdf2PasswordHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {
    @Test
    fun saltedHashesVerifyUnicodeAndRejectOtherPasswords() {
        val hasher = Pbkdf2PasswordHasher()
        val first = hasher.create("user", "SenhaSeguraÇ2026")
        val second = hasher.create("user", "SenhaSeguraÇ2026")
        assertNotEquals(first.salt, second.salt)
        assertNotEquals(first.hash, second.hash)
        assertTrue(hasher.matches("SenhaSeguraÇ2026", first))
        assertFalse(hasher.matches("SenhaErrada", first))
        assertFalse(hasher.matches("SenhaErrada", first.copy(hash = "corrompido")))
    }
}

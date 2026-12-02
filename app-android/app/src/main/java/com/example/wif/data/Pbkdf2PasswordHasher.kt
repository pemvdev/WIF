package com.example.wif.data

import com.example.wif.domain.auth.PasswordCredential
import com.example.wif.domain.auth.PasswordHasher
import java.security.MessageDigest
import java.security.SecureRandom
import org.bouncycastle.crypto.digests.SHA256Digest
import org.bouncycastle.crypto.generators.PKCS5S2ParametersGenerator
import org.bouncycastle.crypto.params.KeyParameter

class Pbkdf2PasswordHasher : PasswordHasher {
    override fun create(userId: String, password: String): PasswordCredential {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }.toHex()
        return PasswordCredential(userId, salt, derive(password, salt).toHex())
    }

    override fun matches(password: String, credential: PasswordCredential): Boolean {
        if (!credential.salt.matches(Regex("[0-9a-f]{32}")) || !credential.hash.matches(Regex("[0-9a-f]{64}"))) return false
        return MessageDigest.isEqual(derive(password, credential.salt), credential.hash.fromHex())
    }

    private fun derive(password: String, salt: String): ByteArray {
        val bytes = password.toByteArray(Charsets.UTF_8)
        return try {
            val generator = PKCS5S2ParametersGenerator(SHA256Digest())
            generator.init(bytes, salt.fromHex(), 600_000)
            (generator.generateDerivedParameters(256) as KeyParameter).key
        } finally {
            bytes.fill(0)
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
    private fun String.fromHex(): ByteArray = chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}

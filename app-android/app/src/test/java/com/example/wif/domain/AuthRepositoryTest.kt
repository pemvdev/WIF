package com.example.wif.domain

import com.example.wif.domain.auth.AuthRepository
import com.example.wif.domain.auth.LocalAuthRepository
import com.example.wif.domain.auth.PasswordCredential
import com.example.wif.domain.auth.PasswordHasher

import com.example.wif.data.Pbkdf2PasswordHasher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class MemoryDemoStore(initial: DemoData = DemoData()) : DemoStore {
    override val data = MutableStateFlow(initial)
    override suspend fun update(transform: (DemoData) -> DemoData) {
        data.value = transform(data.value)
    }
}

suspend fun AuthRepository.loginAs(role: Role) {
    login(DemoFixtures.users.first { it.role == role }.registration, "ifsp2026")
}

class AuthRepositoryTest {
    @Test
    fun seededAccountsRequirePasswordAndLogoutRevokesSession() = runBlocking<Unit> {
        val auth = LocalAuthRepository(MemoryDemoStore(), Pbkdf2PasswordHasher())
        Role.entries.forEach { role ->
            auth.loginAs(role); assertEquals(
            role,
            auth.requireUser().role
        )
        }
        auth.signOut()
        assertNull(auth.session.value)
        assertThrows(DomainException::class.java) { runBlocking { auth.requireUser() } }
    }

    @Test
    fun invalidCredentialsDoNotCreateSession() = runBlocking<Unit> {
        val auth = LocalAuthRepository(MemoryDemoStore(), Pbkdf2PasswordHasher())
        listOf("", "<script>", "SL9999999", "SL3012456").forEach { registration ->
            assertThrows(
                DomainException::class.java
            ) { runBlocking { auth.login(registration, "SenhaErrada") } }
        }
        assertNull(auth.session.value)
    }

    @Test
    fun inactiveUserCannotLoginOrReuseSession() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.STUDENT)
        store.update { data -> data.copy(users = data.users.map { it.copy(active = false) }) }
        assertThrows(DomainException::class.java) { runBlocking { auth.requireUser() } }
        auth.signOut()
        assertThrows(DomainException::class.java) { runBlocking { auth.loginAs(Role.STUDENT) } }
        assertNull(auth.session.value)
    }

    @Test
    fun repeatedFailuresAreBlockedUntilCooldown() = runBlocking<Unit> {
        var clock = 0L
        val auth = LocalAuthRepository(MemoryDemoStore(), Pbkdf2PasswordHasher()) { clock }
        repeat(5) {
            assertThrows(DomainException::class.java) {
                runBlocking {
                    auth.login(
                        "SL3012456",
                        "SenhaErrada"
                    )
                }
            }
        }
        assertThrows(DomainException::class.java) { runBlocking { auth.loginAs(Role.STUDENT) } }
        clock = 300_001
        auth.login(" sl3012456 ", "ifsp2026")
        assertEquals("student", auth.session.value)
    }

    @Test
    fun logoutDuringVerificationCannotBeOverwrittenByLogin() = runBlocking<Unit> {
        lateinit var auth: LocalAuthRepository
        val hasher = object : PasswordHasher {
            override fun create(userId: String, password: String): PasswordCredential =
                error("Não utilizado")

            override fun matches(password: String, credential: PasswordCredential): Boolean {
                auth.signOut(); return true
            }
        }
        auth = LocalAuthRepository(MemoryDemoStore(), hasher)
        assertThrows(DomainException::class.java) { runBlocking { auth.loginAs(Role.STUDENT) } }
        assertNull(auth.session.value)
    }

}

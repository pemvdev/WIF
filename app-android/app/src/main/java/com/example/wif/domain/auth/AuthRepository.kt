package com.example.wif.domain.auth

import com.example.wif.domain.DemoStore
import com.example.wif.domain.DomainException
import com.example.wif.domain.User
import com.example.wif.domain.ensure

import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

interface AuthRepository {
    val session: StateFlow<String?>
    suspend fun login(registration: String, password: String)
    suspend fun requireUser(): User
    fun signOut()
}

class LocalAuthRepository(
    private val store: DemoStore,
    private val passwordHasher: PasswordHasher,
    private val now: () -> Long = { System.nanoTime() / 1_000_000 }
) : AuthRepository {
    private val currentSession = MutableStateFlow<String?>(null)
    override val session: StateFlow<String?> = currentSession
    private val mutex = Mutex()
    private val generation = AtomicLong()
    private val sessionLock = Any()
    private var failures = 0
    private var blockedUntil = 0L

    override suspend fun login(registration: String, password: String) = mutex.withLock {
        val attemptGeneration =
            synchronized(sessionLock) { currentSession.value = null; generation.get() }
        val normalized = registration.trim().uppercase(Locale.ROOT)
        ensure(
            normalized.matches(Regex("[A-Z]{2}[0-9]{5,10}")) && password.length in 8..128,
            "Prontuário ou senha inválidos."
        )
        ensure(
            blockedUntil == 0L || now() >= blockedUntil,
            "Muitas tentativas. Aguarde cinco minutos e tente novamente."
        )
        val snapshot = store.data.first()
        val user = snapshot.users.firstOrNull { it.registration == normalized && it.active }
        val credential = snapshot.credentials.firstOrNull { it.userId == user?.id }
        val valid = withContext(Dispatchers.Default) {
            passwordHasher.matches(
                password,
                credential ?: LocalAccountFixtures.credentials.first()
            )
        }
        val latest = store.data.first()
        if (!valid || user == null || credential == null || latest.users.none { it == user && it.active } || credential !in latest.credentials) {
            failures++
            if (failures >= 5) {
                blockedUntil = now() + 300_000; failures = 0
            }
            throw DomainException("Prontuário ou senha inválidos.")
        }
        synchronized(sessionLock) {
            ensure(
                generation.get() == attemptGeneration,
                "O acesso foi cancelado. Entre novamente."
            )
            failures = 0
            currentSession.value = user.id
        }
    }

    override suspend fun requireUser(): User {
        val user =
            store.data.first().users.firstOrNull { it.id == currentSession.value && it.active }
        ensure(user != null, "Sua sessão terminou. Entre novamente.")
        return user!!
    }

    override fun signOut() {
        synchronized(sessionLock) { generation.incrementAndGet(); currentSession.value = null }
    }
}

package com.example.wif.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class MemoryDemoStore(initial: DemoData = DemoData()) : DemoStore {
    override val data = MutableStateFlow(initial)
    override suspend fun update(transform: (DemoData) -> DemoData) { data.value = transform(data.value) }
}

class AuthRepositoryTest {
    @Test fun demoSelectsRealProfileAndLogoutRevokesSession() = runBlocking<Unit> {
        val auth = DemoAuthRepository(MemoryDemoStore(), true)
        Role.entries.forEach { role -> auth.enterDemo(role); assertEquals(role, auth.requireUser().role) }
        auth.signOut()
        assertNull(auth.session.value)
        assertThrows(DomainException::class.java) { runBlocking { auth.requireUser() } }
    }
    @Test fun releaseCannotEnterDemo() { assertThrows(DomainException::class.java) { runBlocking { DemoAuthRepository(MemoryDemoStore(), false).enterDemo(Role.CAE) } } }
    @Test fun inactiveUserCannotReuseSession() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = DemoAuthRepository(store, true)
        auth.enterDemo(Role.STUDENT)
        store.update { data -> data.copy(users = data.users.map { it.copy(active = false) }) }
        assertThrows(DomainException::class.java) { runBlocking { auth.requireUser() } }
    }
    @Test fun institutionalLoginNeverCreatesSession() {
        val auth = DemoAuthRepository(MemoryDemoStore(), true)
        listOf("", "<script>", "SL1234567").forEach { registration -> assertThrows(DomainException::class.java) { auth.institutionalLogin(registration, "not-a-real-password") } }
        assertNull(auth.session.value)
    }
}

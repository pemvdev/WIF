package com.example.wif.domain

import com.example.wif.domain.auth.AuthRepository
import com.example.wif.domain.auth.LocalAuthRepository
import com.example.wif.domain.avisos.DemoNoticeReader
import com.example.wif.domain.avisos.DemoNoticeRepository
import com.example.wif.domain.avisos.NoticeCategory
import com.example.wif.domain.avisos.NoticeInput
import com.example.wif.domain.turmas.ClassFixtures
import com.example.wif.domain.turmas.DemoClassRepository
import com.example.wif.domain.usuarios.DemoUserRepository

import com.example.wif.data.Pbkdf2PasswordHasher
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SessionRevocationTest {
    @Test
    fun logoutBeforePersistencePreventsAllPendingMutations() = runBlocking<Unit> {
        val backing = MemoryDemoStore()
        lateinit var auth: AuthRepository
        val store = object : DemoStore {
            override val data = backing.data
            override suspend fun update(transform: (DemoData) -> DemoData) {
                auth.signOut()
                backing.update(transform)
            }
        }
        auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        val operations: List<suspend () -> Unit> = listOf(
            {
                DemoClassRepository(store, auth).save(
                    ClassFixtures.classes.first().copy(name = "Alteração pendente")
                )
            },
            {
                DemoUserRepository(
                    store,
                    auth,
                    Pbkdf2PasswordHasher()
                ).save(DemoFixtures.users.first().copy(name = "Alteração pendente"))
            },
            {
                DemoNoticeRepository(
                    store,
                    auth,
                    MemoryPdfStorage()
                ).save(
                    NoticeInput(
                        category = NoticeCategory.CAMPUS,
                        targetClassId = null,
                        title = "Aviso pendente",
                        message = "Mensagem",
                        publish = true
                    )
                )
            },
            { DemoNoticeReader(store, auth, MemoryPdfStorage()).markRead("campus") },
            { DemoNoticeRepository(store, auth, MemoryPdfStorage()).delete("campus") }
        )
        val original = backing.data.value
        operations.forEach { operation ->
            auth.loginAs(Role.CAE)
            assertThrows(DomainException::class.java) { runBlocking { operation() } }
            assertEquals(original, backing.data.value)
        }
    }
}

package com.example.wif.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first

interface AuthRepository {
    val session: StateFlow<String?>
    suspend fun enterDemo(role: Role)
    suspend fun requireUser(): User
    fun signOut()
    fun institutionalLogin(registration: String, password: String)
}

class DemoAuthRepository(private val store: DemoStore, private val demoEnabled: Boolean) : AuthRepository {
    private val currentSession = MutableStateFlow<String?>(null)
    override val session: StateFlow<String?> = currentSession

    override suspend fun enterDemo(role: Role) {
        ensure(demoEnabled, "Demonstração indisponível nesta versão.")
        val user = store.data.first().users.firstOrNull { it.role == role && it.active }
        ensure(user != null, "Não há usuário ativo para este perfil.")
        currentSession.value = user!!.id
    }

    override suspend fun requireUser(): User {
        ensure(demoEnabled, "A integração institucional ainda não está configurada.")
        val user = store.data.first().users.firstOrNull { it.id == currentSession.value && it.active }
        ensure(user != null, "Sua sessão terminou. Entre novamente.")
        return user!!
    }

    override fun signOut() { currentSession.value = null }

    override fun institutionalLogin(registration: String, password: String) {
        ensure(registration.trim().matches(Regex("(?i)[A-Z]{2}[0-9]{5,10}")), "Informe um prontuário válido, como SL1234567.")
        ensure(password.isNotBlank() && password.length <= 256, "Informe uma senha de até 256 caracteres.")
        throw DomainException("O acesso institucional depende da homologação do SUAP. Nenhuma credencial foi enviada ou armazenada.")
    }
}

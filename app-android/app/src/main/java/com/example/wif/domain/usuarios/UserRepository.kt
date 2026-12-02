package com.example.wif.domain.usuarios

import com.example.wif.domain.DemoStore
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.auth.AuthRepository
import com.example.wif.domain.auth.PasswordHasher
import com.example.wif.domain.ensure
import com.example.wif.domain.turmas.courses

import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.first

interface UserRepository {
    suspend fun list(): List<User>
    suspend fun save(user: User, password: String? = null)
    suspend fun resetPassword(userId: String, password: String)
}

class DemoUserRepository(
    private val store: DemoStore,
    private val auth: AuthRepository,
    private val passwordHasher: PasswordHasher
) : UserRepository {
    override suspend fun list(): List<User> {
        ensure(auth.requireUser().role == Role.CAE, "A gestão de usuários é restrita à CAE.")
        return store.data.first().users
    }

    override suspend fun resetPassword(userId: String, password: String) {
        val session = auth.requireUser()
        ensure(session.role == Role.CAE, "A redefinição de senha é restrita à CAE.")
        ensure(password.length in 8..128, "A senha deve ter de 8 a 128 caracteres.")
        val credential = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            passwordHasher.create(
                userId,
                password
            )
        }
        store.update { data ->
            ensure(
                auth.session.value == session.id && data.users.any { it.id == session.id && it.active && it.role == Role.CAE },
                "A redefinição de senha é restrita à CAE."
            )
            ensure(data.users.any { it.id == userId }, "Usuário não encontrado.")
            data.copy(credentials = data.credentials.filterNot { it.userId == userId } + credential)
        }
    }

    override suspend fun save(user: User, password: String?) {
        val session = auth.requireUser()
        val normalized = user.copy(
            name = user.name.trim(),
            registration = user.registration.trim().uppercase(Locale.ROOT),
            courseIds = when (user.role) {
                Role.CAE -> emptySet(); Role.TEACHER -> user.courseIds; else -> setOf(user.courseId)
            }
        )
        ensure(
            normalized.name.length in 3..100 && normalized.name.none { it.isISOControl() },
            "Informe um nome entre 3 e 100 caracteres."
        )
        ensure(
            normalized.registration.matches(Regex("[A-Z]{2}[0-9]{5,10}")),
            "Informe um prontuário válido, como SL1234567."
        )
        ensure(normalized.role == Role.CAE || (normalized.courseIds.isNotEmpty() && normalized.courseIds.all { it in courses } && normalized.courseId in normalized.courseIds),
            "Selecione cursos válidos para o usuário.")
        ensure(
            normalized.role != Role.STUDENT || normalized.classIds.size == 1,
            "O aluno deve estar vinculado a exatamente uma turma."
        )
        ensure(
            normalized.role != Role.CAE || normalized.classIds.isEmpty(),
            "Este perfil não utiliza vínculos individuais de turma."
        )
        ensure(
            normalized.role != Role.CAE || normalized.courseId.isBlank(),
            "O perfil CAE tem abrangência de campus."
        )
        val newPassword = password?.takeIf { it.isNotEmpty() }
        ensure(
            newPassword == null || newPassword.length in 8..128,
            "A senha deve ter de 8 a 128 caracteres."
        )
        val newCredential = newPassword?.let {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                passwordHasher.create(
                    normalized.id,
                    it
                )
            }
        }
        store.update { data ->
            ensure(auth.session.value == session.id, "Sua sessão terminou. Entre novamente.")
            val actor = data.users.firstOrNull { it.id == session.id && it.active }
            ensure(actor?.role == Role.CAE, "A gestão de usuários é restrita à CAE.")
            val existing = data.users.firstOrNull { it.id == normalized.id }
            if (normalized.id.isNotBlank()) ensure(existing != null, "Usuário não encontrado.")
            ensure(data.users.none {
                it.id != normalized.id && it.registration.equals(
                    normalized.registration,
                    true
                )
            }, "Este prontuário já está cadastrado.")
            ensure(
                normalized.classIds.all { classId -> data.classes.any { it.id == classId && it.courseId in normalized.courseIds } },
                "As turmas devem pertencer ao curso do usuário."
            )
            ensure(
                normalized.classIds.all { id -> data.classes.any { it.id == id && it.active } || id in existing?.classIds.orEmpty() },
                "Novos vínculos exigem uma turma ativa."
            )
            if (normalized.id == actor?.id) ensure(
                normalized.active && normalized.role == Role.CAE,
                "Não é possível desativar ou remover o perfil CAE da própria conta."
            )
            ensure(
                existing != null || newCredential != null,
                "Defina uma senha para o novo usuário."
            )
            val saved = normalized.copy(id = existing?.id ?: UUID.randomUUID().toString())
            data.copy(users = data.users.filterNot { it.id == saved.id } + saved,
                credentials = if (newCredential == null) data.credentials else data.credentials.filterNot { it.userId == saved.id } + newCredential.copy(
                    userId = saved.id
                ),
                membershipChanges = data.membershipChanges + listOfNotNull(
                    membershipChange(
                        existing,
                        saved,
                        actor!!.id,
                        if (existing == null) "Cadastro de usuário" else "Alteração de vínculos pela CAE"
                    )
                ))
        }
    }
}

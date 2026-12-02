package com.example.wif.domain.turmas

import com.example.wif.domain.DemoStore
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.auth.AuthRepository
import com.example.wif.domain.ensure
import com.example.wif.domain.usuarios.membershipChange

import java.util.Calendar
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable

val courses = linkedMapOf(
    "ADS" to "Análise e Desenvolvimento de Sistemas",
    "INFO" to "Informática",
    "SI" to "Sistemas de Informação",
    "ENGSOFT" to "Engenharia de Software",
    "REDES" to "Redes de Computadores",
    "ADM" to "Administração",
    "LOG" to "Logística",
    "MEC" to "Mecânica",
    "ELET" to "Eletrotécnica",
    "EDIF" to "Edificações"
)

@Serializable
enum class ClassState(val label: String) { ACTIVE("Ativa"), INACTIVE("Inativa"), COMPLETED("Concluída") }

@Serializable
data class SchoolClass(
    val id: String,
    val name: String,
    val courseId: String,
    val semester: Int,
    val shift: String,
    val entryYear: Int,
    val active: Boolean = true,
    val state: ClassState = if (active) ClassState.ACTIVE else ClassState.INACTIVE
)

fun canViewClass(user: User, schoolClass: SchoolClass): Boolean = when (user.role) {
    Role.CAE -> true
    Role.COORDINATOR -> schoolClass.courseId in user.courseIds && schoolClass.id in user.classIds
    else -> schoolClass.id in user.classIds
}

fun canManageClass(user: User, schoolClass: SchoolClass): Boolean = user.role == Role.CAE

interface ClassRepository {
    suspend fun list(): List<SchoolClass>
    suspend fun save(schoolClass: SchoolClass)
    suspend fun members(classId: String): List<User>
}

class DemoClassRepository(private val store: DemoStore, private val auth: AuthRepository) :
    ClassRepository {
    override suspend fun list(): List<SchoolClass> {
        val user = auth.requireUser()
        return store.data.first().classes.filter { canViewClass(user, it) }
    }

    override suspend fun members(classId: String): List<User> {
        val actor = auth.requireUser()
        val data = store.data.first()
        val schoolClass = data.classes.firstOrNull { it.id == classId }
        ensure(
            actor.role != Role.STUDENT && schoolClass != null && canViewClass(
                actor,
                schoolClass
            ), "Turma não encontrada ou acesso não permitido."
        )
        return data.users.filter {
            classId in it.classIds && it.role in setOf(
                Role.STUDENT,
                Role.TEACHER
            )
        }.sortedBy { it.name }
    }

    override suspend fun save(schoolClass: SchoolClass) {
        val session = auth.requireUser()
        val normalized = schoolClass.copy(
            name = schoolClass.name.trim(),
            active = schoolClass.active && schoolClass.state == ClassState.ACTIVE,
            state = if (!schoolClass.active && schoolClass.state == ClassState.ACTIVE) ClassState.INACTIVE else schoolClass.state
        )
        ensure(
            normalized.name.length in 3..80 && normalized.name.none { it.isISOControl() },
            "Informe um nome de turma entre 3 e 80 caracteres."
        )
        ensure(normalized.courseId in courses, "Selecione um curso válido.")
        ensure(normalized.semester in 1..12, "O semestre deve estar entre 1 e 12.")
        ensure(
            normalized.shift in listOf("Matutino", "Vespertino", "Noturno", "Integral"),
            "Selecione um turno válido."
        )
        ensure(
            normalized.entryYear in 2000..(Calendar.getInstance().get(Calendar.YEAR) + 1),
            "Informe um ano de ingresso válido."
        )
        store.update { data ->
            ensure(auth.session.value == session.id, "Sua sessão terminou. Entre novamente.")
            val user = data.users.firstOrNull { it.id == session.id && it.active }
            ensure(
                user != null && canManageClass(user, normalized),
                "Você não tem permissão para manter esta turma."
            )
            val existing = data.classes.firstOrNull { it.id == normalized.id }
            if (normalized.id.isNotBlank()) ensure(existing != null, "Turma não encontrada.")
            if (existing != null) {
                ensure(
                    canManageClass(user!!, existing),
                    "Você não tem permissão para manter esta turma."
                )
                ensure(
                    existing.courseId == normalized.courseId,
                    "Não é possível alterar o curso de uma turma existente."
                )
            }
            ensure(data.classes.none {
                it.id != normalized.id && it.courseId == normalized.courseId && it.name.equals(
                    normalized.name,
                    true
                )
            }, "Já existe uma turma com esse nome neste curso.")
            ensure(
                existing?.state != ClassState.COMPLETED || normalized == existing,
                "Turmas concluídas são somente leitura."
            )
            val saved = normalized.copy(id = existing?.id ?: UUID.randomUUID().toString())
            if (!saved.active) ensure(
                data.users.none { it.active && it.role == Role.STUDENT && saved.id in it.classIds },
                "Transfira ou inative os alunos vinculados antes de encerrar a turma."
            )
            val updatedUsers = data.users.map {
                if (!saved.active && it.role == Role.TEACHER && saved.id in it.classIds) it.copy(
                    classIds = it.classIds - saved.id
                ) else it
            }
            val changes = updatedUsers.mapNotNull { next ->
                membershipChange(
                    data.users.first { it.id == next.id },
                    next,
                    user!!.id,
                    "Encerramento da turma ${saved.name}"
                )
            }
            data.copy(classes = data.classes.filterNot { it.id == saved.id } + saved,
                users = updatedUsers,
                membershipChanges = data.membershipChanges + changes)
        }
    }
}

object ClassFixtures {
    val classes = listOf(
        SchoolClass("ads2024", "ADS 2024", "ADS", 6, "Noturno", 2024),
        SchoolClass("ads2025", "ADS 2025", "ADS", 4, "Noturno", 2025),
        SchoolClass("ads2026", "ADS 2026", "ADS", 2, "Noturno", 2026),
        SchoolClass("info2026", "Informática 2026", "INFO", 2, "Integral", 2026)
    )
}

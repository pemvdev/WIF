package com.example.wif.domain

import java.util.Calendar
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable

val courses = mapOf("ADS" to "Análise e Desenvolvimento de Sistemas", "INFO" to "Informática")

@Serializable
data class SchoolClass(val id: String, val name: String, val courseId: String, val semester: Int, val shift: String, val entryYear: Int, val active: Boolean = true)

fun canViewClass(user: User, schoolClass: SchoolClass): Boolean = when (user.role) {
    Role.CAE -> true
    Role.COORDINATOR -> user.courseId == schoolClass.courseId
    else -> schoolClass.id in user.classIds
}

fun canManageClass(user: User, schoolClass: SchoolClass): Boolean = user.role == Role.CAE || (user.role == Role.COORDINATOR && user.courseId == schoolClass.courseId)

interface ClassRepository {
    suspend fun list(): List<SchoolClass>
    suspend fun save(schoolClass: SchoolClass)
}

class DemoClassRepository(private val store: DemoStore, private val auth: AuthRepository) : ClassRepository {
    override suspend fun list(): List<SchoolClass> {
        val user = auth.requireUser()
        return store.data.first().classes.filter { canViewClass(user, it) }
    }

    override suspend fun save(schoolClass: SchoolClass) {
        val session = auth.requireUser()
        val normalized = schoolClass.copy(name = schoolClass.name.trim())
        ensure(normalized.name.length in 3..80 && normalized.name.none { it.isISOControl() }, "Informe um nome de turma entre 3 e 80 caracteres.")
        ensure(normalized.courseId in courses, "Selecione um curso válido.")
        ensure(normalized.semester in 1..12, "O semestre deve estar entre 1 e 12.")
        ensure(normalized.shift in listOf("Matutino", "Vespertino", "Noturno", "Integral"), "Selecione um turno válido.")
        ensure(normalized.entryYear in 2000..(Calendar.getInstance().get(Calendar.YEAR) + 1), "Informe um ano de ingresso válido.")
        store.update { data ->
            ensure(auth.session.value == session.id, "Sua sessão terminou. Entre novamente.")
            val user = data.users.firstOrNull { it.id == session.id && it.active }
            ensure(user != null && canManageClass(user, normalized), "Você não tem permissão para manter esta turma.")
            val existing = data.classes.firstOrNull { it.id == normalized.id }
            if (normalized.id.isNotBlank()) ensure(existing != null, "Turma não encontrada.")
            if (existing != null) {
                ensure(canManageClass(user!!, existing), "Você não tem permissão para manter esta turma.")
                ensure(existing.courseId == normalized.courseId, "Não é possível alterar o curso de uma turma existente.")
            }
            ensure(data.classes.none { it.id != normalized.id && it.courseId == normalized.courseId && it.name.equals(normalized.name, true) }, "Já existe uma turma com esse nome neste curso.")
            val saved = normalized.copy(id = existing?.id ?: UUID.randomUUID().toString())
            data.copy(classes = data.classes.filterNot { it.id == saved.id } + saved)
        }
    }
}

object ClassFixtures {
    val classes = listOf(SchoolClass("ads2024", "ADS 2024", "ADS", 6, "Noturno", 2024), SchoolClass("ads2025", "ADS 2025", "ADS", 4, "Noturno", 2025), SchoolClass("ads2026", "ADS 2026", "ADS", 2, "Noturno", 2026), SchoolClass("info2026", "Informática 2026", "INFO", 2, "Integral", 2026))
}

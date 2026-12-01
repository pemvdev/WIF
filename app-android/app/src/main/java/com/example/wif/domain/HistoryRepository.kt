package com.example.wif.domain

import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable

@Serializable
enum class AcademicStatus(val label: String) { APPROVED("Aprovado"), FAILED("Reprovado"), IN_PROGRESS("Em curso") }

@Serializable
data class SubjectResult(val subject: String, val period: String, val grade: Double?, val attendance: Int, val status: AcademicStatus)

@Serializable
data class AcademicHistory(val studentId: String, val courseId: String, val classId: String, val entryYear: Int, val shift: String, val results: List<SubjectResult>, val updatedAt: Long)

fun canConsultStudent(actor: User, student: User): Boolean {
    if (student.role != Role.STUDENT) return false
    return when (actor.role) {
        Role.STUDENT -> actor.id == student.id
        Role.CAE -> true
        Role.COORDINATOR -> actor.courseId == student.courseId
        Role.TEACHER -> actor.classIds.intersect(student.classIds).isNotEmpty()
    }
}

fun canReadHistory(actor: User, history: AcademicHistory): Boolean = when (actor.role) {
    Role.STUDENT -> actor.id == history.studentId
    Role.CAE -> true
    Role.COORDINATOR -> actor.courseId == history.courseId
    Role.TEACHER -> history.classId in actor.classIds
}

interface HistoryRepository {
    suspend fun students(): List<User>
    suspend fun find(studentId: String): AcademicHistory?
}

class DemoHistoryRepository(private val store: DemoStore, private val auth: AuthRepository) : HistoryRepository {
    override suspend fun students(): List<User> {
        val actor = auth.requireUser()
        return store.data.first().users.filter { canConsultStudent(actor, it) }.sortedBy { it.name }
    }

    override suspend fun find(studentId: String): AcademicHistory? {
        val actor = auth.requireUser()
        val data = store.data.first()
        val student = data.users.firstOrNull { it.id == studentId }
        ensure(student != null && canConsultStudent(actor, student), "Histórico não encontrado ou acesso não permitido.")
        return data.histories.firstOrNull { it.studentId == studentId && canReadHistory(actor, it) }
    }
}

object HistoryFixtures {
    private val results = listOf(
        SubjectResult("Banco de Dados II", "2026 • 2º semestre", 8.5, 94, AcademicStatus.APPROVED),
        SubjectResult("Engenharia de Software", "2026 • 2º semestre", 9.0, 96, AcademicStatus.APPROVED),
        SubjectResult("Redes de Computadores", "2026 • 2º semestre", 7.8, 88, AcademicStatus.APPROVED),
        SubjectResult("Programação Orientada a Objetos", "2026 • 1º semestre", 8.2, 90, AcademicStatus.APPROVED),
        SubjectResult("Projeto Integrador", "2026 • 2º semestre", null, 92, AcademicStatus.IN_PROGRESS)
    )
    val histories = listOf(AcademicHistory("student", "ADS", "ads2024", 2024, "Noturno", results, 1796148000000), AcademicHistory("ads-student", "ADS", "ads2025", 2025, "Noturno", results, 1796148000000), AcademicHistory("other-student", "INFO", "info2026", 2026, "Integral", listOf(SubjectResult("Programação", "2026 • 2º semestre", 8.0, 95, AcademicStatus.APPROVED)), 1796148000000))
}

package com.example.wif.domain

import com.example.wif.domain.auth.LocalAccountFixtures
import com.example.wif.domain.auth.PasswordCredential
import com.example.wif.domain.avisos.Notice
import com.example.wif.domain.avisos.NoticeFixtures
import com.example.wif.domain.historico.AcademicHistory
import com.example.wif.domain.turmas.ClassFixtures
import com.example.wif.domain.turmas.SchoolClass
import com.example.wif.domain.usuarios.MembershipChange

import kotlinx.serialization.Serializable

@Serializable
enum class Role(val label: String) {
    STUDENT("Aluno"), TEACHER("Professor"), COORDINATOR("Coordenador"), CAE(
        "Equipe CAE"
    )
}

@Serializable
data class User(
    val id: String,
    val name: String,
    val registration: String,
    val role: Role,
    val courseId: String,
    val classIds: Set<String>,
    val active: Boolean = true,
    val courseIds: Set<String> = if (courseId.isBlank()) emptySet() else setOf(courseId)
)

@Serializable
data class DemoData(
    val users: List<User> = DemoFixtures.users,
    val classes: List<SchoolClass> = ClassFixtures.classes,
    val notices: List<Notice> = NoticeFixtures.notices,
    val histories: List<AcademicHistory> = emptyList(),
    val credentials: List<PasswordCredential> = LocalAccountFixtures.credentials,
    val notifiedNotices: Map<String, Set<String>> = emptyMap(),
    val membershipChanges: List<MembershipChange> = emptyList(),
    val linkSchemaVersion: Int = 0
)

object DemoFixtures {
    val users = listOf(
        User(
            "student",
            "Mariana Oliveira",
            "SL3012456",
            Role.STUDENT,
            "ADS",
            setOf("ads2024")
        ),
        User(
            "teacher",
            "Ricardo Almeida",
            "SL1023871",
            Role.TEACHER,
            "ADS",
            setOf("ads2024", "ads2025")
        ),
        User(
            "coordinator",
            "Ana Beatriz Costa",
            "SL1021456",
            Role.COORDINATOR,
            "ADS",
            setOf("ads2024", "ads2025", "ads2026")
        ),
        User("cae", "Equipe CAE", "SL1000100", Role.CAE, "", emptySet()),
        User(
            "other-student",
            "Lucas Pereira",
            "SL3012457",
            Role.STUDENT,
            "INFO",
            setOf("info2026")
        ),
        User("ads-student", "João Santos", "SL3012458", Role.STUDENT, "ADS", setOf("ads2025"))
    )
}

class DomainException(message: String) : IllegalArgumentException(message)

fun ensure(condition: Boolean, message: String) {
    if (!condition) throw DomainException(message)
}

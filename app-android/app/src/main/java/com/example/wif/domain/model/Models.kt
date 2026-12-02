package com.example.wif.domain.model

enum class UserRole(val displayName: String, val headerTag: String, val description: String) {
    ALUNO(
        displayName = "Aluno",
        headerTag = "ALUNO",
        description = "Consultar avisos dos seus professores"
    ),
    PROFESSOR(
        displayName = "Professor",
        headerTag = "PROFESSOR",
        description = "Acompanhar turmas e publicar avisos"
    ),
    COORDENADOR(
        displayName = "Coordenador",
        headerTag = "COORDENADOR",
        description = "Gerenciar turmas e avisos do curso"
    ),
    CAE(
        displayName = "Equipe CAE",
        headerTag = "EQUIPE CAE",
        description = "Gerenciar usuários e comunicados"
    );

    companion object {
        fun fromNameOrDefault(name: String): UserRole =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: ALUNO
    }
}

enum class UserStatus(val label: String) {
    ATIVO("Ativo"),
    INATIVO("Inativo");

    companion object {
        fun fromNameOrDefault(name: String): UserStatus =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: ATIVO
    }
}

data class WifUser(
    val id: String = "",
    val name: String,
    val prontuario: String,
    val email: String,
    val role: UserRole,
    val course: String = "Análise e Desenvolvimento de Sistemas",
    val classIds: Set<String> = emptySet(),
    val turmaId: String? = null,
    val turmaName: String? = null,
    val ingressoAno: Int? = null,
    val turno: String? = null,
    val status: UserStatus = UserStatus.ATIVO
) {
    val firstName: String
        get() = name.trim().substringBefore(" ").ifBlank { name }

    val roleAndTurmaHeader: String
        get() = when (role) {
            UserRole.ALUNO -> "${role.headerTag} • ${turmaName ?: "Sem turma"}"
            UserRole.COORDENADOR -> "${role.headerTag} • $course"
            else -> role.headerTag
        }
}

enum class TurmaStatus(val label: String) {
    ATIVA("Ativa"),
    INATIVA("Inativa"),
    CONCLUIDA("Concluída");

    companion object {
        fun fromNameOrDefault(name: String): TurmaStatus =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: ATIVA
    }
}

data class Turma(
    val id: String = "",
    val name: String,
    val course: String,
    val semestre: String,
    val turno: String,
    val anoIngresso: Int,
    val status: TurmaStatus = TurmaStatus.ATIVA,
    val studentCount: Int = 0
) {
    val displayAudience: String
        get() = "$name • $semestre"
}

enum class NoticeCategory(val badgeText: String, val formLabel: String) {
    ALTERACAO_AULA("ALTERAÇÃO DE AULA", "Alteração de aula"),
    REPOSICAO("REPOSIÇÃO", "Reposição / Compensação de falta"),
    CAMPUS("CAMPUS", "Campus / Institucional"),
    ATIVIDADE("ATIVIDADE", "Atividade / Avaliação"),
    ACADEMICO("ACADÊMICO", "Aviso Acadêmico");

    companion object {
        fun fromNameOrDefault(name: String): NoticeCategory =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: ACADEMICO
    }
}

enum class NoticeStatus(val badgeText: String) {
    PUBLICADO("Publicado"),
    RASCUNHO("Rascunho");

    companion object {
        fun fromNameOrDefault(name: String): NoticeStatus =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: PUBLICADO
    }
}

data class Notice(
    val id: String = "",
    val title: String,
    val message: String,
    val category: NoticeCategory,
    val authorId: String,
    val authorName: String,
    val authorRoleLabel: String,
    val targetTurmaId: String?,
    val targetLabel: String,
    val subjectName: String? = null,
    val eventDateLabel: String? = null,
    val eventTimeLabel: String? = null,
    val attachmentName: String? = null,
    val attachmentUri: String? = null,
    val attachmentSizeBytes: Long? = null,
    val notifyRecipients: Boolean = true,
    val status: NoticeStatus = NoticeStatus.PUBLICADO,
    val publishedAtMillis: Long = System.currentTimeMillis(),
    val readCount: Int = 0,
    val totalRecipients: Int = 35,
    val isReadByCurrentUser: Boolean = false,
    val targetTurmaIds: Set<String> = setOfNotNull(targetTurmaId),
    val event: String = "NONE",
    val replacesNoticeId: String? = null,
    val cancelled: Boolean = false,
    val cancellationReason: String? = null,
    val version: Int = 1
)

enum class DisciplineStatus(val label: String) {
    APROVADO("Aprovado"),
    EM_CURSO("Em curso"),
    REPROVADO("Reprovado");

    companion object {
        fun fromNameOrDefault(name: String): DisciplineStatus =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: EM_CURSO
    }
}

data class DisciplineGrade(
    val id: String = "",
    val studentProntuario: String,
    val semesterLabel: String,
    val disciplineName: String,
    val teacherName: String,
    val grade: Double?,
    val attendancePercent: Int,
    val status: DisciplineStatus
)

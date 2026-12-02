package com.example.wif.ui.turmas

import com.example.wif.ui.usuarios.toPresentation

import com.example.wif.domain.model.Turma
import com.example.wif.domain.model.TurmaStatus
import com.example.wif.domain.turmas.SchoolClass
import com.example.wif.domain.User
import com.example.wif.domain.Role
import com.example.wif.domain.turmas.courses

fun SchoolClass.toPresentation(users: List<User>): Turma = Turma(
    id,
    name,
    courses[courseId] ?: courseId,
    "${semester}º semestre",
    shift,
    entryYear,
    when (state) {
        com.example.wif.domain.turmas.ClassState.ACTIVE -> TurmaStatus.ATIVA; com.example.wif.domain.turmas.ClassState.INACTIVE -> TurmaStatus.INATIVA; com.example.wif.domain.turmas.ClassState.COMPLETED -> TurmaStatus.CONCLUIDA
    },
    users.count { it.active && it.role == Role.STUDENT && id in it.classIds })

fun User.withClassInfo(classes: List<SchoolClass>) = toPresentation().let { presentation ->
    val schoolClass = classes.firstOrNull { it.id in classIds }
    presentation.copy(
        turmaName = schoolClass?.name,
        ingressoAno = schoolClass?.entryYear,
        turno = schoolClass?.shift
    )
}

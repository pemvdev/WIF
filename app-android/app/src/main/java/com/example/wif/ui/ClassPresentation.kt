package com.example.wif.ui

import br.edu.ifsp.salto.wif.domain.model.Turma
import br.edu.ifsp.salto.wif.domain.model.TurmaStatus
import com.example.wif.domain.SchoolClass
import com.example.wif.domain.User
import com.example.wif.domain.Role
import com.example.wif.domain.courses

fun SchoolClass.toPresentation(users: List<User>): Turma = Turma(id, name, courses[courseId] ?: courseId, "${semester}º semestre", shift, entryYear, when (state) { com.example.wif.domain.ClassState.ACTIVE -> TurmaStatus.ATIVA; com.example.wif.domain.ClassState.INACTIVE -> TurmaStatus.INATIVA; com.example.wif.domain.ClassState.COMPLETED -> TurmaStatus.CONCLUIDA }, users.count { it.active && it.role == Role.STUDENT && id in it.classIds })

fun User.withClassInfo(classes: List<SchoolClass>) = toPresentation().let { presentation ->
    val schoolClass = classes.firstOrNull { it.id in classIds }
    presentation.copy(turmaName = schoolClass?.name, ingressoAno = schoolClass?.entryYear, turno = schoolClass?.shift)
}

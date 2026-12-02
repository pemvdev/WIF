package com.example.wif.ui

import br.edu.ifsp.salto.wif.domain.java.SuapCredentialsValidator
import br.edu.ifsp.salto.wif.domain.model.UserRole
import br.edu.ifsp.salto.wif.domain.model.UserStatus
import br.edu.ifsp.salto.wif.domain.model.WifUser
import com.example.wif.domain.Role
import com.example.wif.domain.User

fun User.toPresentation(): WifUser = WifUser(id = id, name = name, prontuario = registration, email = SuapCredentialsValidator.buildInstitutionalEmail(registration, role == Role.STUDENT), role = when (role) { Role.STUDENT -> UserRole.ALUNO; Role.TEACHER -> UserRole.PROFESSOR; Role.COORDINATOR -> UserRole.COORDENADOR; Role.CAE -> UserRole.CAE }, course = courseIds.mapNotNull { com.example.wif.domain.courses[it] }.joinToString(" • ").ifBlank { "Campus Salto" }, classIds = classIds, turmaId = classIds.firstOrNull(), status = if (active) UserStatus.ATIVO else UserStatus.INATIVO)

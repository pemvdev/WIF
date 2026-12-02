package com.example.wif.domain.usuarios

import com.example.wif.domain.Role
import com.example.wif.domain.User

import kotlinx.serialization.Serializable

@Serializable
data class UserLinks(
    val role: Role,
    val courseIds: Set<String>,
    val classIds: Set<String>,
    val active: Boolean
)

@Serializable
data class MembershipChange(
    val userId: String,
    val before: UserLinks?,
    val after: UserLinks,
    val changedAt: Long,
    val actorId: String,
    val reason: String
)

fun User.links() = UserLinks(role, courseIds, classIds, active)

fun membershipChange(
    previous: User?,
    saved: User,
    actorId: String,
    reason: String,
    now: Long = System.currentTimeMillis()
): MembershipChange? = if (previous?.links() == saved.links()) null else MembershipChange(
    saved.id,
    previous?.links(),
    saved.links(),
    now,
    actorId,
    reason
)

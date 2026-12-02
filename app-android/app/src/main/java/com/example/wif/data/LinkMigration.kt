package com.example.wif.data

import com.example.wif.domain.DemoData
import com.example.wif.domain.Role

internal fun migrateLinks(data: DemoData): DemoData =
    if (data.linkSchemaVersion >= 1) data else data.copy(
        linkSchemaVersion = 1,
        users = data.users.map { user ->
            if (user.role == Role.COORDINATOR && user.classIds.isEmpty()) user.copy(
                classIds = data.classes.filter { it.courseId == user.courseId }.map { it.id }
                    .toSet()
            ) else user
        })

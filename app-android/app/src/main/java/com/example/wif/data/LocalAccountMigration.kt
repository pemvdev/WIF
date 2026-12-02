package com.example.wif.data

import com.example.wif.domain.DemoData

internal fun migrateLocalAccounts(data: DemoData): DemoData {
    if (data.users.any { it.registration == "SL1000100" }) return data
    return data.copy(users = data.users.map {
        if (it.id == "cae" && it.registration == "SL1000001") it.copy(
            registration = "SL1000100"
        ) else it
    })
}

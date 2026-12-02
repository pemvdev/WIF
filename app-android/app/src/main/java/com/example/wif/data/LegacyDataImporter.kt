package com.example.wif.data

import com.example.wif.domain.DemoData
import java.io.File
import kotlinx.serialization.json.Json

internal class LegacyDataImporter(private val file: File) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    fun read(): DemoData? {
        if (!file.exists()) return null
        check(file.isFile && file.length() in 1..32L * 1024 * 1024) { "Não foi possível importar os dados locais anteriores." }
        val decoded = json.decodeFromString<DemoData>(file.readText(Charsets.UTF_8))
        val migrated = migrateLocalAccounts(migrateNoticeAudiences(migrateLinks(decoded)))
        val users = migrated.users.map { it.id }.toSet()
        return migrated.copy(credentials = migrated.credentials.filter { it.userId in users })
    }
}

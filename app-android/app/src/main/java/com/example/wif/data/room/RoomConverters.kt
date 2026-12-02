package com.example.wif.data.room

import androidx.room.TypeConverter
import com.example.wif.domain.historico.AcademicHistory
import com.example.wif.domain.avisos.NoticeRecipient
import com.example.wif.domain.avisos.NoticeRevision
import com.example.wif.domain.usuarios.UserLinks
import kotlinx.serialization.json.Json

class RoomConverters {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @TypeConverter
    fun recipientsToJson(value: List<NoticeRecipient>): String = json.encodeToString(value)

    @TypeConverter
    fun recipientsFromJson(value: String): List<NoticeRecipient> = json.decodeFromString(value)

    @TypeConverter
    fun revisionsToJson(value: List<NoticeRevision>): String = json.encodeToString(value)

    @TypeConverter
    fun revisionsFromJson(value: String): List<NoticeRevision> = json.decodeFromString(value)

    @TypeConverter
    fun linksToJson(value: UserLinks): String = json.encodeToString(value)

    @TypeConverter
    fun linksFromJson(value: String): UserLinks = json.decodeFromString(value)

    @TypeConverter
    fun ledgerToJson(value: Map<String, Set<String>>): String = json.encodeToString(value)

    @TypeConverter
    fun ledgerFromJson(value: String): Map<String, Set<String>> = json.decodeFromString(value)

    @TypeConverter
    fun historiesToJson(value: List<AcademicHistory>): String = json.encodeToString(value)

    @TypeConverter
    fun historiesFromJson(value: String): List<AcademicHistory> = json.decodeFromString(value)
}

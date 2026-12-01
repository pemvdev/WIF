package com.example.wif.domain

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class PersistenceContractTest {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test fun allUseCaseDataSurvivesJsonRoundTrip() {
        val original = DemoData(notices = NoticeFixtures.notices.map { it.copy(readBy = setOf("student")) })
        assertEquals(original, json.decodeFromString<DemoData>(json.encodeToString(original)))
    }

    @Test fun olderLoginOnlyDataReceivesNewCollectionsWithoutLosingUsers() {
        val original = DemoData()
        val oldData = "{\"users\":${json.encodeToString(original.users)}}"
        val restored = json.decodeFromString<DemoData>(oldData)
        assertEquals(original.users, restored.users)
        assertEquals(ClassFixtures.classes, restored.classes)
        assertEquals(HistoryFixtures.histories, restored.histories)
    }
}

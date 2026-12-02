package com.example.wif.domain

import com.example.wif.domain.auth.LocalAuthRepository
import com.example.wif.domain.avisos.NoticeEvent
import com.example.wif.domain.avisos.NoticeFixtures
import com.example.wif.domain.historico.DemoHistoryRepository
import com.example.wif.domain.historico.attendanceFromNotices

import com.example.wif.data.Pbkdf2PasswordHasher

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class HistoryRepositoryTest {
    private fun event(id: String, type: NoticeEvent, date: String = "2026-12-01") =
        NoticeFixtures.notices.first()
            .copy(id = id, event = type, eventDateLabel = date, eventTimeLabel = "19:00")

    @Test
    fun onlyDeclaredEventsCountAndMakeupDoesNotIncreaseTheBase() {
        val absence = event("absence", NoticeEvent.ABSENCE)
        val presence = event("presence", NoticeEvent.PRESENCE, "2026-12-02")
        val makeup =
            event("makeup-new", NoticeEvent.MAKEUP, "2026-12-03").copy(replacesNoticeId = "absence")
        assertNull(attendanceFromNotices(NoticeFixtures.notices).percentage)
        assertEquals(50.0, attendanceFromNotices(listOf(absence, presence)).percentage!!, 0.01)
        assertEquals(
            100.0,
            attendanceFromNotices(listOf(absence, presence, makeup, makeup)).percentage!!,
            0.01
        )
        assertEquals(1, attendanceFromNotices(listOf(absence, presence, makeup)).compensated)
        assertEquals(
            0,
            attendanceFromNotices(listOf(absence.copy(cancelledAt = 1), makeup)).absences
        )
    }

    @Test
    fun coordinatorCannotInspectAnotherCourseOfTheSameProfessor() = runBlocking<Unit> {
        val data = DemoData(
            notices = listOf(
                event("ads", NoticeEvent.ABSENCE),
                event("info", NoticeEvent.PRESENCE).copy(
                    targetClassId = "info2026",
                    targetClassIds = setOf("info2026")
                )
            )
        )
        val store = MemoryDemoStore(data)
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.COORDINATOR)
        val repository = DemoHistoryRepository(store, auth)
        assertEquals(listOf("ads"), repository.find("teacher").notices.map { it.id })
        assertThrows(DomainException::class.java) {
            runBlocking {
                repository.find(
                    "teacher",
                    "info2026"
                )
            }
        }
        auth.loginAs(Role.CAE)
        assertEquals(2, repository.find("teacher").notices.size)
        assertThrows(DomainException::class.java) {
            runBlocking {
                repository.find(
                    "teacher",
                    from = "2026-12-30",
                    to = "2026-12-01"
                )
            }
        }
    }

    @Test
    fun studentHasNoTeacherHistoryAndTeacherSeesOnlyOwnRecords() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        val repository = DemoHistoryRepository(store, auth)
        auth.loginAs(Role.STUDENT)
        assertThrows(DomainException::class.java) { runBlocking { repository.teachers() } }
        assertThrows(DomainException::class.java) { runBlocking { repository.find("teacher") } }
        auth.loginAs(Role.TEACHER)
        assertEquals(listOf("teacher"), repository.teachers().map { it.id })
        assertThrows(DomainException::class.java) { runBlocking { repository.find("cae") } }
    }
}

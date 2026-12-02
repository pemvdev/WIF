package com.example.wif

import androidx.compose.ui.text.AnnotatedString
import com.example.wif.domain.avisos.validNoticeDate
import com.example.wif.domain.avisos.validNoticeTime
import com.example.wif.ui.components.DateTimeMask
import com.example.wif.ui.components.dateInputDigits
import com.example.wif.ui.components.dateInputToIso
import com.example.wif.ui.components.timeInputToLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DateTimeInputTest {
    @Test
    fun brazilianInputPreservesIsoStorageAndValidatesCalendar() {
        assertEquals("02122026", dateInputDigits("02/12/2026"))
        assertEquals("02122026", dateInputDigits("2026-12-02"))
        assertEquals("2026-12-02", dateInputToIso("02122026"))
        assertEquals("", dateInputToIso(""))
        assertTrue(validNoticeDate(dateInputToIso("29022028")))
        assertFalse(validNoticeDate(dateInputToIso("29022026")))
        assertFalse(validNoticeDate(dateInputToIso("0212")))
        assertEquals("14:30", timeInputToLabel("1430"))
        assertTrue(validNoticeTime(timeInputToLabel("2359")))
        assertFalse(validNoticeTime(timeInputToLabel("2400")))
    }

    @Test
    fun masksKeepCursorValidForPartialInputAndDeletion() {
        listOf(true to "02122026", false to "1430").forEach { (date, digits) ->
            for (length in 0..digits.length) {
                val result = DateTimeMask(date).filter(AnnotatedString(digits.take(length)))
                for (offset in 0..length) {
                    val mapped = result.offsetMapping.originalToTransformed(offset)
                    assertTrue(mapped in 0..result.text.length)
                    assertEquals(offset, result.offsetMapping.transformedToOriginal(mapped))
                }
                for (offset in 0..result.text.length) assertTrue(
                    result.offsetMapping.transformedToOriginal(
                        offset
                    ) in 0..length
                )
            }
        }
        assertEquals("02/12/2026", DateTimeMask(true).filter(AnnotatedString("02122026")).text.text)
        assertEquals("14:30", DateTimeMask(false).filter(AnnotatedString("1430")).text.text)
    }
}

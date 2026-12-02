package com.example.wif

import com.example.wif.domain.java.LgpdComplianceHelper
import com.example.wif.domain.java.SuapCredentialsValidator
import com.example.wif.domain.model.NoticeCategory
import com.example.wif.domain.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WifDomainTest {

    @Test
    fun `validates and normalizes institutional prontuario`() {
        assertTrue(SuapCredentialsValidator.isValidProntuario("sl3012456"))
        assertTrue(SuapCredentialsValidator.isValidProntuario("SL1023871"))
        assertTrue(SuapCredentialsValidator.isValidProntuario("SL12345"))
        assertTrue(SuapCredentialsValidator.isValidProntuario("SL1234567890"))
        assertFalse(SuapCredentialsValidator.isValidProntuario("SL1234"))
        assertFalse(SuapCredentialsValidator.isValidProntuario("SL12345678901"))
        assertFalse(SuapCredentialsValidator.isValidProntuario("12345"))
        assertEquals("SL3012456", SuapCredentialsValidator.normalizeProntuario(" sl3012456 "))
    }

    @Test
    fun `builds institutional email for student and staff`() {
        assertEquals(
            "sl3012456@aluno.ifsp.edu.br",
            SuapCredentialsValidator.buildInstitutionalEmail("SL3012456", true)
        )
        assertEquals(
            "sl1023871@ifsp.edu.br",
            SuapCredentialsValidator.buildInstitutionalEmail("SL1023871", false)
        )
    }

    @Test
    fun `computes grade average and attendance percentage`() {
        val avg = SuapCredentialsValidator.calculateAverageGrade(listOf(8.5, 9.0, 7.8))
        val freq = SuapCredentialsValidator.calculateAverageAttendance(listOf(94, 96, 88))
        assertEquals(8.43, avg, 0.05)
        assertEquals(93, freq)
        assertEquals("8,4", SuapCredentialsValidator.formatGradePtBr(8.43))
    }

    @Test
    fun `lgpd compliance detects sensitive data and allows academic notices`() {
        val clean = LgpdComplianceHelper.inspectNoticeContent(
            "Aula de Banco de Dados transferida",
            "A aula de hoje será no Laboratório 3, bloco B, às 19h."
        )
        assertTrue(clean.isCompliant)

        val sensitive = LgpdComplianceHelper.inspectNoticeContent(
            "Comprovante de aluno",
            "Aluno CPF 123.456.789-00 apresentou atestado médico."
        )
        assertFalse(sensitive.isCompliant)
        assertTrue(sensitive.findings.any { it.contains("CPF") })
    }

    @Test
    fun `parses domain roles and notice categories safely`() {
        assertEquals(UserRole.COORDENADOR, UserRole.fromNameOrDefault("coordenador"))
        assertEquals(NoticeCategory.REPOSICAO, NoticeCategory.fromNameOrDefault("REPOSICAO"))
    }
}

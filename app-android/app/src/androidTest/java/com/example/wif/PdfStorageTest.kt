package com.example.wif

import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.wif.data.LocalPdfStorage
import com.example.wif.domain.DomainException
import com.example.wif.domain.avisos.MAX_PDF_BYTES
import com.example.wif.domain.avisos.PdfAttachment
import java.io.File
import java.io.RandomAccessFile
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PdfStorageTest {
    private val context = ApplicationProvider.getApplicationContext<WifApplication>()
    private val storage = LocalPdfStorage(context)

    private fun file(): File = context.filesDir.resolve("attachments").apply { mkdirs() }
        .resolve("${UUID.randomUUID()}.pdf")

    private fun uri(file: File): String =
        FileProvider.getUriForFile(context, "${context.packageName}.files", file).toString()

    @Test
    fun validPdfCanBeImportedAndSurvivesStorageRecreation() = runBlocking<Unit> {
        val source = file()
        try {
            val pdf = PdfDocument()
            try {
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(200, 200, 1).create())
                pdf.finishPage(page)
                source.outputStream().use { pdf.writeTo(it) }
            } finally {
                pdf.close()
            }
            val attachment = storage.importPdf(uri(source))
            assertTrue(LocalPdfStorage(context).isValid(attachment))
            context.filesDir.resolve("attachments/${attachment.id}.pdf").delete()
        } finally {
            source.delete()
        }
    }

    @Test
    fun disguisedOversizeAndPathTraversalAreRejected() = runBlocking<Unit> {
        val source = file()
        try {
            source.writeText("%PDF-fake")
            assertThrows(DomainException::class.java) { runBlocking { storage.importPdf(uri(source)) } }
            RandomAccessFile(source, "rw").use { it.setLength(MAX_PDF_BYTES + 1) }
            assertThrows(DomainException::class.java) { runBlocking { storage.importPdf(uri(source)) } }
            assertThrows(DomainException::class.java) { runBlocking { storage.importPdf("file:///private/document.pdf") } }
            assertFalse(storage.isValid(PdfAttachment("../../outside", "test.pdf", 1)))
        } finally {
            source.delete()
        }
    }
}

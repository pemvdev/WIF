package com.example.wif.data

import android.content.Context
import android.content.Intent
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.example.wif.domain.avisos.MAX_PDF_BYTES
import com.example.wif.domain.avisos.PdfAttachment
import com.example.wif.domain.avisos.PdfStorage
import com.example.wif.domain.ensure
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocalPdfStorage(private val context: Context) : PdfStorage {
    private val directory = context.filesDir.resolve("attachments").apply { mkdirs() }

    override suspend fun importPdf(contentUri: String): PdfAttachment =
        withContext(Dispatchers.IO) {
            val uri = Uri.parse(contentUri)
            ensure(uri.scheme == "content", "Selecione um arquivo pelo seletor de documentos.")
            ensure(
                context.contentResolver.getType(uri) == "application/pdf",
                "O anexo deve ser um PDF."
            )
            val name = context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
                ?: "documento.pdf"
            ensure(
                name.length in 1..120 && name.none { it.isISOControl() || it == '/' || it == '\\' },
                "Nome de arquivo inválido."
            )
            val id = UUID.randomUUID().toString()
            val file = fileFor(id)
            try {
                var size = 0L
                context.contentResolver.openInputStream(uri)?.use { input ->
                    file.outputStream().use { output ->
                        val buffer = ByteArray(8192)
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            size += count
                            ensure(size <= MAX_PDF_BYTES, "O PDF deve ter até 10 MB.")
                            output.write(buffer, 0, count)
                        }
                    }
                }
                val attachment = PdfAttachment(id, name, size)
                ensure(
                    isValid(attachment),
                    "Não foi possível ler este PDF. Verifique se ele é válido e não exige senha."
                )
                attachment
            } catch (error: Exception) {
                file.delete()
                throw error
            }
        }

    override suspend fun isValid(attachment: PdfAttachment): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val file = fileFor(attachment.id)
            if (attachment.size !in 1..MAX_PDF_BYTES || file.length() != attachment.size) return@runCatching false
            val signature = file.inputStream().use { input ->
                ByteArray(5).also { java.io.DataInputStream(input).readFully(it) }.decodeToString()
            }
            if (signature != "%PDF-") return@runCatching false
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                .use { descriptor -> PdfRenderer(descriptor).use { it.pageCount > 0 } }
        }.getOrDefault(false)
    }

    override fun open(attachment: PdfAttachment) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.files",
            fileFor(attachment.id)
        )
        context.startActivity(
            Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/pdf")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    private fun fileFor(id: String): File {
        ensure(
            id.matches(Regex("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}")),
            "Anexo inválido."
        )
        return directory.resolve("$id.pdf")
    }
}

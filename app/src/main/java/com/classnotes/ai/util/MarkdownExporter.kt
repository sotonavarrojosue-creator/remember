package com.classnotes.ai.util

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.documentfile.provider.DocumentFile
import java.io.File
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object MarkdownExporter {

    fun export(
        context: Context,
        materia: String,
        content: String,
        fileName: String = generateFileName(materia),
        exportTreeUri: Uri? = null
    ): Result<String> {
        return try {
            when {
                exportTreeUri != null ->
                    exportWithTreeUri(context, exportTreeUri, materia, content, fileName)
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ->
                    exportWithMediaStore(context, materia, content, fileName)
                else ->
                    exportWithLegacyStorage(materia, content, fileName)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Exporta a una carpeta elegida por el usuario vía Storage Access Framework.
     * Crea (o reusa) una subcarpeta con el nombre de la materia dentro del árbol elegido.
     */
    private fun exportWithTreeUri(
        context: Context,
        treeUri: Uri,
        materia: String,
        content: String,
        fileName: String
    ): Result<String> {
        val tree = DocumentFile.fromTreeUri(context, treeUri)
            ?: return Result.failure(Exception("No se pudo acceder a la carpeta elegida"))
        if (!tree.canWrite()) {
            return Result.failure(Exception("Sin permiso de escritura en la carpeta elegida"))
        }

        val subDir = tree.findFile(materia)?.takeIf { it.isDirectory }
            ?: tree.createDirectory(materia)
            ?: return Result.failure(Exception("No se pudo crear la carpeta de la materia"))

        // Si ya existe un archivo con el mismo nombre, lo reemplazamos.
        subDir.findFile(fileName)?.delete()

        val file = subDir.createFile("text/markdown", fileName)
            ?: return Result.failure(Exception("No se pudo crear el archivo"))

        context.contentResolver.openOutputStream(file.uri)?.use { outputStream: OutputStream ->
            outputStream.write(content.toByteArray(Charsets.UTF_8))
        } ?: return Result.failure(Exception("No se pudo escribir el archivo"))

        return Result.success("${tree.name ?: "Carpeta"}/$materia/$fileName")
    }

    private fun exportWithMediaStore(
        context: Context,
        materia: String,
        content: String,
        fileName: String
    ): Result<String> {
        val contentValues = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "text/markdown")
            put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/ClassNotes AI/$materia")
        }

        val uri = context.contentResolver.insert(
            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
            contentValues
        ) ?: return Result.failure(Exception("No se pudo crear el archivo en MediaStore"))

        context.contentResolver.openOutputStream(uri)?.use { outputStream: OutputStream ->
            outputStream.write(content.toByteArray(Charsets.UTF_8))
        } ?: return Result.failure(Exception("No se pudo escribir el archivo"))

        return Result.success("Downloads/ClassNotes AI/$materia/$fileName")
    }

    @Suppress("DEPRECATION")
    private fun exportWithLegacyStorage(
        materia: String,
        content: String,
        fileName: String
    ): Result<String> {
        val baseDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "ClassNotes AI/$materia"
        )
        if (!baseDir.exists()) baseDir.mkdirs()

        val file = File(baseDir, fileName)
        file.writeText(content)

        return Result.success(file.absolutePath)
    }

    fun generateFileName(materia: String): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = dateFormat.format(Date())
        return "${date}_${materia.replace(" ", "_")}.md"
    }

    fun formatDuration(seconds: Int): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return if (hours > 0) {
            String.format("%d:%02d:%02d", hours, minutes, secs)
        } else {
            String.format("%02d:%02d", minutes, secs)
        }
    }

    fun formatDate(timestamp: Long): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return dateFormat.format(Date(timestamp))
    }

    fun formatDateIso(timestamp: Long): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date(timestamp))
    }
}

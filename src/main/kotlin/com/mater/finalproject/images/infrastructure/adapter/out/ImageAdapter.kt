package com.mater.finalproject.images.infrastructure.adapter.out

import com.mater.finalproject.images.application.ImageStoragePort
import com.mater.finalproject.images.domain.ImageModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Component
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

@Component
class ImageAdapter : ImageStoragePort {

    private val baseFolder: Path = Path.of("uploads")
        .also { if (!Files.exists(it)) Files.createDirectories(it) }

    // -----------------------------
    //  Helpers funcionales
    // -----------------------------

    private fun sanitize(text: String): String =
        text.replace(Regex("[^A-Za-z0-9._-]"), "_")

    private fun contentTypeByExtension(ext: String): String =
        when (ext.lowercase()) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "gif" -> "image/gif"
            "webp" -> "image/webp"
            else -> "application/octet-stream"
        }

    private fun ensureValid(file: File) {
        require(file.exists()) { "El archivo no existe." }
        require(file.length() > 0) { "El archivo está vacío." }
    }

    private fun buildFinalName(file: File): String {
        val safeName = sanitize(file.name)
        val timestamp = System.currentTimeMillis()
        return "${timestamp}_$safeName"
    }

    private fun copyToUploads(file: File, finalName: String): File {
        val finalPath = baseFolder.resolve(finalName)
        Files.copy(file.inputStream(), finalPath, StandardCopyOption.REPLACE_EXISTING)
        return finalPath.toFile()
    }

    // -----------------------------
    //  Método funcional
    // -----------------------------
    override suspend fun save(file: File): ImageModel =
        withContext(Dispatchers.IO) {
            ensureValid(file)
            val finalName = buildFinalName(file)
            val ext = file.extension.ifEmpty { "bin" }
            val saved = copyToUploads(file, finalName)
            ImageModel(name = finalName, path = saved.absolutePath, contentType = contentTypeByExtension(ext), size = saved.length())
        }
}

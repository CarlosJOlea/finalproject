package com.mater.finalproject.images.infrastructure.adapter.out

import com.mater.finalproject.images.application.ImageFilterPort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

@Component
class LocalImageFilterAdapter : ImageFilterPort {

    // -----------------------------
    //     Helpers
    // -----------------------------
    private fun readMultipart(file: MultipartFile): BufferedImage =
        ImageIO.read(file.inputStream) ?: error("No se pudo leer la imagen")

    private fun readFile(file: File): BufferedImage =
        ImageIO.read(file) ?: error("No se pudo leer la imagen")

    private fun writeTempImage(image: BufferedImage, ext: String): File {
        val temp = File.createTempFile("img_", ".$ext")
        ImageIO.write(image, ext, temp)
        return temp
    }

    private fun getExt(name: String?): String =
        name?.substringAfterLast(".", "jpg") ?: "jpg"

    override suspend fun grayscale(file: MultipartFile): File =
        withContext(Dispatchers.IO) {
            val original = readMultipart(file)
            val grayImage = BufferedImage(original.width, original.height, BufferedImage.TYPE_BYTE_GRAY)
                .apply { val g = createGraphics()
                g.drawImage(original, 0, 0, null)
                g.dispose()
            }
            val ext = getExt(file.originalFilename)
            writeTempImage(grayImage, ext) // <-- YA NO SE GUARDA EN NINGUNA CARPETA REAL
        }

    override suspend fun resize(file: File, scale: Double): File =
        withContext(Dispatchers.IO) {

            require(scale > 0) { "El porcentaje debe ser mayor a 0" }

            val original = readFile(file)
            val w = (original.width * scale).toInt()
            val h = (original.height * scale).toInt()

            val resized = BufferedImage(w, h, original.type).apply {
                val g = createGraphics()
                g.drawImage(original, 0, 0, w, h, null)
                g.dispose()
            }

            val ext = file.extension.ifEmpty { "jpg" }
            writeTempImage(resized, ext)
        }
}

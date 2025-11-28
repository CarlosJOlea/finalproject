package com.mater.finalproject.images.domain


import com.mater.finalproject.images.application.ImageFilterPort
import com.mater.finalproject.images.application.ImagePersistencePort
import com.mater.finalproject.images.application.ImageStoragePort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile


@Service
class ImageUseCases(
    private val imageStoragePort: ImageStoragePort,
    private val imageFilterPort: ImageFilterPort
) : ImagePersistencePort {

    override suspend fun upload(files: List<MultipartFile>): List<ImageModel> =
        coroutineScope {

            println("🚀 Lanzando ${files.size} corrutinas...")

            val totalStart = System.nanoTime()

            suspend fun processImage(index: Int, file: MultipartFile): Result<ImageModel> =
                runCatching {
                    val start = System.nanoTime()
                    println("🧵 Worker #$index procesando ${file.originalFilename} en hilo: ${Thread.currentThread().name}")

                    file
                        .let { imageFilterPort.grayscale(it) }
                        .let { imageFilterPort.resize(it, 0.5) }
                        .let { imageStoragePort.save(it) }
                        .also { saved ->
                            val elapsed = (System.nanoTime() - start) / 1_000_000
                            println("⏱ Worker #$index terminó ${file.originalFilename} en ${elapsed} ms, tamaño: ${saved.size} bytes")
                        }
                }.onFailure {
                    println("❌ Worker #$index falló procesando ${file.originalFilename}: ${it.message}")
                }

            // Paralelismo con workers
            val results: List<Result<ImageModel>> =
                files.mapIndexed { index, file ->
                    async(Dispatchers.IO) { processImage(index, file) }
                }.awaitAll()

            // Resultados
            val successes = results.mapNotNull { it.getOrNull() }
            val errors = results.count { it.isFailure }
            val totalBytes = successes.sumOf { it.size }

            val totalElapsed = (System.nanoTime() - totalStart) / 1_000_000
            val throughput = if (totalElapsed > 0)
                successes.size * 1000.0 / totalElapsed else 0.0

            println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
            println("📊 MÉTRICAS FINALES")
            println("📦 Imágenes procesadas: ${successes.size}/${files.size}")
            println("❌ Errores: $errors")
            println("⏱ Tiempo total: ${totalElapsed} ms")
            println("⚡ Throughput: ${"%.2f".format(throughput)} imágenes/segundo")
            println("💾 Total procesado: ${totalBytes} bytes")
            println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")

            successes
        }
}

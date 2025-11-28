package com.mater.finalproject.images.infrastructure.adapter.`in`

import com.mater.finalproject.images.domain.ImageModel
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import com.mater.finalproject.images.application.ImagePersistencePort


@RestController
class ImageController(
    private val imagePersistencePort: ImagePersistencePort
) : ImageApi {

    override suspend fun upload(files: List<MultipartFile>): List<ImageModel> {
        return imagePersistencePort.upload(files)
    }
}
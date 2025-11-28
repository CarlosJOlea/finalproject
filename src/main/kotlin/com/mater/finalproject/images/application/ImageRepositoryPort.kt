package com.mater.finalproject.images.application
import com.mater.finalproject.images.domain.ImageModel
import org.springframework.web.multipart.MultipartFile

interface ImagePersistencePort {
    suspend fun upload(files: List<MultipartFile>): List<ImageModel>

}

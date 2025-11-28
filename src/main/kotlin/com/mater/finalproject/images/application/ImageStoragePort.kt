package com.mater.finalproject.images.application

import com.mater.finalproject.images.domain.ImageModel
import org.springframework.web.multipart.MultipartFile
import java.io.File

interface ImageStoragePort {
    suspend fun save(file: File): ImageModel
}
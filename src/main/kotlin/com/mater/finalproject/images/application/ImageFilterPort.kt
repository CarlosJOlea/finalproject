package com.mater.finalproject.images.application

import com.mater.finalproject.images.domain.ImageModel
import org.springframework.web.multipart.MultipartFile
import java.awt.image.ImageFilter
import java.io.File

interface ImageFilterPort {
    suspend fun grayscale(file: MultipartFile): File
    suspend fun resize(file: File, scale: Double): File

}
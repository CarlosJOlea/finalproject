package com.mater.finalproject.images.infrastructure.adapter.`in`

import com.mater.finalproject.images.domain.ImageModel
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.multipart.MultipartFile

@Tag(name = "Images", description = "Operaciones para subir y gestionar imágenes")
@RequestMapping("/images")
interface ImageApi {

    @Operation(
        summary = "Subir imágenes",
        description = "Sube una o varias imágenes y retorna la información de cada imagen cargada.",
        responses = [
            ApiResponse(responseCode = "200", description = "Imágenes subidas correctamente"),
            ApiResponse(responseCode = "400", description = "Solicitud inválida")
        ]
    )
    @PostMapping(
        "/upload",
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    suspend fun upload(
        @Parameter(description = "Archivos de imagen a subir", required = true)
        @RequestParam("files") files: List<MultipartFile>
    ): List<ImageModel>
}
package com.mater.finalproject.images.infrastructure.mapper

import com.mater.finalproject.images.domain.ImageModel
import com.mater.finalproject.images.infrastructure.adapter.out.ImageEntity
import org.mapstruct.Mapper
import org.mapstruct.factory.Mappers

@Mapper(componentModel = "spring")
interface ImageMapper {

    fun toEntity(model: ImageModel): ImageEntity
    fun toModel(entity: ImageEntity): ImageModel

    companion object {
        val INSTANCE: ImageMapper = Mappers.getMapper(ImageMapper::class.java)
    }
}
package com.rohith.cleanarchsample.data.mapper

import com.rohith.cleanarchsample.data.local.entity.UserEntity
import com.rohith.cleanarchsample.data.remote.dto.UserDto
import com.rohith.cleanarchsample.domain.model.User

/**
 * Mapper extension function to map from Network DTO to Database Entity.
 */
fun UserDto.toUserEntity(): UserEntity {
    return UserEntity(
        id = id,
        name = name,
        username = username,
        email = email,
        phone = phone,
        website = website,
        companyName = company.name,
        city = address.city
    )
}

/**
 * Mapper extension function to map from Database Entity to Domain Model.
 */
fun UserEntity.toUser(): User {
    return User(
        id = id,
        name = name,
        username = username,
        email = email,
        phone = phone,
        website = website,
        companyName = companyName,
        city = city
    )
}

package com.rohith.cleanarchsample.domain.model

/**
 * Domain representation of a User.
 * This is a pure Kotlin data class, free from database annotations, network parsing annotations,
 * or Android platform framework dependencies.
 */
data class User(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String,
    val website: String,
    val companyName: String,
    val city: String
)

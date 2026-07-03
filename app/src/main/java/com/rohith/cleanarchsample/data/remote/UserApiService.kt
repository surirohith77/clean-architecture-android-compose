package com.rohith.cleanarchsample.data.remote

import com.rohith.cleanarchsample.data.remote.dto.UserDto
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Retrofit interface representing the JSONPlaceholder API endpoint for Users.
 */
interface UserApiService {

    @GET("users")
    suspend fun getUsers(): List<UserDto>

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") id: Int): UserDto

    companion object {
        const val BASE_URL = "https://jsonplaceholder.typicode.com/"
    }
}

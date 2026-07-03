package com.rohith.cleanarchsample.di

import android.content.Context
import androidx.room.Room
import com.rohith.cleanarchsample.data.local.UserDao
import com.rohith.cleanarchsample.data.local.UserDatabase
import com.rohith.cleanarchsample.data.remote.UserApiService
import com.rohith.cleanarchsample.data.repository.UserRepositoryImpl
import com.rohith.cleanarchsample.domain.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

/**
 * Hilt Dependency Injection module that provides application-level dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideUserApiService(): UserApiService {
        return Retrofit.Builder()
            .baseUrl(UserApiService.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UserApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideUserDatabase(
        @ApplicationContext context: Context
    ): UserDatabase {
        return Room.databaseBuilder(
            context,
            UserDatabase::class.java,
            UserDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    @Singleton
    fun provideUserDao(userDatabase: UserDatabase): UserDao {
        return userDatabase.userDao
    }

    @Provides
    @Singleton
    fun provideUserRepository(
        apiService: UserApiService,
        userDao: UserDao
    ): UserRepository {
        return UserRepositoryImpl(apiService, userDao)
    }
}

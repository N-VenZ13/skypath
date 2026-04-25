package com.example.skypath.di

import com.example.skypath.data.ai.GeminiService
import com.example.skypath.data.api.GeminiApi
import com.example.skypath.data.api.WeatherApi
import com.example.skypath.data.repository.WeatherRepositoryImpl
import com.example.skypath.domain.repository.WeatherRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideWeatherRepository(api: WeatherApi): WeatherRepository {
        return WeatherRepositoryImpl(api)
    }

    // Tambahkan ini di dalam object RepositoryModule
    @Provides
    @Singleton
    fun provideGeminiService(): GeminiService {
        return GeminiService()
    }
//    fun provideGeminiService(api: GeminiApi): GeminiService { return GeminiService(api) }
}
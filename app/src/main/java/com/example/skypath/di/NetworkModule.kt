package com.example.skypath.di

import com.example.skypath.data.api.WeatherApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL_WEATHER = "https://api.openweathermap.org/"

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            // "BODY" akan menampilkan semua data JSON masuk dan keluar di Logcat
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(loggingInterceptor: HttpLoggingInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL_WEATHER)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create()) // Converter JSON ke DTO otomatis
            .build()
    }

    @Provides
    @Singleton
    fun provideWeatherApi(retrofit: Retrofit): WeatherApi {
        return retrofit.create(WeatherApi::class.java)
    }

    // Tambahkan ini di dalam NetworkModule.kt
//    @Provides
//    @Singleton
//    fun provideGeminiApi(okHttpClient: okhttp3.OkHttpClient): com.example.skypath.data.api.GeminiApi {
//        return retrofit2.Retrofit.Builder()
//            .baseUrl("https://generativelanguage.googleapis.com/") // URL Server Gemini
//            .client(okHttpClient)
//            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
//            .build()
//            .create(com.example.skypath.data.api.GeminiApi::class.java)
//    }
}
package com.example.fitnesstracker.core.di

import com.example.fitnesstracker.data.remote.api.FitnessApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // TODO: Replace with your actual backend URL
    private const val BASE_URL = "http://fitnesstracker.test/"

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(loggingInterceptor: HttpLoggingInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor { chain ->
                val request = chain.request()
                android.util.Log.d("NetworkDebug", "Request URL: ${request.url()}")
                android.util.Log.d("NetworkDebug", "Request Headers: ${request.headers()}")
                
                val response = chain.proceed(request)
                val responseBody = response.peekBody(Long.MAX_VALUE)
                
                android.util.Log.d("NetworkDebug", "Response Code: ${response.code()} for ${request.url()}")
                android.util.Log.d("NetworkDebug", "Response Body: ${responseBody.string()}")
                
                response
            }
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideFitnessApi(retrofit: Retrofit): FitnessApi {
        return retrofit.create(FitnessApi::class.java)
    }
}

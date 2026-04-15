package com.example.tickeitingapp.di

import android.content.Context
import com.example.tickeitingapp.BuildConfig
import com.example.tickeitingapp.data.local.TokenManager
import com.example.tickeitingapp.data.local.dataStore
import com.example.tickeitingapp.data.local.ProjectImageStore
import com.example.tickeitingapp.data.local.projectDataStore
import com.example.tickeitingapp.data.remote.api.ProjectApi
import com.example.tickeitingapp.data.remote.api.TaskApi
import com.example.tickeitingapp.data.remote.api.UserApi
import com.example.tickeitingapp.data.remote.interceptor.AuthInterceptor
import com.example.tickeitingapp.data.remote.interceptor.TokenAuthenticator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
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

    @Provides
    @Singleton
    fun provideTokenManager(@ApplicationContext context: Context): TokenManager {
        return TokenManager(context.dataStore)
    }

    @Provides
    @Singleton
    fun provideProjectImageStore(@ApplicationContext context: Context): ProjectImageStore {
        return ProjectImageStore(context.projectDataStore)
    }

    @Provides
    @Singleton
    fun provideAuthInterceptor(tokenManager: TokenManager): AuthInterceptor {
        return AuthInterceptor(tokenManager)
    }

    @Provides
    @Singleton
    fun provideTokenAuthenticator(tokenManager: TokenManager): TokenAuthenticator {
        return TokenAuthenticator(tokenManager)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .authenticator(tokenAuthenticator)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        val gson = com.google.gson.GsonBuilder()
            .create()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.GATEWAY_URL + "/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideUserApi(retrofit: Retrofit): UserApi {
        return retrofit.create(UserApi::class.java)
    }

    @Provides
    @Singleton
    fun provideProjectApi(retrofit: Retrofit): ProjectApi {
        return retrofit.create(ProjectApi::class.java)
    }

    @Provides
    @Singleton
    fun provideTaskApi(retrofit: Retrofit): TaskApi {
        return retrofit.create(TaskApi::class.java)
    }

    @Provides
    @Singleton
    fun providePexelsApi(): com.example.tickeitingapp.data.remote.api.PexelsApi {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        val cleanClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
            
        return Retrofit.Builder()
            .baseUrl(com.example.tickeitingapp.data.remote.api.PexelsApi.BASE_URL)
            .client(cleanClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(com.example.tickeitingapp.data.remote.api.PexelsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideFreepikApi(): com.example.tickeitingapp.data.remote.api.FreepikApi {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        val cleanClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
            
        return Retrofit.Builder()
            .baseUrl(com.example.tickeitingapp.data.remote.api.FreepikApi.BASE_URL)
            .client(cleanClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(com.example.tickeitingapp.data.remote.api.FreepikApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGenerativeModel(): com.google.ai.client.generativeai.GenerativeModel {
        return com.google.ai.client.generativeai.GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = com.example.tickeitingapp.BuildConfig.GEMINI_API_KEY
        )
    }
}

package com.portosdev.pruebaredeban.di

import android.util.Log
import com.portosdev.pruebaredeban.BuildConfig
import com.portosdev.pruebaredeban.data.remote.api.PaymentApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Módulo de red de la aplicación.
 *
 * Centraliza la creación de OkHttp, Retrofit y PaymentApiService.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideAuthorizationInterceptor(): Interceptor {
        return Interceptor { chain ->
            val originalRequest = chain.request()

            val authenticatedRequest = originalRequest.newBuilder()
                .addHeader("Authorization", BuildConfig.AUTHORIZATION_HEADER)
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .build()

            Log.d(
                NETWORK_TAG,
                "REQUEST ${authenticatedRequest.method} ${authenticatedRequest.url.encodedPath} " +
                        "authorizationHeaderInjected=${authenticatedRequest.header("Authorization") != null}"
            )

            chain.proceed(authenticatedRequest)
        }
    }

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor{ message ->
            Log.d(NETWORK_TAG, message)
        }.apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authorizationInterceptor: Interceptor,
        httpLoggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(authorizationInterceptor)
            .addInterceptor(httpLoggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun providePaymentApiService(
        retrofit: Retrofit
    ): PaymentApiService {
        return retrofit.create(PaymentApiService::class.java)
    }
    private const val NETWORK_TAG = "RedebanNetwork"
}

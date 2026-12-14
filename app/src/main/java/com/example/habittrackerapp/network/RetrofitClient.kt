package com.example.habittrackerapp.network

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    const val BASE_URL = "http://10.0.2.2:8080/"

    @Volatile
    private var retrofit: Retrofit? = null

    @Synchronized
    fun getRetrofit(context: Context): Retrofit {

        if (retrofit == null) {

            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val client = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .addInterceptor(
                    AuthInterceptor(context.applicationContext)
                )
                .authenticator(
                    TokenAuthenticator(context.applicationContext)
                )
                .addInterceptor(logging)
                .build()

            retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(
                    GsonConverterFactory.create()
                )
                .build()
        }

        return retrofit!!
    }

    fun getInstance(context: Context): AuthApiService {
        return getRetrofit(context)
            .create(AuthApiService::class.java)
    }

    fun getHabitApiService(context: Context): HabitApiService {
        return getRetrofit(context)
            .create(HabitApiService::class.java)
    }

    fun getScheduleApiService(context: Context): ScheduleApiService {
        return getRetrofit(context)
            .create(ScheduleApiService::class.java)
    }
}

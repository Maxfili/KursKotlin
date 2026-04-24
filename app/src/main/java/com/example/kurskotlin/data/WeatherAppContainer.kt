package com.example.kurskotlin.data

import com.example.kurskotlin.BuildConfig
import com.example.kurskotlin.data.remote.ApiNinjasService
import com.example.kurskotlin.data.remote.OpenMeteoService
import com.example.kurskotlin.data.repository.WeatherRepository
import com.example.kurskotlin.data.repository.WeatherRepositoryImpl
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object WeatherAppContainer {

    private const val API_NINJAS_BASE_URL = "https://api.api-ninjas.com/"
    private const val OPEN_METEO_BASE_URL = "https://api.open-meteo.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val apiNinjasClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
            if (BuildConfig.API_NINJAS_KEY.isNotBlank()) {
                requestBuilder.header("X-Api-Key", BuildConfig.API_NINJAS_KEY)
            }
            chain.proceed(requestBuilder.build())
        }
        .build()

    private val openMeteoClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val apiNinjasRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl(API_NINJAS_BASE_URL)
        .client(apiNinjasClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val openMeteoRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl(OPEN_METEO_BASE_URL)
        .client(openMeteoClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiNinjasService: ApiNinjasService by lazy {
        apiNinjasRetrofit.create(ApiNinjasService::class.java)
    }

    private val openMeteoService: OpenMeteoService by lazy {
        openMeteoRetrofit.create(OpenMeteoService::class.java)
    }

    val weatherRepository: WeatherRepository by lazy {
        WeatherRepositoryImpl(
            apiNinjasService = apiNinjasService,
            openMeteoService = openMeteoService
        )
    }
}

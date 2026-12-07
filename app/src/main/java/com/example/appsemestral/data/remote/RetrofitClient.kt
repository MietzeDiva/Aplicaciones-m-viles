package com.example.appsemestral.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val HOST = "10.37.147.209"

    private fun crear(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val weatherApi: WeatherApi by lazy {
        crear("https://api.open-meteo.com/").create(WeatherApi::class.java)
    }

    val candidataApi: CandidataApi by lazy {
        crear("http://$HOST:8081/").create(CandidataApi::class.java)
    }

    val evaluacionApi: EvaluacionApi by lazy {
        crear("http://$HOST:8082/").create(EvaluacionApi::class.java)
    }

    val historialApi: HistorialApi by lazy {
        crear("http://$HOST:8082/").create(HistorialApi::class.java)
    }
}

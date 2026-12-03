package com.naotendo.polkedex.data

import com.naotendo.polkedex.data.remote.PokeApiService
import com.naotendo.polkedex.data.repository.PokemonRepository
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Injeção de dependência manual (simples e suficiente para este app). */
object ServiceLocator {

    private val okHttp by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val repository: PokemonRepository by lazy {
        PokemonRepository(retrofit.create(PokeApiService::class.java))
    }
}

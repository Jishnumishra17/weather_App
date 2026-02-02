package api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import wheatherapi

object RetrofitInstance {

    private const val BASE_URL = "https://api.weatherapi.com/"

    // ✅ Retrofit instance
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // ✅ Weather API instance
    val weatherApi: wheatherapi by lazy {
        retrofit.create(wheatherapi::class.java)
    }
}

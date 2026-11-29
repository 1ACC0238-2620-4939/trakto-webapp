package pe.trako.traktoroute.core.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "https://trakto-backend.onrender.com/"
    //private const val BASE_URL = "http://10.0.2.2:8080/"

    @Provides // cuando alguien necesite este tipo de retorno, Hilt llama a esta función
    @Singleton // Hilt crea el objeto una sola vez y reutiliza siempre la misma instancia
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true // si el backend agrega campos, no se rompe
        explicitNulls = false // los campos null no pueden venir en el JSON
    }

    @Provides
    @Singleton
    fun provideRetrofit(json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
}
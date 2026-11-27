package com.example.patients.di

import android.content.Context
import androidx.room.Room
import com.example.patients.data.local.AppDatabase
import com.example.patients.data.local.ProfilRepository
import com.example.patients.data.local.UserPreferencesRepository
import com.example.patients.data.local.dataStore
import com.example.patients.data.local.profilDataStore
import com.example.patients.data.remote.PatientApi
import com.example.patients.data.repository.PatientRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

// Émulateur avec adb forward : http://localhost:5000/api/ — Téléphone réel : IP du PC (ex. http://192.168.1.20:5000/api/)
private const val BASE_URL = "http://localhost:5000/api/"

class AppContainer(private val context: Context) {

    // Ignore les champs JSON absents de nos classes (createdAt, updatedAt...)
    private val json = Json { ignoreUnknownKeys = true }

    // Affiche chaque requête et réponse dans Logcat (filtre : okhttp)
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .connectTimeout(10, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val patientApi: PatientApi = retrofit.create(PatientApi::class.java)

    private val database by lazy {
        Room.databaseBuilder(context, AppDatabase::class.java, "patients.db").build()
    }

    val userPreferencesRepository by lazy { UserPreferencesRepository(context.dataStore) }
    val profilRepository by lazy { ProfilRepository(context.profilDataStore) }
    val patientRepository = PatientRepository(patientApi, database.patientDao(), userPreferencesRepository, json)
}

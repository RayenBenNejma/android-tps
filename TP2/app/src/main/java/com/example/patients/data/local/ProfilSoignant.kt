package com.example.patients.data.local

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import java.io.InputStream
import java.io.OutputStream
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Serializable
data class ProfilSoignant(
    val nom: String = "",
    val specialite: String = "",
    val numeroOrdre: String = ""
)

object ProfilSerializer : Serializer<ProfilSoignant> {
    override val defaultValue = ProfilSoignant()

    override suspend fun readFrom(input: InputStream): ProfilSoignant = try {
        Json.decodeFromString(input.readBytes().decodeToString())
    } catch (e: SerializationException) {
        throw CorruptionException("Profil illisible", e)
    }

    override suspend fun writeTo(t: ProfilSoignant, output: OutputStream) {
        output.write(Json.encodeToString(t).encodeToByteArray())
    }
}

val Context.profilDataStore: DataStore<ProfilSoignant> by dataStore(
    fileName = "profil.json",
    serializer = ProfilSerializer
)

class ProfilRepository(private val dataStore: DataStore<ProfilSoignant>) {
    val profil = dataStore.data

    suspend fun changerNom(nom: String) {
        dataStore.updateData { it.copy(nom = nom) }
    }

    suspend fun changerSpecialite(specialite: String) {
        dataStore.updateData { it.copy(specialite = specialite) }
    }

    suspend fun changerNumeroOrdre(numeroOrdre: String) {
        dataStore.updateData { it.copy(numeroOrdre = numeroOrdre) }
    }
}

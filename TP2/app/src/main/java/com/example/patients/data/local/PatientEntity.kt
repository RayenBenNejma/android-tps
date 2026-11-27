package com.example.patients.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey val id: String,
    val nom: String,
    val prenom: String,
    val age: Int?,
    val telephone: String?,
    val medecin: String?,
    val statut: String
)

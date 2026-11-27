package com.example.patients.data.local

import com.example.patients.data.model.Patient

fun Patient.toEntity(): PatientEntity = PatientEntity(
    id = id,
    nom = nom,
    prenom = prenom,
    age = age,
    telephone = telephone,
    medecin = medecin,
    statut = statut
)

fun PatientEntity.toPatient(): Patient = Patient(
    id = id,
    nom = nom,
    prenom = prenom,
    age = age,
    telephone = telephone,
    medecin = medecin,
    statut = statut
)

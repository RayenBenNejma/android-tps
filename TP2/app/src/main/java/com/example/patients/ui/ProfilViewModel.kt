package com.example.patients.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.patients.PatientsApplication
import com.example.patients.data.local.ProfilRepository
import com.example.patients.data.local.ProfilSoignant
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfilViewModel(private val repo: ProfilRepository) : ViewModel() {
    val profil: StateFlow<ProfilSoignant> = repo.profil.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ProfilSoignant()
    )

    fun changerSpecialite(value: String) = viewModelScope.launch { repo.changerSpecialite(value) }
    fun changerNom(value: String) = viewModelScope.launch { repo.changerNom(value) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PatientsApplication
                ProfilViewModel(app.container.profilRepository)
            }
        }
    }
}

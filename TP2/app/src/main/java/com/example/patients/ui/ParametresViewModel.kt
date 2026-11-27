package com.example.patients.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.patients.PatientsApplication
import com.example.patients.data.local.Parametres
import com.example.patients.data.local.Tri
import com.example.patients.data.local.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ParametresViewModel(private val repo: UserPreferencesRepository) : ViewModel() {
    val parametres: StateFlow<Parametres> = repo.parametres.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        Parametres()
    )

    fun choisirTri(tri: Tri) = viewModelScope.launch { repo.setTri(tri) }
    fun basculerTheme(actif: Boolean) = viewModelScope.launch { repo.setThemeSombre(actif) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PatientsApplication
                ParametresViewModel(app.container.userPreferencesRepository)
            }
        }
    }
}

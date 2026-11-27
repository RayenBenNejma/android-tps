package com.example.patients.ui.patients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.patients.PatientsApplication
import com.example.patients.data.local.Tri
import com.example.patients.data.local.UserPreferencesRepository
import com.example.patients.data.model.Patient
import com.example.patients.data.model.PatientRequest
import com.example.patients.data.repository.PatientRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PatientViewModel(
    private val repository: PatientRepository,
    private val prefs: UserPreferencesRepository
) : ViewModel() {

    private val _statutFilter = MutableStateFlow<String?>(null)
    val statutFilter: StateFlow<String?> = _statutFilter.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val horsLigne = MutableStateFlow(false)
    private val _derniereSynchro = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<PatientsUiState> = combine(
        repository.observePatients(),
        prefs.parametres,
        _statutFilter,
        horsLigne
    ) { patients, parametres, filtre, _ ->
        val filtres = if (filtre == null) patients else patients.filter { it.statut == filtre }
        val tries = when (parametres.tri) {
            Tri.NOM -> filtres.sortedBy { it.nom }
            Tri.AGE -> filtres.sortedBy { it.age ?: Int.MAX_VALUE }
        }
        _derniereSynchro.value = parametres.derniereSynchro
        PatientsUiState.Success(tries)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PatientsUiState.Loading)

    val isOffline: StateFlow<Boolean> = horsLigne.asStateFlow()
    val derniereSynchro: StateFlow<Long?> = _derniereSynchro.asStateFlow()

    init { loadPatients() }

    fun loadPatients() {
        viewModelScope.launch {
            val result = repository.refresh()
            result.onSuccess { horsLigne.value = false }
                .onFailure { horsLigne.value = true }
        }
    }

    fun setStatutFilter(statut: String?) {
        if (_statutFilter.value != statut) _statutFilter.value = statut
    }

    fun addPatient(request: PatientRequest) {
        viewModelScope.launch {
            repository.createPatient(request)
                .onSuccess { _messages.emit("${it.prenom} ${it.nom} ajouté") }
                .onFailure { _messages.emit(it.message ?: "Ajout impossible") }
        }
    }

    fun updatePatient(id: String, request: PatientRequest) {
        viewModelScope.launch {
            repository.updatePatient(id, request)
                .onSuccess { _messages.emit("${it.prenom} ${it.nom} modifié") }
                .onFailure { _messages.emit(it.message ?: "Modification impossible") }
        }
    }

    fun deletePatient(patient: Patient) {
        viewModelScope.launch {
            repository.deletePatient(patient.id)
                .onSuccess { _messages.emit("${patient.prenom} ${patient.nom} supprimé") }
                .onFailure { _messages.emit(it.message ?: "Suppression impossible") }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PatientsApplication
                PatientViewModel(app.container.patientRepository, app.container.userPreferencesRepository)
            }
        }
    }
}

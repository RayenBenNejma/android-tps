package com.example.patients

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.patients.ui.patients.PatientsScreen
import com.example.tp2.ui.theme.Tp2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val parametres by (application as PatientsApplication)
                .container.userPreferencesRepository.parametres
                .collectAsStateWithLifecycle(initialValue = com.example.patients.data.local.Parametres())
            Tp2Theme(darkTheme = parametres.themeSombre) {
                PatientsScreen()
            }
        }
    }
}

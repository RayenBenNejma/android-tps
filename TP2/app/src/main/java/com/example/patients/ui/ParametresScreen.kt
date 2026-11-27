package com.example.patients.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.patients.data.local.Tri

@Composable
fun ParametresScreen(
    vm: ParametresViewModel = viewModel(factory = ParametresViewModel.Factory),
    profilVm: ProfilViewModel = viewModel(factory = ProfilViewModel.Factory)
) {
    val p by vm.parametres.collectAsStateWithLifecycle()
    val profil by profilVm.profil.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Profil du soignant")
        OutlinedTextField(
            value = profil.nom,
            onValueChange = profilVm::changerNom,
            label = { Text("Nom") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = profil.specialite,
            onValueChange = profilVm::changerSpecialite,
            label = { Text("Spécialité") },
            modifier = Modifier.fillMaxWidth()
        )
        Text("Dr ${profil.nom} — ${profil.specialite}".trim())

        Text("Trier les patients par", Modifier.padding(top = 16.dp))
        Row {
            Tri.entries.forEach { tri ->
                FilterChip(
                    selected = p.tri == tri,
                    onClick = { vm.choisirTri(tri) },
                    label = { Text(tri.name) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Thème sombre", Modifier.weight(1f))
            Switch(checked = p.themeSombre, onCheckedChange = vm::basculerTheme)
        }
    }
}

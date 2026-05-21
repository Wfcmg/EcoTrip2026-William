package com.example.ecotrip2026.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ecotrip2026.viewmodel.EcoTripViewModel
import com.example.ecotrip2026.viewmodel.EcoTripViewModelFactory

@Composable
fun EcoTripNavHost(
    navController: NavHostController = rememberNavController(),
    viewModel: EcoTripViewModel = viewModel(factory = EcoTripViewModelFactory.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = FormularioRoute
    ) {
        composable<FormularioRoute> {
            Scaffold { padding ->
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "Formulario EcoTrip")

                    TextField(
                        value = uiState.nombre,
                        onValueChange = viewModel::actualizarNombre,
                        label = { Text("Nombre") }
                    )

                    TextField(
                        value = uiState.destino,
                        onValueChange = viewModel::actualizarDestino,
                        label = { Text("Destino") }
                    )

                    TextField(
                        value = uiState.diasDuracion,
                        onValueChange = viewModel::actualizarDiasDuracion,
                        label = { Text("Días de duración") }
                    )

                    Text(text = "Transporte: ${uiState.tipoTransporte}")

                    Switch(
                        checked = uiState.huellaCarbonoActiva,
                        onCheckedChange = viewModel::actualizarHuellaCarbono
                    )

                    uiState.mensajeError?.let {
                        Text(text = it)
                    }

                    Button(
                        onClick = {
                            if (viewModel.validarFormulario()) {
                                navController.navigate(
                                    ResumenRoute(
                                        nombre = uiState.nombre,
                                        tipoTransporte = uiState.tipoTransporte,
                                        huellaCarbonoActiva = uiState.huellaCarbonoActiva
                                    )
                                ) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    ) {
                        Text("Ver resumen")
                    }
                }
            }
        }

        composable<ResumenRoute> { backStackEntry ->
            val datos = backStackEntry.toRoute<ResumenRoute>()

            Scaffold { padding ->
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "Resumen del viaje")
                    Text(text = "Viajero: ${datos.nombre}")
                    Text(text = "Transporte: ${datos.tipoTransporte}")
                    Text(
                        text = "Ruta baja en carbono: ${
                            if (datos.huellaCarbonoActiva) "Sí" else "No"
                        }"
                    )

                    Button(
                        onClick = {
                            navController.navigate(FormularioRoute) {
                                popUpTo<FormularioRoute> {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Text("Volver al formulario")
                    }
                }
            }
        }
    }
}

package com.example.minedustmonitor.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
// Importar el ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.minedustmonitor.data.local.AppDatabase
import com.example.minedustmonitor.data.model.MedicionPolvo
import com.example.minedustmonitor.data.network.NetworkModule
import com.example.minedustmonitor.data.network.MedicionRemoteRepository
import com.example.minedustmonitor.data.repository.MedicionRepository
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenMedicionesPolvo(
    // Recibe la factory desde MainActivity
    factory: MedicionViewModelFactory
) {
    // 1. Inicializa el ViewModel usando la factory
    val viewModel: MedicionViewModel = viewModel(factory = factory)

    // 2. Observa el UiState del ViewModel
    val uiState by viewModel.uiState.collectAsState()

    // 3. Los estados de los campos de texto se quedan en la UI
    var nivelPolvo by remember { mutableStateOf("") }
    var areaTrabajo by remember { mutableStateOf("") }
    var equipoSensor by remember { mutableStateOf("") }
    var turno by remember { mutableStateOf("Mañana") }
    var editingId by remember { mutableStateOf<Int?>(null) }

    // Evitar inicializar DB / red cuando estamos en el preview de herramientas
    val isPreview = LocalInspectionMode.current
    if (isPreview) {
        // UI ligera para preview, evita inicializar Room/Red
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Preview: Monitoreo de Sílice", fontWeight = FontWeight.Bold)
        }
        return
    }

    fun clearForm() {
        nivelPolvo = ""
        areaTrabajo = ""
        equipoSensor = ""
        turno = "Mañana"
        editingId = null
    }

    fun guardarMedicion() {
        // Delega la lógica al ViewModel
        viewModel.guardarMedicion(
            nivelPolvoStr = nivelPolvo,
            areaTrabajo = areaTrabajo,
            equipoSensor = equipoSensor,
            turno = turno,
            editingId = editingId
        )
        // Limpia el formulario en la UI
        clearForm()
    }

    fun eliminarMedicion(id: Int) {
        // Delega la lógica al ViewModel
        viewModel.eliminarMedicion(id)
    }

    fun editarMedicion(medicion: MedicionPolvo) {
        editingId = medicion.id
        nivelPolvo = medicion.nivelPolvo.toString()
        areaTrabajo = medicion.areaTrabajo
        equipoSensor = medicion.equipoSensor
        turno = medicion.turno
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Monitoreo de Sílice",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2E7D32)
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { guardarMedicion() }, // Llama a la nueva función
                containerColor = Color(0xFF2E7D32),
                contentColor = Color.White
            ) {
                Text(if (editingId == null) "+" else "✓")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
        ) {
            // 6. Lee el estado de carga desde el uiState
            if (uiState.isLoading) {
                // ✅ Indicador visual de carga
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF2E7D32))
                }
            } else {
                // ✅ Tarjeta de resumen
                Card(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Resumen de Seguridad",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // 7. Lee la lista de mediciones desde el uiState
                        val alertasPeligro = uiState.mediciones.count { it.estadoAlerta == "Peligro" }
                        val alertasPrecaucion = uiState.mediciones.count { it.estadoAlerta == "Precaución" }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            EstadisticaItem(
                                valor = alertasPeligro.toString(),
                                label = "Alertas Peligro",
                                color = Color(0xFFF44336)
                            )
                            EstadisticaItem(
                                valor = alertasPrecaucion.toString(),
                                label = "En Precaución",
                                color = Color(0xFFFF9800)
                            )
                            EstadisticaItem(
                                valor = uiState.mediciones.size.toString(),
                                label = "Total Mediciones",
                                color = Color(0xFF2196F3)
                            )
                        }
                    }
                }

                // ✅ Formulario (Este código queda casi igual, ya que usa estados locales)
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            if (editingId == null) "Nueva Medición" else "Editando Medición",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = nivelPolvo,
                            onValueChange = { nivelPolvo = it },
                            label = { Text("Nivel de Polvo (μg/m³)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = areaTrabajo,
                            onValueChange = { areaTrabajo = it },
                            label = { Text("Área de Trabajo") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = equipoSensor,
                            onValueChange = { equipoSensor = it },
                            label = { Text("Equipo Sensor") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Turno:", style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            listOf("Mañana", "Tarde", "Noche").forEach { item ->
                                FilterChip(
                                    selected = turno == item,
                                    onClick = { turno = item },
                                    label = { Text(item) }
                                )
                            }
                        }
                    }
                }

                // ✅ Lista de mediciones
                Text(
                    "Historial de Mediciones",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .weight(1f)
                ) {
                    // 8. Lee la lista de mediciones desde el uiState
                    items(uiState.mediciones) { medicion ->
                        ItemMedicion(
                            medicion = medicion,
                            onEdit = { editarMedicion(medicion) },
                            onDelete = { eliminarMedicion(medicion.id) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ItemMedicion(
    medicion: MedicionPolvo,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(medicion.getColorAlerta())
                )

                Text(
                    "${medicion.nivelPolvo} μg/m³",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = medicion.getColorAlerta()
                )

                Row {
                    TextButton(onClick = onEdit) {
                        Text("Editar", color = Color(0xFF2196F3))
                    }
                    TextButton(onClick = onDelete) {
                        Text("Eliminar", color = Color(0xFFF44336))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Área: ${medicion.areaTrabajo}")
            Text("Sensor: ${medicion.equipoSensor} • Turno: ${medicion.turno}")

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    medicion.getNivelRiesgo(),
                    fontWeight = FontWeight.Bold,
                    color = medicion.getColorAlerta()
                )

                Text(
                    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                        .format(Date(medicion.fechaMedicion))
                )
            }
        }
    }
}

@Composable
fun EstadisticaItem(valor: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            valor,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = Color.Gray
        )
    }
}
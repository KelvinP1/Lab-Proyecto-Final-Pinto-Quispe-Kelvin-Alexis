package com.example.minedustmonitor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier // Importar Modifier
import com.example.minedustmonitor.data.local.AppDatabase // Asumimos esta importación
import com.example.minedustmonitor.data.network.MedicionRemoteRepository
import com.example.minedustmonitor.data.network.NetworkModule
import com.example.minedustmonitor.data.repository.MedicionRepository
import com.example.minedustmonitor.ui.screens.MedicionViewModelFactory
import com.example.minedustmonitor.ui.screens.ScreenMedicionesPolvo
import com.example.minedustmonitor.ui.theme.MineDustMonitorTheme

class MainActivity : ComponentActivity() {

    // Usamos 'by lazy' para crear la cadena de dependencias
    // solo una vez, cuando se acceda por primera vez.
    private val medicionViewModelFactory by lazy {
        // 1. Contexto de la aplicación
        val context = applicationContext

        // 2. Base de datos
        // NOTA: Idealmente, 'AppDatabase.getDatabase' no debería hacer
        // .build() en el hilo principal. Si sigue fallando aquí,
        // tendrás que arreglar tu archivo AppDatabase.kt (que no compartiste)
        // para usar un inicializador en la clase Application.
        // Pero esto ya saca la lógica del Composable.
        val db = AppDatabase.getDatabase(context)
        val dao = db.medicionPolvoDao()

        // 3. Red
        val api = NetworkModule.provideApiService()
        val remoteRepo = MedicionRemoteRepository(api)

        // 4. Repositorio
        val repository = MedicionRepository(dao, remoteRepo)

        // 5. Fábrica del ViewModel
        MedicionViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MineDustMonitorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(), // [cite: 78]
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Le pasamos la fábrica a la pantalla
                    ScreenMedicionesPolvo(factory = medicionViewModelFactory)
                }
            }
        }
    }
}
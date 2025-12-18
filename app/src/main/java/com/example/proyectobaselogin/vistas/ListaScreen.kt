package com.example.proyectobaselogin.vistas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.proyectobaselogin.models.SensorData
import com.google.firebase.database.*

data class SensorItem(
    val id: String = "",
    val data: SensorData = SensorData()
)

@Composable
fun ListaScreen(
    onBackToMenu: () -> Unit
) {
    val ref = FirebaseDatabase.getInstance().getReference("datos")
    var listaDatos by remember { mutableStateOf(listOf<SensorItem>()) }

    // Escuchar cambios en RTDB
    DisposableEffect(Unit) {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children.mapNotNull { child ->
                    val id = child.key ?: return@mapNotNull null

                    fun asFloat(key: String): Float {
                        val v = child.child(key).value
                        return when (v) {
                            is Number -> v.toFloat()
                            is String -> v.toFloatOrNull() ?: 0f
                            else -> 0f
                        }
                    }

                    val data = SensorData(
                        temperatura = asFloat("temperatura"),
                        humedad = asFloat("humedad"),
                        humo = asFloat("humo")
                    )

                    SensorItem(id = id, data = data)
                }.reversed() // últimos al final -> si quieres últimos arriba, quita reversed()

                listaDatos = items
            }

            override fun onCancelled(error: DatabaseError) {}
        }

        ref.addValueEventListener(listener)
        onDispose { ref.removeEventListener(listener) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        TextButton(
            onClick = onBackToMenu,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Text(
                text = "Menú",
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                color = Color(0xFF6A1B9A)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(top = 48.dp)
        ) {

            Text(
                text = "Listado de datos (RTDB)",
                style = MaterialTheme.typography.headlineSmall,
                color = Color(0xFF6A1B9A)
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (listaDatos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Sin datos aún.")
                }
            } else {
                LazyColumn {
                    items(listaDatos) { item ->
                        val sensor = item.data
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFE1BEE7)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "🌡 Temperatura: ${"%.1f".format(sensor.temperatura)} °C",
                                    color = Color(0xFF4A148C)
                                )
                                Text(
                                    text = "💧 Humedad: ${"%.1f".format(sensor.humedad)} %",
                                    color = Color(0xFF4A148C)
                                )
                                Text(
                                    text = "🔥 Humo: ${"%.0f".format(sensor.humo)}",
                                    color = Color(0xFF4A148C)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

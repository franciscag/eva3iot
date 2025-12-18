package com.example.proyectobaselogin.vistas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.database.*

// BORRAR ESTE MENSAJE DESPUES ↓↓
// HICE MUCHAS MODIFICACIONES -- RECOMENDACION COPIAR Y PEGAR

@Composable
fun Advertencia01(texto: String) {
    Text(
        text = "⚠ $texto",
        color = Color.Red,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(top = 16.dp)
    )
}

@Composable
fun HumedadScreen(onBackToMenu: () -> Unit) {
    var humedad by remember { mutableStateOf(0.0f) }

    DisposableEffect(Unit) {
        // OBTINE TODOS TODOS LOS DATOS DE sensores\
        val objectFB = FirebaseDatabase.getInstance().getReference("sensores")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // SOLO CAPTURA EL DATO DE LA FILA humedad\
                val valor = snapshot.child("humedad").value
                humedad = when (valor) {
                    is Number -> valor.toFloat()
                    is String -> valor.toFloatOrNull() ?: 0f
                    else -> 0f
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        }

        objectFB.addValueEventListener(listener)
        onDispose { objectFB.removeEventListener(listener) }
    }

    val advertencia = when {
        humedad >= 80f -> "Humedad demasiado alta"
        humedad <= 20f -> "Humedad muy baja"
        else -> null
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFFC49DCB)),
        contentAlignment = Alignment.Center
    ) {
        TextButton(
            onClick = onBackToMenu,
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
        ) { Text("Menú", fontWeight = FontWeight.Bold) }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Humedad actual", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))

            Card(
                modifier = Modifier.width(200.dp).height(100.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF673AB7))
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    // EL .1f PERMITE CORTAR LOS DECIMALES
                    Text("${"%.1f".format(humedad)}%", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                }
            }

            advertencia?.let { Advertencia01(it) }
        }
    }
}

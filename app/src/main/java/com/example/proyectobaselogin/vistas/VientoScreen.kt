package com.example.proyectobaselogin.vistas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// BORRAR ESTE MENSAJE DESPUES ↓↓
// RECOMENDACION BORRAR ESTE ARCHIVO .KT SI YA DESCARTARON LA IDEA
// DE CASO CONTRARIO SERIA COPIAR UNO DE LOS ARCHIVOS, como el de temperatura
// y luego adecuarlos al contexto, si lo hacen MODIFICAR el model

// IDEA DESCARTADA -- VIENTO NO - NO toque nada de aqui

@Composable
fun Advertencia03(texto: String) {
    Text(
        text = "⚠ $texto",
        color = Color.Red,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(top = 16.dp)
    )
}

@Composable
fun VientoScreen(
    velocidadViento: String,
    onBackToMenu: () -> Unit
) {
    val velocidadNum = velocidadViento
        .filter { it.isDigit() }
        .toIntOrNull() ?: 0

    val advertencia = if (velocidadNum >= 50) {
        "Velocidad de viento peligrosa"
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC49DCB))
    ) {

        // Botón menú
        TextButton(
            onClick = onBackToMenu,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Text(
                text = "Menú",
                fontWeight = FontWeight.Bold
            )
        }


        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Viento actual",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier
                    .width(200.dp)
                    .height(100.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF673AB7)
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = velocidadViento,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                }
            }
        }


        advertencia?.let {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
            ) {
                Advertencia03(it)
            }
        }
    }
}


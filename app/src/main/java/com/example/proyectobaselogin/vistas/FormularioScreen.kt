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
import com.example.proyectobaselogin.models.SensorData
import com.google.firebase.database.FirebaseDatabase

@Composable
fun FormularioScreen(
    onBackToMenu: () -> Unit
) {
    val ref = FirebaseDatabase.getInstance().getReference("datos")

    var temperatura by remember { mutableStateOf("") }
    var humedad by remember { mutableStateOf("") }
    var humo by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    val morado = Color(0xFF6A1B9A)
    val moradoClaro = Color(0xFF9C4DCC)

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
                color = morado
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(top = 48.dp),
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Agregar datos",
                style = MaterialTheme.typography.headlineSmall,
                color = morado
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = temperatura,
                onValueChange = { temperatura = it },
                label = { Text("Temperatura") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = morado,
                    focusedLabelColor = morado,
                    cursorColor = morado
                )
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = humedad,
                onValueChange = { humedad = it },
                label = { Text("Humedad") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = morado,
                    focusedLabelColor = morado,
                    cursorColor = morado
                )
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = humo,
                onValueChange = { humo = it },
                label = { Text("Humo") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = morado,
                    focusedLabelColor = morado,
                    cursorColor = morado
                )
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    val t = temperatura.toFloatOrNull()
                    val h = humedad.toFloatOrNull()
                    val s = humo.toFloatOrNull()

                    if (t == null || h == null || s == null) {
                        mensaje = "Valores inválidos. Revisa los campos."
                        return@Button
                    }

                    val data = SensorData(
                        temperatura = t,
                        humedad = h,
                        humo = s
                    )

                    // Guarda como registro nuevo en /datos/{pushId}
                    ref.push().setValue(data)
                        .addOnSuccessListener {
                            mensaje = "Datos guardados correctamente"
                            temperatura = ""
                            humedad = ""
                            humo = ""
                        }
                        .addOnFailureListener {
                            mensaje = "Error al guardar los datos"
                        }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = morado,
                    contentColor = Color.White
                )
            ) {
                Text("Guardar")
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = mensaje,
                color = moradoClaro
            )
        }
    }
}

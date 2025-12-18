package com.example.proyectobaselogin.vistas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.proyectobaselogin.models.SensorData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

private const val HUMO_UMBRAL = 2000f

@Composable
fun MenuScreen(
    navController: NavController,
    auth: FirebaseAuth
) {
    var sensorData by remember { mutableStateOf(SensorData()) }


    DisposableEffect(Unit) {
        val ref = FirebaseDatabase.getInstance().getReference("sensores")


        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) return

                fun asFloat(key: String): Float {
                    val v = snapshot.child(key).value
                    return when (v) {
                        is Number -> v.toFloat()
                        is String -> v.toFloatOrNull() ?: 0f
                        else -> 0f
                    }
                }

                sensorData = SensorData(
                    humo = asFloat("humo"),
                    humedad = asFloat("humedad"),
                    temperatura = asFloat("temperatura")
                )
            }

            override fun onCancelled(error: DatabaseError) {}
        }

        ref.addValueEventListener(listener)
        onDispose { ref.removeEventListener(listener) }
    }

    val estadoHumo = if (sensorData.humo >= HUMO_UMBRAL) "Existente" else "Inexistente"

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFC49DCB)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(8.dp))

            Column(modifier = Modifier.fillMaxWidth()) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SensorCircle(
                        label = "Temperatura",
                        value = "${"%.1f".format(sensorData.temperatura)} °C",
                        bg = Color(0xFF673AB7),
                        onClick = { navController.navigate("temperatura") }
                    )

                    SensorCircle(
                        label = "Humedad",
                        value = "${"%.1f".format(sensorData.humedad)} %",
                        bg = Color(0xFF673AB7),
                        onClick = { navController.navigate("humedad") }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SensorCircle(
                        label = "Humo",
                        value = estadoHumo,
                        bg = if (sensorData.humo >= HUMO_UMBRAL) Color.Red else Color(0xFF673AB7),
                        onClick = { navController.navigate("humo") }
                    )

                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .padding(4.dp)
                            .background(Color.White, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "RTDB 🔥\n/sensores 🔥",
                            textAlign = TextAlign.Center,
                            color = Color(0xFF673AB7),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(Color.White, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Prevención que protege vidas 🔥",
                    fontSize = 20.sp,
                    color = Color(0xFF673AB7)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // BOTON DE REGRESO AL MENU
            Button(
                onClick = {
                    auth.signOut()
                    navController.navigate("login") {
                        popUpTo("menu") { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF673AB7),
                    contentColor = Color.White
                )
            ) {
                Text("Cerrar sesión", fontWeight = FontWeight.Bold)
            }
        }
    }
}



// ESTA FUNCION ES USADA PARA AUTOMATIZAR LA VISUALIZACION DE DATOS,
// LA DEFINICION DE LOS COLORES LAS ETIQUETAS DE ELEMENTOS
@Composable
private fun SensorCircle(
    label: String,
    value: String,
    bg: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(160.dp)
            .padding(4.dp)
            .clickable { onClick() },
        shape = CircleShape,
        color = bg,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = label,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                color = Color.White
            )
        }
    }
}

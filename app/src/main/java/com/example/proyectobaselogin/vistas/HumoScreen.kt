package com.example.proyectobaselogin.vistas

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.proyectobaselogin.utils.NotificationHelper
import com.google.firebase.database.*

private const val HUMO_UMBRAL = 300f

@Composable
fun Advertencia02(texto: String) {
    Text(
        text = "⚠ $texto",
        color = Color.Red,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(top = 16.dp)
    )
}

@Composable
fun HumoScreen(onBackToMenu: () -> Unit) {

    var humo by remember { mutableStateOf(0.0f) }
    var notificacionEnviada by remember { mutableStateOf(false) }

    val context = LocalContext.current

    // Lanzador para pedir permiso de notificación (Android 13+)
    val requestPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { /* isGranted -> podrías guardar el resultado si lo necesitas */ }

    // Crear canal + pedir permiso una sola vez
    LaunchedEffect(Unit) {
        NotificationHelper.crearCanal(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    DisposableEffect(Unit) {

        val objectFB = FirebaseDatabase.getInstance().getReference("sensores")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val valor = snapshot.child("humo").value
                humo = when (valor) {
                    is Number -> valor.toFloat()
                    is String -> valor.toFloatOrNull() ?: 0f
                    else -> 0f
                }

                if (humo >= HUMO_UMBRAL && !notificacionEnviada) {
                    NotificationHelper.mostrar(context, humo.toInt())
                    notificacionEnviada = true
                } else if (humo < HUMO_UMBRAL) {
                    notificacionEnviada = false
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        }

        objectFB.addValueEventListener(listener)
        onDispose { objectFB.removeEventListener(listener) }
    }

    val textoHumo = if (humo >= HUMO_UMBRAL) "Alto" else "Bajo"
    val advertencia = if (humo >= HUMO_UMBRAL) "Nivel de CO2 alto" else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC49DCB))
    ) {

        TextButton(
            onClick = onBackToMenu,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Text("Menu", fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Nivel de humo",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier
                    .width(200.dp)
                    .height(100.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        if (humo >= HUMO_UMBRAL) Color.Red else Color(0xFF673AB7)
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$textoHumo\n(${("%.1f").format(humo)})",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                }
            }

            advertencia?.let { Advertencia02(it) }
        }
    }
}

//hola jsjs
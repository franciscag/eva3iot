package com.example.proyectobaselogin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.proyectobaselogin.vistas.LoginScreen
import com.example.proyectobaselogin.vistas.RegisterScreen
import com.example.proyectobaselogin.ui.theme.ProyectoBaseLoginTheme
import com.example.proyectobaselogin.vistas.FormularioScreen
import com.example.proyectobaselogin.vistas.HumedadScreen
import com.example.proyectobaselogin.vistas.HumoScreen
import com.example.proyectobaselogin.vistas.ListaScreen
import com.example.proyectobaselogin.vistas.MenuScreen
import com.example.proyectobaselogin.vistas.TemperaturaScreen
import com.example.proyectobaselogin.vistas.VientoScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            auth = Firebase.auth

            ProyectoBaseLoginTheme {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {

                        NavHost(
                            navController = navController,
                            startDestination = "login",
                        ) {
                            composable("login") {
                                LoginScreen(navController = navController, auth = auth)
                            }
                            composable("register") {
                                RegisterScreen(navController = navController, auth = auth)
                            }
                            composable("menu") {
                                MenuScreen(navController = navController, auth = auth)
                            }
                            composable("Lista") {
                                ListaScreen(
                                    onBackToMenu = { navController.navigate("menu") }
                                )
                            }

                            composable("Formulario") {
                                FormularioScreen(
                                    onBackToMenu = { navController.navigate("menu") }
                                )
                            }

                            composable("humedad") {
                                HumedadScreen(
                                    onBackToMenu = { navController.navigate("menu") }
                                )
                            }
                            composable("humo") {
                                HumoScreen(
                                    onBackToMenu = { navController.navigate("menu") }
                                )
                            }
                            composable("temperatura") {
                                TemperaturaScreen(
                                    onBackToMenu = { navController.navigate("menu") }
                                )
                            }
                            composable("viento") {
                                VientoScreen(velocidadViento = "30 km/h",
                                    onBackToMenu = {
                                        navController.navigate("menu")
                                    })
                            }

                        }


                    }
                }
            }
        }
    }
}
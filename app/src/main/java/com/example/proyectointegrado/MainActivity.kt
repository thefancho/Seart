package com.example.proyectointegrado

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.proyectointegrado.data.UserPreferences
import com.example.proyectointegrado.navegacion.NavegacionApp
import com.example.proyectointegrado.ui.theme.ProyectoIntegradoTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var userPreferences: UserPreferences
    private lateinit var navController: NavHostController
    private lateinit var auth: FirebaseAuth
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = Firebase.auth
        enableEdgeToEdge()
        setContent {
            navController = rememberNavController()
            ProyectoIntegradoTheme {
                NavegacionApp(navController,userPreferences)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val usuario = auth.currentUser
        if(usuario!=null){
            Log.i("Nacho","usuario ya logueado")
            auth.signOut()
        }
    }
}


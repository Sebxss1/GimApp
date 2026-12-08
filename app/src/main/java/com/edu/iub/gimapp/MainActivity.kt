package com.edu.iub.gimapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.edu.iub.gimapp.domain.repository.SesionRepository
import com.edu.iub.gimapp.navigation.AppNavigation
import com.edu.iub.gimapp.ui.theme.GimAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var sesion: SesionRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GimAppTheme { AppNavigation(sesion) }
        }
    }
}

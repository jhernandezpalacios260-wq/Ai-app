package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.di.AppContainer
import com.example.ui.LunaStudioApp
import com.example.ui.LunaStudioViewModel
import com.example.ui.theme.LunaAIStudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val container = AppContainer(applicationContext)

        setContent {
            LunaAIStudioTheme {
                val studioViewModel: LunaStudioViewModel = viewModel(
                    factory = LunaStudioViewModel.provideFactory(application, container)
                )
                LunaStudioApp(viewModel = studioViewModel)
            }
        }
    }
}

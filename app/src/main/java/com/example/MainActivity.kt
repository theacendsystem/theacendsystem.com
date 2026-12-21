package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.AiFaceRepository
import com.example.data.AiSkillRepository
import com.example.data.AppDatabase
import com.example.data.AscendRepository
import com.example.ui.AscendApp
import com.example.ui.MainViewModel
import com.example.ui.theme.AscendTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Step 1: Configure Firebase App Check with launch intent before any UI or ViewModel
        configureAppCheck(this, intent)

        // Step 2: Edge-to-edge void chrome
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        // Step 3: Constructor injection for Room + Firebase AI Logic repositories
        val database = AppDatabase.getInstance(applicationContext)
        val repository = AscendRepository(database.appDao())
        val aiSkillRepository = AiSkillRepository()
        val aiFaceRepository = AiFaceRepository()
        val viewModel = ViewModelProvider(
            this,
            MainViewModel.Factory(repository, aiSkillRepository, aiFaceRepository)
        )[MainViewModel::class.java]

        setContent {
            AscendTheme {
                AscendApp(viewModel = viewModel)
            }
        }
    }
}

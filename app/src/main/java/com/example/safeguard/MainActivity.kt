package com.example.safeguard

import android.os.Bundle
import com.example.safeguard.screens.HomeScreen
import com.example.safeguard.screens.MapScreen
import com.example.safeguard.screens.ContactsScreen
import com.example.safeguard.screens.SettingsScreen
import com.example.safeguard.screens.BottomNavigationBar
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SafeGuardApp()
        }
    }
}

@Composable
fun SafeGuardApp() {

    var selectedScreen by remember {
        mutableStateOf("Home")
    }

    Scaffold(
        containerColor = Color(0xFFF5F7F8),

        bottomBar = {
            BottomNavigationBar(
                selectedScreen = selectedScreen,
                onScreenSelected = {
                    selectedScreen = it
                }
            )
        }

    ) { paddingValues ->

        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            when (selectedScreen) {

                "Home" -> HomeScreen()

                "Map" -> MapScreen()

                "Contacts" -> ContactsScreen()

                "Settings" -> SettingsScreen()
            }
        }
    }
}











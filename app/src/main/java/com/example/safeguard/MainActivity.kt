package com.example.safeguard

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat

import com.example.safeguard.screens.BottomNavigationBar
import com.example.safeguard.screens.ContactsScreen
import com.example.safeguard.screens.HomeScreen
import com.example.safeguard.screens.MapScreen
import com.example.safeguard.screens.SettingsScreen


class MainActivity : ComponentActivity() {

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) {
            // Permissions are checked again when required.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestSafetyPermissions()

        setContent {
            SafeGuardApp()
        }
    }

    private fun requestSafetyPermissions() {

        val permissions = mutableListOf<String>()

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CALL_PHONE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(
                Manifest.permission.CALL_PHONE
            )
        }

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(
                Manifest.permission.SEND_SMS
            )
        }

        if (permissions.isNotEmpty()) {

            permissionLauncher.launch(
                permissions.toTypedArray()
            )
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

    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            when (selectedScreen) {

                "Home" -> {

                    HomeScreen(
                        onOpenDisasterMap = {
                            selectedScreen = "Map"
                        }
                    )
                }

                "Map" -> {

                    MapScreen()
                }

                "Contacts" -> {

                    ContactsScreen()
                }

                "Settings" -> {

                    SettingsScreen()
                }
            }
        }
    }
}
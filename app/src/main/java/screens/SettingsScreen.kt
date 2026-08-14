package com.example.safeguard.screens

import android.content.Context
import android.content.Intent
import android.net.Uri

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val SETTINGS_PREFS = "safeguard_settings"

private val SettingsDark = Color(0xFF101820)
private val SettingsBlue = Color(0xFF2876B8)
private val SettingsOrange = Color(0xFFE06B32)
private val SettingsGreen = Color(0xFF2B9A59)
private val SettingsBackground = Color(0xFFF5F7F8)

@Composable
fun SettingsScreen() {

    val context = LocalContext.current

    val prefs = remember {
        context.getSharedPreferences(
            SETTINGS_PREFS,
            Context.MODE_PRIVATE
        )
    }

    var emergencyNotifications by remember {
        mutableStateOf(
            prefs.getBoolean(
                "emergency_notifications",
                true
            )
        )
    }

    var locationSharing by remember {
        mutableStateOf(
            prefs.getBoolean(
                "location_sharing",
                true
            )
        )
    }

    var safetyMode by remember {
        mutableStateOf(
            prefs.getBoolean(
                "safety_mode",
                true
            )
        )
    }

    var showPrivacyDialog by remember {
        mutableStateOf(false)
    }

    var showAboutDialog by remember {
        mutableStateOf(false)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SettingsBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Settings",
                        color = SettingsDark,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(3.dp)
                    )

                    Text(
                        text = "Manage your SafeGuard protection",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(SettingsDark),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "⚙",
                        color = Color.White,
                        fontSize = 23.sp
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(7.dp)
            )
        }

        item {

            // SAFETY STATUS
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE7F6EC)
                ),
                shape = RoundedCornerShape(20.dp)
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(17.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(45.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = "🛡️",
                            fontSize = 22.sp
                        )
                    }

                    Spacer(
                        modifier = Modifier.width(12.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = if (safetyMode) {
                                "Safety Mode Active"
                            } else {
                                "Safety Mode Paused"
                            },
                            color = if (safetyMode) {
                                SettingsGreen
                            } else {
                                Color.Gray
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (safetyMode) {
                                "SafeGuard emergency protection is enabled."
                            } else {
                                "Enhanced protection is currently disabled."
                            },
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }

                    Text(
                        text = if (safetyMode) {
                            "● ON"
                        } else {
                            "○ OFF"
                        },
                        color = if (safetyMode) {
                            SettingsGreen
                        } else {
                            Color.Gray
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {

            SectionTitle(
                text = "EMERGENCY & SAFETY"
            )
        }

        item {

            SettingSwitchCard(
                icon = "🔔",
                title = "Emergency Notifications",
                subtitle = "Receive important emergency alerts",
                checked = emergencyNotifications,
                onCheckedChange = {

                    emergencyNotifications = it

                    prefs.edit()
                        .putBoolean(
                            "emergency_notifications",
                            it
                        )
                        .apply()
                }
            )
        }

        item {

            SettingSwitchCard(
                icon = "📍",
                title = "Location Sharing",
                subtitle = "Allow SafeGuard to use your location for emergency features",
                checked = locationSharing,
                onCheckedChange = {

                    locationSharing = it

                    prefs.edit()
                        .putBoolean(
                            "location_sharing",
                            it
                        )
                        .apply()
                }
            )
        }

        item {

            SettingSwitchCard(
                icon = "🛡️",
                title = "Safety Mode",
                subtitle = "Enhanced emergency protection",
                checked = safetyMode,
                onCheckedChange = {

                    safetyMode = it

                    prefs.edit()
                        .putBoolean(
                            "safety_mode",
                            it
                        )
                        .apply()
                }
            )
        }

        item {

            SectionTitle(
                text = "PRIVACY & SECURITY"
            )
        }

        item {

            SettingActionCard(
                icon = "🔒",
                title = "Privacy & Security",
                subtitle = "Manage your safety information",
                onClick = {
                    showPrivacyDialog = true
                }
            )
        }

        item {

            SettingActionCard(
                icon = "👥",
                title = "Trusted Contacts",
                subtitle = "Your emergency contacts are managed from the Contacts tab",
                onClick = {
                    // Contacts are managed from the Contacts tab.
                }
            )
        }

        item {

            SectionTitle(
                text = "ABOUT SAFEGUARD"
            )
        }

        item {

            SettingActionCard(
                icon = "ℹ️",
                title = "About SafeGuard",
                subtitle = "Safety information and app details",
                onClick = {
                    showAboutDialog = true
                }
            )
        }

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(18.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "SafeGuard",
                        color = SettingsDark,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(3.dp)
                    )

                    Text(
                        text = "Smart Disaster & Emergency Protection",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Divider(
                        color = Color(0xFFECEFF1)
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "Version 1.0",
                        color = Color.Gray,
                        fontSize = 10.sp
                    )
                }
            }
        }

        item {

            Spacer(
                modifier = Modifier.height(75.dp)
            )
        }
    }

    // PRIVACY DIALOG
    if (showPrivacyDialog) {

        AlertDialog(
            onDismissRequest = {
                showPrivacyDialog = false
            },

            title = {
                Text(
                    text = "🔒 Privacy & Security",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Column {

                    Text(
                        text = "SafeGuard uses information such as your trusted contacts and location only to provide emergency-related features.",
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = "Location sharing can be controlled from the settings above. Trusted contacts can be managed from the Contacts tab.",
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showPrivacyDialog = false
                    }
                ) {

                    Text(
                        text = "CLOSE",
                        color = SettingsBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    // ABOUT DIALOG
    if (showAboutDialog) {

        AlertDialog(
            onDismissRequest = {
                showAboutDialog = false
            },

            title = {
                Text(
                    text = "🛡️ About SafeGuard",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Column {

                    Text(
                        text = "SafeGuard is a Smart Disaster & Emergency Protection app designed to provide quick access to emergency services, trusted contacts, location-based assistance and safety information.",
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "Version 1.0",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showAboutDialog = false
                    }
                ) {

                    Text(
                        text = "CLOSE",
                        color = SettingsBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}


// ============================================================
// SECTION TITLE
// ============================================================

@Composable
private fun SectionTitle(
    text: String
) {

    Text(
        text = text,
        modifier = Modifier.padding(
            top = 6.dp,
            start = 3.dp
        ),
        color = Color(0xFF4A5055),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp
    )
}


// ============================================================
// SWITCH SETTING CARD
// ============================================================

@Composable
private fun SettingSwitchCard(
    icon: String,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (checked)
                            Color(0xFFEAF3FA)
                        else
                            Color(0xFFF0F2F3)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = icon,
                    fontSize = 22.sp
                )
            }

            Spacer(
                modifier = Modifier.width(13.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    color = SettingsDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(3.dp)
                )

                Text(
                    text = subtitle,
                    color = Color.Gray,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = SettingsBlue,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFFD1D6DA)
                )
            )
        }
    }
}


// ============================================================
// ACTION SETTING CARD
// ============================================================

@Composable
private fun SettingActionCard(
    icon: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF0F2F3)),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = icon,
                    fontSize = 21.sp
                )
            }

            Spacer(
                modifier = Modifier.width(13.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    color = SettingsDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(3.dp)
                )

                Text(
                    text = subtitle,
                    color = Color.Gray,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }

            Text(
                text = "›",
                color = Color.Gray,
                fontSize = 27.sp
            )
        }
    }
}
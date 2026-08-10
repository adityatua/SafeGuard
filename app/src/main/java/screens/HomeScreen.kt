package com.example.safeguard.screens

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen() {

    var showSOSDialog by remember {
        mutableStateOf(false)
    }

    var emergencyActivated by remember {
        mutableStateOf(false)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        item {

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(Color(0xFF101820)),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "S",
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(
                    modifier = Modifier.width(14.dp)
                )

                Text(
                    text = "SafeGuard",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE06B32)
                )

                Spacer(
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "● SECURE",
                    color = Color(0xFF278B50),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.width(10.dp)
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD7E0E5)),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "👤",
                        fontSize = 24.sp
                    )
                }
            }
        }

        item {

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
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "●",
                        color = Color(0xFF2BA35A),
                        fontSize = 25.sp
                    )

                    Spacer(
                        modifier = Modifier.width(10.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Active Tracking Enabled",
                            color = Color(0xFF278B50),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Broadcasting to Trusted Contacts",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }

                    Text(
                        text = "›",
                        fontSize = 30.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF101820)
                ),
                shape = RoundedCornerShape(27.dp)
            ) {

                Column(
                    modifier = Modifier.padding(22.dp)
                ) {

                    Text(
                        text = "EMERGENCY DISPATCH",
                        color = Color(0xFFFF5B61),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )

                    Text(
                        text = "Need Immediate Help?",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        Button(
                            onClick = {
                                showSOSDialog = true
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF3038)
                            ),
                            shape = RoundedCornerShape(35.dp)
                        ) {

                            Text(
                                text = "⚠ SOS",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                // Side alert action will be added later
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF172A3D)
                            ),
                            shape = RoundedCornerShape(35.dp)
                        ) {

                            Text(
                                text = "Side to Alert ›",
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(13.dp)
                    )

                    Text(
                        text = if (emergencyActivated)
                            "Emergency response is currently activated."
                        else
                            "Trigger dispatch, trusted contacts, and emergency guard response.",
                        color = if (emergencyActivated)
                            Color(0xFFFF8A8A)
                        else
                            Color(0xFFB9C0C5),
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {

            Text(
                text = "CORE DISPATCH SERVICES",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4A5055)
            )
        }

        item {

            ServiceCard(
                icon = "🛡️",
                title = "Police / Law Enforcement",
                subtitle = "100 | Dial Quickly",
                onClick = {
                    // Police action will be added later
                }
            )
        }

        item {

            ServiceCard(
                icon = "🔥",
                title = "Fire / Hazard Response",
                subtitle = "101 | Dial Quickly",
                onClick = {
                    // Fire action will be added later
                }
            )
        }

        item {

            ServiceCard(
                icon = "❤️",
                title = "Ambulance / Medical Trauma",
                subtitle = "102 | Dial Quickly",
                onClick = {
                    // Ambulance action will be added later
                }
            )
        }

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "GUARDIANS",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A5055)
                )

                Spacer(
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "Manage (3)",
                    color = Color(0xFF2774A8),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                GuardianCard(
                    modifier = Modifier.weight(1f),
                    name = "Father",
                    onClick = {
                        // Father action later
                    }
                )

                GuardianCard(
                    modifier = Modifier.weight(1f),
                    name = "Mother",
                    onClick = {
                        // Mother action later
                    }
                )

                GuardianCard(
                    modifier = Modifier.weight(1f),
                    name = "Brother",
                    onClick = {
                        // Brother action later
                    }
                )
            }
        }

        item {

            Text(
                text = "QUICK ACCESS",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4A5055)
            )
        }

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                QuickAccessCard(
                    modifier = Modifier.weight(1f),
                    icon = "🗺️",
                    title = "Disaster Map"
                )

                QuickAccessCard(
                    modifier = Modifier.weight(1f),
                    icon = "📞",
                    title = "Poison Control"
                )
            }
        }

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                QuickAccessCard(
                    modifier = Modifier.weight(1f),
                    icon = "🩹",
                    title = "First Aid Guide"
                )

                QuickAccessCard(
                    modifier = Modifier.weight(1f),
                    icon = "🚨",
                    title = "Panic Alarm"
                )
            }

            Spacer(
                modifier = Modifier.height(15.dp)
            )
        }
    }

    if (showSOSDialog) {

        AlertDialog(
            onDismissRequest = {
                showSOSDialog = false
            },

            title = {
                Text(
                    text = if (emergencyActivated)
                        "Emergency Activated"
                    else
                        "Emergency SOS"
                )
            },

            text = {
                Text(
                    text = if (emergencyActivated)
                        "Emergency response has been activated. Trusted contacts and emergency services can be notified in the next step."
                    else
                        "Are you sure you want to activate the emergency response?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        if (!emergencyActivated) {
                            emergencyActivated = true
                        } else {
                            showSOSDialog = false
                        }
                    }
                ) {

                    Text(
                        text = if (emergencyActivated)
                            "DONE"
                        else
                            "CONFIRM"
                    )
                }
            },

            dismissButton = {

                if (!emergencyActivated) {

                    TextButton(
                        onClick = {
                            showSOSDialog = false
                        }
                    ) {

                        Text("CANCEL")
                    }
                }
            }
        )
    }
}

@Composable
fun ServiceCard(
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
            defaultElevation = 3.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = icon,
                fontSize = 27.sp
            )

            Spacer(
                modifier = Modifier.width(14.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = subtitle,
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            Text(
                text = "☎",
                fontSize = 25.sp,
                color = Color(0xFFD94C4C)
            )
        }
    }
}

@Composable
fun GuardianCard(
    modifier: Modifier,
    name: String,
    onClick: () -> Unit
) {

    Card(
        modifier = modifier.clickable {
            onClick()
        },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(18.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(47.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE3E7EA)),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "👤",
                    fontSize = 22.sp
                )
            }

            Spacer(
                modifier = Modifier.height(7.dp)
            )

            Text(
                text = name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Safe",
                color = Color(0xFF2B9A59),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun QuickAccessCard(
    modifier: Modifier,
    icon: String,
    title: String
) {

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(20.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = icon,
                fontSize = 30.sp
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
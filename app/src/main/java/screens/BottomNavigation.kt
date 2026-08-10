package com.example.safeguard.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BottomNavigationBar(
    selectedScreen: String,
    onScreenSelected: (String) -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(
            topStart = 22.dp,
            topEnd = 22.dp
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 8.dp,
                    vertical = 8.dp
                ),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            BottomNavItem(
                icon = "⌂",
                title = "Home",
                selected = selectedScreen == "Home",
                onClick = {
                    onScreenSelected("Home")
                }
            )

            BottomNavItem(
                icon = "➤",
                title = "Map",
                selected = selectedScreen == "Map",
                onClick = {
                    onScreenSelected("Map")
                }
            )

            BottomNavItem(
                icon = "♙",
                title = "Contacts",
                selected = selectedScreen == "Contacts",
                onClick = {
                    onScreenSelected("Contacts")
                }
            )

            BottomNavItem(
                icon = "⚙",
                title = "Settings",
                selected = selectedScreen == "Settings",
                onClick = {
                    onScreenSelected("Settings")
                }
            )
        }
    }
}

@Composable
fun BottomNavItem(
    icon: String,
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    val backgroundColor =
        if (selected) Color(0xFFE7F0FF)
        else Color.Transparent

    val textColor =
        if (selected) Color(0xFF2876B8)
        else Color(0xFF858A8E)

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(17.dp))
            .background(backgroundColor)
            .clickable {
                onClick()
            }
            .padding(
                horizontal = 19.dp,
                vertical = 8.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = icon,
            fontSize = 23.sp,
            color = textColor
        )

        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = if (selected)
                FontWeight.Bold
            else
                FontWeight.Normal,
            color = textColor
        )
    }
}
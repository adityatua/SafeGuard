package com.example.safeguard.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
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
fun MapScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7F8))
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Disaster Map",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF101820)
            )

            Spacer(
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "● LIVE",
                color = Color(0xFF2E9D5B),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFDDE8D7))
        ) {

            Box(
                modifier = Modifier
                    .size(230.dp, 190.dp)
                    .clip(RoundedCornerShape(45.dp))
                    .background(Color(0xFFE8F0E1))
                    .align(Alignment.TopStart)
            )

            Box(
                modifier = Modifier
                    .size(190.dp, 170.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFFEFF4E8))
                    .align(Alignment.TopEnd)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(Color(0xFFC8BFAE))
                    .align(Alignment.Center)
            )

            Box(
                modifier = Modifier
                    .width(10.dp)
                    .fillMaxSize()
                    .background(Color(0xFFD1C7B7))
                    .align(Alignment.Center)
            )

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE53935))
                    .align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {

                Box(
                    modifier = Modifier
                        .size(15.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1976D2))
                    .align(Alignment.BottomEnd)
            )

            Card(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    text = "📍 Your Location",
                    modifier = Modifier.padding(
                        horizontal = 13.dp,
                        vertical = 9.dp
                    ),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Card(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp)
            ) {

                Column(
                    modifier = Modifier.padding(12.dp)
                ) {

                    Text(
                        text = "Map Legend",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(5.dp)
                    )

                    Text(
                        text = "🔴 Emergency",
                        fontSize = 12.sp
                    )

                    Text(
                        text = "🔵 Safe Zone",
                        fontSize = 12.sp
                    )
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            shape = RoundedCornerShape(18.dp)
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Nearby Emergency Areas",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(5.dp)
                )

                Text(
                    text = "Live emergency locations and safe zones",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }
    }
}


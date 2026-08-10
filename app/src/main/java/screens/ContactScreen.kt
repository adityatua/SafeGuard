package com.example.safeguard.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
fun ContactsScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {

        Text(
            text = "Trusted Contacts",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.padding(top = 6.dp)
        )

        Text(
            text = "People who can receive your emergency alerts",
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(
            modifier = Modifier.padding(top = 14.dp)
        )

        ContactRow(
            name = "Father",
            relation = "Primary Guardian"
        )

        Spacer(
            modifier = Modifier.padding(top = 12.dp)
        )

        ContactRow(
            name = "Mother",
            relation = "Trusted Guardian"
        )

        Spacer(
            modifier = Modifier.padding(top = 12.dp)
        )

        ContactRow(
            name = "Brother",
            relation = "Trusted Contact"
        )
    }
}

@Composable
fun ContactRow(
    name: String,
    relation: String
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(20.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Card(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3E8EC)
                )
            ) {

                Text(
                    text = "👤",
                    modifier = Modifier.padding(13.dp),
                    fontSize = 25.sp
                )
            }

            Spacer(
                modifier = Modifier.width(14.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = relation,
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            Text(
                text = "● Safe",
                color = Color(0xFF2B9A59),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
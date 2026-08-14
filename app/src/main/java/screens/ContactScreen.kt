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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.OutlinedTextField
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

private const val CONTACT_PREFS = "safeguard_contacts"

private val Dark = Color(0xFF101820)
private val Orange = Color(0xFFE06B32)
private val Blue = Color(0xFF2876B8)
private val Green = Color(0xFF2B9A59)
private val Red = Color(0xFFD94C4C)
private val Background = Color(0xFFF5F7F8)

data class SafeGuardContact(
    val id: Int,
    val name: String,
    val relation: String,
    val number: String
)

@Composable
fun ContactsScreen() {

    val context = LocalContext.current

    var contacts by remember {
        mutableStateOf(loadContacts(context))
    }

    var primaryId by remember {
        mutableStateOf(loadPrimaryId(context))
    }

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var editingContact by remember {
        mutableStateOf<SafeGuardContact?>(null)
    }

    var deletingContact by remember {
        mutableStateOf<SafeGuardContact?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 16.dp)
    ) {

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
                    text = "Trusted Contacts",
                    color = Dark,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(3.dp)
                )

                Text(
                    text = "People who can help you in an emergency",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            Button(
                onClick = {
                    showAddDialog = true
                },
                enabled = contacts.size < 10,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue,
                    disabledContainerColor = Color(0xFFB8C1C8)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {

                Text(
                    text = "+ Add",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(
            modifier = Modifier.height(14.dp)
        )

        // CONTACT COUNT / INFO CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFEAF3FA)
            ),
            shape = RoundedCornerShape(18.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "👥",
                        fontSize = 21.sp
                    )
                }

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "${contacts.size}/10 Contacts",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Dark
                    )

                    Text(
                        text = if (contacts.isEmpty()) {
                            "Add trusted people for emergency alerts."
                        } else {
                            "Primary contact receives the emergency call."
                        },
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                if (primaryId != -1 && contacts.isNotEmpty()) {

                    Text(
                        text = "● READY",
                        color = Green,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        if (contacts.isEmpty()) {

            // EMPTY STATE
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEAF3FA)),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = "👥",
                            fontSize = 36.sp
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text = "No Trusted Contacts",
                        color = Dark,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )

                    Text(
                        text = "Add family members, friends or anyone you trust. They can be alerted when you activate SafeGuard SOS.",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    Button(
                        onClick = {
                            showAddDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Blue
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {

                        Text(
                            text = "＋ Add First Contact",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

        } else {

            Text(
                text = "YOUR CONTACTS",
                color = Color(0xFF4A5055),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {

                items(
                    items = contacts,
                    key = { it.id }
                ) { contact ->

                    ContactCard(
                        contact = contact,
                        isPrimary = contact.id == primaryId,

                        onCall = {
                            dialNumber(
                                context,
                                contact.number
                            )
                        },

                        onEdit = {
                            editingContact = contact
                        },

                        onDelete = {
                            deletingContact = contact
                        },

                        onSetPrimary = {

                            primaryId = contact.id

                            savePrimaryId(
                                context,
                                contact.id
                            )
                        }
                    )
                }

                item {

                    Spacer(
                        modifier = Modifier.height(80.dp)
                    )
                }
            }
        }
    }

    // ADD CONTACT
    if (showAddDialog) {

        ContactDialog(
            title = "Add Trusted Contact",
            initialName = "",
            initialRelation = "",
            initialNumber = "",

            onDismiss = {
                showAddDialog = false
            },

            onSave = { name, relation, number ->

                val newId = getNextId(contacts)

                val newContact = SafeGuardContact(
                    id = newId,
                    name = name,
                    relation = relation,
                    number = number
                )

                contacts = contacts + newContact

                saveContacts(
                    context,
                    contacts
                )

                if (contacts.size == 1) {

                    primaryId = newId

                    savePrimaryId(
                        context,
                        newId
                    )
                }

                showAddDialog = false
            }
        )
    }

    // EDIT CONTACT
    editingContact?.let { contact ->

        ContactDialog(
            title = "Edit Contact",
            initialName = contact.name,
            initialRelation = contact.relation,
            initialNumber = contact.number,

            onDismiss = {
                editingContact = null
            },

            onSave = { name, relation, number ->

                contacts = contacts.map {

                    if (it.id == contact.id) {

                        it.copy(
                            name = name,
                            relation = relation,
                            number = number
                        )

                    } else {

                        it
                    }
                }

                saveContacts(
                    context,
                    contacts
                )

                editingContact = null
            }
        )
    }

    // DELETE CONTACT
    deletingContact?.let { contact ->

        AlertDialog(

            onDismissRequest = {
                deletingContact = null
            },

            title = {
                Text(
                    text = "Delete Contact?"
                )
            },

            text = {
                Text(
                    text = "Are you sure you want to remove ${contact.name} from your trusted contacts?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        contacts = contacts.filter {
                            it.id != contact.id
                        }

                        saveContacts(
                            context,
                            contacts
                        )

                        if (primaryId == contact.id) {

                            val newPrimary =
                                contacts.firstOrNull()?.id ?: -1

                            primaryId = newPrimary

                            savePrimaryId(
                                context,
                                newPrimary
                            )
                        }

                        deletingContact = null
                    }
                ) {

                    Text(
                        text = "DELETE",
                        color = Color(0xFFD32F2F),
                        fontWeight = FontWeight.Bold
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        deletingContact = null
                    }
                ) {

                    Text("CANCEL")
                }
            }
        )
    }
}


// ============================================================
// CONTACT CARD
// ============================================================

@Composable
private fun ContactCard(
    contact: SafeGuardContact,
    isPrimary: Boolean,
    onCall: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSetPrimary: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            if (isPrimary)
                                Color(0xFFEAF3FA)
                            else
                                Color(0xFFF0F2F3)
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "👤",
                        fontSize = 25.sp
                    )
                }

                Spacer(
                    modifier = Modifier.width(13.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = contact.name,
                            color = Dark,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        if (isPrimary) {

                            Spacer(
                                modifier = Modifier.width(7.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(7.dp)
                                    )
                                    .background(
                                        Color(0xFFE6F1FA)
                                    )
                                    .padding(
                                        horizontal = 7.dp,
                                        vertical = 3.dp
                                    )
                            ) {

                                Text(
                                    text = "PRIMARY",
                                    color = Blue,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(3.dp)
                    )

                    Text(
                        text = contact.relation.ifBlank {
                            "Trusted Contact"
                        },
                        color = Color.Gray,
                        fontSize = 11.sp
                    )

                    Text(
                        text = contact.number,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }

                Text(
                    text = "●",
                    color = Green,
                    fontSize = 13.sp
                )
            }

            Spacer(
                modifier = Modifier.height(13.dp)
            )

            Divider(
                color = Color(0xFFECEFF1),
                thickness = 1.dp
            )

            Spacer(
                modifier = Modifier.height(11.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {

                SmallActionButton(
                    modifier = Modifier.weight(1f),
                    text = "📞 Call",
                    background = Color(0xFFEAF3FA),
                    textColor = Blue,
                    onClick = onCall
                )

                SmallActionButton(
                    modifier = Modifier.weight(1f),
                    text = "✏ Edit",
                    background = Color(0xFFF0F1F2),
                    textColor = Color(0xFF4A5055),
                    onClick = onEdit
                )

                SmallActionButton(
                    modifier = Modifier.weight(1f),
                    text = "🗑 Delete",
                    background = Color(0xFFFFEEEE),
                    textColor = Color(0xFFD32F2F),
                    onClick = onDelete
                )
            }

            if (!isPrimary) {

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                TextButton(
                    onClick = onSetPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = "⭐  Make Primary Contact",
                        color = Blue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}


// ============================================================
// SMALL ACTION BUTTON
// ============================================================

@Composable
private fun SmallActionButton(
    modifier: Modifier,
    text: String,
    background: Color,
    textColor: Color,
    onClick: () -> Unit
) {

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(background)
            .clickable {
                onClick()
            }
            .padding(
                vertical = 11.dp
            ),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}


// ============================================================
// ADD / EDIT DIALOG
// ============================================================

@Composable
private fun ContactDialog(
    title: String,
    initialName: String,
    initialRelation: String,
    initialNumber: String,
    onDismiss: () -> Unit,
    onSave: (
        String,
        String,
        String
    ) -> Unit
) {

    var name by remember {
        mutableStateOf(initialName)
    }

    var relation by remember {
        mutableStateOf(initialRelation)
    }

    var number by remember {
        mutableStateOf(initialNumber)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {

            Text(
                text = title,
                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Column {

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Name")
                    },
                    placeholder = {
                        Text("e.g. Father")
                    },
                    singleLine = true
                )

                Spacer(
                    modifier = Modifier.height(9.dp)
                )

                OutlinedTextField(
                    value = relation,
                    onValueChange = {
                        relation = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Relation")
                    },
                    placeholder = {
                        Text("e.g. Father, Mother, Friend")
                    },
                    singleLine = true
                )

                Spacer(
                    modifier = Modifier.height(9.dp)
                )

                OutlinedTextField(
                    value = number,
                    onValueChange = {
                        number = it
                        errorMessage = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Phone Number")
                    },
                    placeholder = {
                        Text("Enter phone number")
                    },
                    singleLine = true
                )

                if (errorMessage.isNotBlank()) {

                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )

                    Text(
                        text = errorMessage,
                        color = Color(0xFFD32F2F),
                        fontSize = 12.sp
                    )
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = {

                    val cleanNumber =
                        number.filter {
                            it.isDigit() || it == '+'
                        }

                    when {

                        name.trim().isBlank() -> {

                            errorMessage =
                                "Please enter a name."
                        }

                        cleanNumber.length < 7 -> {

                            errorMessage =
                                "Please enter a valid phone number."
                        }

                        else -> {

                            onSave(
                                name.trim(),
                                relation.trim(),
                                cleanNumber
                            )
                        }
                    }
                }
            ) {

                Text(
                    text = "SAVE",
                    color = Blue,
                    fontWeight = FontWeight.Bold
                )
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text("CANCEL")
            }
        }
    )
}


// ============================================================
// LOAD CONTACTS
// ============================================================

private fun loadContacts(
    context: Context
): List<SafeGuardContact> {

    val prefs =
        context.getSharedPreferences(
            CONTACT_PREFS,
            Context.MODE_PRIVATE
        )

    val count =
        prefs.getInt(
            "contactCount",
            0
        )

    val result =
        mutableListOf<SafeGuardContact>()

    for (i in 0 until count) {

        val name =
            prefs.getString(
                "contact_${i}_name",
                ""
            ) ?: ""

        val relation =
            prefs.getString(
                "contact_${i}_relation",
                ""
            ) ?: ""

        val number =
            prefs.getString(
                "contact_${i}_number",
                ""
            ) ?: ""

        if (
            name.isNotBlank() &&
            number.isNotBlank()
        ) {

            result.add(
                SafeGuardContact(
                    id = i,
                    name = name,
                    relation = relation,
                    number = number
                )
            )
        }
    }

    return result
}


// ============================================================
// SAVE CONTACTS
// ============================================================

private fun saveContacts(
    context: Context,
    contacts: List<SafeGuardContact>
) {

    val prefs =
        context.getSharedPreferences(
            CONTACT_PREFS,
            Context.MODE_PRIVATE
        )

    val editor =
        prefs.edit()

    editor.putInt(
        "contactCount",
        contacts.size
    )

    for (
    (index, contact)
    in contacts.withIndex()
    ) {

        editor.putString(
            "contact_${index}_name",
            contact.name
        )

        editor.putString(
            "contact_${index}_relation",
            contact.relation
        )

        editor.putString(
            "contact_${index}_number",
            contact.number
        )
    }

    editor.apply()
}


// ============================================================
// PRIMARY CONTACT
// ============================================================

private fun loadPrimaryId(
    context: Context
): Int {

    return context
        .getSharedPreferences(
            CONTACT_PREFS,
            Context.MODE_PRIVATE
        )
        .getInt(
            "primaryId",
            -1
        )
}

private fun savePrimaryId(
    context: Context,
    id: Int
) {

    context
        .getSharedPreferences(
            CONTACT_PREFS,
            Context.MODE_PRIVATE
        )
        .edit()
        .putInt(
            "primaryId",
            id
        )
        .apply()
}


// ============================================================
// NEXT CONTACT ID
// ============================================================

private fun getNextId(
    contacts: List<SafeGuardContact>
): Int {

    var id = 0

    while (
        contacts.any {
            it.id == id
        }
    ) {
        id++
    }

    return id
}


// ============================================================
// DIAL NUMBER
// ============================================================

private fun dialNumber(
    context: Context,
    number: String
) {

    val intent =
        Intent(
            Intent.ACTION_DIAL,
            Uri.parse(
                "tel:${Uri.encode(number)}"
            )
        )

    context.startActivity(intent)
}
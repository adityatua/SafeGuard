package com.example.safeguard.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.telephony.SmsManager

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

private const val CONTACT_PREFS = "safeguard_contacts"
private const val ALARM_PREFS = "safeguard_alarm"

private const val SAVED_AUDIO_URI = "saved_audio_uri"


// ============================================================
// EMERGENCY NUMBER MODEL
// ============================================================

private data class EmergencyNumber(
    val number: String,
    val service: String,
    val situation: String
)


// ============================================================
// OFFICIAL / NATIONAL EMERGENCY DIRECTORY
// ============================================================

private val emergencyNumbers = listOf(

    EmergencyNumber(
        "112",
        "Integrated Emergency Number",
        "Police, Fire, Ambulance and other emergency assistance"
    ),

    EmergencyNumber(
        "100",
        "Police",
        "Police / law-enforcement emergency"
    ),

    EmergencyNumber(
        "101",
        "Fire",
        "Fire and rescue emergency"
    ),

    EmergencyNumber(
        "102",
        "National Ambulance Service",
        "Ambulance / medical emergency"
    ),

    EmergencyNumber(
        "108",
        "Disaster Management",
        "Disaster and emergency medical response"
    ),

    EmergencyNumber(
        "1033",
        "National Highways Emergency",
        "Emergency assistance on National Highways"
    ),

    EmergencyNumber(
        "1073",
        "Road Accident",
        "Road accident emergency"
    ),

    EmergencyNumber(
        "104",
        "Medical Helpline",
        "Medical information / assistance"
    ),

    EmergencyNumber(
        "1070",
        "Natural Calamity Relief",
        "Natural calamity / relief assistance"
    ),

    EmergencyNumber(
        "1071",
        "Air Accident",
        "Air accident emergency"
    ),

    EmergencyNumber(
        "1072",
        "Rail Accident",
        "Train / railway accident emergency"
    ),

    EmergencyNumber(
        "1077",
        "District Disaster Control Room",
        "District-level disaster assistance"
    ),

    EmergencyNumber(
        "1091",
        "Women in Distress",
        "Emergency assistance for women"
    ),

    EmergencyNumber(
        "1092",
        "Earthquake Helpline",
        "Earthquake-related assistance"
    ),

    EmergencyNumber(
        "1096",
        "Natural Disaster Control Room",
        "Natural-disaster assistance"
    ),

    EmergencyNumber(
        "1099",
        "Central Accident & Trauma Services",
        "Accident / trauma assistance"
    ),

    EmergencyNumber(
        "1322",
        "Indian Railway Security",
        "Railway security / assistance"
    ),

    EmergencyNumber(
        "1363",
        "Tourist Helpline",
        "Tourist emergency / assistance"
    ),

    EmergencyNumber(
        "1930",
        "Cyber Crime Helpline",
        "Report cybercrime / online financial fraud"
    ),

    EmergencyNumber(
        "1906",
        "LPG Leak Helpline",
        "LPG gas leak emergency"
    ),

    EmergencyNumber(
        "1933",
        "MANAS National Narcotics Helpline",
        "Narcotics-related assistance"
    ),

    EmergencyNumber(
        "1098",
        "Child Helpline",
        "Children in distress / emergency assistance"
    ),

    EmergencyNumber(
        "14567",
        "Senior Citizens Helpline",
        "Assistance for senior citizens"
    ),

    EmergencyNumber(
        "14456",
        "Persons with Disabilities Helpline",
        "Assistance for persons with disabilities"
    ),

    EmergencyNumber(
        "1947",
        "UIDAI Helpline",
        "Aadhaar-related assistance"
    ),

    EmergencyNumber(
        "1915",
        "National Consumer Helpline",
        "Consumer complaints / assistance"
    )
)


// ============================================================
// HOME SCREEN
// ============================================================

@Composable
fun HomeScreen(
    onOpenDisasterMap: () -> Unit = {}
) {

    val context = LocalContext.current

    var contacts by remember {
        mutableStateOf(loadHomeContacts(context))
    }

    var showSOSDialog by remember {
        mutableStateOf(false)
    }

    var showSOSResult by remember {
        mutableStateOf(false)
    }

    var showFirstAid by remember {
        mutableStateOf(false)
    }

    var showPanicAlarm by remember {
        mutableStateOf(false)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),

        verticalArrangement =
            Arrangement.spacedBy(14.dp)
    ) {

        // ====================================================
        // HEADER
        // ====================================================

        item {

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(
                            RoundedCornerShape(17.dp)
                        )
                        .background(
                            Color(0xFF101820)
                        ),
                    contentAlignment =
                        Alignment.Center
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
            }
        }


        // ====================================================
        // ACTIVE TRACKING
        // ====================================================

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        Color(0xFFE7F6EC)
                ),
                shape =
                    RoundedCornerShape(20.dp)
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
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
                            text =
                                "Active Tracking Enabled",
                            color =
                                Color(0xFF278B50),
                            fontSize = 16.sp,
                            fontWeight =
                                FontWeight.Bold
                        )

                        Text(
                            text =
                                "Ready to protect you in an emergency",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }


        // ====================================================
        // EMERGENCY DISPATCH
        // ====================================================

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        Color(0xFF101820)
                ),
                shape =
                    RoundedCornerShape(27.dp)
            ) {

                Column(
                    modifier =
                        Modifier.padding(22.dp)
                ) {

                    Text(
                        text =
                            "EMERGENCY DISPATCH",
                        color =
                            Color(0xFFFF5B61),
                        fontSize = 13.sp,
                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(7.dp)
                    )

                    Text(
                        text =
                            "Need Immediate Help?",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(18.dp)
                    )

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Button(
                            onClick = {
                                showSOSDialog = true
                            },

                            modifier =
                                Modifier.weight(1f),

                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        Color(0xFFFF3038)
                                ),

                            shape =
                                RoundedCornerShape(35.dp)
                        ) {

                            Text(
                                text = "⚠ SOS",
                                fontSize = 16.sp,
                                fontWeight =
                                    FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                dialNumber(
                                    context,
                                    "112"
                                )
                            },

                            modifier =
                                Modifier.weight(1f),

                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        Color(0xFF172A3D)
                                ),

                            shape =
                                RoundedCornerShape(35.dp)
                        ) {

                            Text(
                                text = "112 Emergency",
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.height(13.dp)
                    )

                    Text(
                        text =
                            "SOS calls your primary contact and alerts your other trusted contacts with your location.",

                        color =
                            Color(0xFFB9C0C5),

                        fontSize = 12.sp
                    )
                }
            }
        }


        // ====================================================
        // CORE DISPATCH SERVICES
        // ====================================================

        item {

            Text(
                text =
                    "CORE DISPATCH SERVICES",

                fontSize = 16.sp,

                fontWeight =
                    FontWeight.Bold,

                color =
                    Color(0xFF4A5055)
            )
        }


        item {

            ServiceCard(
                icon = "🛡️",
                title =
                    "Police / Law Enforcement",
                subtitle =
                    "100 | Dial Quickly",

                onClick = {
                    dialNumber(
                        context,
                        "100"
                    )
                }
            )
        }


        item {

            ServiceCard(
                icon = "🔥",
                title =
                    "Fire / Hazard Response",
                subtitle =
                    "101 | Dial Quickly",

                onClick = {
                    dialNumber(
                        context,
                        "101"
                    )
                }
            )
        }


        item {

            ServiceCard(
                icon = "❤️",
                title =
                    "Ambulance / Medical Trauma",
                subtitle =
                    "102 | Dial Quickly",

                onClick = {
                    dialNumber(
                        context,
                        "102"
                    )
                }
            )
        }


        // ====================================================
        // TRUSTED CONTACTS
        // ====================================================

        item {

            Text(
                text = "TRUSTED CONTACTS",
                fontSize = 16.sp,
                fontWeight =
                    FontWeight.Bold,
                color =
                    Color(0xFF4A5055)
            )
        }


        if (contacts.isEmpty()) {

            item {

                Card(
                    modifier =
                        Modifier.fillMaxWidth(),

                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                Color.White
                        ),

                    shape =
                        RoundedCornerShape(18.dp)
                ) {

                    Text(
                        text =
                            "No trusted contacts added yet. Add contacts from the Contacts tab.",

                        modifier =
                            Modifier.padding(18.dp),

                        fontSize = 13.sp,

                        color = Color.Gray
                    )
                }
            }

        } else {

            items(
                contacts,
                key = {
                    it.id
                }
            ) { contact ->

                HomeContactCard(
                    contact = contact,

                    onClick = {
                        dialNumber(
                            context,
                            contact.number
                        )
                    }
                )
            }
        }


        // ====================================================
        // QUICK ACCESS
        // ====================================================

        item {

            Text(
                text = "QUICK ACCESS",
                fontSize = 16.sp,
                fontWeight =
                    FontWeight.Bold,
                color =
                    Color(0xFF4A5055)
            )
        }


        item {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                QuickAccessCard(
                    modifier =
                        Modifier.weight(1f),

                    icon = "🗺️",

                    title = "Disaster Map",

                    onClick = {
                        onOpenDisasterMap()
                    }
                )

                QuickAccessCard(
                    modifier =
                        Modifier.weight(1f),

                    icon = "📞",

                    title = "Poison Control",

                    onClick = {
                        dialNumber(
                            context,
                            "1800116117"
                        )
                    }
                )
            }
        }


        item {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                QuickAccessCard(
                    modifier =
                        Modifier.weight(1f),

                    icon = "🩹",

                    title =
                        "First Aid Guide",

                    onClick = {
                        showFirstAid = true
                    }
                )

                QuickAccessCard(
                    modifier =
                        Modifier.weight(1f),

                    icon = "🚨",

                    title =
                        "Panic Alarm",

                    onClick = {
                        showPanicAlarm = true
                    }
                )
            }

            Spacer(
                modifier =
                    Modifier.height(15.dp)
            )
        }
    }


    // ========================================================
    // SOS CONFIRMATION
    // ========================================================

    if (showSOSDialog) {

        AlertDialog(

            onDismissRequest = {
                showSOSDialog = false
            },

            title = {
                Text(
                    text =
                        "Activate Emergency SOS?"
                )
            },

            text = {

                if (contacts.isEmpty()) {

                    Text(
                        text =
                            "No trusted contacts are saved. Please add at least one trusted contact before using SOS."
                    )

                } else {

                    Text(
                        text =
                            "SafeGuard will call your primary contact and send an emergency message with your current location to your other trusted contacts."
                    )
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        if (contacts.isNotEmpty()) {

                            showSOSDialog = false

                            activateSOS(
                                context
                            )

                            showSOSResult = true

                        } else {

                            showSOSDialog = false
                        }
                    }
                ) {

                    Text(
                        text =
                            if (contacts.isEmpty())
                                "OK"
                            else
                                "ACTIVATE SOS"
                    )
                }
            },

            dismissButton = {

                if (contacts.isNotEmpty()) {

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


    // ========================================================
    // SOS RESULT
    // ========================================================

    if (showSOSResult) {

        AlertDialog(

            onDismissRequest = {
                showSOSResult = false
            },

            title = {
                Text(
                    text =
                        "SOS Activated"
                )
            },

            text = {
                Text(
                    text =
                        "The emergency process has started. Your primary contact is being called and your other trusted contacts are being alerted with your location."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showSOSResult = false
                    }
                ) {

                    Text("OK")
                }
            }
        )
    }


    // ========================================================
    // FIRST AID + EMERGENCY DIRECTORY
    // ========================================================

    if (showFirstAid) {

        AlertDialog(

            onDismissRequest = {
                showFirstAid = false
            },

            title = {

                Column {

                    Text(
                        text =
                            "🩹 First Aid Guide",

                        fontSize = 21.sp,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            Color(0xFF101820)
                    )

                    Spacer(
                        modifier =
                            Modifier.height(4.dp)
                    )

                    Text(
                        text =
                            "Quick guidance and important emergency numbers",

                        fontSize = 12.sp,

                        color = Color.Gray
                    )
                }
            },

            text = {

                LazyColumn(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(500.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    // ------------------------------------------------
                    // FIRST AID
                    // ------------------------------------------------

                    item {

                        FirstAidTip(
                            icon = "🩸",
                            title =
                                "Severe Bleeding",

                            instruction =
                                "Apply firm, continuous pressure with clean cloth or gauze. Keep pressure on the wound and seek emergency medical help."
                        )
                    }


                    item {

                        FirstAidTip(
                            icon = "🔥",
                            title =
                                "Burns",

                            instruction =
                                "Cool the burn under clean, cool running water for about 20 minutes. Do not apply ice, butter or creams to a serious burn. Seek medical help for severe burns."
                        )
                    }


                    item {

                        FirstAidTip(
                            icon = "😮",
                            title =
                                "Choking",

                            instruction =
                                "If the person cannot breathe, speak or cough effectively, get emergency help immediately and follow the emergency operator's instructions."
                        )
                    }


                    item {

                        FirstAidTip(
                            icon = "🧍",
                            title =
                                "Fainting / Unconsciousness",

                            instruction =
                                "Check that the area is safe and check responsiveness. If the person is not breathing normally, call 112 immediately and follow the emergency operator's instructions."
                        )
                    }


                    item {

                        FirstAidTip(
                            icon = "🦴",
                            title =
                                "Suspected Fracture",

                            instruction =
                                "Keep the injured area as still as possible. Do not try to straighten the bone. Get medical assistance, especially for serious injuries."
                        )
                    }


                    item {

                        FirstAidTip(
                            icon = "☠️",
                            title =
                                "Poisoning",

                            instruction =
                                "Do not make the person vomit unless instructed by a medical professional. Contact emergency services or an appropriate poison-control service."
                        )
                    }


                    // ------------------------------------------------
                    // EMERGENCY NUMBERS HEADER
                    // ------------------------------------------------

                    item {

                        Text(
                            text =
                                "📞 EMERGENCY NUMBERS",

                            fontSize = 17.sp,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                Color(0xFF101820),

                            modifier =
                                Modifier.padding(
                                    top = 6.dp
                                )
                        )

                        Text(
                            text =
                                "Tap CALL to dial a service. Some helplines may have regional/service-specific availability.",

                            fontSize = 11.sp,

                            color = Color.Gray,

                            modifier =
                                Modifier.padding(
                                    top = 3.dp
                                )
                        )
                    }


                    // ------------------------------------------------
                    // NUMBER LIST
                    // ------------------------------------------------

                    items(
                        emergencyNumbers,
                        key = {
                            it.number + it.service
                        }
                    ) { emergency ->

                        EmergencyNumberCard(
                            emergency = emergency,
                            onCall = {
                                dialNumber(
                                    context,
                                    emergency.number
                                )
                            }
                        )
                    }


                    // ------------------------------------------------
                    // EMERGENCY REMINDER
                    // ------------------------------------------------

                    item {

                        Card(
                            modifier =
                                Modifier.fillMaxWidth(),

                            colors =
                                CardDefaults.cardColors(
                                    containerColor =
                                        Color(0xFFFFF4F1)
                                ),

                            shape =
                                RoundedCornerShape(16.dp)
                        ) {

                            Column(
                                modifier =
                                    Modifier.padding(14.dp)
                            ) {

                                Text(
                                    text =
                                        "⚠️ Emergency Reminder",

                                    fontSize = 14.sp,

                                    fontWeight =
                                        FontWeight.Bold,

                                    color =
                                        Color(0xFFD94C4C)
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(5.dp)
                                )

                                Text(
                                    text =
                                        "For a life-threatening emergency, call 112 immediately and follow instructions from emergency professionals.",

                                    fontSize = 12.sp,

                                    color =
                                        Color(0xFF5F6368)
                                )
                            }
                        }
                    }
                }
            },

            confirmButton = {

                Button(
                    onClick = {
                        showFirstAid = false
                    },

                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor =
                                Color(0xFF101820)
                        ),

                    shape =
                        RoundedCornerShape(12.dp)
                ) {

                    Text(
                        text = "DONE"
                    )
                }
            }
        )
    }


    // ========================================================
    // PANIC ALARM
    // ========================================================

    if (showPanicAlarm) {

        PanicAlarmDialog(
            context = context,
            onDismiss = {
                showPanicAlarm = false
            }
        )
    }
}


// ============================================================
// PANIC ALARM DIALOG
// ============================================================

@Composable
private fun PanicAlarmDialog(
    context: Context,
    onDismiss: () -> Unit
) {

    val prefs =
        remember {
            context.getSharedPreferences(
                ALARM_PREFS,
                Context.MODE_PRIVATE
            )
        }

    var selectedAudioUri by remember {

        mutableStateOf(
            prefs.getString(
                SAVED_AUDIO_URI,
                null
            )
        )
    }

    var isPlaying by remember {
        mutableStateOf(false)
    }

    var mediaPlayer by remember {
        mutableStateOf<MediaPlayer?>(null)
    }


    // --------------------------------------------------------
    // FILE PICKER
    // --------------------------------------------------------

    val audioPicker =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.OpenDocument()
        ) { uri ->

            if (uri != null) {

                try {

                    context.contentResolver
                        .takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )

                } catch (_: Exception) {
                }

                selectedAudioUri =
                    uri.toString()

                prefs.edit()
                    .putString(
                        SAVED_AUDIO_URI,
                        uri.toString()
                    )
                    .apply()
            }
        }


    // --------------------------------------------------------
    // CLEANUP
    // --------------------------------------------------------

    DisposableEffect(Unit) {

        onDispose {

            try {

                mediaPlayer?.stop()

            } catch (_: Exception) {
            }

            mediaPlayer?.release()

            mediaPlayer = null
        }
    }


    // --------------------------------------------------------
    // PLAY / STOP
    // --------------------------------------------------------

    fun stopAudio() {

        try {

            mediaPlayer?.stop()

        } catch (_: Exception) {
        }

        mediaPlayer?.release()

        mediaPlayer = null

        isPlaying = false
    }


    fun playAudio() {

        stopAudio()

        try {

            val uriString =
                selectedAudioUri

            if (uriString == null) {

                // No custom audio selected:
                // use system notification/alarm sound.

                val defaultUri =
                    android.provider.Settings
                        .System
                        .DEFAULT_ALARM_ALERT_URI

                val player =
                    MediaPlayer.create(
                        context,
                        defaultUri
                    )

                if (player == null) {

                    ToastMessage(
                        context,
                        "Unable to play alarm sound."
                    )

                    return
                }

                player.isLooping = true

                player.setOnCompletionListener {
                    isPlaying = false
                }

                player.start()

                mediaPlayer = player

                isPlaying = true

            } else {

                val uri =
                    Uri.parse(uriString)

                val player =
                    MediaPlayer()

                player.setDataSource(
                    context,
                    uri
                )

                player.isLooping = true

                player.setOnPreparedListener {

                    it.start()

                    mediaPlayer = it

                    isPlaying = true
                }

                player.setOnErrorListener { mp, _, _ ->

                    mp.release()

                    mediaPlayer = null

                    isPlaying = false

                    ToastMessage(
                        context,
                        "Unable to play selected audio."
                    )

                    true
                }

                player.prepareAsync()

                mediaPlayer = player
            }

        } catch (_: Exception) {

            isPlaying = false

            mediaPlayer?.release()

            mediaPlayer = null

            ToastMessage(
                context,
                "Unable to play alarm sound."
            )
        }
    }


    AlertDialog(

        onDismissRequest = {

            stopAudio()

            onDismiss()
        },

        title = {

            Column {

                Text(
                    text =
                        "🚨 Panic Alarm",

                    fontSize = 21.sp,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        Color(0xFF101820)
                )

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Text(
                    text =
                        "Quick emergency access",

                    fontSize = 12.sp,

                    color = Color.Gray
                )
            }
        },

        text = {

            Column {

                Card(
                    modifier =
                        Modifier.fillMaxWidth(),

                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                Color(0xFFFFEEEE)
                        ),

                    shape =
                        RoundedCornerShape(16.dp)
                ) {

                    Column(
                        modifier =
                            Modifier.padding(15.dp)
                    ) {

                        Text(
                            text =
                                "⚠️ Are you in immediate danger?",

                            fontSize = 15.sp,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                Color(0xFFD32F2F)
                        )

                        Spacer(
                            modifier =
                                Modifier.height(7.dp)
                        )

                        Text(
                            text =
                                "Use this alarm when you need to attract attention or urgently contact emergency services.",

                            fontSize = 12.sp,

                            color =
                                Color(0xFF5F6368)
                        )
                    }
                }


                Spacer(
                    modifier =
                        Modifier.height(13.dp)
                )


                Text(
                    text =
                        "Alarm sound",

                    fontSize = 12.sp,

                    color = Color.Gray
                )


                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )


                Card(
                    modifier =
                        Modifier.fillMaxWidth(),

                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                Color(0xFFF7F8F9)
                        ),

                    shape =
                        RoundedCornerShape(14.dp)
                ) {

                    Column(
                        modifier =
                            Modifier.padding(13.dp)
                    ) {

                        Text(
                            text =
                                if (
                                    selectedAudioUri == null
                                )
                                    "Default alarm sound"
                                else
                                    "Custom audio selected",

                            fontSize = 13.sp,

                            fontWeight =
                                FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            OutlinedButton(
                                onClick = {

                                    audioPicker.launch(
                                        arrayOf(
                                            "audio/*"
                                        )
                                    )
                                },

                                modifier =
                                    Modifier.weight(1f),

                                shape =
                                    RoundedCornerShape(11.dp)
                            ) {

                                Text(
                                    text =
                                        "📁 Choose Audio",

                                    fontSize = 11.sp
                                )
                            }


                            if (selectedAudioUri != null) {

                                OutlinedButton(
                                    onClick = {

                                        prefs.edit()
                                            .remove(
                                                SAVED_AUDIO_URI
                                            )
                                            .apply()

                                        selectedAudioUri =
                                            null

                                        stopAudio()
                                    },

                                    modifier =
                                        Modifier.weight(1f),

                                    shape =
                                        RoundedCornerShape(11.dp)
                                ) {

                                    Text(
                                        text =
                                            "Remove",

                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }


                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )


                Button(
                    onClick = {

                        if (isPlaying) {
                            stopAudio()
                        } else {
                            playAudio()
                        }
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor =
                                if (isPlaying)
                                    Color(0xFF555B60)
                                else
                                    Color(0xFFD32F2F)
                        ),

                    shape =
                        RoundedCornerShape(13.dp)
                ) {

                    Text(
                        text =
                            if (isPlaying)
                                "⏹ STOP SIREN"
                            else
                                "🚨 PLAY SIREN",

                        fontWeight =
                            FontWeight.Bold
                    )
                }


                Spacer(
                    modifier =
                        Modifier.height(11.dp)
                )


                Text(
                    text =
                        "Emergency number",

                    fontSize = 12.sp,

                    color = Color.Gray
                )


                Text(
                    text = "112",

                    fontSize = 27.sp,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        Color(0xFFD32F2F)
                )


                Text(
                    text =
                        "Calling 112 connects you with emergency services.",

                    fontSize = 12.sp,

                    color = Color.Gray
                )
            }
        },


        confirmButton = {

            Button(
                onClick = {

                    stopAudio()

                    onDismiss()

                    dialNumber(
                        context,
                        "112"
                    )
                },

                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            Color(0xFFD32F2F)
                    ),

                shape =
                    RoundedCornerShape(12.dp)
            ) {

                Text(
                    text =
                        "🚨 CALL 112",

                    fontWeight =
                        FontWeight.Bold
                )
            }
        },


        dismissButton = {

            TextButton(
                onClick = {

                    stopAudio()

                    onDismiss()
                }
            ) {

                Text(
                    text = "CLOSE",
                    color = Color.Gray
                )
            }
        }
    )
}


// ============================================================
// SMALL TOAST HELPER
// ============================================================

private fun ToastMessage(
    context: Context,
    message: String
) {

    android.widget.Toast
        .makeText(
            context,
            message,
            android.widget.Toast.LENGTH_SHORT
        )
        .show()
}


// ============================================================
// EMERGENCY NUMBER CARD
// ============================================================

@Composable
private fun EmergencyNumberCard(
    emergency: EmergencyNumber,
    onCall: () -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth(),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    Color.White
            ),

        shape =
            RoundedCornerShape(15.dp),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 1.dp
            )
    ) {

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(12.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text =
                        emergency.service,

                    fontSize = 13.sp,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        Color(0xFF101820)
                )

                Text(
                    text =
                        emergency.situation,

                    fontSize = 10.sp,

                    color = Color.Gray,

                    lineHeight = 14.sp
                )

                Spacer(
                    modifier =
                        Modifier.height(3.dp)
                )

                Text(
                    text =
                        emergency.number,

                    fontSize = 18.sp,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        Color(0xFFD94C4C)
                )
            }


            Button(
                onClick = onCall,

                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            Color(0xFF101820)
                    ),

                shape =
                    RoundedCornerShape(10.dp),

                contentPadding =
                    PaddingValues(
                        horizontal = 13.dp,
                        vertical = 7.dp
                    )
            ) {

                Text(
                    text = "CALL",

                    fontSize = 11.sp,

                    fontWeight =
                        FontWeight.Bold
                )
            }
        }
    }
}


// ============================================================
// FIRST AID TIP
// ============================================================

@Composable
private fun FirstAidTip(
    icon: String,
    title: String,
    instruction: String
) {

    Card(
        modifier =
            Modifier.fillMaxWidth(),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    Color(0xFFF7F8F9)
            ),

        shape =
            RoundedCornerShape(16.dp)
    ) {

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(13.dp),

            verticalAlignment =
                Alignment.Top
        ) {

            Box(
                modifier =
                    Modifier
                        .size(42.dp)
                        .clip(
                            RoundedCornerShape(12.dp)
                        )
                        .background(
                            Color.White
                        ),

                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text = icon,
                    fontSize = 21.sp
                )
            }


            Spacer(
                modifier =
                    Modifier.width(11.dp)
            )


            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text = title,

                    fontSize = 14.sp,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        Color(0xFF101820)
                )

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Text(
                    text = instruction,

                    fontSize = 11.sp,

                    lineHeight = 16.sp,

                    color =
                        Color(0xFF62676B)
                )
            }
        }
    }
}


// ============================================================
// CONTACT MODEL
// ============================================================

private data class HomeContact(
    val id: Int,
    val name: String,
    val relation: String,
    val number: String,
    val primary: Boolean
)


// ============================================================
// LOAD CONTACTS
// ============================================================

private fun loadHomeContacts(
    context: Context
): List<HomeContact> {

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

    val primaryId =
        prefs.getInt(
            "primaryId",
            -1
        )

    val result =
        mutableListOf<HomeContact>()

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
                HomeContact(
                    id = i,
                    name = name,
                    relation = relation,
                    number = number,
                    primary = i == primaryId
                )
            )
        }
    }

    return result
}


// ============================================================
// ACTIVATE SOS
// ============================================================

private fun activateSOS(
    context: Context
) {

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

    val primaryId =
        prefs.getInt(
            "primaryId",
            -1
        )

    val contacts =
        mutableListOf<HomeContact>()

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

            contacts.add(
                HomeContact(
                    id = i,
                    name = name,
                    relation = relation,
                    number = number,
                    primary = i == primaryId
                )
            )
        }
    }

    if (contacts.isEmpty()) return


    val primaryContact =
        contacts.firstOrNull {
            it.id == primaryId
        } ?: contacts.first()


    val otherContacts =
        contacts.filter {
            it.id != primaryContact.id
        }


    val locationManager =
        context.getSystemService(
            Context.LOCATION_SERVICE
        ) as LocationManager


    var latitude: Double? = null
    var longitude: Double? = null


    val hasFineLocation =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED


    val hasCoarseLocation =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED


    if (
        hasFineLocation ||
        hasCoarseLocation
    ) {

        val providers =
            listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER
            )

        for (provider in providers) {

            try {

                val location =
                    locationManager
                        .getLastKnownLocation(
                            provider
                        )

                if (location != null) {

                    latitude =
                        location.latitude

                    longitude =
                        location.longitude

                    break
                }

            } catch (_: SecurityException) {
            }
        }
    }


    val locationMessage =
        if (
            latitude != null &&
            longitude != null
        ) {

            "https://maps.google.com/?q=$latitude,$longitude"

        } else {

            "Location is currently unavailable."
        }


    val emergencyMessage =
        "EMERGENCY! I am in danger and need help. SafeGuard SOS has been activated. My current location: $locationMessage"


    val hasSmsPermission =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED


    if (hasSmsPermission) {

        try {

            val smsManager =
                SmsManager.getDefault()

            for (contact in otherContacts) {

                val parts =
                    smsManager.divideMessage(
                        emergencyMessage
                    )

                if (parts.size > 1) {

                    smsManager
                        .sendMultipartTextMessage(
                            contact.number,
                            null,
                            ArrayList(parts),
                            null,
                            null
                        )

                } else {

                    smsManager.sendTextMessage(
                        contact.number,
                        null,
                        emergencyMessage,
                        null,
                        null
                    )
                }
            }

        } catch (_: Exception) {
        }
    }


    val hasCallPermission =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED


    if (hasCallPermission) {

        try {

            val callIntent =
                Intent(
                    Intent.ACTION_CALL,
                    Uri.parse(
                        "tel:${primaryContact.number}"
                    )
                )

            callIntent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
            )

            context.startActivity(
                callIntent
            )

        } catch (_: Exception) {
        }

    } else {

        dialNumber(
            context,
            primaryContact.number
        )
    }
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


// ============================================================
// CONTACT CARD
// ============================================================

@Composable
private fun HomeContactCard(
    contact: HomeContact,
    onClick: () -> Unit
) {

    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable {
                    onClick()
                },

        colors =
            CardDefaults.cardColors(
                containerColor =
                    Color.White
            ),

        shape =
            RoundedCornerShape(18.dp)
    ) {

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(14.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier =
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Color(0xFFE3E7EA)
                        ),

                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text = "👤",
                    fontSize = 22.sp
                )
            }


            Spacer(
                modifier =
                    Modifier.width(13.dp)
            )


            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text =
                            contact.name,

                        fontSize = 15.sp,

                        fontWeight =
                            FontWeight.Bold
                    )


                    if (contact.primary) {

                        Spacer(
                            modifier =
                                Modifier.width(7.dp)
                        )

                        Text(
                            text = "PRIMARY",

                            fontSize = 9.sp,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                Color(0xFF2876B8)
                        )
                    }
                }


                Text(
                    text =
                        contact.relation.ifBlank {
                            "Trusted Contact"
                        },

                    fontSize = 11.sp,

                    color = Color.Gray
                )
            }


            Text(
                text = "☎",

                fontSize = 23.sp,

                color =
                    Color(0xFFD94C4C)
            )
        }
    }
}


// ============================================================
// SERVICE CARD
// ============================================================

@Composable
private fun ServiceCard(
    icon: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {

    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable {
                    onClick()
                },

        colors =
            CardDefaults.cardColors(
                containerColor =
                    Color.White
            ),

        shape =
            RoundedCornerShape(20.dp),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
    ) {

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = icon,
                fontSize = 27.sp
            )


            Spacer(
                modifier =
                    Modifier.width(14.dp)
            )


            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text = title,

                    fontSize = 16.sp,

                    fontWeight =
                        FontWeight.Bold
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

                color =
                    Color(0xFFD94C4C)
            )
        }
    }
}


// ============================================================
// QUICK ACCESS CARD
// ============================================================

@Composable
private fun QuickAccessCard(
    modifier: Modifier,
    icon: String,
    title: String,
    onClick: () -> Unit
) {

    Card(
        modifier =
            modifier.clickable {
                onClick()
            },

        colors =
            CardDefaults.cardColors(
                containerColor =
                    Color.White
            ),

        shape =
            RoundedCornerShape(20.dp),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
    ) {

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = 20.dp
                    ),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = icon,
                fontSize = 30.sp
            )


            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )


            Text(
                text = title,

                fontSize = 14.sp,

                fontWeight =
                    FontWeight.Bold
            )
        }
    }
}
package com.example.safeguard.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.location.Location
import android.net.Uri
import android.os.Looper
import android.widget.Toast

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toDrawable

import com.google.android.gms.location.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import org.json.JSONObject
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.sqrt


data class NearbyPlace(
    val name: String,
    val type: String,
    val latitude: Double,
    val longitude: Double
)


@Composable
fun MapScreen() {

    val context = LocalContext.current

    var currentLocation by remember {
        mutableStateOf<Location?>(null)
    }

    var nearbyPlaces by remember {
        mutableStateOf<List<NearbyPlace>>(emptyList())
    }

    var selectedPlace by remember {
        mutableStateOf<NearbyPlace?>(null)
    }

    var isLoadingPlaces by remember {
        mutableStateOf(false)
    }

    var searchCompleted by remember {
        mutableStateOf(false)
    }

    var mapViewReference by remember {
        mutableStateOf<MapView?>(null)
    }

    var hasCenteredOnUser by remember {
        mutableStateOf(false)
    }

    var lastSearchLatitude by remember {
        mutableStateOf<Double?>(null)
    }

    var lastSearchLongitude by remember {
        mutableStateOf<Double?>(null)
    }


    // =========================================================
    // LOCATION PERMISSION
    // =========================================================

    var permissionGranted by remember {

        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }


    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result ->

            permissionGranted =
                result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        }


    LaunchedEffect(Unit) {

        if (!permissionGranted) {

            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }


    // =========================================================
    // OSM CONFIGURATION
    // =========================================================

    LaunchedEffect(Unit) {

        val preferences =
            context.getSharedPreferences(
                "osmdroid",
                Context.MODE_PRIVATE
            )

        Configuration.getInstance().load(
            context,
            preferences
        )

        Configuration.getInstance().userAgentValue =
            "SafeGuard/1.0 Android"
    }


    // =========================================================
    // LIVE LOCATION
    // =========================================================

    DisposableEffect(permissionGranted) {

        if (!permissionGranted) {

            onDispose { }

        } else {

            val locationClient =
                LocationServices.getFusedLocationProviderClient(
                    context
                )


            try {

                locationClient.lastLocation
                    .addOnSuccessListener { location ->

                        if (location != null) {
                            currentLocation = location
                        }
                    }

            } catch (_: SecurityException) {
            }


            val request =
                LocationRequest.Builder(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    3000L
                )
                    .setMinUpdateIntervalMillis(1500L)
                    .setWaitForAccurateLocation(false)
                    .build()


            val callback =
                object : LocationCallback() {

                    override fun onLocationResult(
                        result: LocationResult
                    ) {

                        result.lastLocation?.let {

                            currentLocation = it
                        }
                    }
                }


            try {

                locationClient.requestLocationUpdates(
                    request,
                    callback,
                    Looper.getMainLooper()
                )

            } catch (_: SecurityException) {
            }


            onDispose {

                locationClient.removeLocationUpdates(
                    callback
                )
            }
        }
    }


    // =========================================================
    // NEARBY SERVICES
    //
    // IMPORTANT:
    // We DO NOT search every 3 seconds.
    // Search happens initially and only when user has
    // moved significantly.
    // =========================================================

    LaunchedEffect(currentLocation) {

        val location =
            currentLocation
                ?: return@LaunchedEffect


        val previousLat =
            lastSearchLatitude


        val previousLon =
            lastSearchLongitude


        var shouldSearch = false


        if (
            previousLat == null ||
            previousLon == null
        ) {

            shouldSearch = true

        } else {

            val distance =
                distanceInMeters(
                    previousLat,
                    previousLon,
                    location.latitude,
                    location.longitude
                )

            // Search again only after moving 500 metres.
            if (distance >= 500.0) {
                shouldSearch = true
            }
        }


        if (!shouldSearch) {
            return@LaunchedEffect
        }


        isLoadingPlaces = true
        searchCompleted = false


        val result =
            withContext(Dispatchers.IO) {

                fetchNearbyPlaces(
                    location.latitude,
                    location.longitude
                )
            }


        nearbyPlaces = result


        lastSearchLatitude =
            location.latitude

        lastSearchLongitude =
            location.longitude


        isLoadingPlaces = false
        searchCompleted = true
    }


    // =========================================================
    // UI
    // =========================================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7F8))
            .padding(16.dp)
    ) {


        // =====================================================
        // HEADER
        // =====================================================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text = "Disaster Map",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF101820)
                )

                Text(
                    text = "Emergency services near you",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }


            Surface(
                color = Color(0xFFE5F6EC),
                shape = RoundedCornerShape(20.dp)
            ) {

                Text(
                    text = "● LIVE",

                    modifier =
                        Modifier.padding(
                            horizontal = 11.dp,
                            vertical = 7.dp
                        ),

                    color = Color(0xFF278B50),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }


        // =====================================================
        // MAP
        // =====================================================

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(
                    RoundedCornerShape(24.dp)
                )
        ) {


            AndroidView(

                modifier =
                    Modifier.fillMaxSize(),

                factory = { ctx ->

                    MapView(ctx).apply {

                        mapViewReference =
                            this


                        // -------------------------------------------------
                        // CARTO MAP TILES
                        //
                        // This avoids relying on the public OSM tile
                        // endpoint that was returning 403.
                        // -------------------------------------------------

                        val tileSource =
                            XYTileSource(

                                "Carto Voyager",

                                0,
                                20,
                                256,
                                ".png",

                                arrayOf(
                                    "https://a.basemaps.cartocdn.com/rastertiles/voyager/",
                                    "https://b.basemaps.cartocdn.com/rastertiles/voyager/",
                                    "https://c.basemaps.cartocdn.com/rastertiles/voyager/"
                                )
                            )


                        setTileSource(
                            tileSource
                        )


                        setMultiTouchControls(
                            true
                        )


                        setBuiltInZoomControls(
                            false
                        )


                        minZoomLevel =
                            3.0


                        maxZoomLevel =
                            20.0


                        isTilesScaledToDpi =
                            false


                        // Patna fallback
                        controller.setCenter(
                            GeoPoint(
                                25.5941,
                                85.1376
                            )
                        )


                        controller.setZoom(
                            12.0
                        )


                        setUseDataConnection(
                            true
                        )
                    }
                },


                update = { mapView ->

                    val location =
                        currentLocation


                    // =================================================
                    // USER LOCATION
                    // =================================================

                    if (location != null) {

                        val userPoint =
                            GeoPoint(
                                location.latitude,
                                location.longitude
                            )


                        mapView.overlays.removeAll { overlay ->

                            overlay is Marker &&
                                    overlay.title ==
                                    "SafeGuard Current Location"
                        }


                        val userMarker =
                            Marker(mapView)


                        userMarker.position =
                            userPoint


                        userMarker.title =
                            "SafeGuard Current Location"


                        userMarker.snippet =
                            "Your live location"


                        userMarker.icon =
                            createMarkerIcon(
                                context,
                                Color(0xFF2876B8),
                                "●"
                            )


                        userMarker.setAnchor(
                            Marker.ANCHOR_CENTER,
                            Marker.ANCHOR_BOTTOM
                        )


                        mapView.overlays.add(
                            userMarker
                        )


                        // First time only.
                        if (!hasCenteredOnUser) {

                            mapView.controller.animateTo(
                                userPoint
                            )

                            mapView.controller.setZoom(
                                15.0
                            )

                            hasCenteredOnUser =
                                true
                        }
                    }


                    // =================================================
                    // SERVICE MARKERS
                    // =================================================

                    mapView.overlays.removeAll { overlay ->

                        overlay is Marker &&
                                overlay.title
                                    ?.startsWith(
                                        "SafeGuardService:"
                                    ) == true
                    }


                    nearbyPlaces.forEach { place ->

                        val marker =
                            Marker(mapView)


                        marker.position =
                            GeoPoint(
                                place.latitude,
                                place.longitude
                            )


                        marker.title =
                            "SafeGuardService:${place.name}"


                        marker.snippet =
                            serviceDescription(
                                place.type
                            )


                        val markerColor =
                            when (place.type) {

                                "hospital" ->
                                    Color(0xFFE53935)

                                "police" ->
                                    Color(0xFF1976D2)

                                "fire" ->
                                    Color(0xFFFF6D00)

                                "pharmacy" ->
                                    Color(0xFF2E7D32)

                                else ->
                                    Color.DarkGray
                            }


                        val letter =
                            when (place.type) {

                                "hospital" ->
                                    "H"

                                "police" ->
                                    "P"

                                "fire" ->
                                    "F"

                                "pharmacy" ->
                                    "M"

                                else ->
                                    "?"
                            }


                        marker.icon =
                            createMarkerIcon(
                                context,
                                markerColor,
                                letter
                            )


                        marker.setAnchor(
                            Marker.ANCHOR_CENTER,
                            Marker.ANCHOR_BOTTOM
                        )


                        marker.setOnMarkerClickListener { clickedMarker, _ ->

                            selectedPlace =
                                place

                            clickedMarker.showInfoWindow()

                            true
                        }


                        mapView.overlays.add(
                            marker
                        )
                    }


                    mapView.invalidate()
                }
            )


            // =====================================================
            // LOCATION LABEL
            // =====================================================

            Surface(
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),

                color =
                    Color.White,

                shape =
                    RoundedCornerShape(13.dp),

                shadowElevation =
                    3.dp
            ) {

                Text(
                    text = "📍 Your Location",

                    modifier =
                        Modifier.padding(
                            horizontal = 13.dp,
                            vertical = 9.dp
                        ),

                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }


            // =====================================================
            // SEARCH STATUS
            // =====================================================

            if (isLoadingPlaces) {

                Surface(
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 14.dp),

                    color =
                        Color.White,

                    shape =
                        RoundedCornerShape(13.dp),

                    shadowElevation =
                        3.dp
                ) {

                    Text(
                        text =
                            "Finding nearby services...",

                        modifier =
                            Modifier.padding(
                                horizontal = 14.dp,
                                vertical = 9.dp
                            ),

                        fontSize = 12.sp
                    )
                }
            }


            // =====================================================
            // RECENTER
            // =====================================================

            Surface(
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp),

                onClick = {

                    val location =
                        currentLocation

                    val map =
                        mapViewReference

                    if (
                        location != null &&
                        map != null
                    ) {

                        map.controller.animateTo(
                            GeoPoint(
                                location.latitude,
                                location.longitude
                            )
                        )

                        map.controller.setZoom(
                            16.0
                        )
                    }
                },

                color =
                    Color.White,

                shape =
                    RoundedCornerShape(15.dp),

                shadowElevation =
                    4.dp
            ) {

                Text(
                    text = "⌾",

                    modifier =
                        Modifier.padding(
                            horizontal = 15.dp,
                            vertical = 10.dp
                        ),

                    fontSize = 22.sp,

                    color =
                        Color(0xFF2876B8)
                )
            }


            // =====================================================
            // SEND LOCATION
            // =====================================================

            Button(

                onClick = {

                    val location =
                        currentLocation

                    if (location == null) {

                        Toast.makeText(
                            context,
                            "Current location not available.",
                            Toast.LENGTH_SHORT
                        ).show()

                    } else {

                        shareCurrentLocation(
                            context,
                            location
                        )
                    }
                },

                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp),

                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            Color(0xFF2876B8)
                    ),

                shape =
                    RoundedCornerShape(14.dp)
            ) {

                Text(
                    text = "📍 Send Location",
                    fontSize = 12.sp
                )
            }


            // =====================================================
            // LEGEND
            // =====================================================

            Surface(
                modifier =
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),

                color =
                    Color.White,

                shape =
                    RoundedCornerShape(15.dp),

                shadowElevation =
                    4.dp
            ) {

                Column(
                    modifier =
                        Modifier.padding(12.dp)
                ) {

                    Text(
                        text =
                            "Emergency Services",

                        fontSize = 12.sp,

                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(5.dp)
                    )

                    Text(
                        "🔴 Hospital",
                        fontSize = 11.sp
                    )

                    Text(
                        "🔵 Police",
                        fontSize = 11.sp
                    )

                    Text(
                        "🟠 Fire Station",
                        fontSize = 11.sp
                    )

                    Text(
                        "🟢 Pharmacy",
                        fontSize = 11.sp
                    )
                }
            }
        }


        // =====================================================
        // BOTTOM INFO
        // =====================================================

        Card(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = 13.dp),

            colors =
                CardDefaults.cardColors(
                    containerColor =
                        Color.White
                ),

            shape =
                RoundedCornerShape(19.dp),

            elevation =
                CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
        ) {

            Column(
                modifier =
                    Modifier.padding(15.dp)
            ) {

                Text(
                    text =
                        "Nearby Emergency Services",

                    fontSize =
                        16.sp,

                    fontWeight =
                        FontWeight.Bold
                )


                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )


                Text(
                    text = when {

                        isLoadingPlaces ->
                            "Searching nearby emergency services..."

                        nearbyPlaces.isNotEmpty() ->
                            "${nearbyPlaces.size} emergency services found nearby."

                        searchCompleted ->
                            "Couldn't find nearby services right now. Your map and location are still working."

                        else ->
                            "Waiting for your location..."

                    },

                    fontSize =
                        12.sp,

                    color =
                        Color.Gray
                )
            }
        }
    }


    // =========================================================
    // DIALOG
    // =========================================================

    selectedPlace?.let { place ->

        AlertDialog(

            onDismissRequest = {
                selectedPlace = null
            },

            title = {

                Text(
                    text = place.name
                )
            },

            text = {

                Column {

                    Text(
                        text =
                            serviceDescription(
                                place.type
                            ),

                        fontWeight =
                            FontWeight.Medium
                    )


                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )


                    Text(
                        text =
                            "Navigate from your current location to this emergency service.",

                        fontSize = 13.sp,

                        color =
                            Color.Gray
                    )
                }
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        openNavigation(
                            context,
                            place
                        )

                        selectedPlace =
                            null
                    }
                ) {

                    Text(
                        "GET DIRECTIONS",
                        fontWeight =
                            FontWeight.Bold
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        selectedPlace =
                            null
                    }
                ) {

                    Text("CLOSE")
                }
            }
        )
    }
}


// =============================================================
// DISTANCE
// =============================================================

private fun distanceInMeters(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Double {

    val results =
        FloatArray(1)

    Location.distanceBetween(
        lat1,
        lon1,
        lat2,
        lon2,
        results
    )

    return results[0].toDouble()
}


// =============================================================
// MARKER ICON
// =============================================================

private fun createMarkerIcon(
    context: Context,
    color: Color,
    text: String
): android.graphics.drawable.Drawable {

    val density =
        context.resources.displayMetrics.density

    val size =
        (52 * density).toInt()

    val bitmap =
        Bitmap.createBitmap(
            size,
            size,
            Bitmap.Config.ARGB_8888
        )

    val canvas =
        Canvas(bitmap)

    val paint =
        Paint(Paint.ANTI_ALIAS_FLAG)


    paint.color =
        android.graphics.Color.argb(
            70,
            0,
            0,
            0
        )

    canvas.drawCircle(
        size / 2f + 2f,
        size / 2f + 3f,
        size / 2.6f,
        paint
    )


    paint.color =
        android.graphics.Color.rgb(
            (color.red * 255).toInt(),
            (color.green * 255).toInt(),
            (color.blue * 255).toInt()
        )

    canvas.drawCircle(
        size / 2f,
        size / 2f,
        size / 2.7f,
        paint
    )


    paint.style =
        Paint.Style.STROKE

    paint.strokeWidth =
        3 * density

    paint.color =
        android.graphics.Color.WHITE

    canvas.drawCircle(
        size / 2f,
        size / 2f,
        size / 2.7f,
        paint
    )


    paint.style =
        Paint.Style.FILL

    paint.color =
        android.graphics.Color.WHITE

    paint.textSize =
        18 * density

    paint.typeface =
        Typeface.create(
            Typeface.DEFAULT,
            Typeface.BOLD
        )

    paint.textAlign =
        Paint.Align.CENTER


    val textY =
        size / 2f -
                (
                        paint.ascent() +
                                paint.descent()
                        ) / 2f


    canvas.drawText(
        text,
        size / 2f,
        textY,
        paint
    )


    return bitmap.toDrawable(
        context.resources
    )
}


// =============================================================
// SERVICE DESCRIPTION
// =============================================================

private fun serviceDescription(
    type: String
): String {

    return when (type) {

        "hospital" ->
            "🏥 Hospital"

        "police" ->
            "👮 Police Station"

        "fire" ->
            "🚒 Fire Station"

        "pharmacy" ->
            "💊 Pharmacy / Medical Store"

        else ->
            "Emergency Service"
    }
}


// =============================================================
// SHARE LOCATION
// =============================================================

private fun shareCurrentLocation(
    context: Context,
    location: Location
) {

    val mapsLink =
        "https://www.google.com/maps/search/?api=1" +
                "&query=" +
                Uri.encode(
                    "${location.latitude},${location.longitude}"
                )


    val message =
        "My current location from SafeGuard:\n\n" +
                mapsLink


    val intent =
        Intent(Intent.ACTION_SEND).apply {

            type =
                "text/plain"

            putExtra(
                Intent.EXTRA_TEXT,
                message
            )
        }


    context.startActivity(
        Intent.createChooser(
            intent,
            "Send my location"
        )
    )
}


// =============================================================
// GOOGLE NAVIGATION
// =============================================================

private fun openNavigation(
    context: Context,
    place: NearbyPlace
) {

    val destination =
        "${place.latitude},${place.longitude}"


    val navigationUri =
        Uri.parse(
            "google.navigation:q=" +
                    Uri.encode(destination) +
                    "&mode=d"
        )


    try {

        val intent =
            Intent(
                Intent.ACTION_VIEW,
                navigationUri
            )

        intent.setPackage(
            "com.google.android.apps.maps"
        )

        context.startActivity(
            intent
        )

    } catch (_: Exception) {

        val webUri =
            Uri.parse(
                "https://www.google.com/maps/dir/?api=1" +
                        "&destination=" +
                        URLEncoder.encode(
                            destination,
                            "UTF-8"
                        ) +
                        "&travelmode=driving"
            )


        try {

            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    webUri
                )
            )

        } catch (_: Exception) {

            Toast.makeText(
                context,
                "Unable to open navigation.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}


// =============================================================
// OVERPASS SEARCH WITH FALLBACK SERVERS
// =============================================================

private fun fetchNearbyPlaces(
    latitude: Double,
    longitude: Double
): List<NearbyPlace> {

    val query =
        """
        [out:json][timeout:20];
        (
          nwr["amenity"="hospital"](around:5000,$latitude,$longitude);
          nwr["amenity"="police"](around:5000,$latitude,$longitude);
          nwr["amenity"="fire_station"](around:5000,$latitude,$longitude);
          nwr["amenity"="pharmacy"](around:5000,$latitude,$longitude);
        );
        out center;
        """.trimIndent()


    val encoded =
        URLEncoder.encode(
            query,
            "UTF-8"
        )


    val servers =
        listOf(
            "https://overpass-api.de/api/interpreter?data=$encoded",
            "https://overpass.kumi.systems/api/interpreter?data=$encoded",
            "https://overpass.private.coffee/api/interpreter?data=$encoded"
        )


    for (server in servers) {

        try {

            val connection =
                URL(server)
                    .openConnection()
                        as HttpURLConnection


            connection.requestMethod =
                "GET"


            connection.connectTimeout =
                8000


            connection.readTimeout =
                15000


            connection.setRequestProperty(
                "User-Agent",
                "SafeGuard/1.0 Android"
            )


            if (
                connection.responseCode ==
                HttpURLConnection.HTTP_OK
            ) {

                val response =
                    connection.inputStream
                        .bufferedReader()
                        .use {
                            it.readText()
                        }


                connection.disconnect()


                val places =
                    parseNearbyPlaces(
                        response
                    )


                if (places.isNotEmpty()) {

                    return places
                }

            } else {

                connection.disconnect()
            }

        } catch (_: Exception) {
            // Try next Overpass server.
        }
    }


    return emptyList()
}


// =============================================================
// JSON PARSER
// =============================================================

private fun parseNearbyPlaces(
    response: String
): List<NearbyPlace> {

    return try {

        val json =
            JSONObject(response)


        val elements =
            json.optJSONArray(
                "elements"
            )
                ?: return emptyList()


        val result =
            mutableListOf<NearbyPlace>()


        for (i in 0 until elements.length()) {

            val element =
                elements.getJSONObject(i)


            val tags =
                element.optJSONObject(
                    "tags"
                )


            val amenity =
                tags?.optString(
                    "amenity",
                    ""
                )


            val type =
                when (amenity) {

                    "hospital" ->
                        "hospital"

                    "police" ->
                        "police"

                    "fire_station" ->
                        "fire"

                    "pharmacy" ->
                        "pharmacy"

                    else ->
                        continue
                }


            var lat =
                element.optDouble(
                    "lat",
                    Double.NaN
                )


            var lon =
                element.optDouble(
                    "lon",
                    Double.NaN
                )


            if (
                lat.isNaN() ||
                lon.isNaN()
            ) {

                val center =
                    element.optJSONObject(
                        "center"
                    )


                if (center != null) {

                    lat =
                        center.optDouble(
                            "lat",
                            Double.NaN
                        )

                    lon =
                        center.optDouble(
                            "lon",
                            Double.NaN
                        )
                }
            }


            if (
                lat.isNaN() ||
                lon.isNaN()
            ) {
                continue
            }


            val name =
                tags?.optString(
                    "name",
                    ""
                )
                    ?: ""


            val finalName =
                if (name.isBlank()) {

                    when (type) {

                        "hospital" ->
                            "Hospital"

                        "police" ->
                            "Police Station"

                        "fire" ->
                            "Fire Station"

                        "pharmacy" ->
                            "Pharmacy / Medical Store"

                        else ->
                            "Emergency Service"
                    }

                } else {

                    name
                }


            result.add(
                NearbyPlace(
                    name = finalName,
                    type = type,
                    latitude = lat,
                    longitude = lon
                )
            )
        }


        result
            .distinctBy {
                "${it.name}_${it.latitude}_${it.longitude}"
            }
            .take(60)

    } catch (_: Exception) {

        emptyList()
    }
}
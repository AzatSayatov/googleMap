package com.example.map

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.util.Log

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.map.helper.Helper.getNearbyPlaces
import com.example.map.helper.LocatonManager
import com.example.map.ui.theme.MapTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.maps.android.compose.AdvancedMarker
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import kotlinx.coroutines.launch
import java.util.Locale


class MainActivity : ComponentActivity() {
    @SuppressLint("UnrememberedMutableState", "PermissionLaunchedDuringComposition",
        "CoroutineCreationDuringComposition"
    )
    @OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {

        val MY_API = "AIzaSyChZlzcrjSXZNEeoykJe_9QX2rKe5kB0mk"
        if (!Places.isInitialized()){
            Places.initialize(applicationContext,MY_API)
        }

        super.onCreate(savedInstanceState)
        setContent {
            MapTheme {

                val coroutine = rememberCoroutineScope()

                val context = LocalContext.current
                val locationManager = remember {
                    LocatonManager(
                        context = context,
                        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)
                    )
                }

                val locationPermission = rememberMultiplePermissionsState(
                    permissions = listOf(
                        android.Manifest.permission.ACCESS_FINE_LOCATION,
                        android.Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )

                var location = remember { mutableStateOf<Location?>(null) }

                var showBottomSheet by remember { mutableStateOf(false) }
                Scaffold { paddingValues ->

                    if (!locationPermission.allPermissionsGranted || locationPermission.shouldShowRationale) {
                        locationPermission.launchMultiplePermissionRequest()
                    } else {
                        coroutine.launch {

                            location.value = locationManager.getLocation()
                            Log.e("Location", "onCreate: ${location.value?.latitude} ${location.value?.longitude}", )
                        }
                    }
                    val mary = if (location.value != null){
                        LatLng(location.value!!.latitude, location.value!!.longitude)
                    }else{
                        LatLng(37.51546,58.351)

                    }

                    var uIsettings by remember { mutableStateOf(MapUiSettings(mapToolbarEnabled = true)) }
                    var properties by remember {
                        mutableStateOf(MapProperties(mapType = MapType.NORMAL))
                    }

                    val markerState = rememberMarkerState(position = mary)

                    val cameraPosition = rememberCameraPositionState {
                        position = CameraPosition.fromLatLngZoom(markerState.position, 15f)
                    }
                    var text by remember { mutableStateOf<String?>(null) }

                    GoogleMap(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        cameraPositionState = cameraPosition,
                        properties = properties,
                        uiSettings = uIsettings,
                        onMapClick = { latLng: LatLng ->
                            markerState.position = latLng
                            val click = markerState.position
                            val address = getAddressFromCoordinates(this,
                                click.latitude,click.longitude)
                            text = address

                            coroutine.launch {
                                try {
                                    val addressN = getNearbyPlaces(click.latitude,
                                        click.longitude,MY_API)
                                }catch (e: Exception){
                                    e.printStackTrace()

                                }

                            }

                            Log.i("MapClick", "onCreate: "+address)
                            Log.i("MapClick", "onCreate: ${click.latitude} , ${click.longitude}")
                        }
                    ) {

                        if (markerState.position != null) {
                            AdvancedMarker(
                                state = MarkerState(markerState.position),
                                title = "Clicked location",
                                onClick = {
                                    true.also { showBottomSheet = it }
                                }
                            )
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize()
                            .padding(3.dp),
                        contentAlignment = Alignment.Center,
                    ){
                        IconButton(
                            onClick = {
                                if (!locationPermission.allPermissionsGranted || locationPermission.shouldShowRationale) {
                                    locationPermission.launchMultiplePermissionRequest()
                                } else {
                                    coroutine.launch {
                                        location.value = locationManager.getLocation()
                                        markerState.position = LatLng(location.value!!.latitude,location.value!!.longitude)
                                        cameraPosition.position = CameraPosition.fromLatLngZoom(markerState.position, 15f)
                                    }
                                }
                            },
                            modifier = Modifier.align(Alignment.CenterEnd),

                        ) {
                            Box(
                                modifier = Modifier
                                    .background(color = colorResource(android.R.color.white))
                                    .fillMaxSize()
                                    .clip(CircleShape)

                            ){
                                Icon(
                                    modifier = Modifier.fillMaxSize()
                                        .padding(4.dp),
                                    painter = painterResource(R.drawable.location_searching_16),
                                    contentDescription = ""
                                )
                            }

                        }
                    }


                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ){
                        AnimatedVisibility(
                            visible = showBottomSheet,
                            enter = slideInVertically (
                                initialOffsetY = { fullHeight -> fullHeight }
                            ) + fadeIn(initialAlpha = 0.3f),
                            exit = slideOutVertically(
                                targetOffsetY = {fullHeight -> fullHeight}
                            ),
                            modifier = Modifier.align(Alignment.BottomCenter)

                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                        Text(text = text.toString())
                                        Log.e("BottomText", "onCreate: ${markerState.position}",)
                                        Spacer(Modifier.height(8.dp))

                                    Button(
                                        onClick = {
                                            showBottomSheet = false },
                                    ) {
                                        Text(
                                            text = "Ayyr"
                                        )

                                    }
                                }
                            }
                        }
                    }

                }
            }

        }
    }
    fun getAddressFromCoordinates(context: Context,latitude: Double, longitude: Double): String{
        val geocoder = Geocoder(context, Locale.getDefault())
        return try {
            val addresses = geocoder.getFromLocation(latitude,longitude,1)
            Log.e("CoordinateAdress", "getAddressFromCoordinates adressses: $addresses", )
            if (addresses!!.isNotEmpty()){
                val address = addresses[0]
                Log.e("CoordinateAdress", "getAddressFromCoordinates adres: $address", )
                address.getAddressLine(0) ?: "Адрес не найден"
            }else{
                "Tapylmady"
            }
        }catch (e: Exception){
            e.printStackTrace()
            "Error!"
        }
    }

}
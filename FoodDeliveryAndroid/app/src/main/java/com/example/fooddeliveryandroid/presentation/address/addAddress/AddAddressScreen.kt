package com.example.fooddeliveryandroid.presentation.address.addAddress

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fooddeliveryandroid.domain.model.AddressMapSelection
import com.example.fooddeliveryandroid.presentation.address.map.AddressMapPicker
import com.yandex.mapkit.geometry.Point

@Composable
fun AddAddressScreen(
    modifier: Modifier = Modifier,
    onEnterManually: (AddressMapSelection?) -> Unit,
    onContinueToForm: (AddressMapSelection) -> Unit,
    viewModel: AddAddressViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var isMapMoving by remember {
        mutableStateOf(false)
    }

    val context = LocalContext.current

    var cameraTarget by remember {
        mutableStateOf<Point?>(null)
    }

    var isLocating by remember {
        mutableStateOf(false)
    }

    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val hasPermission =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (hasPermission) {
                findCurrentLocation(
                    context = context,
                    onLocationReceived = { point ->
                        cameraTarget = point
                        isLocating = false
                    },
                    onError = {
                        isLocating = false
                    }
                )
            } else {
                isLocating = false
            }
        }


    Scaffold() { innerPadding ->
        Box(modifier = modifier
            .fillMaxSize()) {
            AddressMapPicker(
                modifier = modifier.fillMaxSize(),
                onMapCenterChanged = viewModel::onMapCenterChanged,
                onMapMovingChanged = { isMoving ->
                    isMapMoving = isMoving
                },
                cameraTarget = cameraTarget,
            )

            CurrentLocationButton(
                onClick = {
                    val hasPermission =
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED ||
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED

                    if (hasPermission) {
                        isLocating = true

                        findCurrentLocation(
                            context = context,
                            onLocationReceived = { point ->
                                cameraTarget = point
                                isLocating = false
                            },
                            onError = {
                                isLocating = false
                            }
                        )
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                isLoading = isLocating,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .padding(top = 64.dp)
            )

            PickerMarker()

            AnimatedVisibility (
                visible = !isMapMoving,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),

                enter = slideInVertically { fullHeight -> fullHeight } + fadeIn(),
                exit = slideOutVertically { fullHeight -> fullHeight } + fadeOut()
            ) {
                AddressMapBottomPanel(
                    uiState = uiState,
                    onRetry = viewModel::retry,
                    onEnterManually = {
                        onEnterManually(
                            uiState.selection
                        )
                    },
                    onContinueToForm = {
                        onContinueToForm(
                            uiState.selection
                        )
                    },
                    modifier = Modifier
                        .padding(bottom = innerPadding.calculateBottomPadding())
                )
            }
        }
    }

}

@Composable
fun BoxScope.PickerMarker() {
    Icon(
        imageVector = Icons.Filled.LocationOn,
        contentDescription = "Выбранное местоположение",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .align(Alignment.Center)
            .offset(y = (-20).dp)
            .size(40.dp)
    )
}

@Composable
fun AddressMapBottomPanel(
    uiState: AddAddressUIState,
    onRetry: () -> Unit,
    onEnterManually: () -> Unit,
    onContinueToForm: () -> Unit,
    modifier: Modifier = Modifier
) {

    Surface (
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (uiState.isGeocoding) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                val address = uiState.selection.formattedAddress
                if (!address.isNullOrBlank()) {
                    TextButton(onClick = onEnterManually) {
                        Text(
                            text = address,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                    }
                }
                when {
                    uiState.error != null -> {
                        Text(
                            text = uiState.error,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        if (uiState.canRetry) {
                            TextButton(onClick = onRetry) { Text("Повторить") }
                        }
                    }
                    !address.isNullOrBlank() -> AddAddressButton(onContinueToForm)
                    else -> Text(
                        text = "Переместите карту, чтобы выбрать адрес",
                        style = MaterialTheme.typography.bodyLarge,
                        fontSize = 18.sp
                    )
                }
                EnterAddressManuallyButton(onEnterManually = onEnterManually, modifier = modifier)
            }

        }
    }
}

@Composable
fun AddAddressButton(
    onContinueToForm: () -> Unit
) {
    Button(
        onClick = onContinueToForm,
        modifier = Modifier
            .fillMaxWidth(0.8f)
    ) {
        Text(
            text = "Доставить сюда",
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun EnterAddressManuallyButton(
    modifier: Modifier = Modifier,
    onEnterManually: () -> Unit,
) {
    Button(
        onClick = {
            onEnterManually()
        },
        modifier = modifier
            .fillMaxWidth(0.8f),
        colors = ButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            disabledContentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        )
    ) {
        Text(
            text = "Ввести адрес вручную")
    }
}

@Composable
private fun CurrentLocationButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    isLoading: Boolean = false,
) {
    Surface(
        modifier = modifier.size(48.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f),
    ) {
        IconButton(
            onClick = onClick,
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = "Моё местоположение",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun findCurrentLocation(
    context: Context,
    onLocationReceived: (Point) -> Unit,
    onError: () -> Unit
) {
    val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    val hasFineLocation = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    val provider = when {
        hasFineLocation &&
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ->
            LocationManager.GPS_PROVIDER

        locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ->
            LocationManager.NETWORK_PROVIDER

        else -> null
    }

    if (provider == null) {
        onError()
        return
    }

    locationManager.getCurrentLocation(
        provider,
        null,
        ContextCompat.getMainExecutor(context)
    ) { location ->

        if (location != null) {
            onLocationReceived(
                Point(location.latitude, location.longitude)
            )
        } else {
            onError()
        }
    }
}

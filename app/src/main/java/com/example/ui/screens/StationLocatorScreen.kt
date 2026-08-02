package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EvStation
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.example.model.ChargingStation
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EnergyGreen

import androidx.compose.material.icons.filled.Refresh
import com.example.ui.components.StationMapSkeleton

@Composable
fun StationLocatorScreen(
    stations: List<ChargingStation>,
    searchQuery: String,
    chargerFilter: String,
    selectedStation: ChargingStation?,
    isLoading: Boolean = false,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onSelectStation: (ChargingStation?) -> Unit,
    onReserveSlot: (ChargingStation, String) -> Unit,
    onShowMessage: (String) -> Unit,
    onRefresh: () -> Unit = {}
) {
    if (isLoading) {
        StationMapSkeleton()
        return
    }

    val context = LocalContext.current
    var stationToReserve by remember { mutableStateOf<ChargingStation?>(null) }
    var isGoogleMapMode by remember { mutableStateOf(true) }

    val filteredStations = stations.filter { st ->
        val matchesSearch = st.name.contains(searchQuery, ignoreCase = true) ||
                st.address.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (chargerFilter) {
            "DC" -> st.chargerType.contains("DC", ignoreCase = true)
            "AC" -> st.chargerType.contains("AC", ignoreCase = true)
            "PARTNER" -> st.isPartner
            else -> true
        }
        matchesSearch && matchesFilter
    }

    val defaultLatLng = if (filteredStations.isNotEmpty()) {
        LatLng(filteredStations.first().latitude, filteredStations.first().longitude)
    } else {
        LatLng(12.9716, 77.5946)
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultLatLng, 12f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Search & Filter Header
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search EV charging stations, highway, area...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricBlue,
                focusedLabelColor = ElectricBlue,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            )
        )

        // Filter Chips & Map View Mode Toggle Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val filterOptions = listOf(
                    "ALL" to "All",
                    "DC" to "DC Fast",
                    "AC" to "AC Type 2",
                    "PARTNER" to "Partners"
                )

                filterOptions.forEach { (code, label) ->
                    val isSelected = chargerFilter == code
                    FilterChip(
                        selected = isSelected,
                        onClick = { onFilterChange(code) },
                        label = { Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = Color.Black
                        )
                    )
                }

                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh Stations",
                        tint = ElectricBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Map Interface Mode Switcher
            IconButton(
                onClick = { isGoogleMapMode = !isGoogleMapMode },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ElectricBlue.copy(alpha = 0.2f))
            ) {
                Icon(
                    imageVector = if (isGoogleMapMode) Icons.Default.Map else Icons.Default.GridView,
                    contentDescription = "Toggle Map Interface",
                    tint = ElectricBlue
                )
            }
        }

        // Interactive Map Box (Google Maps SDK or Radar Mode)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, ElectricBlue.copy(alpha = 0.4f))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (isGoogleMapMode) {
                    // Google Maps SDK View
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        uiSettings = MapUiSettings(
                            zoomControlsEnabled = true,
                            myLocationButtonEnabled = false,
                            mapToolbarEnabled = true
                        ),
                        properties = MapProperties(
                            mapType = MapType.NORMAL
                        )
                    ) {
                        filteredStations.forEach { station ->
                            val pos = LatLng(station.latitude, station.longitude)
                            Marker(
                                state = MarkerState(position = pos),
                                title = station.name,
                                snippet = "${station.chargerType} (${station.chargingPowerKw} kW) • ${station.availableSockets}/${station.totalSockets} Sockets Free",
                                onClick = {
                                    onSelectStation(station)
                                    false
                                }
                            )
                        }
                    }
                } else {
                    // Radar Canvas Mode
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        val primaryColor = ElectricBlue
                        val secondaryColor = EnergyGreen

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2, size.height / 2)

                            // Draw Radar Circles
                            drawCircle(primaryColor.copy(alpha = 0.1f), radius = size.width * 0.45f, center = center, style = Stroke(width = 2f))
                            drawCircle(primaryColor.copy(alpha = 0.2f), radius = size.width * 0.30f, center = center, style = Stroke(width = 2f))
                            drawCircle(primaryColor.copy(alpha = 0.3f), radius = size.width * 0.15f, center = center, style = Stroke(width = 2f))

                            // Center User Location Pin
                            drawCircle(secondaryColor, radius = 12f, center = center)
                            drawCircle(secondaryColor.copy(alpha = 0.3f), radius = 24f, center = center)

                            // Draw Station Pins
                            val offsets = listOf(
                                Offset(center.x + 80f, center.y - 45f),
                                Offset(center.x - 110f, center.y + 30f),
                                Offset(center.x + 130f, center.y + 55f),
                                Offset(center.x - 60f, center.y - 70f)
                            )

                            offsets.forEach { pos ->
                                drawCircle(primaryColor, radius = 9f, center = pos)
                                drawLine(
                                    color = primaryColor.copy(alpha = 0.4f),
                                    start = center,
                                    end = pos,
                                    strokeWidth = 2f
                                )
                            }
                        }
                    }
                }

                // Overlay Status Tag
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.75f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isGoogleMapMode) Icons.Default.Map else Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = EnergyGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isGoogleMapMode) "GOOGLE MAPS SDK: ${filteredStations.size} Live Markers" else "GPS RADAR: ${filteredStations.size} Stations in 10km",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        // Stations List
        Text(
            text = "AVAILABLE CHARGING HUB SITES",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = ElectricBlue,
                letterSpacing = 1.sp
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredStations) { station ->
                StationCardItem(
                    station = station,
                    onCallStation = {
                        try {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${station.phone}"))
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            onShowMessage("Calling ${station.name}: ${station.phone}")
                        }
                    },
                    onNavigateToStation = {
                        try {
                            val mapIntent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("google.navigation:q=${station.latitude},${station.longitude}&mode=d")
                            ).apply {
                                setPackage("com.google.android.apps.maps")
                            }
                            context.startActivity(mapIntent)
                        } catch (e: Exception) {
                            try {
                                val browserMapIntent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${station.latitude},${station.longitude}")
                                )
                                context.startActivity(browserMapIntent)
                            } catch (e2: Exception) {
                                onShowMessage("Navigating to ${station.name} (${station.distanceKm} km)")
                            }
                        }
                    },
                    onReserveSlot = {
                        stationToReserve = station
                    }
                )
            }
        }
    }

    // Reservation Dialog Modal
    stationToReserve?.let { station ->
        ReserveSlotModal(
            station = station,
            onConfirm = { slotTime ->
                onReserveSlot(station, slotTime)
                stationToReserve = null
            },
            onDismiss = { stationToReserve = null }
        )
    }
}

@Composable
private fun StationCardItem(
    station: ChargingStation,
    onCallStation: () -> Unit,
    onNavigateToStation: () -> Unit,
    onReserveSlot: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Station Title & Distance Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(EnergyGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EvStation,
                            contentDescription = null,
                            tint = EnergyGreen
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = station.name,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            if (station.isPartner) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "PARTNER",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ElectricBlue,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 8.sp
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(ElectricBlue.copy(alpha = 0.2f))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = station.address,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }

                // Distance Badge
                Text(
                    text = "${station.distanceKm} km",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = ElectricBlue
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ElectricBlue.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Specs & Pricing Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sockets Status
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = EnergyGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${station.availableSockets}/${station.totalSockets} Ports Free",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EnergyGreen
                        )
                    )
                }

                // Power & Speed
                Text(
                    text = "${station.chargingPowerKw} kW ${station.chargerType}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                // Price
                Text(
                    text = "₹${station.pricePerKwh}/kWh",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = ElectricBlue
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons (Call, Navigate, Reserve)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onCallStation,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "Call Station",
                        tint = EnergyGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onNavigateToStation,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = "Navigate",
                        tint = ElectricBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Button(
                    onClick = onReserveSlot,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                ) {
                    Text("Reserve Charging Slot", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ReserveSlotModal(
    station: ChargingStation,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTimeSlot by remember { mutableStateOf("10:30 AM") }
    val slots = listOf("10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM", "02:00 PM", "04:30 PM")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Reserve Charging Slot",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = station.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = ElectricBlue
                    )
                )
                Text(
                    text = "Speed: ${station.chargingPowerKw} kW ${station.chargerType} | Rate: ₹${station.pricePerKwh}/kWh",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "SELECT TIME SLOT TODAY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    slots.chunked(3).forEach { rowSlots ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowSlots.forEach { slot ->
                                val isSelected = selectedTimeSlot == slot
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) EnergyGreen else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { selectedTimeSlot = slot }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = slot,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { onConfirm(selectedTimeSlot) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EnergyGreen)
                ) {
                    Text("Confirm Slot Reservation ($selectedTimeSlot)", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

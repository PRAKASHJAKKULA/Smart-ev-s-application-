package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.auth.AuthUiState
import com.example.model.EvVehicle
import com.example.model.NavigationTab
import com.example.model.UserAccount
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EnergyGreen

import androidx.compose.material.icons.filled.Refresh
import com.example.ui.components.UserProfileSkeleton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    user: UserAccount,
    vehicle: EvVehicle,
    authUiState: AuthUiState,
    themeMode: AppThemeMode = AppThemeMode.NIGHT_DRIVING,
    isLoading: Boolean = false,
    onUpdateProfile: (name: String, email: String, phone: String, evModel: String, batteryCapacityKwh: Double, bloodGroup: String, medicalNotes: String) -> Unit,
    onOpenAuthModal: () -> Unit,
    onSignOutFirebase: () -> Unit,
    onNavigateTab: (NavigationTab) -> Unit,
    onShowMessage: (String) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit = {},
    onRefresh: () -> Unit = {}
) {
    if (isLoading) {
        UserProfileSkeleton()
        return
    }

    val scrollState = rememberScrollState()

    var isEditing by remember { mutableStateOf(false) }

    var nameInput by remember(user) { mutableStateOf(user.name) }
    var emailInput by remember(user) { mutableStateOf(user.email) }
    var phoneInput by remember(user) { mutableStateOf(user.phone) }
    var evModelInput by remember(user) { mutableStateOf(user.evModelName) }
    var batteryCapacityInput by remember(user) { mutableStateOf(user.batteryCapacityKwh.toString()) }
    var bloodGroupInput by remember(user) { mutableStateOf(user.bloodGroup) }
    var medicalNotesInput by remember(user) { mutableStateOf(user.medicalNotes) }

    var expandedEvDropdown by remember { mutableStateOf(false) }
    var expandedBloodDropdown by remember { mutableStateOf(false) }

    val evModelsList = listOf(
        "Ather 450X Gen 3",
        "Ola S1 Pro Gen 2",
        "Revolt RV400 Electric",
        "TVS iQube Electric",
        "Hero VIDA V1 Pro",
        "Ultraviolette F77",
        "Custom EV Two-Wheeler"
    )

    val bloodGroupsList = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // User Profile Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, ElectricBlue.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(ElectricBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = user.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 18.sp
                                )
                            )
                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Text(
                                text = "🏍️ ${user.evModelName}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = EnergyGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ElectricBlue.copy(alpha = 0.15f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh Profile from Firestore",
                                tint = ElectricBlue
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = { isEditing = !isEditing },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ElectricBlue.copy(alpha = 0.15f))
                        ) {
                            Icon(
                                imageVector = if (isEditing) Icons.Default.CheckCircle else Icons.Default.Edit,
                                contentDescription = "Edit Profile",
                                tint = ElectricBlue
                            )
                        }
                    }
                }
            }
        }

        // Firebase Auth Security Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (authUiState is AuthUiState.Authenticated) EnergyGreen.copy(alpha = 0.1f)
                else MaterialTheme.colorScheme.surfaceVariant
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (authUiState is AuthUiState.Authenticated) EnergyGreen else ElectricBlue.copy(alpha = 0.5f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = if (authUiState is AuthUiState.Authenticated) EnergyGreen else ElectricBlue,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (authUiState is AuthUiState.Authenticated) "Firebase Auth: Signed In" else "Firebase Auth: Offline / Local Profile",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = if (authUiState is AuthUiState.Authenticated) authUiState.email else "Tap to sign in or create cloud account",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }

                if (authUiState is AuthUiState.Authenticated) {
                    IconButton(onClick = onSignOutFirebase) {
                        Icon(Icons.Default.Logout, contentDescription = "Sign Out", tint = AlertRed)
                    }
                } else {
                    Button(
                        onClick = onOpenAuthModal,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                    ) {
                        Text("Sign In", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Display Theme & Night Driving High Contrast Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = ElectricBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DISPLAY THEME & NIGHT DRIVING SAFETY",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp
                        )
                    )
                }

                Text(
                    text = "High-contrast OLED dark modes minimize cabin glare and maximize nighttime driving glanceability.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemeMode.values().forEach { mode ->
                        val isSelected = mode == themeMode
                        Card(
                            onClick = { onSelectThemeMode(mode) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) ElectricBlue.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (isSelected) ElectricBlue else Color.Transparent
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mode.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) ElectricBlue else MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = mode.subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 10.sp
                                        )
                                    )
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = ElectricBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Account & Vehicle Edit Form
        Text(
            text = if (isEditing) "EDIT RIDER & VEHICLE DETAILS" else "RIDER & VEHICLE DETAILS",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = ElectricBlue,
                letterSpacing = 1.sp
            )
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Name Field
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    enabled = isEditing,
                    label = { Text("Rider Display Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        focusedLabelColor = ElectricBlue
                    )
                )

                // Phone Field
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    enabled = isEditing,
                    label = { Text("Emergency Mobile Phone") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        focusedLabelColor = ElectricBlue
                    )
                )

                // EV Model Dropdown or Text
                if (isEditing) {
                    ExposedDropdownMenuBox(
                        expanded = expandedEvDropdown,
                        onExpandedChange = { expandedEvDropdown = !expandedEvDropdown }
                    ) {
                        OutlinedTextField(
                            value = evModelInput,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Linked EV Model") },
                            leadingIcon = { Icon(Icons.Default.DirectionsBike, contentDescription = null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEvDropdown) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricBlue,
                                focusedLabelColor = ElectricBlue
                            )
                        )

                        ExposedDropdownMenu(
                            expanded = expandedEvDropdown,
                            onDismissRequest = { expandedEvDropdown = false }
                        ) {
                            evModelsList.forEach { model ->
                                DropdownMenuItem(
                                    text = { Text(model) },
                                    onClick = {
                                        evModelInput = model
                                        expandedEvDropdown = false
                                    }
                                )
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = evModelInput,
                        onValueChange = { evModelInput = it },
                        enabled = false,
                        label = { Text("Linked EV Model") },
                        leadingIcon = { Icon(Icons.Default.DirectionsBike, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Battery Capacity in kWh
                OutlinedTextField(
                    value = batteryCapacityInput,
                    onValueChange = { batteryCapacityInput = it },
                    enabled = isEditing,
                    label = { Text("Battery Capacity (kWh)") },
                    leadingIcon = { Icon(Icons.Default.BatteryChargingFull, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        focusedLabelColor = ElectricBlue
                    )
                )

                // Blood Group Dropdown
                if (isEditing) {
                    ExposedDropdownMenuBox(
                        expanded = expandedBloodDropdown,
                        onExpandedChange = { expandedBloodDropdown = !expandedBloodDropdown }
                    ) {
                        OutlinedTextField(
                            value = bloodGroupInput,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Emergency Blood Group") },
                            leadingIcon = { Icon(Icons.Default.LocalHospital, contentDescription = null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedBloodDropdown) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricBlue,
                                focusedLabelColor = ElectricBlue
                            )
                        )

                        ExposedDropdownMenu(
                            expanded = expandedBloodDropdown,
                            onDismissRequest = { expandedBloodDropdown = false }
                        ) {
                            bloodGroupsList.forEach { bg ->
                                DropdownMenuItem(
                                    text = { Text(bg) },
                                    onClick = {
                                        bloodGroupInput = bg
                                        expandedBloodDropdown = false
                                    }
                                )
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = bloodGroupInput,
                        onValueChange = { bloodGroupInput = it },
                        enabled = false,
                        label = { Text("Emergency Blood Group") },
                        leadingIcon = { Icon(Icons.Default.LocalHospital, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Medical Notes / Allergies
                OutlinedTextField(
                    value = medicalNotesInput,
                    onValueChange = { medicalNotesInput = it },
                    enabled = isEditing,
                    label = { Text("Medical Notes / Allergies (For Rescue Responders)") },
                    leadingIcon = { Icon(Icons.Default.Warning, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        focusedLabelColor = ElectricBlue
                    )
                )

                // Save Changes Button (if editing)
                if (isEditing) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            val capacityDouble = batteryCapacityInput.toDoubleOrNull() ?: 3.8
                            onUpdateProfile(
                                nameInput.trim(),
                                emailInput.trim(),
                                phoneInput.trim(),
                                evModelInput,
                                capacityDouble,
                                bloodGroupInput,
                                medicalNotesInput.trim()
                            )
                            isEditing = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EnergyGreen)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Profile & Vehicle Updates", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Live Vehicle Telemetry Card
        Text(
            text = "LINKED VEHICLE TELEMETRY SUMMARY",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = ElectricBlue,
                letterSpacing = 1.sp
            )
        )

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Battery SoC",
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = "${vehicle.batteryPercent}%",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = EnergyGreen
                            )
                        )
                    }

                    Column {
                        Text(
                            text = "Est Range",
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = "${vehicle.estimatedRangeKm} km",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = ElectricBlue
                            )
                        )
                    }

                    Column {
                        Text(
                            text = "Health (SoH)",
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = "${vehicle.sohPercent}%",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Odometer: ${vehicle.odometerKm} km",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Text(
                        text = "Drive Mode: ${vehicle.currentDriveMode}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = ElectricBlue
                        )
                    )
                }
            }
        }

        // Quick Link to Emergency Contacts
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateTab(NavigationTab.EMERGENCY_SOS) },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AmberWarning.copy(alpha = 0.15f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, AmberWarning)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Safety Contacts (${user.emergencyContacts.size} configured)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "Manage emergency alert phone numbers & rescue dispatch",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = AmberWarning
                )
            }
        }
    }
}

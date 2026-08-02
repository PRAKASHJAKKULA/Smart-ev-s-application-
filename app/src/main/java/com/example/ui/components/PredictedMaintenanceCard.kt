package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EvVehicle
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EnergyGreen

data class MaintenancePrediction(
    val id: String,
    val name: String,
    val category: String,
    val icon: ImageVector,
    val healthPercent: Int,
    val dueInKm: Int,
    val statusLevel: MaintenanceStatusLevel,
    val telemetryTrigger: String,
    val recommendedAction: String,
    val estimatedCost: String
)

enum class MaintenanceStatusLevel {
    ATTENTION_SOON,
    GOOD_CONDITION,
    OPTIMAL
}

@Composable
fun PredictedMaintenanceCard(
    vehicle: EvVehicle,
    onScheduleService: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("ALL") } // "ALL", "UPCOMING", "TELEMETRY"
    var expandedItemId by remember { mutableStateOf<String?>(null) }

    // Dynamic telemetry calculations based on vehicle stats
    val tpmsDiff = Math.abs(vehicle.tpmsFrontBar - vehicle.tpmsRearBar)
    val tireRotationDueKm = if (tpmsDiff > 0.15) 720 else 2400
    val tireHealthPercent = if (tpmsDiff > 0.15) 72 else 88

    val predictions = remember(vehicle) {
        listOf(
            MaintenancePrediction(
                id = "tire_rotation",
                name = "Front & Rear Tire Rotation",
                category = "Tire & Suspension",
                icon = Icons.Default.DirectionsBike,
                healthPercent = tireHealthPercent,
                dueInKm = tireRotationDueKm,
                statusLevel = if (tireRotationDueKm < 1000) MaintenanceStatusLevel.ATTENTION_SOON else MaintenanceStatusLevel.GOOD_CONDITION,
                telemetryTrigger = "Triggered by TPMS pressure delta (Front: ${vehicle.tpmsFrontBar} bar vs Rear: ${vehicle.tpmsRearBar} bar) & ${vehicle.odometerKm} km odometer mileage.",
                recommendedAction = "Rotate front and rear tires to equalize tread wear across front-wheel drive motor torque distribution.",
                estimatedCost = "$35 (Or Free with Care Plan)"
            ),
            MaintenancePrediction(
                id = "brake_inspection",
                name = "Regenerative Brake Pad Check",
                category = "Braking System",
                icon = Icons.Default.Speed,
                healthPercent = 86,
                dueInKm = 3720,
                statusLevel = MaintenanceStatusLevel.GOOD_CONDITION,
                telemetryTrigger = "Telemetry indicates 82% kinetic energy recovery via regen braking, extending mechanical brake pad lifespan by 2.4x.",
                recommendedAction = "Inspect brake fluid moisture content and clean caliper slides during scheduled 8,000 km checkup.",
                estimatedCost = "$0 (Covered under Warranty)"
            ),
            MaintenancePrediction(
                id = "thermal_coolant",
                name = "Battery Thermal Loop Coolant",
                category = "EV Battery & Thermal",
                icon = Icons.Default.Thermostat,
                healthPercent = 94,
                dueInKm = 5720,
                statusLevel = MaintenanceStatusLevel.OPTIMAL,
                telemetryTrigger = "Battery pack temperature stable at ${vehicle.batteryTempC}°C (Operating window 25°C–35°C). Cell balance delta < 12mV.",
                recommendedAction = "Flush and top-up de-ionized battery cooling fluid at 10,000 km service interval.",
                estimatedCost = "$49"
            ),
            MaintenancePrediction(
                id = "motor_lubricant",
                name = "Electric Drive Gearbox Fluid",
                category = "Powertrain & Motor",
                icon = Icons.Default.Build,
                healthPercent = 91,
                dueInKm = 10720,
                statusLevel = MaintenanceStatusLevel.OPTIMAL,
                telemetryTrigger = "Motor housing temperature logged at ${vehicle.motorTempC}°C. Zero abnormal harmonic vibration detected.",
                recommendedAction = "Perform synthetic reduction gear oil sampling and seal inspection at 15,000 km.",
                estimatedCost = "$65"
            )
        )
    }

    val filteredPredictions = when (selectedFilter) {
        "UPCOMING" -> predictions.filter { it.dueInKm < 4000 }
        "TELEMETRY" -> predictions.filter { it.statusLevel == MaintenanceStatusLevel.ATTENTION_SOON }
        else -> predictions
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(ElectricBlue.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = "Predictive Telemetry",
                            tint = ElectricBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "PREDICTED MAINTENANCE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = ElectricBlue,
                                letterSpacing = 1.sp
                            )
                        )
                        Text(
                            text = "EV Health Telemetry & AI Forecast",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(EnergyGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(EnergyGreen)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "TELEMETRY LIVE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = EnergyGreen
                            )
                        )
                    }
                }
            }

            // Overall Vehicle Maintenance Health Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Overall System Readiness: ",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp
                                )
                            )
                            Text(
                                text = "88% OPTIMAL",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EnergyGreen,
                                    fontSize = 12.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "1 item requires attention within 720 km based on front/rear TPMS pressure delta.",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 10.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { onShowMessage("Triggered full vehicle telemetry diagnosis scan. All sensors operational.") },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SCAN NOW", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp)
                    }
                }
            }

            // Filter Chips Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf(
                    "ALL" to "All Systems (4)",
                    "UPCOMING" to "Due Soon (<4k km)",
                    "TELEMETRY" to "Alerts (1)"
                )

                filters.forEach { (key, label) ->
                    val isSelected = selectedFilter == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) ElectricBlue.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) ElectricBlue else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedFilter = key }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isSelected) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }

            // Maintenance Predictions List
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredPredictions.forEach { item ->
                    val isExpanded = expandedItemId == item.id
                    val statusColor = when (item.statusLevel) {
                        MaintenanceStatusLevel.ATTENTION_SOON -> AmberWarning
                        MaintenanceStatusLevel.GOOD_CONDITION -> ElectricBlue
                        MaintenanceStatusLevel.OPTIMAL -> EnergyGreen
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandedItemId = if (isExpanded) null else item.id
                            },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (item.statusLevel == MaintenanceStatusLevel.ATTENTION_SOON) AmberWarning.copy(alpha = 0.6f) else Color.Transparent
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(statusColor.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.name,
                                            tint = statusColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontSize = 13.sp
                                            )
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = item.category,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontSize = 10.sp
                                                )
                                            )
                                            Text(
                                                text = " • Due in ~${item.dueInKm} km",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = statusColor,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${item.healthPercent}%",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Black,
                                                color = statusColor,
                                                fontSize = 14.sp
                                            )
                                        )
                                        Text(
                                            text = "Health",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = "Expand details",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Health Progress Bar
                            LinearProgressIndicator(
                                progress = { item.healthPercent / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = statusColor,
                                trackColor = Color.Gray.copy(alpha = 0.2f)
                            )

                            // Expanded Telemetry Details
                            AnimatedVisibility(visible = isExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surface
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.Top) {
                                                Icon(
                                                    imageVector = Icons.Default.Info,
                                                    contentDescription = null,
                                                    tint = ElectricBlue,
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .padding(top = 2.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Telemetry Reason: ${item.telemetryTrigger}",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                )
                                            }

                                            Row(verticalAlignment = Alignment.Top) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = EnergyGreen,
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .padding(top = 2.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Recommended Action: ${item.recommendedAction}",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                )
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Est. Service Cost: ${item.estimatedCost}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = ElectricBlue,
                                                        fontSize = 11.sp
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { onScheduleService(item.name) },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = Color.Black,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Schedule Service",
                                                color = Color.Black,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                onShowMessage("Logged service record for ${item.name}. Reset telemetry algorithm.")
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "Mark Serviced",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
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
    }
}

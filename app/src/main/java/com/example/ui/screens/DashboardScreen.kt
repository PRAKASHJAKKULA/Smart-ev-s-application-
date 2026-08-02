package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.EvStation
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.weather.EvWeatherImpact
import com.example.model.EvVehicle
import com.example.model.NavigationTab
import com.example.model.TripLog
import com.example.model.UserAccount
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberWarning
import com.example.service.LowBatteryNotification
import com.example.ui.components.GreenMilesCard
import com.example.ui.components.LiveWeatherImpactCard
import com.example.ui.components.PersistentEmergencyFab
import com.example.ui.components.PredictedMaintenanceCard
import com.example.ui.components.TripHistoryCard
import com.example.ui.components.VoiceAssistantWidget
import com.example.model.GreenMilesStats
import com.example.model.GreenReward
import com.example.model.LeaderboardEntry
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EnergyGreen

@Composable
fun DashboardScreen(
    user: UserAccount,
    vehicle: EvVehicle,
    isSosActive: Boolean,
    sosCountdown: Int,
    lowBatteryNotification: LowBatteryNotification? = null,
    tripLogs: List<TripLog> = emptyList(),
    weatherImpact: EvWeatherImpact? = null,
    isWeatherLoading: Boolean = false,
    greenMilesStats: GreenMilesStats = GreenMilesStats(),
    greenLeaderboard: List<LeaderboardEntry> = emptyList(),
    greenRewards: List<GreenReward> = emptyList(),
    onNavigateTab: (NavigationTab) -> Unit,
    onToggleCharging: () -> Unit,
    onToggleRiding: () -> Unit,
    onSetDriveMode: (String) -> Unit,
    onTriggerSos: (String) -> Unit,
    onCancelSos: () -> Unit,
    onDismissLowBatteryAlert: () -> Unit = {},
    onSimulateLowBattery: () -> Unit = {},
    onRecordNewTrip: () -> Unit = {},
    onFetchWeatherByCity: (String) -> Unit = {},
    onSimulateTempScenario: (Double) -> Unit = {},
    onPreconditionBattery: () -> Unit = {},
    onCallEmergencyServices: () -> Unit = {},
    onSendSosToFamily: (String) -> Unit = {},
    onClaimGreenBonus: () -> Unit = {},
    onRedeemReward: (String) -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // Real-Time Low Battery Notification Banner (<20%)
        AnimatedVisibility(visible = lowBatteryNotification != null && !lowBatteryNotification.isDismissed) {
            lowBatteryNotification?.let { alert ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = AlertRed),
                    border = androidx.compose.foundation.BorderStroke(2.dp, AmberWarning),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Low Battery Warning",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = alert.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        fontSize = 15.sp
                                    )
                                )
                            }
                            Text(
                                text = alert.timestamp,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = alert.message,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onNavigateTab(NavigationTab.STATIONS) },
                                colors = ButtonDefaults.buttonColors(containerColor = EnergyGreen),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EvStation,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("FIND STATIONS", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = onDismissLowBatteryAlert,
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White),
                                modifier = Modifier.weight(0.7f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("DISMISS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
        // Vehicle Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "WELCOME BACK, ${user.name.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ElectricBlue,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = user.evModelName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "Capacity: ${user.batteryCapacityKwh} kWh Li-Ion Battery",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(ElectricBlue.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsBike,
                        contentDescription = "EV Bike",
                        tint = ElectricBlue,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Hands-Free EV Driving Voice Assistant Widget (Speech-to-Text & Quick Commands)
        VoiceAssistantWidget(
            onTriggerSos = onTriggerSos,
            onNavigateToStations = { onNavigateTab(NavigationTab.STATIONS) },
            onPreconditionBattery = onPreconditionBattery,
            onShowMessage = onShowMessage
        )

        // Emergency SOS Active Banner (If active)
        AnimatedVisibility(visible = isSosActive) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AlertRed),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "SOS Active",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "ACCIDENT DETECTED! SOS COUNTDOWN: ${sosCountdown}s",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Transmitting live GPS location & medical profile to Family, Hospital & Rescue teams...",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(
                            onClick = onCancelSos,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                        ) {
                            Text("I AM SAFE (CANCEL)", color = AlertRed, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { onNavigateTab(NavigationTab.EMERGENCY_SOS) },
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)
                        ) {
                            Text("View Dispatch", color = Color.White)
                        }
                    }
                }
            }
        }

        // Circular Battery Gauge HUD Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Interactive Battery Circle Gauge Canvas
                Box(
                    modifier = Modifier.size(210.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val sweepAngle = (vehicle.batteryPercent / 100f) * 260f
                    val strokeWidth = 22.dp

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Background Arc
                        drawArc(
                            color = Color.DarkGray.copy(alpha = 0.3f),
                            startAngle = 140f,
                            sweepAngle = 260f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                        )

                        // Foreground Battery Gradient Arc
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    if (vehicle.batteryPercent < 20) AlertRed else EnergyGreen,
                                    ElectricBlue,
                                    EnergyGreen
                                )
                            ),
                            startAngle = 140f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // Center HUD Stats
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (vehicle.isCharging) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = "Charging",
                                    tint = EnergyGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "CHARGING (30 kW)",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = EnergyGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        } else if (vehicle.isRiding) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = "Riding",
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "${vehicle.currentSpeedKmh} km/h",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = ElectricBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Text(
                            text = "${vehicle.batteryPercent}%",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 48.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )

                        Text(
                            text = "ESTIMATED RANGE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 1.sp
                            )
                        )

                        Text(
                            text = "${vehicle.estimatedRangeKm} km",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = ElectricBlue
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Drive Mode Selectors (ECO / RIDE / SPORT)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val modes = listOf("ECO", "RIDE", "SPORT")
                    modes.forEach { mode ->
                        val isSelected = vehicle.currentDriveMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) ElectricBlue else Color.Transparent)
                                .clickable { onSetDriveMode(mode) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Simulation Controls Bar (Start Ride & Toggle Charging)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleCharging,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (vehicle.isCharging) AmberWarning else EnergyGreen
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = Color.Black
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (vehicle.isCharging) "Stop Charge" else "Simulate Charge",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onToggleRiding,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (vehicle.isRiding) AlertRed else ElectricBlue
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (vehicle.isRiding) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.Black
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (vehicle.isRiding) "End Ride" else "Start Ride",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onSimulateLowBattery,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AlertRed.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = AlertRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Simulate Low Battery (<20% Alert)",
                        color = AlertRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Quick Actions Grid (4 Cards)
        Text(
            text = "QUICK ACTIONS",
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                color = ElectricBlue,
                letterSpacing = 1.sp
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                title = "Station Locator",
                subtitle = "Find fast chargers",
                icon = Icons.Default.EvStation,
                tint = EnergyGreen,
                onClick = { onNavigateTab(NavigationTab.STATIONS) },
                modifier = Modifier.weight(1f)
            )

            QuickActionCard(
                title = "Diagnostics",
                subtitle = "SOH ${vehicle.sohPercent}% Health",
                icon = Icons.Default.Speed,
                tint = ElectricBlue,
                onClick = { onNavigateTab(NavigationTab.DIAGNOSTICS) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                title = "Emergency SOS",
                subtitle = "Accident alert system",
                icon = Icons.Default.Warning,
                tint = AlertRed,
                onClick = { onTriggerSos("Manual SOS Triggered from Dashboard") },
                modifier = Modifier.weight(1f)
            )

            QuickActionCard(
                title = "Roadside Assist",
                subtitle = "Tow & Mobile Charge",
                icon = Icons.Default.Build,
                tint = AmberWarning,
                onClick = { onNavigateTab(NavigationTab.ROADSIDE) },
                modifier = Modifier.weight(1f)
            )
        }

        // OpenWeather API Live Weather & EV Battery Impact Forecast
        LiveWeatherImpactCard(
            weatherImpact = weatherImpact,
            isLoading = isWeatherLoading,
            onFetchWeatherByCity = onFetchWeatherByCity,
            onSimulateTempScenario = onSimulateTempScenario,
            onPreconditionBattery = onPreconditionBattery,
            onShowMessage = onShowMessage
        )

        // Green Miles Leaderboard & CO2 Savings Rewards System
        GreenMilesCard(
            stats = greenMilesStats,
            leaderboard = greenLeaderboard,
            rewards = greenRewards,
            onClaimGreenBonus = onClaimGreenBonus,
            onRedeemReward = onRedeemReward,
            onShowMessage = onShowMessage
        )

        // Predicted Vehicle Maintenance Telemetry Dashboard Visualization
        PredictedMaintenanceCard(
            vehicle = vehicle,
            onScheduleService = { serviceName ->
                onShowMessage("Navigating to Roadside Service to schedule $serviceName...")
                onNavigateTab(NavigationTab.ROADSIDE)
            },
            onShowMessage = onShowMessage
        )

        // Trip History Log Feature (Scrollable List of Previous Routes & Charging Sessions)
        TripHistoryCard(
            tripLogs = tripLogs,
            onRecordNewTrip = onRecordNewTrip,
            onReNavigateRoute = { trip ->
                onShowMessage("Setting route guidance for ${trip.endLocation} (${trip.distanceKm} km)...")
                onNavigateTab(NavigationTab.STATIONS)
            },
            onShowMessage = onShowMessage
        )

        // Real-time Vehicle Telemetry Quick Metrics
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
                Text(
                    text = "LIVE VEHICLE TELEMETRY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    TelemetryMetricItem(
                        label = "Battery Temp",
                        value = "${vehicle.batteryTempC}°C",
                        icon = Icons.Default.Thermostat,
                        color = if (vehicle.batteryTempC > 40.0) AlertRed else EnergyGreen
                    )

                    TelemetryMetricItem(
                        label = "Pack Voltage",
                        value = "${vehicle.voltageV} V",
                        icon = Icons.Default.FlashOn,
                        color = ElectricBlue
                    )

                    TelemetryMetricItem(
                        label = "Tire Pressure",
                        value = "${vehicle.tpmsFrontBar}/${vehicle.tpmsRearBar} Bar",
                        icon = Icons.Default.DirectionsBike,
                        color = EnergyGreen
                    )

                    TelemetryMetricItem(
                        label = "Odometer",
                        value = "${vehicle.odometerKm} km",
                        icon = Icons.Default.Navigation,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }

    // Persistent Quick-Access Floating Emergency Button (Bottom-End overlay)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(end = 20.dp, bottom = 24.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        PersistentEmergencyFab(
            user = user,
            vehicle = vehicle,
            onCallEmergencyServices = onCallEmergencyServices,
            onSendSosToFamily = onSendSosToFamily,
            onTriggerFullSos = { reason -> onTriggerSos(reason) },
            onShowMessage = onShowMessage
        )
    }
}
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun TelemetryMetricItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

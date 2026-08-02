package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ElectricBike
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppMode
import com.example.model.UserAccount
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EnergyGreen

@Composable
fun HeaderTopBar(
    currentMode: AppMode,
    activeUser: UserAccount,
    batteryPercent: Int,
    isSosActive: Boolean,
    themeMode: AppThemeMode = AppThemeMode.NIGHT_DRIVING,
    onModeChange: (AppMode) -> Unit,
    onOpenAccountDialog: () -> Unit,
    onTriggerSos: () -> Unit,
    onCycleThemeMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Logo & App Name
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(ElectricBlue, EnergyGreen)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "SmartCharge Logo",
                            tint = Color.Black,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "SmartCharge",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                letterSpacing = 0.5.sp
                            )
                        )
                        Text(
                            text = "GUARDIAN EV PLATFORM",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = ElectricBlue,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                }

                // Battery Badge & Account Avatar
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Battery indicator pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            EnergyGreen.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Battery",
                                tint = EnergyGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$batteryPercent%",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = EnergyGreen
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // SOS Quick trigger button
                    IconButton(
                        onClick = onTriggerSos,
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                if (isSosActive) AlertRed else AlertRed.copy(alpha = 0.15f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Trigger Emergency SOS",
                            tint = if (isSosActive) Color.White else AlertRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Theme Switcher Button (Night Driving / Dark / Light / System)
                    IconButton(
                        onClick = onCycleThemeMode,
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                color = when (themeMode) {
                                    AppThemeMode.NIGHT_DRIVING -> ElectricBlue.copy(alpha = 0.25f)
                                    AppThemeMode.DARK -> ElectricBlue.copy(alpha = 0.15f)
                                    AppThemeMode.LIGHT -> Color(0xFFFFB300).copy(alpha = 0.2f)
                                    AppThemeMode.SYSTEM -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = CircleShape
                            )
                    ) {
                        val icon = when (themeMode) {
                            AppThemeMode.NIGHT_DRIVING -> Icons.Default.NightsStay
                            AppThemeMode.DARK -> Icons.Default.DarkMode
                            AppThemeMode.LIGHT -> Icons.Default.LightMode
                            AppThemeMode.SYSTEM -> Icons.Default.SettingsBrightness
                        }
                        val iconTint = when (themeMode) {
                            AppThemeMode.NIGHT_DRIVING -> ElectricBlue
                            AppThemeMode.DARK -> ElectricBlue
                            AppThemeMode.LIGHT -> Color(0xFFFF8F00)
                            AppThemeMode.SYSTEM -> MaterialTheme.colorScheme.onSurface
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = "Toggle Theme: ${themeMode.title}",
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Profile Account Avatar Button
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ElectricBlue.copy(alpha = 0.15f))
                            .clickable { onOpenAccountDialog() }
                            .padding(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "User Account",
                            tint = ElectricBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Mode Toggle Switch (Interactive EV App vs Presentation Deck)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(3.dp)
            ) {
                ModeToggleItem(
                    title = "Interactive EV App",
                    icon = Icons.Default.ElectricBike,
                    isSelected = currentMode == AppMode.INTERACTIVE_APP,
                    onClick = { onModeChange(AppMode.INTERACTIVE_APP) },
                    modifier = Modifier.weight(1f)
                )

                ModeToggleItem(
                    title = "Pitch Presentation",
                    icon = Icons.Default.Slideshow,
                    isSelected = currentMode == AppMode.PRESENTATION_DECK,
                    onClick = { onModeChange(AppMode.PRESENTATION_DECK) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ModeToggleItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) ElectricBlue else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                    color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

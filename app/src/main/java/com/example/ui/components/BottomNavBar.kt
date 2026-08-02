package com.example.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.EvStation
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.NavigationTab
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ElectricBlue

@Composable
fun BottomNavBar(
    currentTab: NavigationTab,
    isSosActive: Boolean,
    onTabSelected: (NavigationTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = currentTab == NavigationTab.DASHBOARD,
            onClick = { onTabSelected(NavigationTab.DASHBOARD) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Home Dashboard",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ElectricBlue,
                selectedTextColor = ElectricBlue,
                indicatorColor = ElectricBlue.copy(alpha = 0.15f)
            )
        )

        NavigationBarItem(
            selected = currentTab == NavigationTab.STATIONS,
            onClick = { onTabSelected(NavigationTab.STATIONS) },
            icon = {
                Icon(
                    imageVector = Icons.Default.EvStation,
                    contentDescription = "Charging Stations",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = { Text("Stations", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ElectricBlue,
                selectedTextColor = ElectricBlue,
                indicatorColor = ElectricBlue.copy(alpha = 0.15f)
            )
        )

        NavigationBarItem(
            selected = currentTab == NavigationTab.DIAGNOSTICS,
            onClick = { onTabSelected(NavigationTab.DIAGNOSTICS) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = "Battery Diagnostics",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = { Text("Health", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ElectricBlue,
                selectedTextColor = ElectricBlue,
                indicatorColor = ElectricBlue.copy(alpha = 0.15f)
            )
        )

        NavigationBarItem(
            selected = currentTab == NavigationTab.EMERGENCY_SOS,
            onClick = { onTabSelected(NavigationTab.EMERGENCY_SOS) },
            icon = {
                if (isSosActive) {
                    BadgedBox(badge = { Badge(containerColor = AlertRed) { Text("!") } }) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Emergency SOS",
                            tint = AlertRed,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Emergency SOS",
                        modifier = Modifier.size(22.dp)
                    )
                }
            },
            label = {
                Text(
                    "Safety SOS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSosActive) AlertRed else Color.Unspecified
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = if (isSosActive) AlertRed else ElectricBlue,
                selectedTextColor = if (isSosActive) AlertRed else ElectricBlue,
                indicatorColor = if (isSosActive) AlertRed.copy(alpha = 0.2f) else ElectricBlue.copy(alpha = 0.15f)
            )
        )

        NavigationBarItem(
            selected = currentTab == NavigationTab.ROADSIDE,
            onClick = { onTabSelected(NavigationTab.ROADSIDE) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = "Roadside Assistance",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = { Text("Roadside", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ElectricBlue,
                selectedTextColor = ElectricBlue,
                indicatorColor = ElectricBlue.copy(alpha = 0.15f)
            )
        )

        NavigationBarItem(
            selected = currentTab == NavigationTab.PROFILE,
            onClick = { onTabSelected(NavigationTab.PROFILE) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "User Profile",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ElectricBlue,
                selectedTextColor = ElectricBlue,
                indicatorColor = ElectricBlue.copy(alpha = 0.15f)
            )
        )
    }
}

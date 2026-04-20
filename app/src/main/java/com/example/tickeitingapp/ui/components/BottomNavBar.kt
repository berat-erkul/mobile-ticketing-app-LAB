package com.example.tickeitingapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tickeitingapp.ui.theme.*
import com.example.tickeitingapp.ui.viewmodel.BottomNavViewModel

data class BottomNavItem(
    val label: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val requiredRoles: List<String> = emptyList()
)

val allBottomNavItems = listOf(
    BottomNavItem(
        "Pano", "admin_dashboard",
        Icons.Filled.Dashboard, Icons.Filled.Dashboard,
        requiredRoles = listOf("Admin", "Manager", "Employee")
    ),
    BottomNavItem(
        "Projeler", "project_list",
        Icons.Filled.FolderOpen, Icons.Filled.FolderOpen,
        requiredRoles = listOf("Admin", "Manager", "Employee")
    ),
    BottomNavItem(
        "Görevler", "task_list",
        Icons.Filled.AssignmentTurnedIn, Icons.Filled.AssignmentTurnedIn,
        requiredRoles = listOf("Admin", "Manager", "Employee")
    ),
)

@Composable
fun BottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    viewModel: BottomNavViewModel = hiltViewModel()
) {
    val userRole by viewModel.userRole.collectAsState(initial = "Admin") // Defaulting to Admin for now to prevent flicker, or use actual role

    val visibleItems = allBottomNavItems.filter { item ->
        item.requiredRoles.isEmpty() || userRole in item.requiredRoles
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
        color = Background.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, SurfaceContainerHighest.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp, top = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            visibleItems.forEach { item ->
                val isSelected = currentRoute == item.route
                
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) Primary.copy(alpha = 0.1f) else Color.Transparent)
                        .clickable { onNavigate(item.route) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = item.selectedIcon,
                        contentDescription = item.label,
                        tint = if (isSelected) Primary else Color(0xFF94A3B8).copy(alpha = 0.6f),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = item.label.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isSelected) Primary else Color(0xFF94A3B8).copy(alpha = 0.6f),
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

package com.example.tickeitingapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tickeitingapp.data.remote.dto.ProjectDTO
import com.example.tickeitingapp.ui.components.BottomNavBar
import com.example.tickeitingapp.ui.theme.*
import com.example.tickeitingapp.ui.viewmodel.ProjectListViewModel
import com.example.tickeitingapp.util.UiState
import coil.compose.AsyncImage

private val full = 999.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectListScreen(
    onProjectClick: (String) -> Unit,
    onCreateProject: () -> Unit,
    onNavigate: (String) -> Unit,
    viewModel: ProjectListViewModel = hiltViewModel()
) {
    val projectsState by viewModel.projects.collectAsStateWithLifecycle()
    val userRole by viewModel.userRole.collectAsStateWithLifecycle()
    
    var selectedFilter by remember { mutableStateOf("Hepsi") }
    val filters = listOf("Hepsi", "Yeni", "Aktif", "Bitti")

    LaunchedEffect(Unit) {
        viewModel.loadProjects()
    }

    Scaffold(
        topBar = { ProjectTopAppBar() },
        bottomBar = {
            BottomNavBar(
                currentRoute = "project_list",
                onNavigate = onNavigate
            )
        },
        floatingActionButton = {
            if (userRole == "Admin" || userRole == "Manager") {
                FloatingActionButton(
                    onClick = onCreateProject,
                    containerColor = Color.Transparent,
                    elevation = FloatingActionButtonDefaults.elevation(0.dp),
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Primary, PrimaryContainer)))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Yeni Proje",
                        tint = OnPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        containerColor = Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
        ) {
            // Status Filters
            Spacer(modifier = Modifier.height(24.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filters) { filter ->
                    val isSelected = selectedFilter == filter
                    Surface(
                        onClick = { selectedFilter = filter },
                        shape = RoundedCornerShape(full),
                        color = if (isSelected) PrimaryContainer else SurfaceContainer,
                        border = if (isSelected) null else BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.15f))
                    ) {
                        Text(
                            text = if (filter == "Hepsi" && projectsState is UiState.Success) {
                                "Hepsi (${(projectsState as UiState.Success).data.size})"
                            } else filter,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isSelected) OnPrimaryContainer else OnSurfaceVariant
                        )
                    }
                }
            }

            when (val state = projectsState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Primary)
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = state.message, color = Error, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.loadProjects() }) { Text("Tekrar Dene") }
                        }
                    }
                }
                is UiState.Success -> {
                    val filteredList = when (selectedFilter) {
                        "Yeni" -> state.data.filter { it.projectStatus == "OPEN" }
                        "Aktif" -> state.data.filter { it.projectStatus == "IN_PROGRESS" }
                        "Bitti" -> state.data.filter { it.projectStatus == "COMPLETED" }
                        else -> state.data
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                        contentPadding = PaddingValues(bottom = 100.dp)
                    ) {
                        if (filteredList.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                                    Text(text = "Proje bulunamadı", color = OnSurfaceVariant)
                                }
                            }
                        }
                        
                        items(filteredList) { project ->
                            ModernProjectCard(
                                project = project,
                                onClick = { onProjectClick(project.projectCode ?: "") }
                            )
                        }
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun ProjectTopAppBar() {
    Surface(
        color = Background,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(SurfaceContainer)
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.GridView,
                    contentDescription = null,
                    tint = PrimaryGlow,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "TaskFlow",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = PrimaryGlow,
                    letterSpacing = (-1).sp
                )
            }
            IconButton(onClick = { /* Notifications */ }) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = null,
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun ModernProjectCard(project: ProjectDTO, onClick: () -> Unit) {
    val totalTasks = (project.completeTaskCount ?: 0) + (project.incompleteTaskCount ?: 0)
    val progress = if (totalTasks > 0) (project.completeTaskCount ?: 0).toFloat() / totalTasks.toFloat() else 0f
    val progressPercent = (progress * 100).toInt()
    
    val statusText = when (project.projectStatus) {
        "IN_PROGRESS" -> "Aktif"
        "COMPLETED" -> "Tamamlandı"
        "OPEN" -> "Yeni"
        else -> project.projectStatus ?: "Bilinmiyor"
    }
    
    val statusColor = when (project.projectStatus) {
        "IN_PROGRESS" -> Secondary
        "COMPLETED" -> Tertiary
        "OPEN" -> Primary
        else -> OnSurfaceVariant
    }
    
    val accentColor = if (project.projectStatus == "COMPLETED") Tertiary else Primary

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainer,
        border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.1f))
    ) {
        Column {
            // Project Cover Image - Always show the area with a placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(SurfaceContainerHighest) // Placeholder background
            ) {
                if (project.imageUrl != null) {
                    coil.compose.AsyncImage(
                        model = coil.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                            .data(project.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                    // Gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, SurfaceContainer.copy(alpha = 0.5f))
                                )
                            )
                    )
                } else {
                    // Fallback icon if URL is still null for some reason
                    Icon(
                        imageVector = Icons.Filled.Image,
                        contentDescription = null,
                        tint = OnSurfaceVariant.copy(alpha = 0.2f),
                        modifier = Modifier.size(48.dp).align(Alignment.Center)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(20.dp)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = project.projectCode ?: "TF-2024-XXX",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = accentColor,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = project.projectName ?: "İsimsiz Proje",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Surface(
                    shape = RoundedCornerShape(full),
                    color = statusColor.copy(alpha = 0.2f),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = statusText.uppercase(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Progress Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "İlerleme", fontSize = 11.sp, color = OnSurfaceVariant)
                    Text(text = "%$progressPercent", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OnSurfaceVariant)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(full))
                        .background(SurfaceContainerLowest)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(full))
                            .background(
                                if (project.projectStatus == "COMPLETED") 
                                    Brush.horizontalGradient(listOf(Tertiary, Tertiary))
                                else 
                                    Brush.horizontalGradient(listOf(Primary, PrimaryContainer))
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = OutlineVariant.copy(alpha = 0.05f))
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Manager/Team
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerHighest),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = project.assignedManager?.take(1)?.uppercase() ?: "?",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Primary
                        )
                    }
                    if (project.assignedManager != null) {
                        Text(
                            text = project.assignedManager ?: "",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = OnSurfaceVariant
                        )
                    }
                }
                
                // Info
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (project.projectStatus == "COMPLETED") Icons.Filled.Schedule else Icons.Filled.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = OnSurfaceVariant
                    )
                    Text(
                        text = if (project.projectStatus == "COMPLETED") "Tamamlandı" else "Devam Ediyor",
                        fontSize = 11.sp,
                        color = OnSurfaceVariant
                    )
                }
            }
        }
    }
    }
}

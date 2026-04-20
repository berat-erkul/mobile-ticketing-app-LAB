package com.example.tickeitingapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tickeitingapp.data.remote.dto.TaskDTO
import com.example.tickeitingapp.ui.components.BottomNavBar
import com.example.tickeitingapp.ui.theme.*
import com.example.tickeitingapp.ui.viewmodel.MainViewModel
import com.example.tickeitingapp.ui.viewmodel.TaskListViewModel
import com.example.tickeitingapp.util.UiState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    onTaskClick: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit = {},
    viewModel: TaskListViewModel = hiltViewModel(),
    mainViewModel: MainViewModel = hiltViewModel()
) {
    val tasksState by viewModel.tasks.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val userRole by viewModel.userRole.collectAsStateWithLifecycle()
    val filters = listOf("Tümü", "Devam Ediyor", "Açık", "Tamamlandı")
    var showMenu by remember { mutableStateOf(false) }

    var selectedTask by remember { mutableStateOf<TaskDTO?>(null) }
    var showTaskSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    Scaffold(
        containerColor = Background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Görevlerim",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Primary
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.loadTasks() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Yenile", tint = Primary)
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Menü", tint = Outline)
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(SurfaceContainer)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Çıkış Yap", color = Error) },
                                onClick = {
                                    showMenu = false
                                    mainViewModel.logout { onLogout() }
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.Logout, contentDescription = null, tint = Error)
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SurfaceContainer
                )
            )
        },
        bottomBar = {
            BottomNavBar(
                currentRoute = "task_list",
                onNavigate = onNavigate
            )
        }
    ) { padding ->
        when (val state = tasksState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Primary)
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.message,
                            color = Error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                        Button(onClick = { viewModel.loadTasks() }) {
                            Text("Tekrar Dene")
                        }
                    }
                }
            }
            is UiState.Success -> {
                val filteredTasks = viewModel.getFilteredTasks(state.data, selectedFilter)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    item {
                        // Segmented-style filters
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceContainer)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            filters.forEach { filter ->
                                val isSelected = selectedFilter == filter
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) PrimaryContainer else Color.Transparent)
                                        .clickable { viewModel.setFilter(filter) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = filter,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) OnPrimaryContainer else Outline,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    if (filteredTasks.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Görev bulunamadı",
                                    color = Outline,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    items(filteredTasks) { task ->
                        TaskListItem(
                            task = task,
                            onClick = {
                                selectedTask = task
                                showTaskSheet = true
                            },
                            onToggleStatus = { viewModel.toggleTaskStatus(task) },
                            userRole = userRole
                        )
                    }
                }
            }
            else -> {}
        }

        if (showTaskSheet && selectedTask != null) {
            ModalBottomSheet(
                onDismissRequest = { showTaskSheet = false },
                sheetState = sheetState,
                containerColor = SurfaceContainer,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                TaskDetailBottomSheetContent(
                    task = selectedTask!!,
                    onDismiss = { showTaskSheet = false },
                    onClickAction = { status -> viewModel.employeeUpdateStatus(selectedTask!!.taskCode!!, status) },
                    userRole = userRole
                )
            }
        }
    }
}

@Composable
private fun TaskListItem(
    task: TaskDTO,
    onClick: () -> Unit,
    onToggleStatus: () -> Unit,
    userRole: String?
) {
    val isCompleted = task.taskStatus == "COMPLETED"
    val accentColor = when (task.taskCode?.take(1)) {
        "A" -> Error
        "B" -> Primary
        else -> Outline
    }

    Surface(
        onClick = onClick,
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainerLow,
        border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(40.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(accentColor)
                    )
                    Column {
                        Text(
                            text = task.taskSubject ?: "Başlıksız",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCompleted) Outline else OnSurface,
                            textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "PROJE: ${task.projectCode ?: "-"}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = Primary.copy(alpha = 0.7f),
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = " • ",
                                fontSize = 9.sp,
                                color = Outline.copy(alpha = 0.5f)
                            )
                            Text(
                                text = task.taskDetail ?: "",
                                fontSize = 10.sp,
                                color = Outline,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                    }
                }
                
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (task.taskStatus) {
                        "OPEN" -> {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFFFF4141).copy(alpha = 0.1f),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text(
                                    text = "NEW",
                                    color = Color(0xFFFF4141),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = androidx.compose.ui.text.TextStyle(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                                )
                            }
                        }
                        "IN_PROGRESS" -> {
                            Icon(
                                imageVector = Icons.Filled.HourglassEmpty,
                                contentDescription = "Devam Ediyor",
                                tint = Tertiary,
                                modifier = Modifier.size(22.dp).padding(top = 4.dp)
                            )
                        }
                        "COMPLETED" -> {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Tamamlandı",
                                tint = Primary,
                                modifier = Modifier.size(22.dp).padding(top = 4.dp)
                            )
                        }
                        else -> {
                            if (userRole == "Admin" || userRole == "Manager") {
                                IconButton(
                                    onClick = onToggleStatus,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.RadioButtonUnchecked,
                                        contentDescription = "Durumu Değiştir",
                                        tint = Outline,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatars (simplified)
                Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                    repeat(2) {
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(2.dp, SurfaceContainerLow),
                            modifier = Modifier.size(24.dp),
                            color = SurfaceVariant
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "U", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = OnSurfaceVariant)
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (!isCompleted) {
                        Text(
                            text = formatTaskUpdatedDate(task.lastUpdateDateTime),
                            fontSize = 10.sp,
                            color = Primary,
                            fontWeight = FontWeight.Medium
                        )
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Primary
                        )
                    } else {
                        Text(
                            text = "Tamamlandı",
                            fontSize = 10.sp,
                            color = Outline,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskDetailBottomSheetContent(
    task: TaskDTO,
    onDismiss: () -> Unit,
    onClickAction: (String) -> Unit,
    userRole: String?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "GÖREV DETAYI",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = Primary,
                letterSpacing = 2.sp
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.Close, contentDescription = null, tint = Outline)
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = task.taskSubject ?: "Başlıksız",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = task.taskDetail ?: "Açıklama bulunmuyor.",
                    fontSize = 14.sp,
                    color = OnSurfaceVariant,
                    lineHeight = 22.sp
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoCard(
                label = "DURUM",
                value = when(task.taskStatus) {
                    "OPEN" -> "Açık"
                    "IN_PROGRESS" -> "Devam Ediyor"
                    "COMPLETED" -> "Tamamlandı"
                    else -> task.taskStatus ?: "-"
                },
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Info
            )
            InfoCard(
                label = "KOD",
                value = task.taskCode ?: "-",
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Code
            )
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Secondary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = Secondary)
                }
                Column {
                    Text("ATANAN KİŞİ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Outline)
                    Text(
                        text = task.assignedEmployee ?: "Atanmamış",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = OnSurface
                    )
                }
            }
        }
        
        if (userRole == "Employee" && task.taskStatus == "OPEN") {
            Button(
                onClick = { 
                    onClickAction("IN_PROGRESS")
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("GÖREVE BAŞLA", fontWeight = FontWeight.Bold)
            }
        } else if (userRole == "Employee" && task.taskStatus == "IN_PROGRESS") {
            Button(
                onClick = { 
                    onClickAction("COMPLETED")
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("GÖREVİ SONLANDIR", fontWeight = FontWeight.Bold)
            }
        } else {
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Text("KAPAT", fontWeight = FontWeight.Bold, color = OnPrimary)
            }
        }
    }
}

@Composable
private fun InfoCard(label: String, value: String, modifier: Modifier = Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainerLow,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(12.dp), tint = Outline)
                Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Outline)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = OnSurface)
        }
    }
}

private fun formatTaskUpdatedDate(dateStr: String?): String {
    if (dateStr == null) return "Bugün, 09:00"
    
    return try {
        val backendFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val date = backendFormat.parse(dateStr) ?: return dateStr
        
        val now = Calendar.getInstance()
        val updateTime = Calendar.getInstance().apply { time = date }
        
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dayFormat = SimpleDateFormat("EEE", Locale.forLanguageTag("tr"))
        
        val isToday = now.get(Calendar.YEAR) == updateTime.get(Calendar.YEAR) &&
                      now.get(Calendar.DAY_OF_YEAR) == updateTime.get(Calendar.DAY_OF_YEAR)
                      
        val isYesterday = now.get(Calendar.YEAR) == updateTime.get(Calendar.YEAR) &&
                          now.get(Calendar.DAY_OF_YEAR) - 1 == updateTime.get(Calendar.DAY_OF_YEAR)

        when {
            isToday -> "Bugün, ${timeFormat.format(date)}"
            isYesterday -> "Dün, ${timeFormat.format(date)}"
            else -> "${dayFormat.format(date)}, ${timeFormat.format(date)}"
        }.replaceFirstChar { it.uppercase() }
    } catch (e: Exception) {
        dateStr
    }
}

fun mapStatus(apiStatus: String?): String = when (apiStatus) {
    "OPEN" -> "Açık"
    "IN_PROGRESS" -> "Devam Ediyor"
    "COMPLETED" -> "Tamamlandı"
    else -> apiStatus ?: "Bilinmiyor"
}

fun statusColor(apiStatus: String?): Color = when (apiStatus) {
    "IN_PROGRESS" -> StatusInProgress
    "OPEN" -> StatusOpen
    "COMPLETED" -> StatusCompleted
    else -> Color.Gray
}

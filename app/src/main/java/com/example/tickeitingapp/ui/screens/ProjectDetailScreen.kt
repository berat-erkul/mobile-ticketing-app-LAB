package com.example.tickeitingapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.*
import coil.compose.AsyncImage
import com.example.tickeitingapp.data.remote.dto.TaskDTO
import com.example.tickeitingapp.data.remote.dto.ProjectDTO
import com.example.tickeitingapp.ui.theme.*
import com.example.tickeitingapp.ui.viewmodel.ProjectDetailViewModel
import com.example.tickeitingapp.util.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
    onBack: () -> Unit,
    onAddTask: () -> Unit,
    viewModel: ProjectDetailViewModel = hiltViewModel()
) {
    val projectState by viewModel.project.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasks.collectAsStateWithLifecycle()
    val completeState by viewModel.completeState.collectAsStateWithLifecycle()
    val userRole by viewModel.userRole.collectAsStateWithLifecycle()
    
    var selectedTask by remember { mutableStateOf<TaskDTO?>(null) }
    var showTaskSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadProjectTasks()
                viewModel.loadProject()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val tabs = if (userRole == "Admin") listOf("Genel Bakış") else listOf("Genel Bakış", "Görevler", "Aktivite")
    var selectedTab by remember(userRole) { mutableStateOf(if (userRole == "Admin") "Genel Bakış" else "Görevler") }

    Scaffold(
        containerColor = Background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    val project = (projectState as? UiState.Success)?.data
                    Text(
                        text = project?.projectName ?: "Proje Detayı",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Geri", tint = OnSurface)
                    }
                },
                actions = {
                    IconButton(onClick = { /* More actions */ }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Daha Fazla", tint = Outline)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SurfaceContainer
                )
            )
        },
        floatingActionButton = {
            if (userRole == "Manager") {
                FloatingActionButton(
                    onClick = onAddTask,
                    containerColor = Primary,
                    contentColor = OnPrimary,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(bottom = 16.dp, end = 8.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Görev Ekle")
                }
            }
        }
    ) { padding ->
        when (val state = projectState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary)
                }
            }
            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(text = state.message, color = Error)
                }
            }
            is UiState.Success -> {
                val project = state.data
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Hero Image Section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(200.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceContainerHighest) // Placeholder
                    ) {
                        if (project.imageUrl != null) {
                            AsyncImage(
                                model = coil.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                                    .data(project.imageUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = project.projectName,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            // Gradient Overlay
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Background.copy(alpha = 0.6f))
                                        )
                                    )
                            )
                        }
                        // Status Chip
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = TertiaryContainer.copy(alpha = 0.9f),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Tertiary)
                                )
                                Text(
                                    text = projectMapStatus(project.projectStatus).uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnTertiaryContainer,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        // Edit Image Button (Admin & Manager)
                        if (userRole == "Admin" || userRole == "Manager") {
                            var showImageMenu by remember { mutableStateOf(false) }
                            var showImageDialog by remember { mutableStateOf(false) }

                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                            ) {
                                IconButton(
                                    onClick = { showImageMenu = true },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(SurfaceContainer.copy(alpha = 0.8f), CircleShape)
                                ) {
                                    Icon(Icons.Filled.MoreVert, contentDescription = null, tint = OnSurface, modifier = Modifier.size(16.dp))
                                }

                                DropdownMenu(
                                    expanded = showImageMenu,
                                    onDismissRequest = { showImageMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Proje Fotoğrafını Değiştir", fontSize = 12.sp) },
                                        onClick = {
                                            showImageMenu = false
                                            showImageDialog = true
                                        },
                                        leadingIcon = { Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    )
                                }
                            }

                            if (showImageDialog) {
                                val generatedImage by viewModel.generatedImage.collectAsStateWithLifecycle()
                                ProjectImageUpdateDialog(
                                    currentUrl = project.imageUrl,
                                    generatedUrlState = generatedImage,
                                    onGenerate = { prompt -> viewModel.generateImage(prompt) },
                                    onSave = { url -> 
                                        viewModel.saveNewProjectImage(url)
                                        showImageDialog = false
                                    },
                                    onDismiss = { 
                                        viewModel.resetGeneratedImage()
                                        showImageDialog = false 
                                    }
                                )
                            }
                        }
                    }

                    // Project Title & Info
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = (project.projectName ?: "İsimsiz") + " Projesi",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = OnSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "ID: ${project.projectCode}",
                                fontSize = 10.sp,
                                color = Outline,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.5.sp,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = project.projectDetail ?: "Açıklama bulunmuyor.",
                            fontSize = 14.sp,
                            color = OnSurfaceVariant,
                            lineHeight = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Segmented Tabs
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceContainer)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        tabs.forEach { tab ->
                            val isSelected = selectedTab == tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) PrimaryContainer else Color.Transparent)
                                    .clickable { selectedTab = tab }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) OnPrimaryContainer else Outline
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Content based on tab
                    when (selectedTab) {
                        "Görevler" -> {
                            ProjectTasksSection(
                                tasksState = tasksState,
                                onTaskClick = { task ->
                                    selectedTask = task
                                    showTaskSheet = true
                                },
                                onToggleStatus = { task -> viewModel.toggleTaskStatus(task) }
                            )
                        }
                        "Genel Bakış" -> {
                            ProjectOverviewSection(project, tasksState)
                        }
                        "Aktivite" -> {
                            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                Text("Aktivite geçmişi yakında...", color = Outline, fontSize = 14.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(100.dp)) // Padding for FAB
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
private fun ProjectTasksSection(
    tasksState: UiState<List<TaskDTO>>,
    onTaskClick: (TaskDTO) -> Unit,
    onToggleStatus: (TaskDTO) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val count = (tasksState as? UiState.Success)?.data?.size ?: 0
            Text(
                text = "AKTİF GÖREVLER ($count)",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Outline,
                letterSpacing = 2.sp
            )
            Icon(Icons.Filled.FilterList, contentDescription = null, tint = Outline, modifier = Modifier.size(18.dp))
        }

        when (tasksState) {
            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            is UiState.Success -> {
                tasksState.data.forEach { task ->
                    TaskListItem(
                        task = task,
                        onClick = { onTaskClick(task) },
                        onToggleStatus = { onToggleStatus(task) }
                    )
                }
            }
            is UiState.Error -> Text("Görevler yüklenemedi", color = Error)
            else -> {}
        }
    }
}

@Composable
private fun TaskListItem(
    task: TaskDTO,
    onClick: () -> Unit,
    onToggleStatus: () -> Unit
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
            .padding(vertical = 4.dp)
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
                            .height(32.dp)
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
                        Text(
                            text = task.taskDetail ?: "",
                            fontSize = 10.sp,
                            color = Outline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = androidx.compose.ui.text.TextStyle(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                                )
                            }
                        }
                        "IN_PROGRESS" -> {
                            Icon(
                                imageVector = Icons.Filled.HourglassEmpty,
                                contentDescription = "Devam Ediyor",
                                tint = Tertiary,
                                modifier = Modifier.size(24.dp).padding(top = 4.dp)
                            )
                        }
                        "COMPLETED" -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text(
                                    text = "Bitti",
                                    fontSize = 12.sp,
                                    color = Primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Tamamlandı",
                                    tint = Primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        else -> {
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
                                Text(text = "U", fontSize = 10.sp, fontWeight = FontWeight.Bold)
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
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("KAPAT", fontWeight = FontWeight.Bold)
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

@Composable
private fun ProjectOverviewSection(project: ProjectDTO, tasksState: UiState<List<TaskDTO>>) {
    val tasks = (tasksState as? UiState.Success)?.data ?: emptyList()
    val newCount = tasks.count { it.taskStatus == "OPEN" }
    val completedCount = tasks.count { it.taskStatus == "COMPLETED" }
    val inProgressCount = tasks.count { it.taskStatus == "IN_PROGRESS" }
    val totalCount = tasks.size

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        // Project Detail (Description)
        if (!project.projectDetail.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("PROJE AÇIKLAMASI", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Outline, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = project.projectDetail,
                        fontSize = 14.sp,
                        color = OnSurface,
                        lineHeight = 20.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Manager Info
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
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(Secondary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = Secondary, modifier = Modifier.size(18.dp))
                }
                Column {
                    Text("SORUMLU YÖNETİCİ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Outline)
                    Text(
                        text = project.assignedManager ?: "Atanmamış",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = OnSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Timeline Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("ZAMAN ÇİZELGESİ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Outline, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Başlangıç", fontSize = 10.sp, color = Outline)
                        Text(project.startDate ?: "—", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = OnSurface)
                    }
                    Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = Primary, modifier = Modifier.size(16.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Bitiş", fontSize = 10.sp, color = Outline)
                        Text(project.endDate ?: "—", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = OnSurface)
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(label = "YENİ", count = newCount, color = Error)
                StatItem(label = "DEVAM EDEN", count = inProgressCount, color = StatusInProgress)
                StatItem(label = "TAMAMLANAN", count = completedCount, color = Tertiary)
                StatItem(label = "TOPLAM", count = totalCount, color = OnSurface)
            }
        }
    }
}


private fun formatTaskUpdatedDate(dateStr: String?): String {
    if (dateStr == null) return "Bugün, 09:00"
    
    return try {
        // Handle ISO format from backend: 2024-03-27T10:30:00 or similar
        val backendFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val date = backendFormat.parse(dateStr) ?: return dateStr
        
        val now = Calendar.getInstance()
        val updateTime = Calendar.getInstance().apply { time = date }
        
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dayFormat = SimpleDateFormat("EEE", Locale("tr")) // Short day name in Turkish
        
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

@Composable
private fun StatItem(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = count.toString(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = label, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Outline, letterSpacing = 0.5.sp)
    }
}

private fun projectMapStatus(status: String?): String {
    return when (status?.uppercase()) {
        "OPEN" -> "Açık"
        "IN_PROGRESS" -> "Devam Ediyor"
        "COMPLETED" -> "Tamamlandı"
        else -> status ?: "Bilinmiyor"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectImageUpdateDialog(
    currentUrl: String?,
    generatedUrlState: UiState<String>,
    onGenerate: (String) -> Unit,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.95f),
        content = {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SurfaceContainer,
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Proje Fotoğrafını Güncelle", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Primary)
                    
                    // Preview Area
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceContainerHighest),
                        contentAlignment = Alignment.Center
                    ) {
                        when (generatedUrlState) {
                            is UiState.Loading -> CircularProgressIndicator(color = Primary)
                            is UiState.Success -> {
                                AsyncImage(
                                    model = generatedUrlState.data,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            is UiState.Error -> Text(generatedUrlState.message, color = Error, fontSize = 12.sp, textAlign = TextAlign.Center)
                            else -> {
                                if (currentUrl != null) {
                                    AsyncImage(
                                        model = currentUrl,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        alpha = 0.5f
                                    )
                                }
                                Text("Arama terimi girin ve üretin", color = Outline, fontSize = 12.sp)
                            }
                        }
                    }
                    
                    com.example.tickeitingapp.ui.components.TaskFlowTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        label = "Görsel İçeriği (Örn: Modern Office)",
                        placeholder = "Ne tür bir görsel istiyorsunuz?"
                    )
                    
                    Button(
                        onClick = { onGenerate(prompt) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = prompt.isNotBlank() && generatedUrlState !is UiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = Secondary)
                    ) {
                        Text("YENİ GÖRSEL ÜRET")
                    }
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                            Text("İptal")
                        }
                        Button(
                            onClick = { 
                                if (generatedUrlState is UiState.Success) {
                                    onSave(generatedUrlState.data)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = generatedUrlState is UiState.Success
                        ) {
                            Text("Kaydet")
                        }
                    }
                }
            }
        }
    )
}

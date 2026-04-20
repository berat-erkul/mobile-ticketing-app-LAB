package com.example.tickeitingapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tickeitingapp.data.remote.dto.UserDTO
import com.example.tickeitingapp.ui.components.BottomNavBar
import com.example.tickeitingapp.ui.theme.*
import com.example.tickeitingapp.ui.viewmodel.UserListViewModel
import com.example.tickeitingapp.util.UiState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.MoreVert

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersListScreen(
    onCreateUser: () -> Unit,
    onUserClick: (String) -> Unit,
    onNavigate: (String) -> Unit,
    viewModel: UserListViewModel = hiltViewModel()
) {
    val usersState by viewModel.users.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Tümü") }
    val filters = listOf("Tümü", "Admin", "Yöneticiler", "Çalışanlar")

    Scaffold(
        containerColor = Background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Kullanıcı Yönetimi",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = OnSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { /* Search toggle or similar */ }) {
                        Icon(Icons.Filled.Search, contentDescription = "Ara", tint = Primary)
                    }
                },
                actions = {
                    IconButton(onClick = { /* More menu */ }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Menü", tint = Color(0xFF94A3B8))
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SurfaceContainer
                )
            )
        },
        floatingActionButton = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Primary, PrimaryContainer)
                        )
                    )
                    .clickable { onCreateUser() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Ekle", tint = OnPrimaryContainer)
            }
        },
        bottomBar = {
            BottomNavBar(
                currentRoute = "users_list",
                onNavigate = onNavigate
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                placeholder = { Text("Kullanıcı ara...", color = Outline, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp), tint = Outline) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = SurfaceContainerLow,
                    focusedContainerColor = SurfaceContainerLow,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = Primary.copy(alpha = 0.2f),
                    cursorColor = Primary
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Filter Chips
            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filters) { filter ->
                    val isSelected = selectedFilter == filter
                    Surface(
                        onClick = { selectedFilter = filter },
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSelected) PrimaryContainer else SurfaceContainer,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(
                                text = if (filter == "Tümü" && usersState is UiState.Success) 
                                    "$filter (${(usersState as UiState.Success).data.size})" else filter,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                                color = if (isSelected) OnPrimaryContainer else OnSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Users List
            when (val state = usersState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Primary)
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = state.message, color = Error, textAlign = TextAlign.Center)
                    }
                }
                is UiState.Success -> {
                    val filteredUsers = state.data.filter { user ->
                        val matchesSearch = user.firstName?.contains(searchQuery, ignoreCase = true) == true ||
                                          user.lastName?.contains(searchQuery, ignoreCase = true) == true ||
                                          user.userName?.contains(searchQuery, ignoreCase = true) == true
                        val matchesFilter = when (selectedFilter) {
                            "Admin" -> user.role?.trim()?.equals("Admin", ignoreCase = true) == true
                            "Yöneticiler" -> user.role?.trim()?.equals("Manager", ignoreCase = true) == true
                            "Çalışanlar" -> user.role?.trim()?.equals("Employee", ignoreCase = true) == true
                            else -> true
                        }
                        matchesSearch && matchesFilter
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredUsers) { user ->
                            UserCardItem(user = user, onClick = { onUserClick(user.userName ?: "") })
                        }
                        item { Spacer(modifier = Modifier.height(100.dp)) }
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
private fun UserCardItem(user: UserDTO, onClick: () -> Unit) {
    val fullName = "${user.firstName ?: ""} ${user.lastName ?: ""}".trim()
    val initials = fullName.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { user.userName?.take(2)?.uppercase() ?: "?" }
    
    val roleColor = when {
        user.role?.equals("Admin", ignoreCase = true) == true -> SecondaryContainer
        else -> SurfaceContainerHighest
    }
    
    val roleTextColor = when {
        user.role?.equals("Admin", ignoreCase = true) == true -> OnSecondaryContainer
        else -> OnSurfaceVariant
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainer
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Avatar with Status Dot
            Box {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SurfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = OnSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
                if (user.enabled == true) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainer)
                            .align(Alignment.BottomEnd)
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Tertiary)
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = fullName.ifBlank { user.userName ?: "" },
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = OnSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = roleColor,
                        modifier = Modifier.height(18.dp)
                    ) {
                        Text(
                            text = (user.role ?: "USER").uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = roleTextColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "ID: TF-${(user.userName?.hashCode() ?: 0).toString().takeLast(4)}",
                    fontSize = 11.sp,
                    color = Outline,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
                Text(
                    text = user.userName ?: "",
                    fontSize = 13.sp,
                    color = OnSurfaceVariant,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.MoreVert, contentDescription = null, tint = Outline, modifier = Modifier.size(20.dp))
                Text(
                    text = if (user.enabled == true) "Şimdi Aktif" else "Devre Dışı",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (user.enabled == true) Tertiary else Outline,
                    letterSpacing = (-0.5).sp
                )
            }
        }
    }
}

package com.example.tickeitingapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.tickeitingapp.data.remote.dto.UserDTO
import com.example.tickeitingapp.ui.theme.*
import com.example.tickeitingapp.ui.viewmodel.UserDetailViewModel
import com.example.tickeitingapp.util.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailScreen(
    onBack: () -> Unit,
    viewModel: UserDetailViewModel = hiltViewModel()
) {
    val userState by viewModel.userState.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(updateState) {
        when (updateState) {
            is UiState.Success -> {
                snackbarHostState.showSnackbar("Profil başarıyla güncellendi")
                viewModel.resetUpdateState()
            }
            is UiState.Error -> {
                snackbarHostState.showSnackbar((updateState as UiState.Error).message)
                viewModel.resetUpdateState()
            }
            else -> {}
        }
    }

    Scaffold(
        containerColor = Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Kullanıcı Profili",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Geri", tint = OnSurface)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SurfaceContainer
                )
            )
        }
    ) { padding ->
        when (val state = userState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary)
                }
            }
            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = state.message, color = Error, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadUser() }) {
                            Text("Tekrar Dene")
                        }
                    }
                }
            }
            is UiState.Success -> {
                val user = state.data
                UserDetailContent(
                    user = user,
                    onUpdate = { viewModel.updateUser(it) },
                    modifier = Modifier.padding(padding)
                )
            }
            else -> {}
        }
    }
}

@Composable
private fun UserDetailContent(
    user: UserDTO,
    onUpdate: (UserDTO) -> Unit,
    modifier: Modifier = Modifier
) {
    val fullName = "${user.firstName ?: ""} ${user.lastName ?: ""}".trim()
    val initials = fullName.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { user.userName?.take(2)?.uppercase() ?: "?" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Profile Header
        Spacer(modifier = Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(Primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Primary.copy(alpha = 0.6f)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = fullName.ifBlank { user.userName ?: "İsimsiz Kullanıcı" },
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = OnSurface
        )
        
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = PrimaryContainer,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(
                text = user.role ?: "Rol Belirtilmemiş",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = OnPrimaryContainer
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Info Sections
        InfoSection(title = "HESAP BİLGİLERİ") {
            InfoRow(label = "Kullanıcı Adı", value = "@${user.userName}", icon = Icons.Default.AlternateEmail)
            InfoRow(label = "Hesap Durumu", value = if (user.enabled == true) "Aktif" else "Devre Dışı", icon = Icons.Default.VerifiedUser, valueColor = if (user.enabled == true) Tertiary else Error)
        }

        Spacer(modifier = Modifier.height(16.dp))

        InfoSection(title = "İLETİŞİM VE KİŞİSEL") {
            InfoRow(label = "Telefon", value = user.phone ?: "Belirtilmemiş", icon = Icons.Default.Phone)
            InfoRow(label = "Cinsiyet", value = user.gender?.let { if (it == "M") "Erkek" else "Kadın" } ?: "Belirtilmemiş", icon = Icons.Default.Person)
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        var showEditDialog by remember { mutableStateOf(false) }

        OutlinedButton(
            onClick = { showEditDialog = true },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Primary)
        ) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("PROFİLİ DÜZENLE", fontWeight = FontWeight.Bold)
        }

        if (showEditDialog) {
            UserEditDialog(
                user = user,
                onDismiss = { showEditDialog = false },
                onConfirm = { updatedUser ->
                    onUpdate(updatedUser)
                    showEditDialog = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserEditDialog(
    user: UserDTO,
    onDismiss: () -> Unit,
    onConfirm: (UserDTO) -> Unit
) {
    var firstName by remember { mutableStateOf(user.firstName ?: "") }
    var lastName by remember { mutableStateOf(user.lastName ?: "") }
    var phone by remember { mutableStateOf(user.phone ?: "") }
    var role by remember { 
        val currentRole = when {
            user.role?.equals("Admin", ignoreCase = true) == true -> "Admin"
            user.role?.equals("Manager", ignoreCase = true) == true -> "Manager"
            user.role?.equals("Employee", ignoreCase = true) == true -> "Employee"
            else -> user.role ?: "Employee"
        }
        mutableStateOf(currentRole)
    }
    var gender by remember { mutableStateOf(user.gender ?: "MALE") }
    var enabled by remember { mutableStateOf(user.enabled ?: true) }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .padding(vertical = 24.dp),
        content = {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SurfaceContainer,
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Profili Düzenle",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Primary
                    )

                    if (errorMessage != null) {
                        Surface(
                            color = Error.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage!!,
                                color = Error,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    
                    com.example.tickeitingapp.ui.components.TaskFlowTextField(
                        value = firstName,
                        onValueChange = { 
                            firstName = it
                            errorMessage = null 
                        },
                        label = "Ad",
                        placeholder = "Ad giriniz"
                    )
                    
                    com.example.tickeitingapp.ui.components.TaskFlowTextField(
                        value = lastName,
                        onValueChange = { 
                            lastName = it
                            errorMessage = null
                        },
                        label = "Soyad",
                        placeholder = "Soyad giriniz"
                    )

                    com.example.tickeitingapp.ui.components.TaskFlowTextField(
                        value = phone,
                        onValueChange = { 
                            if (it.all { char -> char.isDigit() } && it.length <= 10) {
                                phone = it
                                errorMessage = null
                            }
                        },
                        label = "Telefon (10 Hane)",
                        placeholder = "5XX XXX XX XX",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )

                    com.example.tickeitingapp.ui.components.TaskFlowTextField(
                        value = password,
                        onValueChange = { 
                            password = it
                            errorMessage = null
                        },
                        label = "Yeni Şifre (Boş bırakılabilir)",
                        placeholder = "Şifre giriniz (Min 4 kr, 1 Büyük, 1 Küçük, 1 Sayı)",
                        visualTransformation = PasswordVisualTransformation()
                    )

                    // Role Selector
                    Column {
                        Text("Rol", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Admin", "Manager", "Employee").forEach { r ->
                                FilterChip(
                                    selected = role == r,
                                    onClick = { role = r },
                                    label = { Text(r) }
                                )
                            }
                        }
                    }

                    // Gender Selector
                    Column {
                        Text("Cinsiyet", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("MALE", "FEMALE").forEach { g ->
                                FilterChip(
                                    selected = gender == g,
                                    onClick = { gender = g },
                                    label = { Text(if (g == "MALE") "Erkek" else "Kadın") }
                                )
                            }
                        }
                    }

                    // Enabled Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Hesap Aktif", fontWeight = FontWeight.Bold)
                        Switch(checked = enabled, onCheckedChange = { enabled = it })
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("İptal")
                        }
                        Button(
                            onClick = {
                                // Validation
                                if (firstName.isBlank() || lastName.isBlank()) {
                                    errorMessage = "Ad ve Soyad zorunludur"
                                    return@Button
                                }
                                if (phone.isNotBlank() && phone.length != 10) {
                                    errorMessage = "Telefon numarası tam 10 hane olmalıdır"
                                    return@Button
                                }
                                if (password.isNotBlank() && !password.matches(Regex("(?=.*\\d)(?=.*[a-z])(?=.*[A-Z]).{4,}"))) {
                                    errorMessage = "Şifre min 4 karakter, 1 büyük, 1 küçük harf ve 1 rakam içermeli"
                                    return@Button
                                }

                                onConfirm(
                                    user.copy(
                                        firstName = firstName,
                                        lastName = lastName,
                                        phone = phone,
                                        role = role,
                                        gender = gender,
                                        enabled = enabled,
                                        password = if (password.isNotBlank()) password else user.password
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary)
                        ) {
                            Text("Kaydet")
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun InfoSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Outline,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceContainerLow,
            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.1f))
        ) {
            Column(modifier = Modifier.padding(4.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    icon: ImageVector,
    valueColor: Color = OnSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = Outline)
        }
        
        Column {
            Text(text = label, fontSize = 10.sp, color = Outline, fontWeight = FontWeight.Medium)
            Text(text = value, fontSize = 14.sp, color = valueColor, fontWeight = FontWeight.SemiBold)
        }
    }
}

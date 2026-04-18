package com.example.tickeitingapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tickeitingapp.ui.components.*
import com.example.tickeitingapp.ui.theme.*
import com.example.tickeitingapp.ui.viewmodel.LoginViewModel
import com.example.tickeitingapp.util.UiState

@Composable
fun LoginScreen(
    onLoginSuccess: (role: String) -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val loginState by viewModel.loginState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(loginState) {
        when (val state = loginState) {
            is UiState.Success -> {
                val role = state.data
                viewModel.resetState()
                onLoginSuccess(role)
            }
            is UiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Decorative Atmosphere Background
        Box(
            modifier = Modifier
                .size(384.dp)
                .offset(x = (-96).dp, y = (-96).dp)
                .blur(120.dp)
                .background(Primary.copy(alpha = 0.05f), shape = RoundedCornerShape(192.dp))
        )
        Box(
            modifier = Modifier
                .size(500.dp)
                .align(Alignment.CenterEnd)
                .offset(x = 192.dp, y = 0.dp)
                .blur(150.dp)
                .background(PrimaryContainer.copy(alpha = 0.05f), shape = RoundedCornerShape(250.dp))
        )

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { scaffoldPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(scaffoldPadding)
                    .padding(horizontal = 32.dp, vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo Section
                Spacer(modifier = Modifier.height(48.dp))
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceContainer)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.GridView,
                        contentDescription = "TaskFlow Logo",
                        tint = Primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "TaskFlow",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Primary,
                    letterSpacing = (-1).sp
                )
                
                // Header
                Spacer(modifier = Modifier.height(64.dp))
                Text(
                    text = "Tekrar Hoş Geldiniz",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface,
                    letterSpacing = (-0.5).sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Hesabınıza erişmek için bilgilerinizi girin.",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = OnSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Login Form
                Spacer(modifier = Modifier.height(40.dp))
                TaskFlowTextField(
                    value = username,
                    onValueChange = { username = it },
                    placeholder = "ad@sirket.com",
                    label = "E-posta",
                    systemLabel = "SİSTEM GİRİŞİ",
                    enabled = loginState !is UiState.Loading
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                TaskFlowTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "••••••••",
                    label = "Şifre",
                    trailingIcon = {
                        Text(
                            text = "Unuttunuz mu?",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Primary,
                            modifier = Modifier
                                .clickable { /* Handle forgot password */ }
                                .padding(end = 12.dp)
                        )
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    enabled = loginState !is UiState.Loading
                )

                Spacer(modifier = Modifier.height(32.dp))
                TaskFlowPrimaryButton(
                    text = "Giriş Yap",
                    onClick = { viewModel.login(username.trim(), password.trim()) },
                    isLoading = loginState is UiState.Loading
                )

                // Divider
                Spacer(modifier = Modifier.height(40.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    HorizontalDivider(
                        color = SurfaceContainerHighest,
                        thickness = 1.dp
                    )
                    Text(
                        text = "VEYA",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = OnSurfaceVariant,
                        modifier = Modifier
                            .background(Background)
                            .padding(horizontal = 16.dp),
                        letterSpacing = 2.sp
                    )
                }

                // Social/SSO Login
                Spacer(modifier = Modifier.height(40.dp))
                TaskFlowSecondaryButton(
                    text = "Şirket Hesabı ile Devam Et",
                    onClick = { /* Mock SSO */ },
                    icon = Icons.Filled.Business
                )

                Spacer(modifier = Modifier.weight(1f))
                
                // Footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Hesabınız yok mu? ",
                        color = OnSurfaceVariant,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Kaydolun",
                        color = Primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable { /* Navigate to Register */ }
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "VERİ GÜVENLİĞİ: AES-256 ŞİFRELEME AKTİF",
                    fontSize = 10.sp,
                    color = Outline.copy(alpha = 0.3f),
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

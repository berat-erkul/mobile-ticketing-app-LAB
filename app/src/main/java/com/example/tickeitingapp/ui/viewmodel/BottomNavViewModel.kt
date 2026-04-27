package com.example.tickeitingapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.tickeitingapp.data.local.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class BottomNavViewModel @Inject constructor(
    tokenManager: TokenManager
) : ViewModel() {
    val userRole: Flow<String?> = tokenManager.getUserRole()
}

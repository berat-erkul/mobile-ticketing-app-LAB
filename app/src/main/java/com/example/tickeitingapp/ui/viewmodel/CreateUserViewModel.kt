package com.example.tickeitingapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickeitingapp.data.remote.dto.UserDTO
import com.example.tickeitingapp.domain.repository.UserRepository
import com.example.tickeitingapp.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateUserViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _createState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val createState: StateFlow<UiState<Unit>> = _createState.asStateFlow()

    val availableRoles = listOf("Admin", "Manager", "Employee")

    fun createUser(
        firstName: String,
        lastName: String,
        userName: String,
        password: String,
        phone: String,
        role: String,
        gender: String
    ) {
        if (firstName.isBlank() || lastName.isBlank() || userName.isBlank() || password.isBlank()) {
            _createState.value = UiState.Error("Ad, soyad, e-posta ve şifre zorunludur")
            return
        }
        if (firstName.length < 3 || firstName.length > 16) {
            _createState.value = UiState.Error("Ad 3-16 karakter arasında olmalıdır")
            return
        }
        if (lastName.length < 3 || lastName.length > 16) {
            _createState.value = UiState.Error("Soyad 3-16 karakter arasında olmalıdır")
            return
        }
        if (!userName.contains("@") || !userName.contains(".")) {
            _createState.value = UiState.Error("Geçerli bir e-posta adresi girin")
            return
        }
        if (!password.matches(Regex("(?=.*\\d)(?=.*[a-z])(?=.*[A-Z]).{4,}"))) {
            _createState.value = UiState.Error("Şifre min 4 karakter, 1 büyük, 1 küçük harf ve 1 rakam içermeli")
            return
        }
        if (phone.length != 10) {
            _createState.value = UiState.Error("Telefon numarası 10 rakam olmalıdır")
            return
        }
        if (gender.isBlank()) {
            _createState.value = UiState.Error("Cinsiyet seçilmelidir")
            return
        }
        if (role.isBlank()) {
            _createState.value = UiState.Error("Rol seçilmelidir")
            return
        }

        viewModelScope.launch {
            _createState.value = UiState.Loading
            val user = UserDTO(
                firstName = firstName,
                lastName = lastName,
                userName = userName,
                password = password,
                phone = phone,
                role = role,
                gender = gender
            )
            userRepository.createUser(user)
                .onSuccess { _createState.value = UiState.Success(Unit) }
                .onFailure { _createState.value = UiState.Error(it.message ?: "Kullanıcı oluşturulamadı") }
        }
    }

    fun resetState() {
        _createState.value = UiState.Idle
    }
}

package com.undip.siapschedule.presentation.auth

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undip.siapschedule.data.local.TokenManager
import com.undip.siapschedule.data.model.LoginRequest
import com.undip.siapschedule.data.model.RegisterRequest
import com.undip.siapschedule.data.remote.ApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val userName: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    // Form fields
    private val _email = mutableStateOf("")
    val email: State<String> = _email

    private val _password = mutableStateOf("")
    val password: State<String> = _password

    private val _name = mutableStateOf("")
    val name: State<String> = _name

    private val _rememberMe = mutableStateOf(false)
    val rememberMe: State<Boolean> = _rememberMe

    init {
        checkAuthStatus()
    }

    fun onEmailChange(newEmail: String) {
        _email.value = newEmail
    }

    fun onPasswordChange(newPassword: String) {
        _password.value = newPassword
    }

    fun onNameChange(newName: String) {
        _name.value = newName
    }

    fun onRememberMeChange(newValue: Boolean) {
        _rememberMe.value = newValue
    }

    private fun checkAuthStatus() {
        viewModelScope.launch {
            tokenManager.getTokenFlow().collect { token ->
                _isAuthenticated.value = token?.isNotEmpty() == true
            }
        }
    }

    fun login() {
        if (_email.value.isBlank() || _password.value.isBlank()) {
            _uiState.value = AuthUiState(error = "Email dan password harus diisi")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                val response = apiService.login(
                    LoginRequest(
                        email = _email.value.trim(),
                        password = _password.value,
                        rememberMe = _rememberMe.value
                    )
                )

                if (response.isSuccessful && response.body()?.success == true) {
                    val authResponse = response.body()!!

                    // Save token
                    authResponse.token?.let { token ->
                        tokenManager.saveToken(token)
                    }

                    _uiState.value = AuthUiState(
                        isSuccess = true,
                        userName = authResponse.user?.name
                    )
                    _isAuthenticated.value = true

                    Timber.d("Login successful for user: ${authResponse.user?.name}")
                } else {
                    val errorMessage = response.body()?.error
                        ?: response.message()
                        ?: "Login gagal"

                    _uiState.value = AuthUiState(error = errorMessage)
                    Timber.e("Login failed: $errorMessage")
                }
            } catch (e: Exception) {
                val errorMessage = when {
                    e.message?.contains("Unable to resolve host") == true ->
                        "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
                    e.message?.contains("timeout") == true ->
                        "Koneksi timeout. Coba lagi."
                    else -> "Terjadi kesalahan: ${e.message}"
                }

                _uiState.value = AuthUiState(error = errorMessage)
                Timber.e(e, "Login error")
            }
        }
    }

    fun register() {
        if (_name.value.isBlank() || _email.value.isBlank() || _password.value.isBlank()) {
            _uiState.value = AuthUiState(error = "Semua field harus diisi")
            return
        }

        if (_password.value.length < 8) {
            _uiState.value = AuthUiState(error = "Password minimal 8 karakter")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                val response = apiService.register(
                    RegisterRequest(
                        name = _name.value.trim(),
                        email = _email.value.trim(),
                        password = _password.value
                    )
                )

                if (response.isSuccessful && response.body()?.success == true) {
                    val authResponse = response.body()!!

                    _uiState.value = AuthUiState(
                        isSuccess = true,
                        userName = _name.value
                    )

                    Timber.d("Registration successful: ${authResponse.message}")
                } else {
                    val errorMessage = response.body()?.error
                        ?: response.message()
                        ?: "Registrasi gagal"

                    _uiState.value = AuthUiState(error = errorMessage)
                    Timber.e("Registration failed: $errorMessage")
                }
            } catch (e: Exception) {
                val errorMessage = when {
                    e.message?.contains("Unable to resolve host") == true ->
                        "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
                    e.message?.contains("timeout") == true ->
                        "Koneksi timeout. Coba lagi."
                    else -> "Terjadi kesalahan: ${e.message}"
                }

                _uiState.value = AuthUiState(error = errorMessage)
                Timber.e(e, "Registration error")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                apiService.logout()
            } catch (e: Exception) {
                Timber.e(e, "Logout API call failed")
            } finally {
                tokenManager.clearToken()
                _isAuthenticated.value = false
                clearForm()
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(isSuccess = false)
    }

    private fun clearForm() {
        _email.value = ""
        _password.value = ""
        _name.value = ""
        _rememberMe.value = false
    }
}

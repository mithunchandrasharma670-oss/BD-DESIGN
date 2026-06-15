package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.SessionEntity
import com.example.data.database.UserEntity
import com.example.data.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthResultState {
    object Idle : AuthResultState
    object Loading : AuthResultState
    data class Success(val user: UserEntity) : AuthResultState
    data class Error(val message: String) : AuthResultState
}

sealed interface ForgotPasswordState {
    object Idle : ForgotPasswordState
    object CodeSent : ForgotPasswordState // Simulated OTP sent state
    object ResetSuccess : ForgotPasswordState
    data class Error(val message: String) : ForgotPasswordState
}

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    val activeSession: StateFlow<SessionEntity?> = authRepository.activeSessionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _registrationState = MutableStateFlow<AuthResultState>(AuthResultState.Idle)
    val registrationState: StateFlow<AuthResultState> = _registrationState.asStateFlow()

    private val _loginState = MutableStateFlow<AuthResultState>(AuthResultState.Idle)
    val loginState: StateFlow<AuthResultState> = _loginState.asStateFlow()

    private val _forgotPasswordState = MutableStateFlow<ForgotPasswordState>(ForgotPasswordState.Idle)
    val forgotPasswordState: StateFlow<ForgotPasswordState> = _forgotPasswordState.asStateFlow()

    private val _simulatedCode = MutableStateFlow<String>("")
    val simulatedCode: StateFlow<String> = _simulatedCode.asStateFlow()

    private val _resetStepEmail = MutableStateFlow<String>("")
    val resetStepEmail: StateFlow<String> = _resetStepEmail.asStateFlow()

    fun resetStates() {
        _registrationState.value = AuthResultState.Idle
        _loginState.value = AuthResultState.Idle
        _forgotPasswordState.value = ForgotPasswordState.Idle
        _simulatedCode.value = ""
        _resetStepEmail.value = ""
    }

    fun login(email: String, passwordRaw: String) {
        if (email.isBlank() || passwordRaw.isBlank()) {
            _loginState.value = AuthResultState.Error("Please fill in all fields.")
            return
        }
        viewModelScope.launch {
            _loginState.value = AuthResultState.Loading
            delay(800) // Realistic latency simulation
            val result = authRepository.loginWithEmail(email, passwordRaw)
            result.onSuccess { user ->
                _loginState.value = AuthResultState.Success(user)
            }.onFailure { error ->
                _loginState.value = AuthResultState.Error(error.message ?: "Authentication failed")
            }
        }
    }

    fun register(email: String, passwordRaw: String, fullName: String) {
        if (email.isBlank() || passwordRaw.isBlank() || fullName.isBlank()) {
            _registrationState.value = AuthResultState.Error("Please fill in all fields.")
            return
        }
        if (passwordRaw.length < 6) {
            _registrationState.value = AuthResultState.Error("Password must be at least 6 characters.")
            return
        }
        viewModelScope.launch {
            _registrationState.value = AuthResultState.Loading
            delay(1000) // Realistic latency simulation
            val result = authRepository.registerUser(email, passwordRaw, fullName)
            result.onSuccess { user ->
                _registrationState.value = AuthResultState.Success(user)
                // Automatically log them in after registration
                authRepository.loginWithEmail(email, passwordRaw)
            }.onFailure { error ->
                _registrationState.value = AuthResultState.Error(error.message ?: "Registration failed")
            }
        }
    }

    fun loginWithGoogle(email: String, name: String) {
        viewModelScope.launch {
            _loginState.value = AuthResultState.Loading
            delay(1200) // Google authentication delay
            val result = authRepository.loginWithGoogle(email, name)
            result.onSuccess { user ->
                _loginState.value = AuthResultState.Success(user)
            }.onFailure { error ->
                _loginState.value = AuthResultState.Error(error.message ?: "Google Sign-In failed")
            }
        }
    }

    fun requestPasswordReset(email: String) {
        if (email.isBlank()) {
            _forgotPasswordState.value = ForgotPasswordState.Error("Please enter your registered email.")
            return
        }
        viewModelScope.launch {
            _forgotPasswordState.value = ForgotPasswordState.Idle
            val profile = authRepository.getUserProfile(email)
            if (profile == null) {
                _forgotPasswordState.value = ForgotPasswordState.Error("No registered account found with this email.")
                return@launch
            }
            if (profile.isGoogleUser) {
                _forgotPasswordState.value = ForgotPasswordState.Error("This email is managed via Google Sign-In. Password reset is not permitted.")
                return@launch
            }

            _forgotPasswordState.value = ForgotPasswordState.Idle
            delay(600)
            _resetStepEmail.value = email
            val mCode = (100000..999999).random().toString()
            _simulatedCode.value = mCode
            _forgotPasswordState.value = ForgotPasswordState.CodeSent
        }
    }

    fun verifyCodeAndResetPassword(codeEntered: String, newPasswordRaw: String) {
        if (codeEntered != _simulatedCode.value) {
            _forgotPasswordState.value = ForgotPasswordState.Error("Invalid reset verification code.")
            return
        }
        if (newPasswordRaw.length < 6) {
            _forgotPasswordState.value = ForgotPasswordState.Error("Password must be at least 6 characters.")
            return
        }
        viewModelScope.launch {
            _forgotPasswordState.value = ForgotPasswordState.Idle
            delay(800)
            val result = authRepository.resetPassword(_resetStepEmail.value, newPasswordRaw)
            result.onSuccess {
                _forgotPasswordState.value = ForgotPasswordState.ResetSuccess
            }.onFailure { error ->
                _forgotPasswordState.value = ForgotPasswordState.Error(error.message ?: "Reset password failed")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            resetStates()
        }
    }

    class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AuthViewModel(authRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

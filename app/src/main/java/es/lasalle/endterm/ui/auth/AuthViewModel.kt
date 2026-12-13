package es.lasalle.endterm.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import es.lasalle.endterm.data.auth.AuthRepository
import es.lasalle.endterm.data.session.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginRequestState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository()
    private val sessionManager = SessionManager(application)

    private val _state = MutableStateFlow(LoginRequestState())
    val state: StateFlow<LoginRequestState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = LoginRequestState(isLoading = true)

            try {
                repository.login(email, password)
                sessionManager.saveSession(email.trim())
                _state.value = LoginRequestState(isSuccess = true)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.value = LoginRequestState(
                    errorMessage = error.message ?: "No se pudo iniciar sesión."
                )
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }
}
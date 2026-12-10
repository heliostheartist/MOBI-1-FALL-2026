package com.example.blow_nexus.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blow_nexus.core.logic.ValidationError
import com.example.blow_nexus.core.logic.Validators
import com.example.blow_nexus.core.network.ApiError
import com.example.blow_nexus.core.network.ApiResult
import com.example.blow_nexus.data.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class LoginState(
    val loading: Boolean = false,
    val emailError: ValidationError? = null,
    val passwordError: ValidationError? = null,
    val apiError: ApiError? = null,
)

sealed interface LoginEvent {
    /** @param admin true khi tài khoản là owner/exec: vào trang quản trị. */
    data class Success(val admin: Boolean) : LoginEvent
}

class LoginViewModel(private val auth: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()
    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun submit(email: String, password: String, requireAdmin: Boolean) {
        if (_state.value.loading) return
        val e = Validators.email(email)
        val p = Validators.loginPassword(password)
        if (e != null || p != null) {
            _state.value = LoginState(emailError = e, passwordError = p)
            return
        }
        _state.value = LoginState(loading = true)
        viewModelScope.launch {
            when (val r = auth.login(email, password, requireAdmin)) {
                is ApiResult.Success -> {
                    _state.value = LoginState()
                    _events.send(LoginEvent.Success(r.value.role == "owner" || r.value.role == "exec"))
                }
                is ApiResult.Failure -> _state.value = LoginState(apiError = r.error)
            }
        }
    }
}

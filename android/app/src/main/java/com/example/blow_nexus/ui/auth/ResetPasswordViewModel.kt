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

data class ResetState(
    val loading: Boolean = false,
    val emailError: ValidationError? = null,
    val codeError: ValidationError? = null,
    val passwordError: ValidationError? = null,
    val confirmError: ValidationError? = null,
    val apiError: ApiError? = null,
)

class ResetPasswordViewModel(private val auth: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(ResetState())
    val state: StateFlow<ResetState> = _state.asStateFlow()
    private val _done = Channel<Unit>(Channel.BUFFERED)
    val done = _done.receiveAsFlow()

    fun submit(email: String, code: String, password: String, confirm: String) {
        if (_state.value.loading) return
        val s = ResetState(
            emailError = Validators.email(email),
            codeError = Validators.resetCode(code),
            passwordError = Validators.newPassword(password),
            confirmError = Validators.confirmPassword(password, confirm),
        )
        if (s.emailError != null || s.codeError != null || s.passwordError != null || s.confirmError != null) {
            _state.value = s
            return
        }
        _state.value = ResetState(loading = true)
        viewModelScope.launch {
            when (val r = auth.resetPassword(email, code, password)) {
                is ApiResult.Success -> { _state.value = ResetState(); _done.send(Unit) }
                is ApiResult.Failure -> _state.value = ResetState(apiError = r.error)
            }
        }
    }
}

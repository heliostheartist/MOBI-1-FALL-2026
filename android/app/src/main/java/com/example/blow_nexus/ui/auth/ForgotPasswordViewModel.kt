package com.example.blow_nexus.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blow_nexus.core.logic.ValidationError
import com.example.blow_nexus.core.logic.Validators
import com.example.blow_nexus.core.network.ApiError
import com.example.blow_nexus.core.network.ApiResult
import com.example.blow_nexus.data.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ForgotState(
    val loading: Boolean = false,
    val sent: Boolean = false,
    /** Số giây còn lại trước khi được gửi lại mã (0 = được gửi). */
    val cooldown: Int = 0,
    val emailError: ValidationError? = null,
    val apiError: ApiError? = null,
)

class ForgotPasswordViewModel(private val auth: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(ForgotState())
    val state: StateFlow<ForgotState> = _state.asStateFlow()

    fun send(email: String) {
        val s = _state.value
        if (s.loading || s.cooldown > 0) return
        val err = Validators.email(email)
        if (err != null) {
            _state.value = s.copy(emailError = err, apiError = null)
            return
        }
        _state.value = s.copy(loading = true, emailError = null, apiError = null)
        viewModelScope.launch {
            when (val r = auth.forgotPassword(email)) {
                is ApiResult.Success -> {
                    _state.value = ForgotState(sent = true, cooldown = COOLDOWN)
                    startCountdown()
                }
                is ApiResult.Failure -> _state.value = _state.value.copy(loading = false, apiError = r.error)
            }
        }
    }

    private fun startCountdown() = viewModelScope.launch {
        while (_state.value.cooldown > 0) {
            delay(1_000)
            _state.value = _state.value.copy(cooldown = _state.value.cooldown - 1)
        }
    }

    companion object { const val COOLDOWN = 60 }
}

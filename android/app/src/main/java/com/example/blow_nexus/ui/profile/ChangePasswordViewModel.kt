package com.example.blow_nexus.ui.profile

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

data class ChangePasswordState(
    val loading: Boolean = false,
    val oldError: ValidationError? = null,
    val newError: ValidationError? = null,
    val confirmError: ValidationError? = null,
    val apiError: ApiError? = null,
)

class ChangePasswordViewModel(private val auth: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(ChangePasswordState())
    val state: StateFlow<ChangePasswordState> = _state.asStateFlow()
    private val _done = Channel<Unit>(Channel.BUFFERED)
    val done = _done.receiveAsFlow()

    fun submit(old: String, new: String, confirm: String) {
        if (_state.value.loading) return
        val s = ChangePasswordState(
            oldError = Validators.oldPassword(old),
            newError = Validators.newPassword(new, old),
            confirmError = Validators.confirmPassword(new, confirm),
        )
        if (s.oldError != null || s.newError != null || s.confirmError != null) {
            _state.value = s
            return
        }
        _state.value = ChangePasswordState(loading = true)
        viewModelScope.launch {
            when (val r = auth.changePassword(old, new)) {
                is ApiResult.Success -> { _state.value = ChangePasswordState(); _done.send(Unit) }
                is ApiResult.Failure -> _state.value = ChangePasswordState(apiError = r.error)
            }
        }
    }
}

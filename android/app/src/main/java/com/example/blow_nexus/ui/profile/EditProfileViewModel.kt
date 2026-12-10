package com.example.blow_nexus.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blow_nexus.core.logic.ValidationError
import com.example.blow_nexus.core.logic.Validators
import com.example.blow_nexus.core.network.ApiError
import com.example.blow_nexus.core.network.ApiResult
import com.example.blow_nexus.data.repository.ProfileRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class EditProfileState(
    val loading: Boolean = false,
    val phoneError: ValidationError? = null,
    val apiError: ApiError? = null,
)

class EditProfileViewModel(private val repo: ProfileRepository) : ViewModel() {
    private val _state = MutableStateFlow(EditProfileState())
    val state: StateFlow<EditProfileState> = _state.asStateFlow()
    private val _done = Channel<Unit>(Channel.BUFFERED)
    val done = _done.receiveAsFlow()

    fun submit(phoneRaw: String) {
        if (_state.value.loading) return
        val err = Validators.phone(phoneRaw)
        if (err != null) {
            _state.value = EditProfileState(phoneError = err)
            return
        }
        _state.value = EditProfileState(loading = true)
        viewModelScope.launch {
            when (val r = repo.updatePhone(Validators.normalizePhone(phoneRaw))) {
                is ApiResult.Success -> { _state.value = EditProfileState(); _done.send(Unit) }
                is ApiResult.Failure -> _state.value = EditProfileState(apiError = r.error)
            }
        }
    }
}

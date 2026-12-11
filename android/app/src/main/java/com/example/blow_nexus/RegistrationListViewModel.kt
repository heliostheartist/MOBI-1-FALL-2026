@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistrationListState(
    val loading: Boolean = true,
    val page: RegistrationPage? = null,
    val error: String? = null
)

class RegistrationListViewModel(private val eventId: Int) : ViewModel() {
    private val _state = MutableStateFlow(RegistrationListState())
    val state: StateFlow<RegistrationListState> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = EventRepository.registrations(eventId)) {
                is ApiResult.Success -> _state.update { RegistrationListState(false, r.data, null) }
                is ApiResult.Failure -> _state.update { it.copy(loading = false, error = r.message) }
            }
        }
    }

    companion object {
        fun factory(eventId: Int) = viewModelFactory { initializer { RegistrationListViewModel(eventId) } }
    }
}

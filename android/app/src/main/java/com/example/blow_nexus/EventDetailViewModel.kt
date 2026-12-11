@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EventDetailState(
    val loading: Boolean = true,      // đang tải lần đầu
    val busy: Boolean = false,        // đang gửi đăng ký / hủy: khóa nút để không bấm đúp
    val event: Event? = null,
    val error: String? = null
)

class EventDetailViewModel(private val eventId: Int) : ViewModel() {

    private val _state = MutableStateFlow(EventDetailState())
    val state: StateFlow<EventDetailState> = _state.asStateFlow()

    /** Thông báo ngắn một lần (toast). */
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            applyLoaded(EventRepository.event(eventId))
        }
    }

    /** Tải lại âm thầm (quay về từ màn sửa, hoặc sau khi đăng ký thất bại vì số liệu đã đổi). */
    fun refresh() {
        viewModelScope.launch { applyLoaded(EventRepository.event(eventId)) }
    }

    private fun applyLoaded(r: ApiResult<Event>) {
        when (r) {
            is ApiResult.Success -> _state.update { it.copy(loading = false, event = r.data, error = null) }
            is ApiResult.Failure -> _state.update {
                it.copy(loading = false, error = if (it.event == null) r.message else null)
            }
        }
    }

    // ---- Thành viên: tối đa 2 chạm từ danh sách (mở sự kiện -> Đăng ký) ----
    fun register() = submit("Đăng ký thành công") { EventRepository.register(eventId) }
    fun unregister() = submit("Đã hủy đăng ký") { EventRepository.unregister(eventId) }

    private fun submit(okMessage: String, call: suspend () -> ApiResult<Event>) {
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            when (val r = call()) {
                is ApiResult.Success -> {
                    _state.update { it.copy(busy = false, event = r.data) }
                    _messages.emit(okMessage)
                }
                is ApiResult.Failure -> {
                    _state.update { it.copy(busy = false) }
                    _messages.emit(r.message)
                    refresh()       // hết chỗ / quá hạn / bị hủy: cập nhật lại màn hình cho đúng thực tế
                }
            }
        }
    }

    // ---- Ban điều hành ----
    fun cancelEvent(reason: String) {
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            when (val r = EventRepository.cancel(eventId, reason)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(busy = false, event = r.data.event) }
                    _messages.emit("Đã hủy sự kiện và báo cho ${r.data.notified} người đã đăng ký")
                }
                is ApiResult.Failure -> {
                    _state.update { it.copy(busy = false) }
                    _messages.emit(r.message)
                    refresh()
                }
            }
        }
    }

    companion object {
        fun factory(eventId: Int) = viewModelFactory { initializer { EventDetailViewModel(eventId) } }
    }
}

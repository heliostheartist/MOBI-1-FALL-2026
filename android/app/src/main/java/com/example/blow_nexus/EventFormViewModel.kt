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

data class EventFormState(
    val saving: Boolean = false,
    val existing: Event? = null,                       // sự kiện đang sửa (null khi tạo mới)
    val fieldErrors: Map<String, String> = emptyMap()  // lỗi từng ô do server trả về
)

/** editId = null: tạo mới (UC21). Khác null: sửa (UC22). */
class EventFormViewModel(private val editId: Int?) : ViewModel() {

    private val _state = MutableStateFlow(EventFormState())
    val state: StateFlow<EventFormState> = _state.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()      // lỗi chung (toast)

    private val _saved = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val saved: SharedFlow<String> = _saved.asSharedFlow()            // lưu xong: đóng màn hình

    init {
        if (editId != null) viewModelScope.launch {
            when (val r = EventRepository.event(editId)) {
                is ApiResult.Success -> _state.update { it.copy(existing = r.data) }
                is ApiResult.Failure -> _messages.emit(r.message)
            }
        }
    }

    fun save(req: EventRequest) {
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true, fieldErrors = emptyMap()) }
            val r = if (editId == null) EventRepository.create(req) else EventRepository.update(editId, req)
            when (r) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false) }
                    val n = r.data.notified
                    _saved.emit(
                        if (editId == null) "Đã tạo sự kiện và báo $n thành viên"
                        else if (n > 0) "Đã cập nhật và báo cho $n người đã đăng ký"
                        else "Đã cập nhật sự kiện"
                    )
                }
                is ApiResult.Failure -> {
                    _state.update { it.copy(saving = false, fieldErrors = r.fields) }
                    if (r.fields.isEmpty()) _messages.emit(r.message)
                }
            }
        }
    }

    companion object {
        fun factory(editId: Int?) = viewModelFactory { initializer { EventFormViewModel(editId) } }
    }
}

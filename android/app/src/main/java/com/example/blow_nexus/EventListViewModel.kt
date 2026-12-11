@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EventListState(
    val isAdmin: Boolean = false,
    val filter: EventStatus = EventStatus.UPCOMING,
    val query: String = "",
    val loading: Boolean = false,
    val events: List<Event> = emptyList(),
    val error: String? = null
)

class EventListViewModel : ViewModel() {

    private val _state = MutableStateFlow(EventListState(isAdmin = Session.isAdmin))
    val state: StateFlow<EventListState> = _state.asStateFlow()
    private var job: Job? = null

    init { load() }

    fun setFilter(filter: EventStatus) {
        if (filter == _state.value.filter) return
        _state.update { it.copy(filter = filter) }
        load()
    }

    /** Gõ tới đâu tìm tới đó nhưng đợi 300 ms sau phím cuối để không gọi server liên tục. */
    fun setQuery(query: String) {
        if (query == _state.value.query) return
        _state.update { it.copy(query = query) }
        load(delayMs = 300)
    }

    fun load(delayMs: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            if (delayMs > 0) delay(delayMs)
            if (!Session.isLoggedIn && !loginAs(ApiConfig.MEMBER_USER_ID)) return@launch
            fetch()
        }
    }

    /** Chỉ để demo: đổi giữa tài khoản BĐH và thành viên mẫu rồi tải lại. Khi có đăng nhập thật thì bỏ. */
    fun switchRole() {
        val target = if (Session.isAdmin) ApiConfig.MEMBER_USER_ID else ApiConfig.ADMIN_USER_ID
        job?.cancel()
        job = viewModelScope.launch {
            if (loginAs(target)) fetch()
        }
    }

    private suspend fun loginAs(userId: Int): Boolean {
        _state.update { it.copy(loading = true, error = null) }
        return when (val r = EventRepository.devLogin(userId)) {
            is ApiResult.Success -> {
                Session.set(r.data.token, r.data.user.id, r.data.user.role)
                true
            }
            is ApiResult.Failure -> {
                _state.update { it.copy(loading = false, error = r.message) }
                false
            }
        }
    }

    private suspend fun fetch() {
        _state.update { it.copy(loading = true, error = null, isAdmin = Session.isAdmin) }
        val s = _state.value
        when (val r = EventRepository.events(s.filter, s.query)) {
            is ApiResult.Success -> _state.update { it.copy(loading = false, events = r.data) }
            is ApiResult.Failure -> {
                if (r.httpStatus == 401) Session.clear()      // token hết hạn: lần tải sau sẽ đăng nhập lại
                _state.update { it.copy(loading = false, error = r.message, events = emptyList()) }
            }
        }
    }
}

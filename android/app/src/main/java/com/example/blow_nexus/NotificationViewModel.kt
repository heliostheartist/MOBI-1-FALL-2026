@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NotificationState(val unread: Int = 0, val items: List<NotificationDto> = emptyList())

/** V5: thông báo "sự kiện mới / bị sửa / bị hủy" của thành viên, hiện ở chuông trên màn danh sách. */
class NotificationViewModel : ViewModel() {
    private val _state = MutableStateFlow(NotificationState())
    val state: StateFlow<NotificationState> = _state.asStateFlow()

    fun refresh() {
        if (!Session.isLoggedIn || Session.isAdmin) {
            _state.value = NotificationState()
            unreadBadgeCount.value = 0
            return
        }
        viewModelScope.launch {
            val r = EventRepository.notifications()
            if (r is ApiResult.Success) {
                _state.value = NotificationState(r.data.unread, r.data.items)
                unreadBadgeCount.value = r.data.unread
            }
        }
    }

    fun markAllRead() {
        viewModelScope.launch {
            EventRepository.markAllRead()
            refresh()
        }
    }

    fun markRead(id: Int) {
        viewModelScope.launch {
            EventRepository.markRead(id)
            refresh()
        }
    }

    companion object {
        val unreadBadgeCount = MutableStateFlow(0)
    }
}

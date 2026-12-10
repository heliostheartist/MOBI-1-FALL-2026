package com.example.blow_nexus.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blow_nexus.core.logic.*
import com.example.blow_nexus.core.network.ApiError
import com.example.blow_nexus.core.network.ApiResult
import com.example.blow_nexus.core.network.dto.UserDto
import com.example.blow_nexus.core.session.SessionManager
import com.example.blow_nexus.data.repository.ProfileRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

data class HistoryUi(
    val loaded: Boolean = false,
    val failed: Boolean = false,
    val stats: ProfileStats? = null,
    val rows: List<HistoryRow> = emptyList(),
    val totalCount: Int = 0,
    val expanded: Boolean = false,
)

data class ProfileUi(
    val user: UserDto? = null,
    val refreshing: Boolean = false,
    val history: HistoryUi = HistoryUi(),
    val uploadingAvatar: Boolean = false,
)

class ProfileViewModel(
    private val session: SessionManager,
    private val repo: ProfileRepository,
) : ViewModel() {

    private val refreshing = MutableStateFlow(false)
    private val _errors = Channel<ApiError>(Channel.BUFFERED)
    /** Lỗi làm mới (hiện một lần bằng Toast, không nằm trong state để khỏi lặp lại). */
    val errors = _errors.receiveAsFlow()
    private val entries = MutableStateFlow<List<HistoryEntry>?>(null)
    private val historyFailed = MutableStateFlow(false)
    private val expanded = MutableStateFlow(false)
    private val uploading = MutableStateFlow(false)
    private val _avatarDone = Channel<Unit>(Channel.BUFFERED)
    val avatarDone = _avatarDone.receiveAsFlow()

    val state: StateFlow<ProfileUi> = buildState()

    private fun buildState(): StateFlow<ProfileUi> {
        val historyFlow = combine(entries, historyFailed, expanded) { list, failed, exp ->
            if (list == null) HistoryUi(loaded = failed, failed = failed, expanded = exp)
            else {
                val now = Instant.now()
                val zone = ZoneId.systemDefault()
                val all = list.map {
                    HistoryRow(it.eventId, it.title, ProfileStatsCalculator.dateLabel(it.startTime, zone),
                        ProfileStatsCalculator.statusOf(it, now))
                }
                HistoryUi(
                    loaded = true, failed = false,
                    stats = ProfileStatsCalculator.compute(list, now),
                    rows = if (exp) all else all.take(PREVIEW),
                    totalCount = all.size, expanded = exp,
                )
            }
        }
        return combine(session.user, refreshing, historyFlow, uploading) { u, r, h, up ->
            ProfileUi(u, r, h, up)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUi(session.user.value))
    }

    init { refresh() }

    fun refresh() {
        if (refreshing.value) return
        refreshing.value = true
        viewModelScope.launch {
            val u = repo.refreshUser()
            if (u is ApiResult.Failure) _errors.send(u.error)
            when (val h = repo.history()) {
                is ApiResult.Success -> { entries.value = h.value; historyFailed.value = false }
                is ApiResult.Failure -> historyFailed.value = entries.value == null
            }
            refreshing.value = false
        }
    }

    /** @param jpeg ảnh đã nén (≤ 2 MB). Thành công thì hồ sơ trong phiên được cập nhật và avatar tự đổi. */
    fun uploadAvatar(jpeg: ByteArray) {
        if (uploading.value) return
        uploading.value = true
        viewModelScope.launch {
            when (val r = repo.uploadAvatar(jpeg, "image/jpeg")) {
                is ApiResult.Success -> _avatarDone.send(Unit)
                is ApiResult.Failure -> _errors.send(r.error)
            }
            uploading.value = false
        }
    }

    fun toggleExpanded() { expanded.value = !expanded.value }

    companion object { const val PREVIEW = 3 }
}

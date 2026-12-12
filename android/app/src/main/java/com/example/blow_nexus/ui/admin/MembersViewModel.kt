package com.example.blow_nexus.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blow_nexus.core.network.ApiError
import com.example.blow_nexus.core.network.ApiResult
import com.example.blow_nexus.core.network.dto.CreateMemberRequest
import com.example.blow_nexus.core.network.dto.DepartmentMemberDto
import com.example.blow_nexus.core.network.dto.DepartmentSummaryDto
import com.example.blow_nexus.core.network.dto.MemberDetailDto
import com.example.blow_nexus.core.network.dto.MemberItemDto
import com.example.blow_nexus.core.network.dto.MemberPagination
import com.example.blow_nexus.core.network.dto.UpdateMemberRequest
import com.example.blow_nexus.data.repository.MembersRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MembersUiState(
    val items: List<MemberItemDto> = emptyList(),
    val pagination: MemberPagination = MemberPagination(page = 1, limit = 20, total = 0, totalPages = 1),
    val loading: Boolean = false,
    val error: ApiError? = null,
    val query: String = "",
    val departmentId: Int? = null,
    val departmentName: String = "Tất cả ban",
    val role: String? = null,
    val status: String? = "active",
    val departments: List<DepartmentSummaryDto> = emptyList(),
    val departmentsLoading: Boolean = false,
    val departmentsError: ApiError? = null,
    val departmentMembers: List<DepartmentMemberDto> = emptyList(),
    val departmentMembersLoading: Boolean = false,
    val departmentMembersError: ApiError? = null,
    val assignableMembers: List<MemberItemDto> = emptyList(),
    val assignableLoading: Boolean = false,
    val assignableError: ApiError? = null,
    val selectedDetail: MemberDetailDto? = null,
    val detailLoading: Boolean = false,
    val detailError: ApiError? = null,
    val saving: Boolean = false,
)

sealed interface MembersEvent {
    data class MemberSaved(val member: MemberDetailDto, val isEdit: Boolean) : MembersEvent
    data class MemberRoleUpdated(val member: MemberDetailDto, val message: String) : MembersEvent
    data class DepartmentSaved(val department: DepartmentSummaryDto, val isEdit: Boolean) : MembersEvent
    data class DepartmentDeleted(val departmentId: Int) : MembersEvent
    data class DepartmentMembersSynced(val departmentId: Int, val added: Int, val removed: Int) : MembersEvent
    data class DepartmentMemberPositionUpdated(val departmentId: Int, val member: DepartmentMemberDto) : MembersEvent
    data class DepartmentMemberRemoved(val departmentId: Int, val userId: Int) : MembersEvent
    data class Error(val error: ApiError) : MembersEvent
}

class MembersViewModel(private val repo: MembersRepository) : ViewModel() {

    private val _state = MutableStateFlow(MembersUiState())
    val state: StateFlow<MembersUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<MembersEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<MembersEvent> = _events.asSharedFlow()

    private var listJob: Job? = null
    private var detailJob: Job? = null
    private var deptMembersJob: Job? = null
    private var assignableJob: Job? = null

    fun loadDepartments() {
        viewModelScope.launch {
            _state.update { it.copy(departmentsLoading = true, departmentsError = null) }
            when (val res = repo.listDepartments()) {
                is ApiResult.Success -> _state.update {
                    it.copy(departments = res.value, departmentsLoading = false, departmentsError = null)
                }
                is ApiResult.Failure -> _state.update {
                    it.copy(departmentsLoading = false, departmentsError = res.error)
                }
            }
        }
    }

    fun createDepartment(name: String, description: String?) {
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            when (val res = repo.createDepartment(name.trim(), description?.trim()?.takeIf { it.isNotEmpty() })) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false) }
                    loadDepartments()
                    _events.tryEmit(MembersEvent.DepartmentSaved(res.value, isEdit = false))
                }
                is ApiResult.Failure -> {
                    _state.update { it.copy(saving = false) }
                    _events.tryEmit(MembersEvent.Error(res.error))
                }
            }
        }
    }

    fun updateDepartment(id: Int, name: String, description: String?) {
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            when (val res = repo.updateDepartment(id, name.trim(), description?.trim()?.takeIf { it.isNotEmpty() })) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false) }
                    loadDepartments()
                    _events.tryEmit(MembersEvent.DepartmentSaved(res.value, isEdit = true))
                }
                is ApiResult.Failure -> {
                    _state.update { it.copy(saving = false) }
                    _events.tryEmit(MembersEvent.Error(res.error))
                }
            }
        }
    }

    fun deleteDepartment(id: Int) {
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            when (val res = repo.deleteDepartment(id)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false) }
                    loadDepartments()
                    _events.tryEmit(MembersEvent.DepartmentDeleted(id))
                }
                is ApiResult.Failure -> {
                    _state.update { it.copy(saving = false) }
                    _events.tryEmit(MembersEvent.Error(res.error))
                }
            }
        }
    }

    fun loadDepartmentMembers(departmentId: Int) {
        deptMembersJob?.cancel()
        deptMembersJob = viewModelScope.launch {
            _state.update {
                it.copy(
                    departmentMembers = emptyList(),
                    departmentMembersLoading = true,
                    departmentMembersError = null,
                )
            }
            when (val res = repo.listDepartmentMembers(departmentId)) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        departmentMembers = res.value,
                        departmentMembersLoading = false,
                        departmentMembersError = null,
                    )
                }
                is ApiResult.Failure -> _state.update {
                    it.copy(
                        departmentMembersLoading = false,
                        departmentMembersError = res.error,
                    )
                }
            }
        }
    }

    fun loadAssignableMembers() {
        assignableJob?.cancel()
        assignableJob = viewModelScope.launch {
            _state.update { it.copy(assignableLoading = true, assignableError = null) }
            when (val res = repo.listMembers(page = 1, limit = 100, status = "active")) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        assignableMembers = res.value.data,
                        assignableLoading = false,
                        assignableError = null,
                    )
                }
                is ApiResult.Failure -> _state.update {
                    it.copy(assignableLoading = false, assignableError = res.error)
                }
            }
        }
    }

    fun syncDepartmentMembers(departmentId: Int, targetUserIds: Set<Int>) {
        if (_state.value.saving) return
        viewModelScope.launch {
            val currentIds = _state.value.departmentMembers.map { it.userId }.toSet()
            val toAdd = targetUserIds - currentIds
            val toRemove = currentIds - targetUserIds
            if (toAdd.isEmpty() && toRemove.isEmpty()) {
                _events.tryEmit(MembersEvent.DepartmentMembersSynced(departmentId, added = 0, removed = 0))
                return@launch
            }
            _state.update { it.copy(saving = true) }
            var firstError: ApiError? = null
            var addedCount = 0
            var removedCount = 0
            for (userId in toAdd) {
                when (val res = repo.addDepartmentMember(departmentId, userId, "member")) {
                    is ApiResult.Success -> addedCount++
                    is ApiResult.Failure -> if (firstError == null) firstError = res.error
                }
            }
            for (userId in toRemove) {
                when (val res = repo.removeDepartmentMember(departmentId, userId)) {
                    is ApiResult.Success -> removedCount++
                    is ApiResult.Failure -> if (firstError == null) firstError = res.error
                }
            }
            _state.update { it.copy(saving = false) }
            loadDepartmentMembers(departmentId)
            loadDepartments()
            if (firstError != null) {
                _events.tryEmit(MembersEvent.Error(firstError))
            } else {
                _events.tryEmit(MembersEvent.DepartmentMembersSynced(departmentId, addedCount, removedCount))
            }
        }
    }

    fun updateDepartmentMemberPosition(departmentId: Int, userId: Int, position: String) {
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            when (val res = repo.updateDepartmentMemberPosition(departmentId, userId, position)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false) }
                    loadDepartmentMembers(departmentId)
                    loadDepartments()
                    _events.tryEmit(MembersEvent.DepartmentMemberPositionUpdated(departmentId, res.value))
                }
                is ApiResult.Failure -> {
                    _state.update { it.copy(saving = false) }
                    _events.tryEmit(MembersEvent.Error(res.error))
                }
            }
        }
    }

    fun removeDepartmentMember(departmentId: Int, userId: Int) {
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            when (val res = repo.removeDepartmentMember(departmentId, userId)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false) }
                    loadDepartmentMembers(departmentId)
                    loadDepartments()
                    _events.tryEmit(MembersEvent.DepartmentMemberRemoved(departmentId, userId))
                }
                is ApiResult.Failure -> {
                    _state.update { it.copy(saving = false) }
                    _events.tryEmit(MembersEvent.Error(res.error))
                }
            }
        }
    }

    fun loadMembers(page: Int = _state.value.pagination.page, debounceMs: Long = 0L) {
        listJob?.cancel()
        listJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            val s = _state.value
            _state.update { it.copy(loading = true, error = null) }
            when (val res = repo.listMembers(
                page = page,
                limit = s.pagination.limit,
                query = s.query,
                departmentId = s.departmentId,
                role = s.role,
                status = s.status,
            )) {
                is ApiResult.Success -> {
                    val pag = res.value.pagination ?: MemberPagination(
                        page = page,
                        limit = s.pagination.limit,
                        total = res.value.data.size,
                        totalPages = 1,
                    )
                    _state.update {
                        it.copy(
                            items = res.value.data,
                            pagination = pag.copy(totalPages = pag.totalPages.coerceAtLeast(1)),
                            loading = false,
                            error = null,
                        )
                    }
                }
                is ApiResult.Failure -> {
                    _state.update {
                        it.copy(
                            items = if (res.error.code == "FORBIDDEN") emptyList() else it.items,
                            loading = false,
                            error = res.error,
                        )
                    }
                }
            }
        }
    }

    fun setQuery(query: String) {
        if (_state.value.query == query) return
        _state.update { it.copy(query = query) }
        loadMembers(page = 1, debounceMs = 300L)
    }

    fun setDepartmentFilter(id: Int?, name: String) {
        _state.update { it.copy(departmentId = id, departmentName = name) }
        loadMembers(page = 1)
    }

    fun setRoleFilter(role: String?) {
        _state.update { it.copy(role = role) }
        loadMembers(page = 1)
    }

    fun setStatusFilter(status: String?) {
        _state.update { it.copy(status = status) }
        loadMembers(page = 1)
    }

    fun nextPage() {
        val pag = _state.value.pagination
        if (pag.page < pag.totalPages) loadMembers(page = pag.page + 1)
    }

    fun prevPage() {
        val pag = _state.value.pagination
        if (pag.page > 1) loadMembers(page = pag.page - 1)
    }

    fun loadMemberDetail(id: Int) {
        detailJob?.cancel()
        detailJob = viewModelScope.launch {
            _state.update { it.copy(detailLoading = true, detailError = null) }
            when (val res = repo.getMember(id)) {
                is ApiResult.Success -> _state.update {
                    it.copy(selectedDetail = res.value, detailLoading = false, detailError = null)
                }
                is ApiResult.Failure -> _state.update {
                    it.copy(detailLoading = false, detailError = res.error)
                }
            }
        }
    }

    fun setSelectedDetail(detail: MemberDetailDto?) {
        _state.update { it.copy(selectedDetail = detail, detailLoading = false, detailError = null) }
    }

    fun createMember(
        fullName: String,
        studentId: String,
        email: String,
        phone: String?,
        password: String,
        role: String,
        departmentIds: List<Int>,
    ) {
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            val req = CreateMemberRequest(
                fullName = fullName,
                email = email,
                studentId = studentId,
                phone = phone?.takeIf { it.isNotBlank() },
                password = password,
                role = role,
                departmentIds = departmentIds,
            )
            when (val res = repo.createMember(req)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false, selectedDetail = res.value) }
                    loadMembers(page = 1)
                    loadDepartments()
                    _events.tryEmit(MembersEvent.MemberSaved(res.value, isEdit = false))
                }
                is ApiResult.Failure -> {
                    _state.update { it.copy(saving = false) }
                    _events.tryEmit(MembersEvent.Error(res.error))
                }
            }
        }
    }

    fun updateMember(
        id: Int,
        fullName: String,
        studentId: String,
        email: String,
        phone: String?,
    ) {
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            val req = UpdateMemberRequest(
                fullName = fullName,
                email = email,
                studentId = studentId,
                phone = phone?.takeIf { it.isNotBlank() },
            )
            when (val res = repo.updateMember(id, req)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false, selectedDetail = res.value) }
                    loadMembers()
                    _events.tryEmit(MembersEvent.MemberSaved(res.value, isEdit = true))
                }
                is ApiResult.Failure -> {
                    _state.update { it.copy(saving = false) }
                    _events.tryEmit(MembersEvent.Error(res.error))
                }
            }
        }
    }

    fun updateMemberStatus(id: Int, status: String) {
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            when (val res = repo.updateMemberStatus(id, status)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false, selectedDetail = res.value) }
                    loadMembers()
                    _events.tryEmit(MembersEvent.MemberSaved(res.value, isEdit = true))
                }
                is ApiResult.Failure -> {
                    _state.update { it.copy(saving = false) }
                    _events.tryEmit(MembersEvent.Error(res.error))
                }
            }
        }
    }

    fun updateMemberRole(id: Int, role: String) {
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            when (val res = repo.updateMemberRole(id, role)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false, selectedDetail = res.value) }
                    loadMembers()
                    val label = if (role == "exec") "Ban điều hành" else "Thành viên"
                    _events.tryEmit(
                        MembersEvent.MemberRoleUpdated(
                            member = res.value,
                            message = "Đã cập nhật vai trò hệ thống: $label",
                        )
                    )
                }
                is ApiResult.Failure -> {
                    _state.update { it.copy(saving = false) }
                    _events.tryEmit(MembersEvent.Error(res.error))
                }
            }
        }
    }

    fun assignDepartmentHeadRole(
        memberId: Int,
        departmentId: Int,
        departmentName: String,
        promoteToExec: Boolean,
    ) {
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            if (promoteToExec) {
                when (val roleRes = repo.updateMemberRole(memberId, "exec")) {
                    is ApiResult.Failure -> {
                        _state.update { it.copy(saving = false) }
                        _events.tryEmit(MembersEvent.Error(roleRes.error))
                        return@launch
                    }
                    is ApiResult.Success -> Unit
                }
            }
            when (val posRes = repo.updateDepartmentMemberPosition(departmentId, memberId, "head")) {
                is ApiResult.Success -> {
                    val refreshed = when (val detailRes = repo.getMember(memberId)) {
                        is ApiResult.Success -> detailRes.value
                        is ApiResult.Failure -> _state.value.selectedDetail
                    }
                    _state.update { it.copy(saving = false, selectedDetail = refreshed ?: it.selectedDetail) }
                    loadMembers()
                    loadDepartments()
                    if (refreshed != null) {
                        _events.tryEmit(
                            MembersEvent.MemberRoleUpdated(
                                member = refreshed,
                                message = "Đã phân quyền Trưởng ban · $departmentName",
                            )
                        )
                    }
                }
                is ApiResult.Failure -> {
                    _state.update { it.copy(saving = false) }
                    _events.tryEmit(MembersEvent.Error(posRes.error))
                }
            }
        }
    }
}


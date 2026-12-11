package com.example.blow_nexus.data.repository

import com.example.blow_nexus.core.network.ApiCaller
import com.example.blow_nexus.core.network.ApiResult
import com.example.blow_nexus.core.network.api.LeaveRequestsApi
import com.example.blow_nexus.core.network.dto.LeaveRequestDto
import com.example.blow_nexus.core.network.dto.SubmitLeaveRequest

class LeaveRequestsRepository(
    private val api: LeaveRequestsApi,
    private val caller: ApiCaller,
) {
    suspend fun myRequest(): ApiResult<LeaveRequestDto?> = caller.call { api.myLeaveRequest().data }

    suspend fun submit(reason: String): ApiResult<LeaveRequestDto> =
        caller.call { api.submitLeaveRequest(SubmitLeaveRequest(reason.trim())).data }

    suspend fun pending(): ApiResult<List<LeaveRequestDto>> =
        caller.call { api.listLeaveRequests().data }

    suspend fun approve(id: Long): ApiResult<LeaveRequestDto> =
        caller.call { api.approveLeaveRequest(id).data }
}

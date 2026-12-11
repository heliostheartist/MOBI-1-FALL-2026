package com.example.blow_nexus.core.network.api

import com.example.blow_nexus.core.network.dto.DataEnvelope
import com.example.blow_nexus.core.network.dto.LeaveRequestDto
import com.example.blow_nexus.core.network.dto.SubmitLeaveRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface LeaveRequestsApi {
    @GET("me/leave-request")
    suspend fun myLeaveRequest(): DataEnvelope<LeaveRequestDto?>

    @POST("me/leave-request")
    suspend fun submitLeaveRequest(@Body body: SubmitLeaveRequest): DataEnvelope<LeaveRequestDto>

    @GET("members/leave-requests")
    suspend fun listLeaveRequests(@Query("status") status: String = "pending"): DataEnvelope<List<LeaveRequestDto>>

    @POST("members/leave-requests/{id}/approve")
    suspend fun approveLeaveRequest(@Path("id") id: Long): DataEnvelope<LeaveRequestDto>
}

package com.example.blow_nexus.core.network.api

import com.example.blow_nexus.core.network.dto.AddDepartmentMemberRequest
import com.example.blow_nexus.core.network.dto.CreateDepartmentRequest
import com.example.blow_nexus.core.network.dto.CreateMemberRequest
import com.example.blow_nexus.core.network.dto.DataEnvelope
import com.example.blow_nexus.core.network.dto.DepartmentMemberDto
import com.example.blow_nexus.core.network.dto.DepartmentSummaryDto
import com.example.blow_nexus.core.network.dto.MemberDetailDto
import com.example.blow_nexus.core.network.dto.MembersPagedEnvelope
import com.example.blow_nexus.core.network.dto.MessageData
import com.example.blow_nexus.core.network.dto.UpdateDepartmentMemberPositionRequest
import com.example.blow_nexus.core.network.dto.UpdateDepartmentRequest
import com.example.blow_nexus.core.network.dto.UpdateMemberRequest
import com.example.blow_nexus.core.network.dto.UpdateMemberRoleRequest
import com.example.blow_nexus.core.network.dto.UpdateMemberStatusRequest
import com.example.blow_nexus.core.network.dto.TransferOwnershipRequest
import com.example.blow_nexus.core.network.dto.OwnershipTransferResult
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface MembersApi {
    @POST("club/transfer-ownership")
    suspend fun transferOwnership(@Body body: TransferOwnershipRequest): DataEnvelope<OwnershipTransferResult>

    @GET("members")
    suspend fun listMembers(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("q") query: String? = null,
        @Query("department_id") departmentId: Int? = null,
        @Query("role") role: String? = null,
        @Query("status") status: String? = null,
    ): MembersPagedEnvelope

    @GET("members/{id}")
    suspend fun getMember(@Path("id") id: Int): DataEnvelope<MemberDetailDto>

    @POST("members")
    suspend fun createMember(@Body body: CreateMemberRequest): DataEnvelope<MemberDetailDto>

    @PUT("members/{id}")
    suspend fun updateMember(
        @Path("id") id: Int,
        @Body body: UpdateMemberRequest,
    ): DataEnvelope<MemberDetailDto>

    @PATCH("members/{id}/status")
    suspend fun updateMemberStatus(
        @Path("id") id: Int,
        @Body body: UpdateMemberStatusRequest,
    ): DataEnvelope<MemberDetailDto>

    @PATCH("members/{id}/role")
    suspend fun updateMemberRole(
        @Path("id") id: Int,
        @Body body: UpdateMemberRoleRequest,
    ): DataEnvelope<MemberDetailDto>

    @GET("departments")
    suspend fun listDepartments(): DataEnvelope<List<DepartmentSummaryDto>>

    @POST("departments")
    suspend fun createDepartment(@Body body: CreateDepartmentRequest): DataEnvelope<DepartmentSummaryDto>

    @PUT("departments/{id}")
    suspend fun updateDepartment(
        @Path("id") id: Int,
        @Body body: UpdateDepartmentRequest,
    ): DataEnvelope<DepartmentSummaryDto>

    @DELETE("departments/{id}")
    suspend fun deleteDepartment(@Path("id") id: Int): DataEnvelope<MessageData>

    @GET("departments/{id}/members")
    suspend fun listDepartmentMembers(@Path("id") departmentId: Int): DataEnvelope<List<DepartmentMemberDto>>

    @POST("departments/{id}/members")
    suspend fun addDepartmentMember(
        @Path("id") departmentId: Int,
        @Body body: AddDepartmentMemberRequest,
    ): DataEnvelope<DepartmentMemberDto>

    @PATCH("departments/{id}/members/{userId}")
    suspend fun updateDepartmentMemberPosition(
        @Path("id") departmentId: Int,
        @Path("userId") userId: Int,
        @Body body: UpdateDepartmentMemberPositionRequest,
    ): DataEnvelope<DepartmentMemberDto>

    @DELETE("departments/{id}/members/{userId}")
    suspend fun removeDepartmentMember(
        @Path("id") departmentId: Int,
        @Path("userId") userId: Int,
    ): DataEnvelope<MessageData>
}


package com.example.blow_nexus.data.repository

import com.example.blow_nexus.core.network.ApiCaller
import com.example.blow_nexus.core.network.ApiResult
import com.example.blow_nexus.core.network.api.MembersApi
import com.example.blow_nexus.core.network.dto.AddDepartmentMemberRequest
import com.example.blow_nexus.core.network.dto.CreateDepartmentRequest
import com.example.blow_nexus.core.network.dto.CreateMemberRequest
import com.example.blow_nexus.core.network.dto.DepartmentMemberDto
import com.example.blow_nexus.core.network.dto.DepartmentSummaryDto
import com.example.blow_nexus.core.network.dto.MemberDetailDto
import com.example.blow_nexus.core.network.dto.MembersPagedEnvelope
import com.example.blow_nexus.core.network.dto.UpdateDepartmentMemberPositionRequest
import com.example.blow_nexus.core.network.dto.UpdateDepartmentRequest
import com.example.blow_nexus.core.network.dto.UpdateMemberRequest
import com.example.blow_nexus.core.network.dto.UpdateMemberRoleRequest
import com.example.blow_nexus.core.network.dto.UpdateMemberStatusRequest
import com.example.blow_nexus.core.network.dto.OwnershipTransferResult
import com.example.blow_nexus.core.network.dto.TransferOwnershipRequest

class MembersRepository(
    private val api: MembersApi,
    private val caller: ApiCaller,
) {
    suspend fun transferOwnership(successorId: Int, currentPassword: String): ApiResult<OwnershipTransferResult> =
        caller.call { api.transferOwnership(TransferOwnershipRequest(successorId, currentPassword)).data }

    suspend fun listMembers(
        page: Int = 1,
        limit: Int = 20,
        query: String? = null,
        departmentId: Int? = null,
        role: String? = null,
        status: String? = null,
    ): ApiResult<MembersPagedEnvelope> = caller.call {
        api.listMembers(
            page = page,
            limit = limit,
            query = query?.trim()?.takeIf { it.isNotEmpty() },
            departmentId = departmentId,
            role = role,
            status = status,
        )
    }

    suspend fun getMember(id: Int): ApiResult<MemberDetailDto> =
        caller.call { api.getMember(id).data }

    suspend fun createMember(request: CreateMemberRequest): ApiResult<MemberDetailDto> =
        caller.call { api.createMember(request).data }

    suspend fun updateMember(id: Int, request: UpdateMemberRequest): ApiResult<MemberDetailDto> =
        caller.call { api.updateMember(id, request).data }

    suspend fun updateMemberStatus(id: Int, status: String, reason: String? = null): ApiResult<MemberDetailDto> =
        caller.call { api.updateMemberStatus(id, UpdateMemberStatusRequest(status, reason)).data }

    suspend fun updateMemberRole(id: Int, role: String): ApiResult<MemberDetailDto> =
        caller.call { api.updateMemberRole(id, UpdateMemberRoleRequest(role)).data }

    suspend fun listDepartments(): ApiResult<List<DepartmentSummaryDto>> =
        caller.call { api.listDepartments().data }

    suspend fun createDepartment(name: String, description: String?): ApiResult<DepartmentSummaryDto> =
        caller.call { api.createDepartment(CreateDepartmentRequest(name, description)).data }

    suspend fun updateDepartment(id: Int, name: String, description: String?): ApiResult<DepartmentSummaryDto> =
        caller.call { api.updateDepartment(id, UpdateDepartmentRequest(name, description)).data }

    suspend fun deleteDepartment(id: Int): ApiResult<Unit> =
        caller.call { api.deleteDepartment(id); Unit }

    suspend fun listDepartmentMembers(departmentId: Int): ApiResult<List<DepartmentMemberDto>> =
        caller.call { api.listDepartmentMembers(departmentId).data }

    suspend fun addDepartmentMember(
        departmentId: Int,
        userId: Int,
        position: String = "member",
    ): ApiResult<DepartmentMemberDto> =
        caller.call { api.addDepartmentMember(departmentId, AddDepartmentMemberRequest(userId, position)).data }

    suspend fun updateDepartmentMemberPosition(
        departmentId: Int,
        userId: Int,
        position: String,
    ): ApiResult<DepartmentMemberDto> =
        caller.call {
            api.updateDepartmentMemberPosition(
                departmentId,
                userId,
                UpdateDepartmentMemberPositionRequest(position),
            ).data
        }

    suspend fun removeDepartmentMember(departmentId: Int, userId: Int): ApiResult<Unit> =
        caller.call { api.removeDepartmentMember(departmentId, userId); Unit }
}


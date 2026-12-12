package com.example.blow_nexus.core.network.dto

import com.google.gson.annotations.SerializedName

data class MemberPagination(
    val page: Int,
    val limit: Int,
    val total: Int,
    @SerializedName("total_pages") val totalPages: Int,
)

data class MembersPagedEnvelope(
    val data: List<MemberItemDto>,
    val pagination: MemberPagination?,
)

data class MemberItemDto(
    val id: Int,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("student_id") val studentId: String?,
    val email: String,
    @SerializedName("avatar_url") val avatarUrl: String?,
    val role: String,
    val status: String,
    val departments: List<DepartmentDto>?,
)

data class AttendanceSummaryDto(
    val registered: Int = 0,
    val attended: Int = 0,
)

data class MemberDetailDto(
    val id: Int,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("student_id") val studentId: String?,
    val email: String,
    val phone: String?,
    @SerializedName("avatar_url") val avatarUrl: String?,
    val role: String,
    val status: String,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("status_reason") val statusReason: String? = null,
    val departments: List<DepartmentDto>?,
    @SerializedName("attendance_summary") val attendanceSummary: AttendanceSummaryDto?,
)

data class CreateMemberRequest(
    @SerializedName("full_name") val fullName: String,
    val email: String,
    @SerializedName("student_id") val studentId: String,
    val phone: String?,
    val password: String,
    val role: String,
    @SerializedName("department_ids") val departmentIds: List<Int>,
)

data class UpdateMemberRequest(
    @SerializedName("full_name") val fullName: String,
    val email: String,
    @SerializedName("student_id") val studentId: String,
    val phone: String?,
)

data class UpdateMemberStatusRequest(
    val status: String,
    val reason: String? = null,
)

data class UpdateMemberRoleRequest(
    val role: String,
)

data class TransferOwnershipRequest(
    @SerializedName("new_owner_id") val successorId: Int,
    val password: String,
)

data class OwnershipTransferResult(
    @SerializedName("previous_owner") val previousOwner: OwnershipTransferUser,
    @SerializedName("new_owner") val newOwner: OwnershipTransferUser,
    @SerializedName("transferred_at") val transferredAt: String,
)

data class OwnershipTransferUser(
    val id: Int,
    @SerializedName("full_name") val fullName: String,
    val role: String,
)

data class SubmitLeaveRequest(val reason: String)

data class LeaveRequestDto(
    val id: Long,
    @SerializedName("user_id") val userId: Long,
    val reason: String,
    val status: String,
    @SerializedName("submitted_at") val submittedAt: String? = null,
    @SerializedName("decided_at") val decidedAt: String? = null,
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("student_id") val studentId: String? = null,
    val email: String? = null,
    @SerializedName("member_status") val memberStatus: String? = null,
    @SerializedName("department_names") val departmentNames: String? = null,
)

data class DepartmentSummaryDto(
    val id: Int,
    val name: String,
    val description: String?,
    @SerializedName("member_count") val memberCount: Int = 0,
)

data class CreateDepartmentRequest(
    val name: String,
    val description: String?,
)

data class UpdateDepartmentRequest(
    val name: String,
    val description: String?,
)

data class DepartmentMemberDto(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("student_id") val studentId: String?,
    val email: String,
    @SerializedName("avatar_url") val avatarUrl: String?,
    val role: String,
    val status: String,
    val position: String,
    @SerializedName("joined_at") val joinedAt: String? = null,
)

data class AddDepartmentMemberRequest(
    @SerializedName("user_id") val userId: Int,
    val position: String = "member",
)

data class UpdateDepartmentMemberPositionRequest(
    val position: String,
)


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
)

data class DepartmentSummaryDto(
    val id: Int,
    val name: String,
    val description: String?,
    @SerializedName("member_count") val memberCount: Int = 0,
)


package com.example.blow_nexus.data.repository

import com.example.blow_nexus.core.logic.HistoryEntry
import com.example.blow_nexus.core.logic.ProfileStatsCalculator
import com.example.blow_nexus.core.network.ApiCaller
import com.example.blow_nexus.core.network.ApiResult
import com.example.blow_nexus.core.network.api.MeApi
import com.example.blow_nexus.core.network.dto.UpdateMeRequest
import com.example.blow_nexus.core.network.dto.UserDto
import com.example.blow_nexus.core.session.SessionManager
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class ProfileRepository(
    private val api: MeApi,
    private val caller: ApiCaller,
    private val session: SessionManager,
) {
    suspend fun refreshUser(): ApiResult<UserDto> =
        caller.call { api.getMe().data }.also { if (it is ApiResult.Success) session.updateUser(it.value) }

    /** phone = null nghĩa là xóa số điện thoại. */
    suspend fun updatePhone(phone: String?): ApiResult<UserDto> =
        caller.call { api.updateMe(UpdateMeRequest(phone)).data }
            .also { if (it is ApiResult.Success) session.updateUser(it.value) }

    /** Lấy tối đa 100 sự kiện gần nhất để tính số liệu trên màn Cá nhân. */
    suspend fun history(): ApiResult<List<HistoryEntry>> =
        caller.call { api.history(1, 100) }.map { env ->
            env.data.mapNotNull { dto ->
                val start = ProfileStatsCalculator.parseInstantOrNull(dto.startTime) ?: return@mapNotNull null
                HistoryEntry(dto.eventId, dto.title, start, dto.attended == true)
            }.sortedByDescending { it.startTime }
        }

    suspend fun uploadAvatar(bytes: ByteArray, mime: String): ApiResult<UserDto> {
        val ext = if (mime == "image/png") "png" else "jpg"
        val part = MultipartBody.Part.createFormData("file", "avatar.$ext", bytes.toRequestBody(mime.toMediaType()))
        val up = caller.call { api.uploadAvatar(part) }
        return when (up) {
            is ApiResult.Failure -> up
            is ApiResult.Success -> refreshUser()
        }
    }
}

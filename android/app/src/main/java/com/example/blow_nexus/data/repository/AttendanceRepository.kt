package com.example.blow_nexus.data.repository

import com.example.blow_nexus.core.network.ApiCaller
import com.example.blow_nexus.core.network.ApiResult
import com.example.blow_nexus.core.network.api.AttendanceApi
import com.example.blow_nexus.core.network.dto.AttendanceCheckInRequest
import com.example.blow_nexus.core.network.dto.AttendanceCheckInResult

class AttendanceRepository(private val api: AttendanceApi, private val caller: ApiCaller) {
    suspend fun checkIn(token: String): ApiResult<AttendanceCheckInResult> =
        caller.call { api.checkIn(AttendanceCheckInRequest(token)).data }
}

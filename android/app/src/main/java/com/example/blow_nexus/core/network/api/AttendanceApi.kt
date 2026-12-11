package com.example.blow_nexus.core.network.api

import com.example.blow_nexus.core.network.dto.AttendanceCheckInRequest
import com.example.blow_nexus.core.network.dto.AttendanceCheckInResult
import com.example.blow_nexus.core.network.dto.DataEnvelope
import retrofit2.http.Body
import retrofit2.http.POST

interface AttendanceApi {
    @POST("attendance")
    suspend fun checkIn(@Body body: AttendanceCheckInRequest): DataEnvelope<AttendanceCheckInResult>
}

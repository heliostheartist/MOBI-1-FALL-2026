package com.example.blow_nexus.core.network.api

import com.example.blow_nexus.core.network.dto.*
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT

interface AuthApi {
    @POST("auth/login") suspend fun login(@Body body: LoginRequest): DataEnvelope<LoginData>
    @POST("auth/logout") suspend fun logout(): DataEnvelope<MessageData>
    @POST("auth/forgot-password") suspend fun forgotPassword(@Body body: ForgotPasswordRequest): DataEnvelope<MessageData>
    @POST("auth/reset-password") suspend fun resetPassword(@Body body: ResetPasswordRequest): DataEnvelope<MessageData>
    @PUT("auth/change-password") suspend fun changePassword(@Body body: ChangePasswordRequest): DataEnvelope<ChangePasswordData>
}

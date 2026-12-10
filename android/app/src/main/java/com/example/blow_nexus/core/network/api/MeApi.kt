package com.example.blow_nexus.core.network.api

import com.example.blow_nexus.core.network.dto.*
import okhttp3.MultipartBody
import retrofit2.http.*

interface MeApi {
    @GET("me") suspend fun getMe(): DataEnvelope<UserDto>
    @PUT("me") suspend fun updateMe(@Body body: UpdateMeRequest): DataEnvelope<UserDto>

    @Multipart
    @POST("me/avatar")
    suspend fun uploadAvatar(@Part file: MultipartBody.Part): DataEnvelope<AvatarData>

    @GET("me/history")
    suspend fun history(@Query("page") page: Int, @Query("limit") limit: Int): PagedEnvelope<HistoryItemDto>
}

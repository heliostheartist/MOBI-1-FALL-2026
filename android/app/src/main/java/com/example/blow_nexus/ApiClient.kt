@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

object ApiConfig {
    /**
     * Máy ảo (emulator): 10.0.2.2 chính là máy tính đang chạy API.
     * Điện thoại thật cắm cáp: chạy `adb reverse tcp:3000 tcp:3000` rồi đổi thành "http://localhost:3000/".
     * Điện thoại thật dùng Wi-Fi: đổi thành IP của máy tính, ví dụ "http://192.168.1.10:3000/".
     */
    const val BASE_URL = "http://10.0.2.2:3000/"

    // Tài khoản mẫu trong sql/seed.sql, dùng cho đăng nhập thử
    const val ADMIN_USER_ID = 1
    const val MEMBER_USER_ID = 2
}

interface EventApi {
    @POST("api/dev/login")
    suspend fun devLogin(@Body body: DevLoginRequest): Response<DevLoginResponse>

    // UC24, UC25
    @GET("api/events")
    suspend fun events(
        @Query("status") status: String?,
        @Query("q") q: String?,
        @Query("page") page: Int,
        @Query("limit") limit: Int
    ): Response<EventListResponse>

    @GET("api/events/{id}")
    suspend fun event(@Path("id") id: Int): Response<EventResponse>

    // UC21, UC22, UC23 (chỉ BĐH)
    @POST("api/events")
    suspend fun createEvent(@Body body: EventRequest): Response<ActionResponse>

    @PUT("api/events/{id}")
    suspend fun updateEvent(@Path("id") id: Int, @Body body: EventRequest): Response<ActionResponse>

    @POST("api/events/{id}/cancel")
    suspend fun cancelEvent(@Path("id") id: Int, @Body body: CancelRequest): Response<ActionResponse>

    // UC26, UC27 (chỉ thành viên)
    @POST("api/events/{id}/registrations")
    suspend fun register(@Path("id") id: Int): Response<RegisterResponse>

    @DELETE("api/events/{id}/registrations/me")
    suspend fun unregister(@Path("id") id: Int): Response<EventResponse>

    // UC28 (chỉ BĐH)
    @GET("api/events/{id}/registrations")
    suspend fun registrations(
        @Path("id") id: Int,
        @Query("page") page: Int,
        @Query("limit") limit: Int
    ): Response<RegistrationListResponse>

    // V5
    @GET("api/notifications")
    suspend fun notifications(@Query("limit") limit: Int): Response<NotificationListResponse>

    @POST("api/notifications/read-all")
    suspend fun markAllRead(): Response<OkResponse>
}

object ApiClient {
    val api: EventApi by lazy {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val builder = chain.request().newBuilder()
                Session.token?.let { builder.header("Authorization", "Bearer $it") }
                chain.proceed(builder.build())
            }
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EventApi::class.java)
    }
}
